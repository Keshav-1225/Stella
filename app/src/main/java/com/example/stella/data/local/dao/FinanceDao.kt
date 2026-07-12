package com.example.stella.data.local.dao

import androidx.room.*
import com.example.stella.data.local.entity.FinanceAccount
import com.example.stella.data.local.entity.FinanceTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {

    // Account operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: FinanceAccount): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(accounts: List<FinanceAccount>): List<Long>

    @Update
    suspend fun updateAccount(account: FinanceAccount): Int

    @Delete
    suspend fun deleteAccount(account: FinanceAccount): Int

    @Query("DELETE FROM finance_accounts WHERE id = :id")
    suspend fun deleteAccountById(id: Long): Int

    @Query("SELECT * FROM finance_accounts ORDER BY sortOrder ASC")
    fun getAllAccounts(): Flow<List<FinanceAccount>>

    @Query("SELECT * FROM finance_accounts WHERE id = :id")
    suspend fun getAccountById(id: Long): FinanceAccount?

    @Query("SELECT * FROM finance_accounts WHERE type = :type")
    fun getAccountsByType(type: com.example.stella.data.local.entity.AccountType): Flow<List<FinanceAccount>>

    // Transaction operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: FinanceTransaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<FinanceTransaction>): List<Long>

    @Update
    suspend fun updateTransaction(transaction: FinanceTransaction): Int

    @Delete
    suspend fun deleteTransaction(transaction: FinanceTransaction): Int

    @Query("DELETE FROM finance_transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long): Int

    @Query("SELECT * FROM finance_transactions WHERE accountId = :accountId ORDER BY date DESC")
    fun getTransactionsForAccount(accountId: Long): Flow<List<FinanceTransaction>>

    @Query("SELECT * FROM finance_transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<FinanceTransaction>>

    @Query("SELECT * FROM finance_transactions WHERE accountId = :accountId AND date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getTransactionsForAccountInRange(accountId: Long, startDate: Long, endDate: Long): Flow<List<FinanceTransaction>>

    @Query("SELECT * FROM finance_transactions WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getAllTransactionsInRange(startDate: Long, endDate: Long): Flow<List<FinanceTransaction>>

    // Statistics
    @Query("SELECT SUM(amount) FROM finance_transactions WHERE accountId = :accountId AND type = 'INCOME'")
    suspend fun getTotalIncomeForAccount(accountId: Long): Double?

    @Query("SELECT SUM(amount) FROM finance_transactions WHERE accountId = :accountId AND type = 'EXPENSE'")
    suspend fun getTotalExpenseForAccount(accountId: Long): Double?

    @Query("SELECT SUM(CASE WHEN type = 'INCOME' THEN amount ELSE -amount END) FROM finance_transactions WHERE date >= :startDate AND date <= :endDate")
    suspend fun getNetFlowInRange(startDate: Long, endDate: Long): Double?

    @Query("SELECT SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END) FROM finance_transactions WHERE date >= :startDate AND date <= :endDate")
    suspend fun getTotalIncomeInRange(startDate: Long, endDate: Long): Double?

    @Query("SELECT SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END) FROM finance_transactions WHERE date >= :startDate AND date <= :endDate")
    suspend fun getTotalExpenseInRange(startDate: Long, endDate: Long): Double?

    @Query("SELECT COUNT(*) FROM finance_transactions WHERE isSubscription = 1 AND type = 'EXPENSE'")
    suspend fun getActiveSubscriptionCount(): Int
}