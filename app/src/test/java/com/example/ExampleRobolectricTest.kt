package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GoogleSheetsApi
import com.example.data.SheetPayload
import com.example.data.UserLoginPayload
import com.example.data.UserRegistrationPayload
import com.example.model.PkrFormatter
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches ENE Eat and Earn`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ENE - Eat & Earn", appName)
    }

    @Test
    fun `sheet payload serializes exact required json keys with linked ENE-C customerId and phone`() {
        val payload = SheetPayload(
            type = "Sale",
            orderType = "Delivery",
            customerOrCategory = "Bilal (0304-0231684)",
            itemsOrDescription = "2x Zinger Burger",
            paymentMethod = "Cash",
            amount = 700L,
            customerId = "ENE-C1001",
            phone = "03040231684"
        )
        val json = JSONObject(payload.toJsonString())
        assertEquals("Sale", json.getString("type"))
        assertEquals("Delivery", json.getString("orderType"))
        assertEquals("Bilal (0304-0231684)", json.getString("customerOrCategory"))
        assertEquals("2x Zinger Burger", json.getString("itemsOrDescription"))
        assertEquals("Cash", json.getString("paymentMethod"))
        assertEquals(700L, json.getLong("amount"))
        assertEquals("ENE-C1001", json.getString("customerId"))
        assertEquals("03040231684", json.getString("phone"))
    }

    @Test
    fun `google sheets api normalizes sequential ENE-C and ENE-O IDs`() {
        val api = GoogleSheetsApi()
        val authRes = api.parseUserAuthResponse(
            """{"status":"success","customerId":"ENE-C1001","name":"Bilal","phone":"03040231684"}"""
        )
        assertTrue(authRes.isSuccess)
        assertEquals("ENE-C1001", authRes.customerId)

        val orderRes = api.parseOrderPostResponse(
            """{"status":"success","orderId":"ENE-O101"}"""
        )
        assertTrue(orderRes.isSuccess)
        assertEquals("ENE-O101", orderRes.orderId)
    }

    @Test
    fun `user registration payload preserves leading zeros in phone`() {
        val payload = UserRegistrationPayload(
            name = "Bilal Ahmed",
            email = "",
            phone = "03040231684"
        )
        val json = JSONObject(payload.toJsonString())
        assertEquals("registerUser", json.getString("action"))
        assertEquals("03040231684", json.getString("phone"))
        assertEquals("Faisalabad, Pakistan", json.getString("city"))
    }

    @Test
    fun `user login payload serializes loginUser action and preserves leading zeros`() {
        val payload = UserLoginPayload(
            name = "Bilal Ahmed",
            phone = "03040231684"
        )
        val json = JSONObject(payload.toJsonString())
        assertEquals("loginUser", json.getString("action"))
        assertEquals("Bilal Ahmed", json.getString("name"))
        assertEquals("03040231684", json.getString("phone"))
    }

    @Test
    fun `pkr currency formatter formats numbers cleanly`() {
        assertEquals("PKR 1,250", PkrFormatter.formatPkr(1250L))
        assertEquals("Rs. 1,250", PkrFormatter.formatRs(1250L))
    }

    @Test
    fun `google sheets menu parser handles object arrays`() {
        val api = GoogleSheetsApi()
        val sample = """
            {
              "items": [
                {
                  "id": "burger_zinger",
                  "name": "Zinger Burger",
                  "price": 350,
                  "category": "Burgers"
                }
              ]
            }
        """.trimIndent()
        val items = api.parseMenuResponse(sample)
        assertEquals(1, items.size)
        assertEquals("Zinger Burger", items.first().name)
        assertEquals(350L, items.first().pricePkr)
    }
}
