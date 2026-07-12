package com.example.stella.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "finance_accounts")
data class FinanceAccount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: AccountType,
    val currency: String,
    val balance: Double,
    val income: Double = 0.0,
    val expense: Double = 0.0,
    val iconName: String,
    val color: Int,
    val isHidden: Boolean = false,
    val sortOrder: Int = 0,
    val bankName: String? = null,
    val accountNumber: String? = null,
    val interestRate: Double? = null
)

enum class AccountType {
    BANK,
    DEMAT,
    WALLET,
    CRYPTO,
    OTHER
}