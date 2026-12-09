package com.example.data

import com.example.model.LedgerRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToLong

// Paste your deployed Google Apps Script Web App URL here (or set it inside the app's Sheets Settings dialog)
const val API_URL = "https://script.google.com/macros/s/AKfycbwWhSYqHE9quljKcgBkF3Zoo_GamQ1VmlxCWXwBXofmKD1IIExV14ziGudswkZnM50VYA/exec"

data class SheetPayload(
    val type: String, // "Sale" | "Expense"
    val orderType: String, // "Dine-In" | "Takeaway" | "Delivery" | "N/A"
    val customerOrCategory: String,
    val itemsOrDescription: String,
    val paymentMethod: String,
    val amount: Long
) {
    fun toJsonString(): String {
        return JSONObject().apply {
            put("type", type)
            put("orderType", orderType)
            put("customerOrCategory", customerOrCategory)
            put("itemsOrDescription", itemsOrDescription)
            put("paymentMethod", paymentMethod)
            put("amount", amount)
        }.toString()
    }
}

data class UserRegistrationPayload(
    val name: String,
    val email: String,
    val phone: String,
    val city: String = "Faisalabad, Pakistan"
) {
    fun toJsonString(): String {
        return JSONObject().apply {
            put("action", "registerUser")
            put("sheet", "Users")
            put("sheetName", "Users")
            put("type", "User")
            put("name", name)
            put("email", email)
            put("phone", phone)
            put("contactNumber", phone)
            put("city", city)
        }.toString()
    }
}

const val APPS_SCRIPT_TEMPLATE = """function doPost(e) {
  var ss = SpreadsheetApp.getActiveSpreadsheet();
  var data = JSON.parse(e.postData.contents);

  // Route Customer Registration into "Users" tab
  if (data.sheet === "Users" || data.sheetName === "Users" || data.type === "User" || data.action === "registerUser") {
    var userSheet = ss.getSheetByName("Users") || ss.insertSheet("Users");
    if (userSheet.getLastRow() === 0) {
      userSheet.appendRow(["Timestamp", "Name", "Email", "Contact Number", "City"]);
    }
    userSheet.appendRow([
      new Date(),
      data.name || "",
      data.email || "",
      data.contactNumber || data.phone || "",
      data.city || "Faisalabad"
    ]);
    return ContentService.createTextOutput(JSON.stringify({ status: "success", sheet: "Users" }))
      .setMimeType(ContentService.MimeType.JSON);
  }

  // Default: Save Sale / Expense into main sheet
  var txSheet = ss.getSheets()[0];
  if (txSheet.getLastRow() === 0) {
    txSheet.appendRow(["Timestamp", "Type", "Order Type", "Customer / Category", "Items / Description", "Payment Method", "Amount"]);
  }
  txSheet.appendRow([
    new Date(),
    data.type || "Sale",
    data.orderType || "N/A",
    data.customerOrCategory || "",
    data.itemsOrDescription || "",
    data.paymentMethod || "",
    Number(data.amount || 0)
  ]);
  return ContentService.createTextOutput(JSON.stringify({ status: "success" }))
    .setMimeType(ContentService.MimeType.JSON);
}

function doGet() {
  var sheet = SpreadsheetApp.getActiveSpreadsheet().getSheets()[0];
  var rows = sheet.getDataRange().getValues();
  return ContentService.createTextOutput(JSON.stringify(rows))
    .setMimeType(ContentService.MimeType.JSON);
}"""

class GoogleSheetsApi {

    private val getClient: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    // Manual redirect handling for POST -> 302 GET so Google Apps Script /exec -> googleusercontent.com works reliably
    private val postNoRedirectClient: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val plainTextMediaType = "text/plain;charset=utf-8".toMediaType()

