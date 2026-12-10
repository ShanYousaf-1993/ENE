package com.example.data

import com.example.model.LedgerRecord
import com.example.model.MenuCategory
import com.example.model.MenuItem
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

// Paste your deployed Google Apps Script Web App URL here (or set it inside Admin -> Sheets Settings)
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

  // 1) Customer Registration -> "Users" sheet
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
    return jsonResponse({ status: "success", sheet: "Users" });
  }

  // 2) Menu & Deals CRUD -> "Menu" sheet (2-Way Sync)
  if (data.sheet === "Menu" || data.sheetName === "Menu") {
    var menuSheet = ss.getSheetByName("Menu") || ss.insertSheet("Menu");
    var headers = ["ID", "Name", "Price", "Category", "Tag", "Description", "Variants", "IsDeal", "SortOrder"];
    if (menuSheet.getLastRow() === 0) {
      menuSheet.appendRow(headers);
    }

    if (data.action === "syncFullMenu" && Array.isArray(data.items)) {
      menuSheet.clear();
      menuSheet.appendRow(headers);
      var rows = data.items.map(function(it) {
        return [it.id, it.name, Number(it.price || 0), it.category, it.tag || "", it.description || "", it.variants || "", Boolean(it.isDeal), Number(it.sortOrder || 100)];
      });
      if (rows.length > 0) {
        menuSheet.getRange(2, 1, rows.length, headers.length).setValues(rows);
      }
      return jsonResponse({ status: "success", sheet: "Menu", count: rows.length });
    }

    var all = menuSheet.getDataRange().getValues();
    var targetId = String(data.id || "");
    var foundRow = -1;
    for (var r = 1; r < all.length; r++) {
      if (String(all[r][0]) === targetId) {
        foundRow = r + 1;
        break;
      }
    }

    if (data.action === "deleteMenu") {
      if (foundRow > 0) menuSheet.deleteRow(foundRow);
      return jsonResponse({ status: "deleted", id: targetId });
    }

    var rowData = [
      targetId,
      data.name || "",
      Number(data.price || 0),
      data.category || "BURGERS",
      data.tag || "",
      data.description || "",
      data.variants || "",
      Boolean(data.isDeal),
      Number(data.sortOrder || 100)
    ];
    if (foundRow > 0) {
      menuSheet.getRange(foundRow, 1, 1, headers.length).setValues([rowData]);
    } else {
      menuSheet.appendRow(rowData);
    }
    return jsonResponse({ status: "success", sheet: "Menu", id: targetId });
  }

  // 3) Default: Sales Orders & Daily Expenses -> Sheet 1 ("Transactions")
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
  return jsonResponse({ status: "success", sheet: txSheet.getName() });
}

function doGet(e) {
  var ss = SpreadsheetApp.getActiveSpreadsheet();
  var sheetParam = (e && e.parameter && e.parameter.sheet) ? String(e.parameter.sheet) : "";

  if (sheetParam === "Menu") {
    var menuSheet = ss.getSheetByName("Menu");
    if (!menuSheet) return jsonResponse([]);
    return jsonResponse(menuSheet.getDataRange().getValues());
  }
  if (sheetParam === "Users") {
    var userSheet = ss.getSheetByName("Users");
    if (!userSheet) return jsonResponse([]);
    return jsonResponse(userSheet.getDataRange().getValues());
  }

  var txSheet = ss.getSheets()[0];
  return jsonResponse(txSheet.getDataRange().getValues());
}

