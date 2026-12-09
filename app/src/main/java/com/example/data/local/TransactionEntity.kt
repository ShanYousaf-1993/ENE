package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.LedgerRecord

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val type: String, // "Sale" | "Expense"
    val orderType: String, // "Dine-In" | "Takeaway" | "Delivery" | "N/A"
    val customerOrCategory: String,
    val itemsOrDescription: String,
    val paymentMethod: String,
    val amount: Long,
    val timestampMillis: Long,
    val isSynced: Boolean,
    val customerPhone: String = "",
    val discountPkr: Long = 0L
) {
    fun toLedgerRecord(): LedgerRecord = LedgerRecord(
        id = id,
        type = type,
        orderType = orderType,
        customerOrCategory = customerOrCategory,
        itemsOrDescription = itemsOrDescription,
        paymentMethod = paymentMethod,
        amount = amount,
        timestampMillis = timestampMillis,
        isSynced = isSynced,
        customerPhone = customerPhone,
        discountPkr = discountPkr
    )
}

fun LedgerRecord.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    type = type,
    orderType = orderType,
    customerOrCategory = customerOrCategory,
    itemsOrDescription = itemsOrDescription,
    paymentMethod = paymentMethod,
    amount = amount,
    timestampMillis = timestampMillis,
    isSynced = isSynced,
    customerPhone = customerPhone,
    discountPkr = discountPkr
)
