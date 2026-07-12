package com.example.stella.ui.finance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stella.data.local.entity.FinanceAccount
import com.example.stella.data.local.entity.AccountType
import com.example.stella.data.local.entity.TransactionCategory
import com.example.stella.data.local.entity.TransactionType
import com.example.stella.ui.theme.StellaTheme
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceDashboard(
    viewModel: FinanceViewModel,
    onAddTransaction: () -> Unit,
    onAccountClick: (FinanceAccount) -> Unit
) {
    val accounts by viewModel.visibleAccounts.collectAsState()
    val totalBalance by viewModel.totalBalance.collectAsState()
    val monthlyIncome by viewModel.monthlyIncome.collectAsState()
    val monthlyExpense by viewModel.monthlyExpense.collectAsState()
    val monthlyNetFlow by viewModel.monthlyNetFlow.collectAsState()
    val recentTransactions by viewModel.recentTransactions.collectAsState()
    val monthlyExpensesByCategory by viewModel.monthlyExpensesByCategory.collectAsState()

    // Colors from the design
    val primaryColor = Color(0xFFC3F5FF) // #c3f5ff
    val surfaceColor = Color(0xFF051424) // #051424
    val surfaceContainerColor = Color(0xFF122131) // #122131
    val surfaceVariantColor = Color(0xFF273647) // #273647
    val onSurfaceColor = Color(0xFFD4E4FA) // #d4e4fa
    val onSurfaceVariantColor = Color(0xFFBAC9CC) // #bac9cc
    val errorColor = Color(0xFFFFB4AB) // #ffb4ab
    val successColor = Color(0xFF4ADE80) // #4ade80
    val glassBackground = Color(0x661E1E2E) // rgba(30, 30, 46, 0.4)
    val glassBorder = Color(0x1AC3F5FF) // rgba(195, 245, 255, 0.1)

    val currencyFormatInr = remember { NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { minimumFractionDigits = 2; maximumFractionDigits = 2 } }
    val currencyFormatUsd = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { minimumFractionDigits = 2; maximumFractionDigits = 2 } }

    fun formatCurrency(amount: Double, currency: String): String {
        return when (currency) {
            "USD" -> currencyFormatUsd.format(amount)
            else -> currencyFormatInr.format(amount)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 100.dp), // Space for bottom nav
        contentPadding = PaddingValues(20.dp, 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header with title and notifications
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .width(40.dp)
                        .height(40.dp)
                        .background(surfaceContainerColor, RoundedCornerShape(20.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(24.dp).align(Alignment.CenterVertically)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "The Quiet Engine",
                    fontFamily = MaterialTheme.typography.headlineMedium.fontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryColor
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { /* notifications */ }) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = primaryColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Wallet/Account Cards - Horizontal Scroll
        item {
            if (accounts.isNotEmpty()) {
                Column(horizontalAlignment = Alignment.Start) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Accounts",
                            fontFamily = MaterialTheme.typography.headlineMedium.fontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = onSurfaceColor
                        )
                        Text(
                            text = "Swipe to view",
                            fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.5.sp,
                            color = onSurfaceVariantColor.copy(alpha = 0.6f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Horizontal pager-like list
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            accounts.forEachIndexed { index, account ->
                                AccountCard(
                                    account = account,
                                    index = index,
                                    onClick = { onAccountClick(account) },
                                    formatCurrency = ::formatCurrency,
                                    primaryColor = primaryColor,
                                    surfaceContainerColor = surfaceContainerColor,
                                    surfaceVariantColor = surfaceVariantColor,
                                    onSurfaceColor = onSurfaceColor,
                                    onSurfaceVariantColor = onSurfaceVariantColor,
                                    successColor = successColor,
                                    errorColor = errorColor,
                                    glassBackground = glassBackground,
                                    glassBorder = glassBorder
                                )
                            }
                        }
                        
                        // Pagination dots
                        if (accounts.size > 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                accounts.forEachIndexed { index, _ ->
                                    val isActive = index == 0 // Simplified
                                    Box(
                                        modifier = Modifier
                                            .width(if (isActive) 16.dp else 6.dp)
                                            .height(1.5.dp)
                                            .background(if (isActive) primaryColor else onSurfaceVariantColor.copy(alpha = 0.2f))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Monthly Overview Section
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Overview",
                        fontFamily = MaterialTheme.typography.headlineMedium.fontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = onSurfaceColor
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = onSurfaceVariantColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Last 30 Days",
                            fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.5.sp,
                            color = onSurfaceVariantColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Income Card
                    StatCard(
                        title = "Income",
                        value = formatCurrency(monthlyIncome, "INR"),
                        icon = Icons.Default.ArrowUpward,
                        iconColor = successColor,
                        backgroundColor = surfaceContainerColor,
                        borderColor = Color.White.copy(alpha = 0.05f),
                        onSurfaceColor = onSurfaceColor,
                        onSurfaceVariantColor = onSurfaceVariantColor
                    )
                    
                    // Expense Card
                    StatCard(
                        title = "Expense",
                        value = formatCurrency(monthlyExpense, "INR"),
                        icon = Icons.Default.ArrowDownward,
                        iconColor = errorColor,
                        backgroundColor = surfaceContainerColor,
                        borderColor = Color.White.copy(alpha = 0.05f),
                        onSurfaceColor = onSurfaceColor,
                        onSurfaceVariantColor = onSurfaceVariantColor
                    )
                    
                    // Net Flow Card
                    StatCard(
                        title = "Net Flow",
                        value = formatCurrency(monthlyNetFlow, "INR"),
                        icon = if (monthlyNetFlow >= 0) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        iconColor = if (monthlyNetFlow >= 0) successColor else errorColor,
                        backgroundColor = surfaceContainerColor,
                        borderColor = Color.White.copy(alpha = 0.05f),
                        onSurfaceColor = onSurfaceColor,
                        onSurfaceVariantColor = onSurfaceVariantColor
                    )
                }
            }
        }

        // Quick Stats Grid
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Quick Stats",
                    fontFamily = MaterialTheme.typography.headlineMedium.fontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurfaceColor
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickStatCard(
                        title = "Savings Rate",
                        value = if ((monthlyIncome + monthlyExpense) > 0) 
                            "${((monthlyIncome - monthlyExpense) / monthlyIncome * 100).toInt()}%" 
                            else "0%",
                        icon = Icons.Default.Visibility,
                        backgroundColor = surfaceContainerColor,
                        borderColor = Color.White.copy(alpha = 0.05f),
                        onSurfaceColor = onSurfaceColor,
                        onSurfaceVariantColor = onSurfaceVariantColor
                    )
                    
                    QuickStatCard(
                        title = "Daily Avg",
                        value = formatCurrency(monthlyExpense / 30, "INR"),
                        icon = Icons.Default.CalendarMonth,
                        backgroundColor = surfaceContainerColor,
                        borderColor = Color.White.copy(alpha = 0.05f),
                        onSurfaceColor = onSurfaceColor,
                        onSurfaceVariantColor = onSurfaceVariantColor
                    )
                }
            }
        }

        // Expense Breakdown by Category
        item {
            if (monthlyExpensesByCategory.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Expense Breakdown",
                        fontFamily = MaterialTheme.typography.headlineMedium.fontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = onSurfaceColor
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    ExpenseBreakdownChart(
                        expensesByCategory = monthlyExpensesByCategory,
                        totalExpense = monthlyExpense,
                        onSurfaceColor = onSurfaceColor,
                        onSurfaceVariantColor = onSurfaceVariantColor,
                        surfaceVariantColor = surfaceVariantColor,
                        primaryColor = primaryColor,
                        errorColor = errorColor,
                        successColor = successColor,
                        surfaceContainerColor = surfaceContainerColor
                    )
                }
            }
        }

        // Recent Transactions
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Transactions",
                        fontFamily = MaterialTheme.typography.headlineMedium.fontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = onSurfaceColor
                    )
                    TextButton(onClick = { /* view all */ }) {
                        Text(
                            text = "View All",
                            fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.5.sp,
                            color = primaryColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                
                if (recentTransactions.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = surfaceContainerColor
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Receipt,
                                contentDescription = null,
                                tint = onSurfaceVariantColor.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .size(48.dp)
                                    .align(Alignment.CenterHorizontally)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No transactions yet",
                                fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                                fontSize = 16.sp,
                                color = onSurfaceVariantColor,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap + to add your first transaction",
                                fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                                fontSize = 12.sp,
                                color = onSurfaceVariantColor.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    recentTransactions.forEachIndexed { index, transaction ->
                        TransactionRow(
                            transaction = transaction,
                            formatCurrency = ::formatCurrency,
                            onSurfaceColor = onSurfaceColor,
                            onSurfaceVariantColor = onSurfaceVariantColor,
                            successColor = successColor,
                            errorColor = errorColor,
                            surfaceContainerColor = surfaceContainerColor,
                            isLast = index == recentTransactions.lastIndex
                        )
                        if (index != recentTransactions.lastIndex) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }

        // Bottom spacing for FAB
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun AccountCard(
    account: FinanceAccount,
    index: Int,
    onClick: () -> Unit,
    formatCurrency: (Double, String) -> String,
    primaryColor: Color,
    surfaceContainerColor: Color,
    surfaceVariantColor: Color,
    onSurfaceColor: Color,
    onSurfaceVariantColor: Color,
    successColor: Color,
    errorColor: Color,
    glassBackground: Color,
    glassBorder: Color
) {
    val cardWidth = 300.dp
    val accountColor = Color(account.color)
    
    Card(
        modifier = Modifier
            .width(cardWidth)
            .height(200.dp)
            .padding(start = if (index == 0) 0.dp else 12.dp, end = 12.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = surfaceContainerColor
        ),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, glassBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            // Background decorative element
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.TopEnd)
                    .background(accountColor.copy(alpha = 0.15f), RoundedCornerShape(40.dp))
            ) {
                Icon(
                    imageVector = getAccountIcon(account.iconName),
                    contentDescription = null,
                    tint = accountColor.copy(alpha = 0.3f),
                    modifier = Modifier.size(40.dp).align(Alignment.Center)
                )
            }
            
            // Content
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = getAccountIcon(account.iconName),
                                contentDescription = null,
                                tint = onSurfaceVariantColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = getAccountTypeLabel(account.type),
                                fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp,
                                color = onSurfaceVariantColor
                            )
                        }
                    }
                    // Decorative large icon
                    Icon(
                        imageVector = getAccountIcon(account.iconName),
                        contentDescription = null,
                        tint = accountColor.copy(alpha = 0.2f),
                        modifier = Modifier.size(48.dp)
                    )
                }
                
                Column {
                    Text(
                        text = account.name,
                        fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp,
                        color = onSurfaceVariantColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatCurrency(account.balance, account.currency),
                        fontFamily = MaterialTheme.typography.displaySmall.fontFamily,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Income
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = null,
                            tint = successColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = formatCurrency(account.income, account.currency),
                            fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = successColor
                        )
                    }
                    
                    // Expense
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = errorColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = formatCurrency(account.expense, account.currency),
                            fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = errorColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    backgroundColor: Color,
    borderColor: Color,
    onSurfaceColor: Color,
    onSurfaceVariantColor: Color
) {
    Card(
        modifier = Modifier
            .weight(1f)
            .height(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                    color = onSurfaceVariantColor.copy(alpha = 0.6f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = value,
                fontFamily = MaterialTheme.typography.headlineMedium.fontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = onSurfaceColor
            )
        }
    }
}

