package com.example.data

import com.example.model.LedgerRecord
import com.example.model.MenuCategory
import com.example.model.MenuItem
import com.example.model.OrderStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToLong

const val API_URL = "https://script.google.com/macros/s/AKfycbwWhSYqHE9quljKcgBkF3Zoo_GamQ1VmlxCWXwBXofmKD1IIExV14ziGudswkZnM50VYA/exec"

data class SheetPayload(
    val type: String, // "Sale"
    val orderType: String, // "Dine-In" | "Takeaway" | "Delivery"
    val customerOrCategory: String,
    val itemsOrDescription: String,
    val paymentMethod: String,
    val amount: Long,
    val customerId: String = "",
    val phone: String = "",
    val status: String = "Pending"
) {
    fun toJsonString(): String {
        return JSONObject().apply {
            put("type", type)
            put("orderType", orderType)
            put("customerOrCategory", customerOrCategory)
            put("itemsOrDescription", itemsOrDescription)
            put("paymentMethod", paymentMethod)
            put("amount", amount)
            put("customerId", customerId)
            put("phone", phone)
            put("customerPhone", phone)
            put("status", status)
            put("orderStatus", status)
        }.toString()
    }
}

data class RemoteOrderEntry(
    val record: LedgerRecord,
    val customerId: String = ""
)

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

data class UserLoginPayload(
    val name: String,
    val phone: String
) {
    fun toJsonString(): String {
        return JSONObject().apply {
            put("action", "loginUser")
            put("sheet", "Users")
            put("sheetName", "Users")
            put("name", name)
            put("phone", phone)
            put("contactNumber", phone)
        }.toString()
    }
}

data class UserAuthResponse(
    val isSuccess: Boolean,
    val code: String = "",
    val message: String = "",
    val customerId: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = ""
) {
    val isAlreadyRegistered: Boolean
        get() = code.equals("ALREADY_REGISTERED", ignoreCase = true) ||
            (!isSuccess && (
                message.contains("already registered", ignoreCase = true) ||
                    message.contains("already exists", ignoreCase = true) ||
                    message.contains("duplicate", ignoreCase = true)
                ))
}

