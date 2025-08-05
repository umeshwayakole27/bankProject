package com.example.bankproject.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bankproject.model.BankCard
import com.example.bankproject.model.CardType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardsScreen(
    cards: List<BankCard>,
    onToggleCardStatus: (String) -> Unit,
    onAddCard: () -> Unit,
    onUpdateCardLimit: (String, Int) -> Unit = { _, _ -> },
    onChangeCardPIN: (String, String) -> Unit = { _, _ -> },
    onReportCardIssue: (String, String) -> Unit = { _, _ -> },
    onDownloadStatement: (String) -> Unit = { _ -> }
) {
    var showCardSettingsDialog by remember { mutableStateOf(false) }
    var selectedCard by remember { mutableStateOf<BankCard?>(null) }
    var showLimitDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Cards",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                FilledTonalButton(
                    onClick = onAddCard
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Card")
                }
            }
        }

        if (cards.isEmpty()) {
            item {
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
                            imageVector = Icons.Default.CreditCard,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No cards available",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Add your first card to get started",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(cards) { card ->
                BankCardItem(
                    card = card,
                    onToggleStatus = { onToggleCardStatus(card.id) },
                    onCardSettings = {
                        selectedCard = card
                        showCardSettingsDialog = true
                    }
                )
            }
        }

        item {
            // Card Benefits Section
            Text(
                text = "Card Benefits",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            LazyColumn(
                modifier = Modifier.height(200.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cardBenefits) { benefit ->
                    BenefitItem(benefit = benefit)
                }
            }
        }
    }

    // Card Settings Dialog
    if (showCardSettingsDialog && selectedCard != null) {
        CardSettingsDialog(
            card = selectedCard!!,
            onDismiss = {
                showCardSettingsDialog = false
                selectedCard = null
            },
            onUpdateLimit = {
                showCardSettingsDialog = false
                showLimitDialog = true
            },
            onViewStatement = {
                showCardSettingsDialog = false
                onDownloadStatement(selectedCard!!.id)
            },
            onReportIssue = {
                showCardSettingsDialog = false
                showReportDialog = true
            },
            onChangePIN = {
                showCardSettingsDialog = false
                showPinDialog = true
            }
        )
    }

    // Transaction Limit Dialog
    if (showLimitDialog && selectedCard != null) {
        TransactionLimitDialog(
            card = selectedCard!!,
            onDismiss = { showLimitDialog = false },
            onUpdateLimit = { newLimit ->
                onUpdateCardLimit(selectedCard!!.id, newLimit)
                showLimitDialog = false
            }
        )
    }

    // PIN Change Dialog
    if (showPinDialog && selectedCard != null) {
        ChangePINDialog(
            onDismiss = { showPinDialog = false },
            onPINChanged = { newPIN ->
                onChangeCardPIN(selectedCard!!.id, newPIN)
                showPinDialog = false
            }
        )
    }

    // Report Issue Dialog
    if (showReportDialog && selectedCard != null) {
        ReportIssueDialog(
            card = selectedCard!!,
            onDismiss = { showReportDialog = false },
            onReportSubmitted = { description ->
                onReportCardIssue(selectedCard!!.id, description)
                showReportDialog = false
            }
        )
    }
}