@Composable
fun RowScope.QuickStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    borderColor: Color,
    onSurfaceColor: Color,
    onSurfaceVariantColor: Color
) {
    Card(
        modifier = Modifier
            .weight(1f)
            .height(80.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = onSurfaceVariantColor,
                    modifier = Modifier.size(20.dp).align(Alignment.Center)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                    color = onSurfaceVariantColor.copy(alpha = 0.6f)
                )
                Text(
                    text = value,
                    fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurfaceColor
                )
            }
        }
    }
}

@Composable
fun ExpenseBreakdownChart(
    expensesByCategory: Map<TransactionCategory, Double>,
    totalExpense: Double,
    onSurfaceColor: Color,
    onSurfaceVariantColor: Color,
    surfaceVariantColor: Color,
    primaryColor: Color,
    errorColor: Color,
    successColor: Color,
    surfaceContainerColor: Color
) {
    val sortedCategories = expensesByCategory.entries.sortedByDescending { it.value }
    val categoryColors = mapOf(
        TransactionCategory.NEED to Color(0xFF00DAF3),
        TransactionCategory.WANT to Color(0xFFFFD600),
        TransactionCategory.WASTE to Color(0xFFFF6B6B),
        TransactionCategory.INVESTMENT to Color(0xFF4ADE80),
        TransactionCategory.TRANSFER to Color(0xFFBB86FC),
        TransactionCategory.OTHER to onSurfaceVariantColor
    )
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = surfaceContainerColor),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            sortedCategories.forEach { entry ->
                val percentage = if (totalExpense > 0) (entry.value / totalExpense * 100) else 0.0
                val color = categoryColors[entry.key] ?: onSurfaceVariantColor
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Color indicator
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(12.dp)
                                .background(color, RoundedCornerShape(3.dp))
                        )
                        Column {
                            Text(
                                text = entry.key.displayName,
                                fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = onSurfaceColor
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = String.format("%.0f%%", percentage),
                            fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                        Text(
                            text = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(entry.value),
                            fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                            fontSize = 12.sp,
                            color = onSurfaceVariantColor.copy(alpha = 0.6f)
                        )
                    }
                }
                // Progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(surfaceVariantColor, RoundedCornerShape(3.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((percentage / 100.0).toFloat())
                            .fillMaxHeight()
                            .background(color, RoundedCornerShape(3.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionRow(
    transaction: com.example.stella.data.local.entity.FinanceTransaction,
    formatCurrency: (Double, String) -> String,
    onSurfaceColor: Color,
    onSurfaceVariantColor: Color,
    successColor: Color,
    errorColor: Color,
    surfaceContainerColor: Color,
    isLast: Boolean,
    primaryColor: Color = Color(0xFFC3F5FF)
) {
    val isIncome = transaction.type == TransactionType.INCOME
    val categoryColor = when (transaction.category) {
        TransactionCategory.NEED -> Color(0xFF00DAF3)
        TransactionCategory.WANT -> Color(0xFFFFD600)
        TransactionCategory.WASTE -> Color(0xFFFF6B6B)
        TransactionCategory.INVESTMENT -> Color(0xFF4ADE80)
        TransactionCategory.TRANSFER -> Color(0xFFBB86FC)
        TransactionCategory.OTHER -> onSurfaceVariantColor
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp)
            .background(if (isLast) Color.Transparent else surfaceContainerColor)
    ) {
        // Category icon circle
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(categoryColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
        ) {
            Icon(
                imageVector = getCategoryIcon(transaction.category),
                contentDescription = null,
                tint = categoryColor,
                modifier = Modifier.size(22.dp).align(Alignment.Center)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        
        // Transaction details
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = transaction.title,
                fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = onSurfaceColor
            )
            if (transaction.notes.isNotBlank()) {
                Text(
                    text = transaction.notes,
                    fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                    fontSize = 12.sp,
                    color = onSurfaceVariantColor.copy(alpha = 0.6f)
                )
            }
        }
        
        // Amount and category
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${if (isIncome) "+" else "-"} ${formatCurrency(transaction.amount, "INR")}",
                fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (isIncome) successColor else errorColor
            )
            if (transaction.isSubscription) {
                Text(
                    text = "Subscription",
                    fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                    color = primaryColor.copy(alpha = 0.8f)
                )
            }
        }
    }
}

