package com.example.stella.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "finance_transactions",
    foreignKeys = [
        ForeignKey(
            entity = FinanceAccount::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("accountId"), Index("date")]
)
data class FinanceTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: TransactionCategory,
    val isSubscription: Boolean = false,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)

enum class TransactionType {
    INCOME,
    EXPENSE
}

enum class TransactionCategory {
    NEED("Need"),
    WANT("Want"),
    WASTE("Waste"),
    INVESTMENT("Investment"),
    TRANSFER("Transfer"),
    OTHER("Other");

    val displayName: String

    constructor(displayName: String) {
        this.displayName = displayName
    }
}