function jsonResponse(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj))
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
        getRawString(targetUrl, sheetQuery = null).mapCatching { body ->
            if (body.isBlank()) emptyList() else parseSheetsResponse(body)
        }

    suspend fun fetchMenuFromSheets(targetUrl: String): Result<List<MenuItem>> =
        getRawString(targetUrl, sheetQuery = "Menu").mapCatching { body ->
            if (body.isBlank()) emptyList() else parseMenuResponse(body)
        }

    suspend fun postTransaction(targetUrl: String, payload: SheetPayload): Result<String> =
        postRawJson(targetUrl, payload.toJsonString())

    suspend fun registerCustomerInSheets(targetUrl: String, payload: UserRegistrationPayload): Result<String> =
        postRawJson(targetUrl, payload.toJsonString())

    suspend fun upsertMenuItemInSheets(targetUrl: String, item: MenuItem): Result<String> {
        val json = JSONObject().apply {
            put("sheet", "Menu")
            put("sheetName", "Menu")
            put("action", "upsertMenu")
            put("id", item.id)
            put("name", item.name)
            put("price", item.pricePkr)
            put("category", item.category.name)
            put("tag", item.tag)
            put("description", item.description)
            put("variants", item.variantsSpec)
            put("isDeal", item.isDeal)
            put("sortOrder", item.sortOrder)
        }.toString()
        return postRawJson(targetUrl, json)
    }

    suspend fun deleteMenuItemInSheets(targetUrl: String, itemId: String): Result<String> {
        val json = JSONObject().apply {
            put("sheet", "Menu")
            put("sheetName", "Menu")
            put("action", "deleteMenu")
            put("id", itemId)
        }.toString()
        return postRawJson(targetUrl, json)
    }

    suspend fun pushFullMenuToSheets(targetUrl: String, items: List<MenuItem>): Result<String> {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("price", item.pricePkr)
                    put("category", item.category.name)
                    put("tag", item.tag)
                    put("description", item.description)
                    put("variants", item.variantsSpec)
                    put("isDeal", item.isDeal)
                    put("sortOrder", item.sortOrder)
                }
            )
        }
        val json = JSONObject().apply {
            put("sheet", "Menu")
            put("sheetName", "Menu")
            put("action", "syncFullMenu")
            put("items", arr)
        }.toString()
        return postRawJson(targetUrl, json)
    }

    private suspend fun getRawString(targetUrl: String, sheetQuery: String?): Result<String> =
        withContext(Dispatchers.IO) {
            val cleanBase = targetUrl.trim().replace("\n", "").replace("\r", "")
            if (!isValidConfiguredUrl(cleanBase)) {
                return@withContext Result.failure(
                    IllegalStateException("Google Sheets Web App URL is not configured yet.")
                )
            }

            val finalUrl = if (sheetQuery.isNullOrBlank()) {
                cleanBase
            } else {
                val sep = if (cleanBase.contains("?")) "&" else "?"
                "${cleanBase}${sep}sheet=$sheetQuery"
            }

            try {
                val request = Request.Builder()
                    .url(finalUrl)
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
                    if (isHtmlResponse(bodyString)) {
                        return@withContext Result.failure(
                            IOException(diagnoseHtmlError(bodyString, isGet = true))
                        )
                    }
                    Result.success(bodyString)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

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
                "Apps Script is missing a doGet(e) function to fetch rows."
            lower.contains("script function not found: dopost") ->
                "Apps Script is missing a doPost(e) function to save records."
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

    internal fun parseMenuResponse(rawJson: String): List<MenuItem> {
        val trimmed = rawJson.trim()
        val array = extractJsonArray(trimmed)
        if (array.length() == 0) return emptyList()

        val objects: List<JSONObject> = if (array.opt(0) is JSONArray) {
            val headerRow = array.optJSONArray(0) ?: return emptyList()
            val headers = (0 until headerRow.length()).map { headerRow.optString(it).trim() }
            // Verify this actually looks like a Menu sheet (must contain a Name & Price header, not a Transactions sheet)
            val lowerHeaders = headers.map { it.lowercase(Locale.US) }
            if (lowerHeaders.none { it.contains("name") } || lowerHeaders.none { it.contains("price") }) {
                return emptyList()
            }
            (1 until array.length()).mapNotNull { i ->
                val row = array.optJSONArray(i) ?: return@mapNotNull null
                JSONObject().apply {
                    for (c in headers.indices) {
                        if (headers[c].isNotBlank()) put(headers[c], row.opt(c))
                    }
                }
            }
        } else {
            (0 until array.length()).mapNotNull { array.optJSONObject(it) }
        }

        return objects.mapIndexedNotNull { idx, obj ->
            val norm = normalizeKeys(obj)
            val name = pickStr(norm, "name", "itemname", "title")
            if (name.isBlank()) return@mapIndexedNotNull null
            val rawPrice = pickStr(norm, "price", "pricepkr", "amount")
                .replace("PKR", "", ignoreCase = true)
                .replace("Rs.", "", ignoreCase = true)
                .replace(",", "")
                .trim()
            val price = rawPrice.toDoubleOrNull()?.roundToLong()?.let { abs(it) } ?: 0L
            val variants = pickStr(norm, "variants", "sizes", "variantsspec")
            if (price <= 0L && variants.isBlank()) return@mapIndexedNotNull null

            val catStr = pickStr(norm, "category", "cat", "group")
            val category = MenuCategory.fromNameOrLabel(catStr)
            val isDealStr = pickStr(norm, "isdeal", "deal")
            val isDeal = isDealStr.equals("true", ignoreCase = true) || category == MenuCategory.DEALS
            val id = pickStr(norm, "id", "itemid").ifBlank {
                "sheet_item_${idx}_${abs(name.hashCode()) % 9999}"
            }
            val sortOrder = pickStr(norm, "sortorder", "order").toIntOrNull() ?: (200 + idx)

            MenuItem(
                id = id,
                name = name,
                pricePkr = if (price > 0L) price else MenuItem.parseVariantsSpec(variants).firstOrNull()?.pricePkr ?: 0L,
                tag = pickStr(norm, "tag", "badge").ifBlank { category.label },
                category = if (isDeal) MenuCategory.DEALS else category,
                description = pickStr(norm, "description", "details", "subtitle"),
                variantsSpec = variants,
                isDeal = isDeal,
                sortOrder = sortOrder
            )
        }
    }

    internal fun parseSheetsResponse(rawJson: String): List<LedgerRecord> {
        val array = extractJsonArray(rawJson.trim())
        if (array.length() == 0) return emptyList()

        val firstElement = array.opt(0)
        if (firstElement is JSONArray) {
            return parse2DArrayRows(array)
        }

        val records = mutableListOf<LedgerRecord>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            parseObjectRow(obj, i)?.let { records.add(it) }
        }
        return records.sortedByDescending { it.timestampMillis }
    }

    private fun extractJsonArray(trimmed: String): JSONArray {
        return when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                when {
                    root.has("data") && root.optJSONArray("data") != null -> root.getJSONArray("data")
                    root.has("records") && root.optJSONArray("records") != null -> root.getJSONArray("records")
                    root.has("rows") && root.optJSONArray("rows") != null -> root.getJSONArray("rows")
                    root.has("values") && root.optJSONArray("values") != null -> root.getJSONArray("values")
                    root.has("transactions") && root.optJSONArray("transactions") != null -> root.getJSONArray("transactions")
                    root.has("menu") && root.optJSONArray("menu") != null -> root.getJSONArray("menu")
                    else -> JSONArray()
                }
            }
            else -> JSONArray()
        }
    }

    private fun normalizeKeys(obj: JSONObject): Map<String, Any?> {
        val normalized = mutableMapOf<String, Any?>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            normalized[k.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")] = obj.opt(k)
        }
        return normalized
    }

    private fun pickStr(normalized: Map<String, Any?>, vararg candidates: String): String {
        for (key in candidates) {
            val value = normalized[key]?.toString()?.trim()
            if (!value.isNullOrEmpty() && !value.equals("null", ignoreCase = true)) {
                return value
            }
        }
        return ""
    }

    private fun parse2DArrayRows(array: JSONArray): List<LedgerRecord> {
        val headerRow = array.optJSONArray(0) ?: return emptyList()
        val headers = (0 until headerRow.length()).map { headerRow.optString(it).trim() }
        val records = mutableListOf<LedgerRecord>()
        for (i in 1 until array.length()) {
            val row = array.optJSONArray(i) ?: continue
            val obj = JSONObject()
            for (c in headers.indices) {
                if (headers[c].isNotBlank()) obj.put(headers[c], row.opt(c))
            }
            parseObjectRow(obj, i)?.let { records.add(it) }
        }
        return records.sortedByDescending { it.timestampMillis }
    }

    private fun parseObjectRow(obj: JSONObject, index: Int): LedgerRecord? {
        val normalized = normalizeKeys(obj)
        val rawType = pickStr(normalized, "type", "transactiontype", "recordtype")
        val type = when {
            rawType.contains("exp", ignoreCase = true) -> "Expense"
            rawType.contains("sale", ignoreCase = true) || rawType.contains("order", ignoreCase = true) -> "Sale"
            rawType.isNotBlank() -> rawType
            else -> return null
        }

        val rawAmount = pickStr(normalized, "amount", "total", "grandtotal", "amountpkr", "price")
            .replace("PKR", "", ignoreCase = true)
            .replace("Rs.", "", ignoreCase = true)
            .replace("Rs", "", ignoreCase = true)
            .replace(",", "")
            .trim()
        val amountLong = rawAmount.toDoubleOrNull()?.roundToLong()?.let { abs(it) } ?: 0L

        val orderType = pickStr(normalized, "ordertype", "service", "mode").ifBlank {
            if (type == "Sale") "Dine-In" else "N/A"
        }
        val customerOrCategory = pickStr(
            normalized,
            "customerorcategory",
            "customer",
            "category",
            "customername",
            "expensecategory",
            "table"
        ).ifBlank { if (type == "Sale") "Walk-in Customer" else "Other" }

        val itemsOrDescription = pickStr(
            normalized,
            "itemsordescription",
            "items",
            "description",
            "details",
            "notes"
        ).ifBlank { if (type == "Sale") "POS Order" else "Daily Expense" }

        val paymentMethod = pickStr(
            normalized,
            "paymentmethod",
            "payment",
            "paidfrom",
            "method"
        ).ifBlank { if (type == "Sale") "Cash" else "Cash Drawer" }

        val rawTimestamp = pickStr(normalized, "timestamp", "date", "createdat", "datetime", "time")
        val timestampMillis = parseTimestamp(rawTimestamp)

        val explicitId = pickStr(normalized, "id", "orderid", "txid", "receiptid", "ref")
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
