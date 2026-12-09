package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GoogleSheetsApi
import com.example.data.SheetPayload
import com.example.model.PkrFormatter
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Eat and Earn`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Eat & Earn", appName)
    }

    @Test
    fun `sheet payload serializes exact required json keys`() {
        val payload = SheetPayload(
            type = "Sale",
            orderType = "Dine-In",
            customerOrCategory = "Table 3",
            itemsOrDescription = "2x Zinger Burger",
            paymentMethod = "Cash",
            amount = 1100L
        )
        val json = JSONObject(payload.toJsonString())
        assertEquals("Sale", json.getString("type"))
        assertEquals("Dine-In", json.getString("orderType"))
        assertEquals("Table 3", json.getString("customerOrCategory"))
        assertEquals("2x Zinger Burger", json.getString("itemsOrDescription"))
        assertEquals("Cash", json.getString("paymentMethod"))
        assertEquals(1100L, json.getLong("amount"))
    }

    @Test
    fun `pkr currency formatter formats numbers cleanly`() {
        assertEquals("PKR 1,250", PkrFormatter.formatPkr(1250L))
        assertEquals("Rs. 1,250", PkrFormatter.formatRs(1250L))
    }

    @Test
    fun `google sheets response parser handles object arrays`() {
        val api = GoogleSheetsApi()
        val sample = """
            [
              {
                "type": "Sale",
                "orderType": "Takeaway",
                "customerOrCategory": "Ali",
                "itemsOrDescription": "1x Karahi",
                "paymentMethod": "JazzCash / EasyPaisa",
                "amount": 1450
              },
              {
                "type": "Expense",
                "orderType": "N/A",
                "customerOrCategory": "Kitchen / Groceries",
                "itemsOrDescription": "Chicken & Oil",
                "paymentMethod": "Cash Drawer",
                "amount": 3200
              }
            ]
        """.trimIndent()
        val records = api.parseSheetsResponse(sample)
        assertEquals(2, records.size)
        assertEquals(1450L, records.first { it.isSale }.amount)
        assertEquals(3200L, records.first { it.isExpense }.amount)
    }
}