data class OrderPostResponse(
    val isSuccess: Boolean,
    val orderId: String = "",
    val message: String = ""
)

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

    suspend fun fetchMenuFromSheets(targetUrl: String = API_URL): Result<List<MenuItem>> =
        getRawString(targetUrl, queryParams = "action=menu").mapCatching { body ->
            if (body.isBlank()) emptyList() else parseMenuResponse(body)
        }

    suspend fun fetchAppConfigJson(
        targetUrl: String = API_URL,
        app: String = "customer"
    ): Result<String> = getRawString(targetUrl, queryParams = "action=appConfig&app=$app")

    /**
     * Fetches customer orders & latest Admin POS statuses from Google Sheets.
     * Supports both `?action=orders&customerId=...&phone=...` and default sheet GET endpoints.
     */
    suspend fun fetchOrdersFromSheets(
        targetUrl: String = API_URL,
        customerId: String = "",
        phone: String = ""
    ): Result<List<RemoteOrderEntry>> {
        val params = buildList {
            add("action=orders")
            if (customerId.isNotBlank()) {
                add("customerId=${URLEncoder.encode(customerId.trim(), "UTF-8")}")
            }
            if (phone.isNotBlank()) {
                add("phone=${URLEncoder.encode(phone.trim(), "UTF-8")}")
            }
        }.joinToString("&")

        val actionRes = getRawString(targetUrl, queryParams = params)
        val parsedFromAction = actionRes.getOrNull()?.let { parseOrdersResponse(it) }
        if (parsedFromAction != null) {
            return Result.success(parsedFromAction)
        }

        // Fallback: default GET endpoint (used by many Apps Script POS ledgers)
        val defaultRes = getRawString(targetUrl, queryParams = null)
        return defaultRes.mapCatching { body ->
            parseOrdersResponse(body).orEmpty()
        }
    }

    suspend fun postTransaction(
        targetUrl: String = API_URL,
        payload: SheetPayload
    ): Result<OrderPostResponse> = postRawJson(targetUrl, payload.toJsonString()).map { body ->
        parseOrderPostResponse(body)
    }

    suspend fun registerCustomerInSheets(
        targetUrl: String = API_URL,
        payload: UserRegistrationPayload
    ): Result<UserAuthResponse> = postRawJson(targetUrl, payload.toJsonString()).map { body ->
        parseUserAuthResponse(body)
    }

    suspend fun loginCustomerInSheets(
        targetUrl: String = API_URL,
        payload: UserLoginPayload
    ): Result<UserAuthResponse> = postRawJson(targetUrl, payload.toJsonString()).map { body ->
        parseUserAuthResponse(body)
    }

    private suspend fun getRawString(targetUrl: String, queryParams: String?): Result<String> =
        withContext(Dispatchers.IO) {
            val cleanBase = targetUrl.trim().replace("\n", "").replace("\r", "")
            if (!isValidConfiguredUrl(cleanBase)) {
                return@withContext Result.failure(
                    IllegalStateException("Google Sheets Web App URL is not configured yet.")
                )
            }

            val finalUrl = if (queryParams.isNullOrBlank()) {
                cleanBase
            } else {
                val sep = if (cleanBase.contains("?")) "&" else "?"
                "${cleanBase}${sep}${queryParams}"
            }

            try {
                val request = Request.Builder()
                    .url(finalUrl)
                    .get()
                    .header("User-Agent", "EatAndEarnCustomer/1.1")
                    .header("Accept", "application/json, text/plain, */*")
                    .header("Cache-Control", "no-cache")
                    .build()

                getClient.newCall(request).execute().use { response ->
                    val finalHost = response.request.url.host
                    val bodyString = response.body?.string().orEmpty().trim()

                    if (finalHost.contains("accounts.google.com", ignoreCase = true)) {
                        return@withContext Result.failure(
                            IOException("Apps Script asked for Google Sign-In.")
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
                    .header("User-Agent", "EatAndEarnCustomer/1.1")
                    .header("Content-Type", "text/plain;charset=utf-8")
                    .header("Accept", "application/json, text/plain, */*")
                    .build()

                postNoRedirectClient.newCall(postRequest).execute().use { initialResponse ->
                    val code = initialResponse.code

                    if (code in 301..303 || code == 307 || code == 308) {
                        val location = initialResponse.header("Location").orEmpty()
                        if (location.contains("accounts.google.com", ignoreCase = true)) {
                            return@withContext Result.failure(
                                IOException("Apps Script asked for Google Sign-In.")
                            )
                        }
                        if (location.isBlank()) {
                            return@withContext Result.success("OK")
                        }
                        val redirectUrl = initialResponse.request.url.resolve(location)?.toString() ?: location
                        val followGet = Request.Builder()
                            .url(redirectUrl)
                            .get()
                            .header("User-Agent", "EatAndEarnCustomer/1.1")
                            .header("Accept", "application/json, text/plain, */*")
                            .header("Cache-Control", "no-cache")
                            .build()

                        getClient.newCall(followGet).execute().use { finalResponse ->
                            val finalHost = finalResponse.request.url.host
                            val responseText = finalResponse.body?.string().orEmpty().trim()
                            if (finalHost.contains("accounts.google.com", ignoreCase = true)) {
                                return@withContext Result.failure(
                                    IOException("Apps Script asked for Google Sign-In.")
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

    internal fun parseUserAuthResponse(rawBody: String): UserAuthResponse {
        val trimmed = rawBody.trim()
        if (trimmed.isBlank() || trimmed.equals("OK", ignoreCase = true)) {
            return UserAuthResponse(isSuccess = true)
        }
        if (!trimmed.startsWith("{")) {
            return UserAuthResponse(isSuccess = true, message = trimmed)
        }

        return try {
            val root = JSONObject(trimmed)
            val normRoot = normalizeKeys(root)
            val nestedUser = root.optJSONObject("user")
                ?: root.optJSONObject("customer")
                ?: root.optJSONObject("data")
            val normNested = if (nestedUser != null) normalizeKeys(nestedUser) else emptyMap()

            val status = pickStr(normRoot, "status", "result").lowercase(Locale.US)
            val code = pickStr(normRoot, "code", "errorcode").ifBlank {
                pickStr(normNested, "code", "errorcode")
            }
            val message = pickStr(normRoot, "message", "error", "msg").ifBlank {
                pickStr(normNested, "message", "error", "msg")
            }
            val successBool = normRoot["success"] as? Boolean ?: normRoot["ok"] as? Boolean

            val isDuplicateCode = code.equals("ALREADY_REGISTERED", ignoreCase = true)
            val isSuccess = when {
                isDuplicateCode -> false
                status == "error" || status == "fail" || status == "failed" -> false
                successBool == false -> false
                status == "success" || status == "ok" || successBool == true -> true
                else -> true
            }

            val rawCustomerId = pickStr(normNested, "customerid", "userid", "id").ifBlank {
                pickStr(normRoot, "customerid", "userid", "id")
            }
            val customerId = normalizeCustomerId(rawCustomerId)
            val name = pickStr(normNested, "name", "fullname").ifBlank {
                pickStr(normRoot, "name", "fullname")
            }
            val phone = pickStr(normNested, "phone", "contactnumber", "mobile").ifBlank {
                pickStr(normRoot, "phone", "contactnumber", "mobile")
            }
            val email = pickStr(normNested, "email").ifBlank {
                pickStr(normRoot, "email")
            }

            UserAuthResponse(
                isSuccess = isSuccess,
                code = code,
                message = message,
                customerId = customerId,
                name = name,
                phone = phone,
                email = email
            )
        } catch (_: Exception) {
            UserAuthResponse(isSuccess = true, message = trimmed)
        }
    }

    internal fun parseOrderPostResponse(rawBody: String): OrderPostResponse {
        val trimmed = rawBody.trim()
        if (trimmed.isBlank() || !trimmed.startsWith("{")) {
            return OrderPostResponse(isSuccess = true, orderId = "", message = trimmed)
        }

        return try {
            val root = JSONObject(trimmed)
            val normRoot = normalizeKeys(root)
            val nested = root.optJSONObject("data") ?: root.optJSONObject("order")
            val normNested = if (nested != null) normalizeKeys(nested) else emptyMap()

            val status = pickStr(normRoot, "status", "result").lowercase(Locale.US)
            val successBool = normRoot["success"] as? Boolean ?: normRoot["ok"] as? Boolean
            val isSuccess = status != "error" && status != "fail" && status != "failed" && successBool != false

            val rawOrderId = pickStr(normNested, "orderid", "transactionid", "id").ifBlank {
                pickStr(normRoot, "orderid", "transactionid", "id")
            }
            val orderId = normalizeOrderId(rawOrderId)
            val message = pickStr(normRoot, "message", "error", "msg")

            OrderPostResponse(
                isSuccess = isSuccess,
                orderId = orderId,
                message = message
            )
        } catch (_: Exception) {
            OrderPostResponse(isSuccess = true, orderId = "", message = trimmed)
        }
    }

    internal fun normalizeCustomerId(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        if (trimmed.startsWith("ENE-C", ignoreCase = true)) {
            return "ENE-C" + trimmed.substring(5).trim()
        }
        val digitsOnly = trimmed.toIntOrNull()
        return if (digitsOnly != null && digitsOnly > 0) {
            "ENE-C$digitsOnly"
        } else {
            trimmed
        }
    }

    internal fun normalizeOrderId(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        if (trimmed.startsWith("ENE-O", ignoreCase = true)) {
            return "ENE-O" + trimmed.substring(5).trim()
        }
        val digitsOnly = trimmed.toIntOrNull()
        return if (digitsOnly != null && digitsOnly > 0) {
            "ENE-O$digitsOnly"
        } else {
            trimmed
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
                "Access denied by Google Apps Script."
            lower.contains("script function not found") ->
                "Apps Script endpoint function not found."
            lower.contains("page not found") || lower.contains("sorry, unable to open") ->
                "Web App URL not found."
            else -> if (isGet) "Unable to load live menu." else "Unable to sync order right now."
        }
    }

    internal fun parseMenuResponse(rawJson: String): List<MenuItem> {
        val trimmed = rawJson.trim()
        val array = extractJsonArray(trimmed)
        if (array.length() == 0) return emptyList()

        val objects: List<JSONObject> = if (array.opt(0) is JSONArray) {
            val headerRow = array.optJSONArray(0) ?: return emptyList()
            val headers = (0 until headerRow.length()).map { headerRow.optString(it).trim() }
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
            val availableStr = pickStr(norm, "available", "isavailable", "active", "status")
            if (availableStr.equals("false", ignoreCase = true) ||
                availableStr.equals("no", ignoreCase = true) ||
                availableStr.equals("inactive", ignoreCase = true) ||
                availableStr.equals("unavailable", ignoreCase = true)
            ) {
                return@mapIndexedNotNull null
            }

            val name = pickStr(norm, "name", "itemname", "title")
            if (name.isBlank()) return@mapIndexedNotNull null
            val rawPrice = pickStr(norm, "price", "pricepkr", "pkr", "amount")
                .replace("PKR", "", ignoreCase = true)
                .replace("Rs.", "", ignoreCase = true)
                .replace(",", "")
                .trim()
            val price = rawPrice.toDoubleOrNull()?.roundToLong()?.let { abs(it) } ?: 0L
            val variants = pickStr(norm, "variants", "sizes", "variantsspec")
            if (price <= 0L && variants.isBlank()) return@mapIndexedNotNull null

            val catStr = pickStr(norm, "category", "cat", "group")
            val desc = pickStr(norm, "description", "details", "subtitle")
            val isDealStr = pickStr(norm, "isdeal", "deal")
            val isDeal = isDealStr.equals("true", ignoreCase = true) ||
                catStr.contains("deal", ignoreCase = true) ||
                name.contains("deal", ignoreCase = true)
            val category = if (isDeal) MenuCategory.DEALS else MenuCategory.resolve(catStr, name, desc)
            val id = pickStr(norm, "id", "itemid").ifBlank {
                "sheet_item_${idx}_${abs(name.hashCode()) % 9999}"
            }
            val sortOrder = pickStr(norm, "sortorder", "order").toIntOrNull() ?: (200 + idx)
            val rawTag = pickStr(norm, "tag", "badge")
            val resolvedTag = when {
                rawTag.isNotBlank() -> rawTag
                category == MenuCategory.BEVERAGES && (
                    name.contains("sauce", ignoreCase = true) ||
                        name.contains("dip", ignoreCase = true) ||
                        name.contains("dynamite", ignoreCase = true) ||
                        name.contains("mayo", ignoreCase = true) ||
                        name.contains("ketchup", ignoreCase = true)
                    ) -> "Sauce"
                category == MenuCategory.BEVERAGES -> "Cold Drink"
                else -> category.label
            }

            MenuItem(
                id = id,
                name = name,
                pricePkr = if (price > 0L) price else MenuItem.parseVariantsSpec(variants).firstOrNull()?.pricePkr ?: 0L,
                tag = resolvedTag,
                category = category,
                description = desc,
                variantsSpec = variants,
                isDeal = isDeal,
                sortOrder = sortOrder
            )
        }
    }

    /**
     * Parses orders/transactions returned by Google Apps Script.
     * Returns null when the response clearly does not represent an orders payload
     * (e.g., error object or menu catalog response) so caller can safely try fallback.
     */
    internal fun parseOrdersResponse(rawJson: String): List<RemoteOrderEntry>? {
        val trimmed = rawJson.trim()
        if (trimmed.isBlank()) return null

        if (trimmed.startsWith("{")) {
            val root = try {
                JSONObject(trimmed)
            } catch (_: Exception) {
                return null
            }
            val normRoot = normalizeKeys(root)
            val rootStatus = pickStr(normRoot, "status", "result").lowercase(Locale.US)
            if (rootStatus == "error" || rootStatus == "fail" || rootStatus == "failed") {
                return null
            }
            // Reject menu-only payloads
            if (root.has("menu") && !root.has("orders") && !root.has("transactions") && !root.has("sales")) {
                return null
            }
        }

        val array = try {
            extractOrdersArray(trimmed)
        } catch (_: Exception) {
            return null
        } ?: return null

        if (array.length() == 0) return emptyList()

        val objects: List<JSONObject> = if (array.opt(0) is JSONArray) {
            val headerRow = array.optJSONArray(0) ?: return null
            val headers = (0 until headerRow.length()).map { headerRow.optString(it).trim() }
            val lowerHeaders = headers.map { it.lowercase(Locale.US) }
            val looksLikeOrders = lowerHeaders.any {
                it.contains("order") || it.contains("customer") || it.contains("amount") ||
                    it.contains("payment") || it.contains("items") || it.contains("status")
            }
            if (!looksLikeOrders) return null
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

        if (objects.isEmpty()) return emptyList()

        // Guard: reject menu arrays accidentally returned by default GET
        val firstNorm = normalizeKeys(objects.first())
        val looksLikeMenu = firstNorm.containsKey("variants") ||
            firstNorm.containsKey("variantsspec") ||
            firstNorm.containsKey("isdeal") ||
            (firstNorm.containsKey("price") && !firstNorm.containsKey("amount") && !firstNorm.containsKey("orderid") && !firstNorm.containsKey("customerorcategory") && !firstNorm.containsKey("itemsordescription"))
        if (looksLikeMenu) return null

        return objects.mapNotNull { obj ->
            val norm = normalizeKeys(obj)
            val rawType = pickStr(norm, "type", "recordtype").ifBlank { "Sale" }
            if (rawType.equals("Expense", ignoreCase = true)) return@mapNotNull null

            val rawId = pickStr(norm, "orderid", "id", "transactionid", "orderno", "ordernumber", "invoiceid")
            val orderId = normalizeOrderId(rawId)
            if (orderId.isBlank()) return@mapNotNull null

            val customerId = normalizeCustomerId(pickStr(norm, "customerid", "userid", "cid"))
            val phone = pickStr(norm, "phone", "customerphone", "contactnumber", "mobile", "contact")
            val customerLabel = pickStr(norm, "customerorcategory", "customer", "customername", "name", "client")
            val itemsDesc = pickStr(norm, "itemsordescription", "items", "orderitems", "description", "details")
            val orderType = pickStr(norm, "ordertype", "service", "deliverytype", "mode").ifBlank { "Delivery" }
            val paymentMethod = pickStr(norm, "paymentmethod", "payment", "paymethod").ifBlank { "Cash" }

            val rawAmount = pickStr(norm, "amount", "grandtotal", "total", "netamount", "price")
                .replace("PKR", "", ignoreCase = true)
                .replace("Rs.", "", ignoreCase = true)
                .replace(",", "")
                .trim()
            val amount = rawAmount.toDoubleOrNull()?.roundToLong()?.let { abs(it) } ?: 0L

            val rawDiscount = pickStr(norm, "discount", "discountpkr")
                .replace("PKR", "", ignoreCase = true)
                .replace("Rs.", "", ignoreCase = true)
                .replace(",", "")
                .trim()
            val discount = rawDiscount.toDoubleOrNull()?.roundToLong()?.let { abs(it) } ?: 0L

            val rawStatus = pickStr(norm, "orderstatus", "deliverystatus", "status", "state", "stage")
            val parsedStatus = OrderStatus.fromRaw(rawStatus).label

            val rawTimestamp = pickStr(norm, "timestampmillis", "timestamp", "datetime", "date", "createdat", "time")
            val timestampMillis = parseFlexibleTimestamp(rawTimestamp)

            RemoteOrderEntry(
                record = LedgerRecord(
                    id = orderId,
                    type = "Sale",
                    orderType = orderType,
                    customerOrCategory = customerLabel,
                    itemsOrDescription = itemsDesc,
                    paymentMethod = paymentMethod,
                    amount = amount,
                    timestampMillis = timestampMillis,
                    isSynced = true,
                    customerPhone = phone,
                    discountPkr = discount,
                    status = parsedStatus
                ),
                customerId = customerId
            )
        }
    }

    private fun extractOrdersArray(trimmed: String): JSONArray? {
        return when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                when {
                    root.has("orders") && root.optJSONArray("orders") != null -> root.getJSONArray("orders")
                    root.has("transactions") && root.optJSONArray("transactions") != null -> root.getJSONArray("transactions")
                    root.has("sales") && root.optJSONArray("sales") != null -> root.getJSONArray("sales")
                    root.has("data") && root.optJSONArray("data") != null -> root.getJSONArray("data")
                    root.has("rows") && root.optJSONArray("rows") != null -> root.getJSONArray("rows")
                    root.has("values") && root.optJSONArray("values") != null -> root.getJSONArray("values")
                    else -> null
                }
            }
            else -> null
        }
    }

    private fun parseFlexibleTimestamp(raw: String): Long {
        if (raw.isBlank()) return System.currentTimeMillis()
        raw.toLongOrNull()?.let { numeric ->
            return if (numeric in 1_000_000_000L..9_999_999_999L) numeric * 1000L else numeric
        }
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "dd MMM yyyy, hh:mm a",
            "yyyy-MM-dd HH:mm:ss",
            "MM/dd/yyyy HH:mm:ss",
            "dd/MM/yyyy HH:mm:ss",
            "yyyy-MM-dd"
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

    private fun extractJsonArray(trimmed: String): JSONArray {
        return when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                when {
                    root.has("items") && root.optJSONArray("items") != null -> root.getJSONArray("items")
                    root.has("menu") && root.optJSONArray("menu") != null -> root.getJSONArray("menu")
                    root.has("data") && root.optJSONArray("data") != null -> root.getJSONArray("data")
                    root.has("rows") && root.optJSONArray("rows") != null -> root.getJSONArray("rows")
                    root.has("values") && root.optJSONArray("values") != null -> root.getJSONArray("values")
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
}
