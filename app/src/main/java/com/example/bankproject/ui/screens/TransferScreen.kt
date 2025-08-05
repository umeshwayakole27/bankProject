package com.example.bankproject.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferScreen(
    currentBalance: Int,
    onTransfer: (Int, String) -> Boolean,
    onNavigateBack: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var accountNumber by remember { mutableStateOf("") }
    var beneficiaryName by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Transfer Money",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // Balance Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Available Balance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "₹$currentBalance",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // Quick Transfer Options
        Text(
            text = "Quick Transfer",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("₹100", "₹500", "₹1000", "₹2000").forEach { quickAmount ->
                FilterChip(
                    onClick = { amount = quickAmount.drop(1) },
                    label = { Text(quickAmount) },
                    selected = amount == quickAmount.drop(1)
                )
            }
        }

        // Transfer Form
        OutlinedTextField(
            value = beneficiaryName,
            onValueChange = {
                beneficiaryName = it
                showError = false
            },
            label = { Text("Beneficiary Name") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(Icons.Default.Person, contentDescription = null)
            }
        )

        OutlinedTextField(
            value = accountNumber,
            onValueChange = {
                accountNumber = it
                showError = false
            },
            label = { Text("Account Number") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            leadingIcon = {
                Icon(Icons.Default.AccountBox, contentDescription = null)
            }
        )

        OutlinedTextField(
            value = amount,
            onValueChange = {
                amount = it
                showError = false
            },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            leadingIcon = {
                Icon(Icons.Default.Star, contentDescription = null)
            },
            isError = showError,
            supportingText = if (showError) {
                { Text(errorMessage) }
            } else null
        )

        Spacer(modifier = Modifier.weight(1f))

        // Transfer Button
        Button(
            onClick = {
                val amountInt = amount.toIntOrNull()
                when {
                    beneficiaryName.isBlank() -> {
                        showError = true
                        errorMessage = "Please enter beneficiary name"
                    }
                    accountNumber.isBlank() -> {
                        showError = true
                        errorMessage = "Please enter account number"
                    }
                    amountInt == null || amountInt <= 0 -> {
                        showError = true
                        errorMessage = "Please enter a valid amount"
                    }
                    amountInt > currentBalance -> {
                        showError = true
                        errorMessage = "Insufficient balance"
                    }
                    else -> {
                        val success = onTransfer(amountInt, "$beneficiaryName ($accountNumber)")
                        if (success) {
                            showSuccess = true
                        } else {
                            showError = true
                            errorMessage = "Transfer failed. Please try again."
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = beneficiaryName.isNotBlank() && accountNumber.isNotBlank() && amount.isNotBlank()
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Transfer Money")
        }
    }

    // Success Dialog
    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Transfer Successful") },
            text = {
                Text("₹$amount has been successfully transferred to $beneficiaryName")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccess = false
                        onNavigateBack()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillPaymentScreen(
    currentBalance: Int,
    onPayBill: (Int, String) -> Boolean,
    onNavigateBack: () -> Unit
) {
    var selectedBillType by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var billNumber by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    val billTypes = listOf(
        BillType("Electricity", Icons.Default.Star),
        BillType("Water", Icons.Default.Info),
        BillType("Gas", Icons.Default.Place),
        BillType("Internet", Icons.Default.Public),
        BillType("Mobile", Icons.Default.Phone),
        BillType("DTH", Icons.Default.Settings)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Pay Bills",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // Balance Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Available Balance",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "₹$currentBalance",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Bill Type Selection
        Text(
            text = "Select Bill Type",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            billTypes.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { billType ->
                        BillTypeCard(
                            billType = billType,
                            isSelected = selectedBillType == billType.name,
                            onClick = {
                                selectedBillType = billType.name
                                showError = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (selectedBillType.isNotEmpty()) {
            OutlinedTextField(
                value = billNumber,
                onValueChange = {
                    billNumber = it
                    showError = false
                },
                label = { Text("$selectedBillType Bill Number") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            OutlinedTextField(
                value = amount,
                onValueChange = {
                    amount = it
                    showError = false
                },
                label = { Text("Amount") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    Icon(Icons.Default.Star, contentDescription = null)
                },
                isError = showError,
                supportingText = if (showError) {
                    { Text(errorMessage) }
                } else null
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Pay Button
        Button(
            onClick = {
                val amountInt = amount.toIntOrNull()
                when {
                    selectedBillType.isEmpty() -> {
                        showError = true
                        errorMessage = "Please select a bill type"
                    }
                    billNumber.isBlank() -> {
                        showError = true
                        errorMessage = "Please enter bill number"
                    }
                    amountInt == null || amountInt <= 0 -> {
                        showError = true
                        errorMessage = "Please enter a valid amount"
                    }
                    amountInt > currentBalance -> {
                        showError = true
                        errorMessage = "Insufficient balance"
                    }
                    else -> {
                        val success = onPayBill(amountInt, selectedBillType)
                        if (success) {
                            showSuccess = true
                        } else {
                            showError = true
                            errorMessage = "Payment failed. Please try again."
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = selectedBillType.isNotEmpty() && billNumber.isNotBlank() && amount.isNotBlank()
        ) {
            Icon(Icons.Default.AccountBox, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Pay Bill")
        }
    }

    // Success Dialog
    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Payment Successful") },
            text = {
                Text("₹$amount has been successfully paid for your $selectedBillType bill")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccess = false
                        onNavigateBack()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun BillTypeCard(
    billType: BillType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = billType.icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = if (isSelected)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = billType.name,
                style = MaterialTheme.typography.bodySmall,
                color = if (isSelected)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class BillType(
    val name: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