    fun isValidConfiguredUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.startsWith("https://") &&
            !trimmed.contains("APNA_WEB_APP_URL", ignoreCase = true) &&
            trimmed.length > 16
    }

    suspend fun fetchTransactions(targetUrl: String): Result<List<LedgerRecord>> =
        withContext(Dispatchers.IO) {
            val cleanUrl = targetUrl.trim().replace("\n", "").replace("\r", "")
            if (!isValidConfiguredUrl(cleanUrl)) {
                return@withContext Result.failure(
                    IllegalStateException("Google Sheets Web App URL is not configured yet.")
                )
            }

            try {
                val request = Request.Builder()
                    .url(cleanUrl)
                    .get()
                    .header("User-Agent", "EatAndEarnPOS/1.0")
                    .header("Accept", "application/json, text/plain, */*")
                    .build()

                getClient.newCall(request).execute().use { response ->
                    val finalHost = response.request.url.host
                    val bodyString = response.body?.string().orEmpty().trim()

                    if (finalHost.contains("accounts.google.com", ignoreCase = true)) {
                        return@withContext Result.failure(
                            IOException("Apps Script asked for Google Sign-In. Redeploy with 'Execute as: Me' and 'Who has access: Anyone'.")
                        )
                    }
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IOException("Server returned HTTP ${response.code}")
                        )
                    }
                    if (bodyString.isEmpty()) {
                        return@withContext Result.success(emptyList())
                    }
                    if (isHtmlResponse(bodyString)) {
                        return@withContext Result.failure(
                            IOException(diagnoseHtmlError(bodyString, isGet = true))
                        )
                    }
                    val parsed = parseSheetsResponse(bodyString)
                    Result.success(parsed)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun postTransaction(targetUrl: String, payload: SheetPayload): Result<String> =
        postRawJson(targetUrl, payload.toJsonString())

    suspend fun registerCustomerInSheets(targetUrl: String, payload: UserRegistrationPayload): Result<String> =
        postRawJson(targetUrl, payload.toJsonString())

    private suspend fun postRawJson(targetUrl: String, jsonBody: String): Result<String> =
        withContext(Dispatchers.IO) {
            val cleanUrl = targetUrl.trim().replace("\n", "").replace("\r", "")
            if (!isValidConfiguredUrl(cleanUrl)) {
                return@withContext Result.failure(
                    IllegalStateException("Google Sheets Web App URL is not configured yet.")
                )
            }

            try {
                val requestBody = jsonBody.toRequestBody(plainTextMediaType)
                val postRequest = Request.Builder()
                    .url(cleanUrl)
                    .post(requestBody)
                    .header("User-Agent", "EatAndEarnPOS/1.0")
                    .header("Content-Type", "text/plain;charset=utf-8")
                    .header("Accept", "application/json, text/plain, */*")
                    .build()

                postNoRedirectClient.newCall(postRequest).execute().use { initialResponse ->
                    val code = initialResponse.code

                    // Google Apps Script executes doPost() and responds with 302 -> script.googleusercontent.com
                    if (code in 301..303 || code == 307 || code == 308) {
                        val location = initialResponse.header("Location").orEmpty()
                        if (location.contains("accounts.google.com", ignoreCase = true)) {
                            return@withContext Result.failure(
                                IOException("Apps Script asked for Google Sign-In. Redeploy with 'Execute as: Me' and 'Who has access: Anyone'.")
                            )
                        }
                        if (location.isBlank()) {
                            return@withContext Result.success("OK")
                        }
                        val redirectUrl = initialResponse.request.url.resolve(location)?.toString() ?: location
                        val followGet = Request.Builder()
                            .url(redirectUrl)
                            .get()
                            .header("User-Agent", "EatAndEarnPOS/1.0")
                            .header("Accept", "application/json, text/plain, */*")
                            .build()

                        getClient.newCall(followGet).execute().use { finalResponse ->
                            val finalHost = finalResponse.request.url.host
                            val responseText = finalResponse.body?.string().orEmpty().trim()
                            if (finalHost.contains("accounts.google.com", ignoreCase = true)) {
                                return@withContext Result.failure(
                                    IOException("Apps Script asked for Google Sign-In. Redeploy with 'Execute as: Me' and 'Who has access: Anyone'.")
                                )
                            }
                            if (!finalResponse.isSuccessful) {
                                return@withContext Result.failure(
                                    IOException("Sync failed (HTTP ${finalResponse.code})")
                                )
                            }
                            if (isHtmlResponse(responseText) && isAppsScriptErrorHtml(responseText)) {
                                return@withContext Result.failure(
                                    IOException(diagnoseHtmlError(responseText, isGet = false))
                                )
                            }
                            return@withContext Result.success(responseText.ifBlank { "OK" })
                        }
                    }

                    val responseText = initialResponse.body?.string().orEmpty().trim()
                    if (!initialResponse.isSuccessful) {
                        return@withContext Result.failure(
                            IOException("Sync failed (HTTP $code)")
                        )
                    }
                    if (isHtmlResponse(responseText) && isAppsScriptErrorHtml(responseText)) {
                        return@withContext Result.failure(
                            IOException(diagnoseHtmlError(responseText, isGet = false))
                        )
                    }
                    Result.success(responseText.ifBlank { "OK" })
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun isHtmlResponse(body: String): Boolean {
        val sample = body.trimStart().take(40)
        return sample.startsWith("<!DOCTYPE", ignoreCase = true) ||
            sample.startsWith("<html", ignoreCase = true) ||
            sample.startsWith("<head", ignoreCase = true)
    }

    private fun isAppsScriptErrorHtml(html: String): Boolean {
        val lower = html.lowercase(Locale.US)
        return lower.contains("accounts.google.com") ||
            lower.contains("servicelogin") ||
            lower.contains("script function not found") ||
            lower.contains("typeerror") ||
            lower.contains("referenceerror") ||
            lower.contains("exception:") ||
            lower.contains("sorry, unable to open") ||
            lower.contains("page not found") ||
            lower.contains("sign in")
    }

    private fun diagnoseHtmlError(html: String, isGet: Boolean): String {
        val lower = html.lowercase(Locale.US)
        return when {
            lower.contains("accounts.google.com") || lower.contains("servicelogin") || lower.contains("sign in") ->
                "Access denied by Google. In Apps Script, set Execute as: 'Me' and Who has access: 'Anyone' (create a New Deployment)."
            lower.contains("script function not found: doget") ->
                "Apps Script is missing a doGet(e) function to fetch ledger rows."
            lower.contains("script function not found: dopost") ->
                "Apps Script is missing a doPost(e) function to save orders/expenses."
            lower.contains("script function not found") ->
                "Apps Script function not found. Ensure both doGet(e) and doPost(e) exist in Code.gs."
            lower.contains("page not found") || lower.contains("sorry, unable to open") ->
                "Web App URL not found. Check your Apps Script deployment URL."
            else -> {
                val cleanText = html
                    .replace(Regex("<style[^>]*>.*?</style>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)), " ")
                    .replace(Regex("<script[^>]*>.*?</script>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)), " ")
                    .replace(Regex("<[^>]+>"), " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                    .take(120)
                if (cleanText.isNotBlank()) {
                    "Apps Script error: $cleanText"
                } else if (isGet) {
                    "Expected JSON from doGet(e) but received HTML. Check your Apps Script deployment."
                } else {
                    "Unexpected HTML response from Apps Script. Check your doPost(e) script."
                }
            }
        }
    }

    internal fun parseSheetsResponse(rawJson: String): List<LedgerRecord> {
        val trimmed = rawJson.trim()
        val array: JSONArray = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                when {
                    root.has("data") && root.optJSONArray("data") != null -> root.getJSONArray("data")
                    root.has("records") && root.optJSONArray("records") != null -> root.getJSONArray("records")
                    root.has("rows") && root.optJSONArray("rows") != null -> root.getJSONArray("rows")
                    root.has("values") && root.optJSONArray("values") != null -> root.getJSONArray("values")
                    root.has("transactions") && root.optJSONArray("transactions") != null -> root.getJSONArray("transactions")
                    else -> JSONArray()
                }
            }
            else -> JSONArray()
        }

        if (array.length() == 0) return emptyList()

        // Support 2D array format (row 0 = header names, rows 1..N = data)
        val firstElement = array.opt(0)
        if (firstElement is JSONArray) {
            return parse2DArrayRows(array)
        }

        val records = mutableListOf<LedgerRecord>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val record = parseObjectRow(obj, i)
            if (record != null) {
                records.add(record)
            }
        }
        return records.sortedByDescending { it.timestampMillis }
    }

    private fun parse2DArrayRows(array: JSONArray): List<LedgerRecord> {
        val headerRow = array.optJSONArray(0) ?: return emptyList()
        val headers = (0 until headerRow.length()).map {
            headerRow.optString(it).trim()
        }
        val records = mutableListOf<LedgerRecord>()
        for (i in 1 until array.length()) {
            val row = array.optJSONArray(i) ?: continue
            val obj = JSONObject()
            for (c in headers.indices) {
                if (headers[c].isNotBlank()) {
                    obj.put(headers[c], row.opt(c))
                }
            }
            parseObjectRow(obj, i)?.let { records.add(it) }
        }
        return records.sortedByDescending { it.timestampMillis }
    }

    private fun parseObjectRow(obj: JSONObject, index: Int): LedgerRecord? {
        val normalized = mutableMapOf<String, Any?>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            normalized[k.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")] = obj.opt(k)
        }

        fun getString(vararg candidates: String): String {
            for (key in candidates) {
                val value = normalized[key]?.toString()?.trim()
                if (!value.isNullOrEmpty() && !value.equals("null", ignoreCase = true)) {
                    return value
                }
            }
            return ""
        }

        val rawType = getString("type", "transactiontype", "recordtype")
        val type = when {
            rawType.contains("exp", ignoreCase = true) -> "Expense"
            rawType.contains("sale", ignoreCase = true) || rawType.contains("order", ignoreCase = true) -> "Sale"
            rawType.isNotBlank() -> rawType
            else -> return null
        }

        val rawAmount = getString("amount", "total", "grandtotal", "amountpkr", "price")
            .replace("PKR", "", ignoreCase = true)
            .replace("Rs.", "", ignoreCase = true)
            .replace("Rs", "", ignoreCase = true)
            .replace(",", "")
            .trim()
        val amountLong = rawAmount.toDoubleOrNull()?.roundToLong()?.let { abs(it) } ?: 0L

        val orderType = getString("ordertype", "service", "mode").ifBlank {
            if (type == "Sale") "Dine-In" else "N/A"
        }
        val customerOrCategory = getString(
            "customerorcategory",
            "customer",
            "category",
            "customername",
            "expensecategory",
            "table"
        ).ifBlank { if (type == "Sale") "Walk-in Customer" else "Other" }

        val itemsOrDescription = getString(
            "itemsordescription",
            "items",
            "description",
            "details",
            "notes"
        ).ifBlank { if (type == "Sale") "POS Order" else "Daily Expense" }

        val paymentMethod = getString(
            "paymentmethod",
            "payment",
            "paidfrom",
            "method"
        ).ifBlank { if (type == "Sale") "Cash" else "Cash Drawer" }

        val rawTimestamp = getString("timestamp", "date", "createdat", "datetime", "time")
        val timestampMillis = parseTimestamp(rawTimestamp)

        val explicitId = getString("id", "orderid", "txid", "receiptid", "ref")
        val stableId = explicitId.ifBlank {
            val prefix = if (type == "Sale") "ENE" else "EXP"
            "$prefix-S-${(index + 1).toString().padStart(4, '0')}-${abs((rawTimestamp + customerOrCategory + amountLong).hashCode()) % 9999}"
        }

        return LedgerRecord(
            id = stableId,
            type = type,
            orderType = orderType,
            customerOrCategory = customerOrCategory,
            itemsOrDescription = itemsOrDescription,
            paymentMethod = paymentMethod,
            amount = amountLong,
            timestampMillis = timestampMillis,
            isSynced = true
        )
    }

    private fun parseTimestamp(raw: String): Long {
        if (raw.isBlank()) return System.currentTimeMillis()
        raw.toLongOrNull()?.let { numeric ->
            return if (numeric < 10_000_000_000L) numeric * 1000L else numeric
        }
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd",
            "dd/MM/yyyy HH:mm:ss",
            "MM/dd/yyyy HH:mm:ss",
            "dd/MM/yyyy",
            "MM/dd/yyyy",
            "dd MMM yyyy, hh:mm a",
            "EEE MMM dd yyyy HH:mm:ss"
        )
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    if (pattern.endsWith("'Z'")) {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                }
                val parsed = sdf.parse(raw)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // Try next format
            }
        }
        return System.currentTimeMillis()
    }
}
