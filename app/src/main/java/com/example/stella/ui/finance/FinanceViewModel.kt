package com.example.stella.ui.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stella.data.local.dao.FinanceDao
import com.example.stella.data.local.entity.FinanceAccount
import com.example.stella.data.local.entity.AccountType
import com.example.stella.data.local.entity.FinanceTransaction
import com.example.stella.data.local.entity.TransactionCategory
import com.example.stella.data.local.entity.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class FinanceViewModel @Inject constructor(
    private val financeDao: FinanceDao
) : ViewModel() {

    // Accounts
    private val _accounts = financeDao.getAllAccounts().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val accounts: StateFlow<List<FinanceAccount>> = _accounts

    // Visible accounts (not hidden)
    val visibleAccounts: StateFlow<List<FinanceAccount>> = _accounts
        .map { it.filter { !it.isHidden } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Transactions
    private val _allTransactions = financeDao.getAllTransactions().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allTransactions: StateFlow<List<FinanceTransaction>> = _allTransactions

    // Current month range
    private val currentMonthStart: Long
    private val currentMonthEnd: Long

    init {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        currentMonthStart = cal.timeInMillis

        cal.add(Calendar.MONTH, 1)
        cal.add(Calendar.MILLISECOND, -1)
        currentMonthEnd = cal.timeInMillis
    }

    // Monthly stats - using combine to convert suspend functions to StateFlow
    private val _monthlyIncome = MutableStateFlow(0.0)
    val monthlyIncome: StateFlow<Double> = _monthlyIncome
        .stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    private val _monthlyExpense = MutableStateFlow(0.0)
    val monthlyExpense: StateFlow<Double> = _monthlyExpense
        .stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    private val _monthlyNetFlow = MutableStateFlow(0.0)
    val monthlyNetFlow: StateFlow<Double> = _monthlyNetFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    private val _subscriptionCount = MutableStateFlow(0)
    val subscriptionCount: StateFlow<Int> = _subscriptionCount
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    // Total balance across all visible accounts
    val totalBalance: StateFlow<Double> = visibleAccounts
        .map { accounts -> accounts.sumOf { it.balance } }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    // Total balance by currency
    val totalBalanceByCurrency: StateFlow<Map<String, Double>> = visibleAccounts
        .map { accounts ->
            accounts.groupBy { it.currency }
                .mapValues { (_, accounts) -> accounts.sumOf { it.balance } }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyMap())

    // Recent transactions (last 10)
    val recentTransactions: StateFlow<List<FinanceTransaction>> = _allTransactions
        .map { it.take(10) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Monthly transactions
    val monthlyTransactions: StateFlow<List<FinanceTransaction>> = financeDao.getAllTransactionsInRange(currentMonthStart, currentMonthEnd)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Monthly expenses by category
    val monthlyExpensesByCategory: StateFlow<Map<TransactionCategory, Double>> = monthlyTransactions
        .map { transactions ->
            transactions
                .filter { it.type == TransactionType.EXPENSE }
                .groupBy { it.category }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyMap())

    init {
        loadMonthlyStats()
    }

    private fun loadMonthlyStats() {
        viewModelScope.launch {
            val income = financeDao.getTotalIncomeInRange(currentMonthStart, currentMonthEnd) ?: 0.0
            val expense = financeDao.getTotalExpenseInRange(currentMonthStart, currentMonthEnd) ?: 0.0
            val netFlow = financeDao.getNetFlowInRange(currentMonthStart, currentMonthEnd) ?: 0.0
            val subs = financeDao.getActiveSubscriptionCount() ?: 0
            
            _monthlyIncome.value = income
            _monthlyExpense.value = expense
            _monthlyNetFlow.value = netFlow
            _subscriptionCount.value = subs
        }
    }

    // Account operations
    suspend fun addAccount(account: FinanceAccount) {
        financeDao.insertAccount(account)
    }

    suspend fun updateAccount(account: FinanceAccount) {
        financeDao.updateAccount(account)
    }

    suspend fun deleteAccount(accountId: Long) {
        financeDao.deleteAccountById(accountId)
    }

    suspend fun toggleAccountVisibility(account: FinanceAccount) {
        financeDao.updateAccount(account.copy(isHidden = !account.isHidden))
    }

    // Transaction operations
    suspend fun addTransaction(transaction: FinanceTransaction) {
        financeDao.insertTransaction(transaction)
        updateAccountBalance(transaction)
    }

    suspend fun updateTransaction(transaction: FinanceTransaction) {
        financeDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: FinanceTransaction) {
        financeDao.deleteTransaction(transaction)
        // Reverse the balance effect
        val reversedTransaction = transaction.copy(
            type = if (transaction.type == TransactionType.INCOME) TransactionType.EXPENSE else TransactionType.INCOME
        )
        updateAccountBalance(reversedTransaction)
    }

    private suspend fun updateAccountBalance(transaction: FinanceTransaction) {
        val account = financeDao.getAccountById(transaction.accountId)
        account?.let {
            val newBalance = when (transaction.type) {
                TransactionType.INCOME -> it.balance + transaction.amount
                TransactionType.EXPENSE -> it.balance - transaction.amount
            }
            val newIncome = if (transaction.type == TransactionType.INCOME) it.income + transaction.amount else it.income
            val newExpense = if (transaction.type == TransactionType.EXPENSE) it.expense + transaction.amount else it.expense
            financeDao.updateAccount(it.copy(balance = newBalance, income = newIncome, expense = newExpense))
        }
    }

    // Get transactions for specific account
    fun getTransactionsForAccount(accountId: Long): Flow<List<FinanceTransaction>> {
        return financeDao.getTransactionsForAccount(accountId)
    }

    // Initialize with sample data if empty
    fun initializeSampleData() {
        viewModelScope.launch {
            val existingAccounts = financeDao.getAllAccounts().first()
            if (existingAccounts.isEmpty()) {
                // Add sample accounts
                val accounts = listOf(
                    FinanceAccount(
                        name = "HDFC Bank",
                        type = AccountType.BANK,
                        currency = "INR",
                        balance = 142850.00,
                        income = 85000.0,
                        expense = 32140.0,
                        iconName = "account_balance",
                        color = 0xFF006875.toInt(),
                        sortOrder = 0,
                        bankName = "HDFC Bank",
                        accountNumber = "**** 4521"
                    ),
                    FinanceAccount(
                        name = "Zerodha Demat",
                        type = AccountType.DEMAT,
                        currency = "INR",
                        balance = 852400.00,
                        income = 12400.0,
                        expense = 0.0,
                        iconName = "trending_up",
                        color = 0xFF00DAF3.toInt(),
                        sortOrder = 1,
                        bankName = "Zerodha"
                    ),
                    FinanceAccount(
                        name = "AirTm Wallet",
                        type = AccountType.WALLET,
                        currency = "USD",
                        balance = 420.50,
                        income = 150.0,
                        expense = 25.0,
                        iconName = "cloud_done",
                        color = 0xFF4ADE80.toInt(),
                        sortOrder = 2
                    )
                )
                financeDao.insertAccounts(accounts)

                // Add sample transactions
                val calendar = Calendar.getInstance()
                val transactions = mutableListOf<FinanceTransaction>()

                // Income transactions
                transactions.add(FinanceTransaction(
                    accountId = 1,
                    title = "Salary Credit",
                    amount = 75000.0,
                    type = TransactionType.INCOME,
                    category = TransactionCategory.INVESTMENT,
                    date = calendar.timeInMillis - 86400000L * 5
                ))

                transactions.add(FinanceTransaction(
                    accountId = 1,
                    title = "Freelance Payment",
                    amount = 10000.0,
                    type = TransactionType.INCOME,
                    category = TransactionCategory.INVESTMENT,
                    date = calendar.timeInMillis - 86400000L * 12
                ))

                // Expense transactions
                data class ExpenseEntry(
                    val title: String,
                    val amount: Double,
                    val category: TransactionCategory,
                    val daysAgo: Int
                )

                val expenseData = listOf(
                    ExpenseEntry("Rent", 25000.0, TransactionCategory.NEED, 2),
                    ExpenseEntry("Groceries", 8500.0, TransactionCategory.NEED, 5),
                    ExpenseEntry("Dining Out", 3200.0, TransactionCategory.WANT, 8),
                    ExpenseEntry("Netflix", 649.0, TransactionCategory.WANT, 1),
                    ExpenseEntry("Uber Rides", 1800.0, TransactionCategory.WANT, 3),
                    ExpenseEntry("Investment - SIP", 15000.0, TransactionCategory.INVESTMENT, 15),
                    ExpenseEntry("Coffee", 450.0, TransactionCategory.WASTE, 10),
                    ExpenseEntry("Amazon Purchase", 2800.0, TransactionCategory.WASTE, 18),
                    ExpenseEntry("Electricity Bill", 2400.0, TransactionCategory.NEED, 22),
                    ExpenseEntry("Phone Bill", 799.0, TransactionCategory.NEED, 25)
                )

                expenseData.forEach { entry ->
                    val isSubscription = entry.category == TransactionCategory.WANT && (entry.title == "Netflix" || entry.title == "Phone Bill")
                    transactions.add(FinanceTransaction(
                        accountId = 1,
                        title = entry.title,
                        amount = entry.amount,
                        type = TransactionType.EXPENSE,
                        category = entry.category,
                        isSubscription = isSubscription,
                        date = calendar.timeInMillis - 86400000L * entry.daysAgo
                    ))
                }

                // Demat transactions
                transactions.add(FinanceTransaction(
                    accountId = 2,
                    title = "Dividend Received",
                    amount = 12400.0,
                    type = TransactionType.INCOME,
                    category = TransactionCategory.INVESTMENT,
                    date = calendar.timeInMillis - 86400000L * 3
                ))

                // AirTm transactions
                transactions.add(FinanceTransaction(
                    accountId = 3,
                    title = "Client Payment",
                    amount = 150.0,
                    type = TransactionType.INCOME,
                    category = TransactionCategory.INVESTMENT,
                    date = calendar.timeInMillis - 86400000L * 7
                ))

                transactions.add(FinanceTransaction(
                    accountId = 3,
                    title = "AWS Bill",
                    amount = 25.0,
                    type = TransactionType.EXPENSE,
                    category = TransactionCategory.NEED,
                    date = calendar.timeInMillis - 86400000L * 2
                ))

                financeDao.insertTransactions(transactions)
                
                // Refresh stats after inserting sample data
                loadMonthlyStats()
            }
        }
    }

    fun getStartOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun getStartOfMonth(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun getEndOfMonth(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }
}