@Composable
fun BankCardItem(
    card: BankCard,
    onToggleStatus: () -> Unit,
    onCardSettings: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = if (card.type == CardType.CREDIT) {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF6B73FF),
                                Color(0xFF9068BE)
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF00BCD4),
                                Color(0xFF4CAF50)
                            )
                        )
                    }
                )
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Card Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = card.type.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (card.isActive) "Active" else "Blocked",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Icon(
                        imageVector = if (card.type == CardType.CREDIT) Icons.Default.CreditCard else Icons.Default.AccountBox,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Card Number
                Text(
                    text = card.cardNumber,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.sp
                )

                // Card Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "VALID THRU",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                        Text(
                            text = card.expiryDate,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Column {
                        Text(
                            text = card.holderName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                        if (card.type == CardType.CREDIT) {
                            Text(
                                text = "Limit: ₹${card.cardLimit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Card Actions
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = onToggleStatus,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = if (card.isActive) Icons.Default.Lock else Icons.Default.CheckCircle,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (card.isActive) "Block Card" else "Activate Card")
        }
        
        FilledTonalButton(
            onClick = onCardSettings,
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.Settings, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Settings")
        }
    }
}

@Composable
fun BenefitItem(benefit: CardBenefit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = benefit.icon,
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    .padding(8.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = benefit.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = benefit.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

data class CardBenefit(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val cardBenefits = listOf(
    CardBenefit(
        "Cashback Rewards",
        "Earn up to 5% cashback on all purchases",
        Icons.Default.Star
    ),
    CardBenefit(
        "Zero Annual Fee",
        "No annual fees for the first year",
        Icons.Default.CheckCircle
    ),
    CardBenefit(
        "Global Acceptance",
        "Use your card anywhere in the world",
        Icons.Default.Public
    ),
    CardBenefit(
        "24/7 Support",
        "Round-the-clock customer support",
        Icons.Default.HelpOutline
    )
)

@Composable
fun CardSettingsDialog(
    card: BankCard,
    onDismiss: () -> Unit,
    onUpdateLimit: () -> Unit,
    onViewStatement: () -> Unit,
    onReportIssue: () -> Unit,
    onChangePIN: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Card Settings",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column {
                // Card Info Header
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (card.type == CardType.CREDIT) Icons.Default.CreditCard else Icons.Default.AccountBox,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${card.type.name} Card",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "**** ${card.cardNumber.takeLast(4)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Settings Options
                SettingsOption(
                    icon = Icons.Default.AccountBalance,
                    title = "Transaction Limit",
                    subtitle = if (card.type == CardType.CREDIT) "₹${card.cardLimit} credit limit" else "Set daily limits",
                    onClick = onUpdateLimit
                )

                SettingsOption(
                    icon = Icons.Default.History,
                    title = "View Statement",
                    subtitle = "Download monthly statements",
                    onClick = onViewStatement
                )

                SettingsOption(
                    icon = Icons.Default.Security,
                    title = "Change PIN",
                    subtitle = "Update your card PIN",
                    onClick = onChangePIN
                )

                SettingsOption(
                    icon = Icons.Default.NotificationsActive,
                    title = "Transaction Alerts",
                    subtitle = "Manage notification settings",
                    onClick = { /* Handle alerts */ }
                )

                SettingsOption(
                    icon = Icons.Default.Report,
                    title = "Report Issue",
                    subtitle = "Lost card or suspicious activity",
                    onClick = onReportIssue
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun SettingsOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun TransactionLimitDialog(
    card: BankCard,
    onDismiss: () -> Unit,
    onUpdateLimit: (Int) -> Unit
) {
    var newLimit by remember { mutableStateOf(card.cardLimit) }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Update Transaction Limit",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column {
                Text(
                    text = "Current Limit: ₹${card.cardLimit}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = newLimit.toString(),
                    onValueChange = { value ->
                        newLimit = value.toIntOrNull() ?: 0
                        isError = newLimit <= 0
                    },
                    label = { Text("New Limit") },
                    placeholder = { Text("Enter new limit") },
                    isError = isError,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isError) {
                    Text(
                        text = "Limit must be greater than 0",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (newLimit > 0) {
                        onUpdateLimit(newLimit)
                    }
                },
                enabled = newLimit > 0
            ) {
                Text("Update Limit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ChangePINDialog(
    onDismiss: () -> Unit,
    onPINChanged: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Change PIN",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column {
                Text(
                    text = "Enter a new PIN for your card",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = pin,
                    onValueChange = { value ->
                        if (value.length <= 4 && value.all { it.isDigit() }) {
                            pin = value
                            isError = pin.isNotEmpty() && pin.length != 4
                        }
                    },
                    label = { Text("New PIN") },
                    placeholder = { Text("Enter 4-digit PIN") },
                    isError = isError,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { value ->
                        if (value.length <= 4 && value.all { it.isDigit() }) {
                            confirmPin = value
                            isError = confirmPin.isNotEmpty() && (confirmPin != pin || confirmPin.length != 4)
                        }
                    },
                    label = { Text("Confirm PIN") },
                    placeholder = { Text("Re-enter your PIN") },
                    isError = isError,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isError) {
                    Text(
                        text = "PINs do not match or invalid PIN",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (pin.length == 4 && pin == confirmPin) {
                        onPINChanged(pin)
                    }
                },
                enabled = pin.length == 4 && pin == confirmPin
            ) {
                Text("Change PIN")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ReportIssueDialog(
    card: BankCard,
    onDismiss: () -> Unit,
    onReportSubmitted: (String) -> Unit
) {
    var issueDescription by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Report an Issue",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column {
                Text(
                    text = "Describe the issue with your card ending in ${card.cardNumber.takeLast(4)}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = issueDescription,
                    onValueChange = { value ->
                        issueDescription = value
                        isError = value.isBlank()
                    },
                    label = { Text("Issue Description") },
                    placeholder = { Text("Describe the problem in detail...") },
                    isError = isError,
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isError) {
                    Text(
                        text = "Description cannot be empty",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (issueDescription.isNotBlank()) {
                        onReportSubmitted(issueDescription)
                    }
                },
                enabled = issueDescription.isNotBlank()
            ) {
                Text("Submit Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
