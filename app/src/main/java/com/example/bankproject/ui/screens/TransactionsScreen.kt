package com.example.bankproject.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bankproject.model.Transaction
import com.example.bankproject.model.TransactionType
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    transactions: List<Transaction>,
    onTransactionClick: (String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Income", "Cash", "Transfer", "Bills")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Transaction History",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            // Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { filter ->
                    FilterChip(
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        selected = selectedFilter == filter
                    )
                }
            }
        }

        item {
            // Transaction Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TransactionSummaryItem(
                        title = "Total Income",
                        amount = calculateTotalByType(transactions, TransactionType.DEPOSIT),
                        icon = Icons.Default.ArrowUpward,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TransactionSummaryItem(
                        title = "Total Spent",
                        amount = calculateTotalSpent(transactions),
                        icon = Icons.Default.ArrowDownward,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (transactions.isEmpty()) {
            item {
                EmptyTransactionsState()
            }
        } else {
            val filteredTransactions = filterTransactions(transactions, selectedFilter)

            items(filteredTransactions.groupBy { getDateGroup(it.timestamp) }.toList()) { (dateGroup, dayTransactions) ->
                Column {
                    Text(
                        text = dateGroup,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Card {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            dayTransactions.forEach { transaction ->
                                TransactionDetailItem(
                                    transaction = transaction,
                                    onClick = { onTransactionClick(transaction.id) }
                                )
                                if (transaction != dayTransactions.last()) {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionSummaryItem(
    title: String,
    amount: Int,
    icon: ImageVector,
    color: androidx.compose.ui.graphics.Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "₹$amount",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun TransactionDetailItem(
    transaction: Transaction,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = getTransactionIcon(transaction.type),
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(getTransactionColor(transaction.type).copy(alpha = 0.1f))
                        .padding(12.dp),
                    tint = getTransactionColor(transaction.type)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = transaction.description,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = transaction.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = SimpleDateFormat("HH:mm", Locale.getDefault())
                            .format(Date(transaction.timestamp)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = if (isNegativeTransaction(transaction.type))
                        "-₹${transaction.amount}" else "+₹${transaction.amount}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isNegativeTransaction(transaction.type))
                        MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Balance: ₹${transaction.balanceAfter}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EmptyTransactionsState() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.List,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No transactions yet",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Your transaction history will appear here",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun getTransactionIcon(type: TransactionType): ImageVector {
    return when (type) {
        TransactionType.DEPOSIT -> Icons.Default.Add
        TransactionType.WITHDRAW -> Icons.Default.Delete
        TransactionType.TRANSFER -> Icons.Default.Send
        TransactionType.PAYMENT -> Icons.Default.AccountBalance
        TransactionType.ACCOUNT_CREATED -> Icons.Default.AccountBalance
    }
}

@Composable
private fun getTransactionColor(type: TransactionType): androidx.compose.ui.graphics.Color {
    return when (type) {
        TransactionType.DEPOSIT -> MaterialTheme.colorScheme.primary
        TransactionType.WITHDRAW -> MaterialTheme.colorScheme.error
        TransactionType.TRANSFER -> MaterialTheme.colorScheme.tertiary
        TransactionType.PAYMENT -> MaterialTheme.colorScheme.secondary
        TransactionType.ACCOUNT_CREATED -> MaterialTheme.colorScheme.primary
    }
}

private fun isNegativeTransaction(type: TransactionType): Boolean {
    return type in listOf(TransactionType.WITHDRAW, TransactionType.TRANSFER, TransactionType.PAYMENT)
}

private fun calculateTotalByType(transactions: List<Transaction>, type: TransactionType): Int {
    return transactions.filter { it.type == type }.sumOf { it.amount }
}

private fun calculateTotalSpent(transactions: List<Transaction>): Int {
    return transactions.filter { isNegativeTransaction(it.type) }.sumOf { it.amount }
}

private fun filterTransactions(transactions: List<Transaction>, filter: String): List<Transaction> {
    return when (filter) {
        "All" -> transactions
        "Income" -> transactions.filter { it.category == "Income" }
        "Cash" -> transactions.filter { it.category == "Cash" }
        "Transfer" -> transactions.filter { it.category == "Transfer" }
        "Bills" -> transactions.filter { it.category == "Bills" }
        else -> transactions
    }
}

private fun getDateGroup(timestamp: Long): String {
    val calendar = Calendar.getInstance()
    val today = calendar.time
    calendar.add(Calendar.DAY_OF_YEAR, -1)
    val yesterday = calendar.time

    val transactionDate = Date(timestamp)
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    return when {
        dateFormat.format(transactionDate) == dateFormat.format(today) -> "Today"
        dateFormat.format(transactionDate) == dateFormat.format(yesterday) -> "Yesterday"
        else -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(transactionDate)
    }
}