fun getAccountIcon(iconName: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (iconName) {
        "account_balance" -> Icons.Default.AccountBalance
        "trending_up" -> Icons.AutoMirrored.Filled.TrendingUp
        "cloud_done" -> Icons.Default.CloudDone
        "currency_bitcoin" -> Icons.Default.CurrencyBitcoin
        "credit_card" -> Icons.Default.CreditCard
        "account_balance_wallet" -> Icons.Default.AccountBalanceWallet
        else -> Icons.Default.AccountBalance
    }
}

fun getAccountTypeLabel(type: AccountType): String {
    return when (type) {
        AccountType.BANK -> "Bank Account"
        AccountType.DEMAT -> "Demat Holdings"
        AccountType.WALLET -> "Wallet"
        AccountType.CRYPTO -> "Crypto"
        AccountType.OTHER -> "Other"
    }
}

fun getCategoryIcon(category: TransactionCategory): androidx.compose.ui.graphics.vector.ImageVector {
    return when (category) {
        TransactionCategory.NEED -> Icons.Default.Home
        TransactionCategory.WANT -> Icons.Default.ShoppingBag
        TransactionCategory.WASTE -> Icons.Default.LocalCafe
        TransactionCategory.INVESTMENT -> Icons.AutoMirrored.Filled.TrendingUp
        TransactionCategory.TRANSFER -> Icons.Default.SwapHoriz
        TransactionCategory.OTHER -> Icons.Default.MoreHoriz
    }
}