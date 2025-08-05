package com.example.bankproject.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bankproject.model.Transaction
import com.example.bankproject.model.TransactionType
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    transactionId: String,
    transactions: List<Transaction>,
    onNavigateBack: () -> Unit
) {
    val transaction = transactions.find { it.id == transactionId }
    
    if (transaction == null) {
        // Handle case where transaction is not found
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Transaction not found",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onNavigateBack) {
                Text("Go Back")
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Transaction Details",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Transaction Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = when (transaction.type) {
                    TransactionType.DEPOSIT -> MaterialTheme.colorScheme.primaryContainer
                    TransactionType.WITHDRAW, TransactionType.TRANSFER, TransactionType.PAYMENT -> MaterialTheme.colorScheme.errorContainer
                    TransactionType.ACCOUNT_CREATED -> MaterialTheme.colorScheme.tertiaryContainer
                }
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = getTransactionIcon(transaction.type),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = when (transaction.type) {
                        TransactionType.DEPOSIT -> MaterialTheme.colorScheme.onPrimaryContainer
                        TransactionType.WITHDRAW, TransactionType.TRANSFER, TransactionType.PAYMENT -> MaterialTheme.colorScheme.onErrorContainer
                        TransactionType.ACCOUNT_CREATED -> MaterialTheme.colorScheme.onTertiaryContainer
                    }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = when (transaction.type) {
                        TransactionType.WITHDRAW, TransactionType.TRANSFER, TransactionType.PAYMENT -> "-₹${transaction.amount}"
                        else -> "+₹${transaction.amount}"
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = when (transaction.type) {
                        TransactionType.DEPOSIT -> MaterialTheme.colorScheme.onPrimaryContainer
                        TransactionType.WITHDRAW, TransactionType.TRANSFER, TransactionType.PAYMENT -> MaterialTheme.colorScheme.onErrorContainer
                        TransactionType.ACCOUNT_CREATED -> MaterialTheme.colorScheme.onTertiaryContainer
                    }
                )
                
                Text(
                    text = "Transaction ${if (transaction.type == TransactionType.DEPOSIT) "Successful" else "Completed"}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = when (transaction.type) {
                        TransactionType.DEPOSIT -> MaterialTheme.colorScheme.onPrimaryContainer
                        TransactionType.WITHDRAW, TransactionType.TRANSFER, TransactionType.PAYMENT -> MaterialTheme.colorScheme.onErrorContainer
                        TransactionType.ACCOUNT_CREATED -> MaterialTheme.colorScheme.onTertiaryContainer
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Transaction Details
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Transaction Details",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                DetailRow("Transaction ID", transaction.id)
                DetailRow("Type", transaction.type.name.lowercase().replaceFirstChar { it.uppercase() })
                DetailRow("Description", transaction.description)
                DetailRow("Category", transaction.category)
                DetailRow("Amount", "₹${transaction.amount}")
                DetailRow("Balance After", "₹${transaction.balanceAfter}")
                DetailRow(
                    "Date & Time", 
                    SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault())
                        .format(Date(transaction.timestamp))
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { /* Handle share transaction */ },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share")
            }
            
            Button(
                onClick = { /* Handle download receipt */ },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Receipt")
            }
        }
    }
}

@Composable
fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun getTransactionIcon(type: TransactionType): androidx.compose.ui.graphics.vector.ImageVector {
    return when (type) {
        TransactionType.DEPOSIT -> Icons.Default.Add
        TransactionType.WITHDRAW -> Icons.Default.Remove
        TransactionType.TRANSFER -> Icons.Default.SwapHoriz
        TransactionType.PAYMENT -> Icons.Default.ShoppingCart
        TransactionType.ACCOUNT_CREATED -> Icons.Default.AccountBox
    }
}
