package com.example.bankproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bankproject.navigation.BottomNavItem
import com.example.bankproject.navigation.Screen
import com.example.bankproject.ui.screens.*
import com.example.bankproject.ui.theme.BankProjectTheme
import com.example.bankproject.viewmodel.BankingViewModel
import com.example.bankproject.model.UserProfile

data class CardDetails(
    val cardNumber: String,
    val holderName: String,
    val expiryDate: String,
    val cvv: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BankProjectTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BankingApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankingApp(
    viewModel: BankingViewModel = viewModel()
) {
    val navController = rememberNavController()

    // Dialog states for deposit and withdraw
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showAddCardDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    if (!viewModel.isAccountCreated) {
        AccountCreationScreen(
            onAccountCreated = { accountType, userProfile ->
                viewModel.createAccount(accountType, userProfile)
            }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    listOf(
                        BottomNavItem.Home,
                        BottomNavItem.Cards,
                        BottomNavItem.Transactions,
                        BottomNavItem.Profile
                    ).forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Home.route) {
                    EnhancedHomeScreen(
                        account = viewModel.account!!,
                        transactions = viewModel.getTransactionHistory(),
                        cards = viewModel.cards,
                        onQuickAction = { action ->
                            when (action) {
                                "deposit" -> {
                                    showDepositDialog = true
                                }
                                "withdraw" -> {
                                    showWithdrawDialog = true
                                }
                                "transfer" -> {
                                    navController.navigate(Screen.Transfer.route)
                                }
                                "bills" -> {
                                    navController.navigate(Screen.BillPayment.route)
                                }
                            }
                        },
                        onViewAllTransactions = {
                            navController.navigate(Screen.Transactions.route)
                        },
                        onManageCards = {
                            navController.navigate(Screen.Cards.route)
                        }
                    )
                }

                composable(Screen.Cards.route) {
                    CardsScreen(
                        cards = viewModel.cards,
                        onToggleCardStatus = { cardId ->
                            viewModel.toggleCardStatus(cardId)
                        },
                        onAddCard = {
                            showAddCardDialog = true
                        },
                        onUpdateCardLimit = { cardId, newLimit ->
                            viewModel.updateCardLimit(cardId, newLimit)
                        },
                        onChangeCardPIN = { cardId, newPIN ->
                            viewModel.changeCardPIN(cardId, newPIN)
                        },
                        onReportCardIssue = { cardId, description ->
                            viewModel.reportCardIssue(cardId, description)
                        },
                        onDownloadStatement = { cardId ->
                            viewModel.downloadStatement(cardId)
                        }
                    )
                }

                composable(Screen.Transactions.route) {
                    TransactionsScreen(
                        transactions = viewModel.getTransactionHistory(),
                        onTransactionClick = { transactionId ->
                            navController.navigate(Screen.TransactionDetail.createRoute(transactionId))
                        }
                    )
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        userProfile = viewModel.userProfile,
                        account = viewModel.account,
                        onEditProfile = {
                            showEditProfileDialog = true
                        },
                        onSettings = {
                            navController.navigate(Screen.Settings.route)
                        },
                        onLogout = {
                            viewModel.resetAccount()
                        }
                    )
                }

                composable(Screen.Transfer.route) {
                    TransferScreen(
                        currentBalance = viewModel.getBalance(),
                        onTransfer = { amount, account ->
                            viewModel.transfer(amount, account)
                        },
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(Screen.BillPayment.route) {
                    BillPaymentScreen(
                        currentBalance = viewModel.getBalance(),
                        onPayBill = { amount, billType ->
                            viewModel.payBill(amount, billType)
                        },
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // Settings Screen
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // Transaction Detail Screen
                composable(
                    route = Screen.TransactionDetail.route,
                    arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val transactionId = backStackEntry.arguments?.getString("transactionId") ?: ""
                    TransactionDetailScreen(
                        transactionId = transactionId,
                        transactions = viewModel.getTransactionHistory(),
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }

        // Deposit Dialog
        if (showDepositDialog) {
            TransactionDialog(
                title = "Deposit Money",
                buttonText = "Deposit",
                onDismiss = { showDepositDialog = false },
                onConfirm = { amount ->
                    val success = viewModel.deposit(amount)
                    if (success) {
                        showDepositDialog = false
                    }
                    success
                }
            )
        }

        // Withdraw Dialog
        if (showWithdrawDialog) {
            TransactionDialog(
                title = "Withdraw Money",
                buttonText = "Withdraw",
                currentBalance = viewModel.getBalance(),
                onDismiss = { showWithdrawDialog = false },
                onConfirm = { amount ->
                    val success = viewModel.withdraw(amount)
                    if (success) {
                        showWithdrawDialog = false
                    }
                    success
                }
            )
        }

        // Add Card Dialog
        if (showAddCardDialog) {
            AddCardDialog(
                onDismiss = { showAddCardDialog = false },
                onCardAdded = { cardDetails ->
                    viewModel.addCard(cardDetails)
                    showAddCardDialog = false
                }
            )
        }

        // Edit Profile Dialog
        if (showEditProfileDialog) {
            EditProfileDialog(
                userProfile = viewModel.userProfile,
                onDismiss = { showEditProfileDialog = false },
                onProfileUpdated = { updatedProfile ->
                    viewModel.updateProfile(updatedProfile)
                    showEditProfileDialog = false
                }
            )
        }
    }
}

@Composable
fun TransactionDialog(
    title: String,
    buttonText: String,
    currentBalance: Int? = null,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Boolean
) {
    var amount by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column {
                if (currentBalance != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = "Available Balance: ₹$currentBalance",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        amount = it
                        showError = false
                    },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(errorMessage) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountInt = amount.toIntOrNull()
                    when {
                        amountInt == null || amountInt <= 0 -> {
                            showError = true
                            errorMessage = "Please enter a valid amount"
                        }
                        currentBalance != null && amountInt > currentBalance -> {
                            showError = true
                            errorMessage = "Insufficient balance"
                        }
                        else -> {
                            val success = onConfirm(amountInt)
                            if (!success) {
                                showError = true
                                errorMessage = when {
                                    title.contains("Withdraw") -> "Withdrawal failed. Check your balance and account type."
                                    title.contains("Deposit") -> "Deposit failed. Please try again."
                                    else -> "Transaction failed. Please try again."
                                }
                            }
                        }
                    }
                }
            ) {
                Text(buttonText)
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
fun AddCardDialog(
    onDismiss: () -> Unit,
    onCardAdded: (CardDetails) -> Unit
) {
    var cardNumber by remember { mutableStateOf("") }
    var cardHolderName by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Card") },
        text = {
            Column {
                OutlinedTextField(
                    value = cardNumber,
                    onValueChange = {
                        cardNumber = it
                        showError = false
                    },
                    label = { Text("Card Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(errorMessage) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = cardHolderName,
                    onValueChange = {
                        cardHolderName = it
                        showError = false
                    },
                    label = { Text("Card Holder Name") },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(errorMessage) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = {
                        expiryDate = it
                        showError = false
                    },
                    label = { Text("Expiry Date (MM/YY)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(errorMessage) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = cvv,
                    onValueChange = {
                        cvv = it
                        showError = false
                    },
                    label = { Text("CVV") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(errorMessage) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cardDetails = CardDetails(cardNumber, cardHolderName, expiryDate, cvv)
                    // Add validation logic
                    onCardAdded(cardDetails)
                }
            ) {
                Text("Add Card")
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
fun EditProfileDialog(
    userProfile: UserProfile,
    onDismiss: () -> Unit,
    onProfileUpdated: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(userProfile.name) }
    var email by remember { mutableStateOf(userProfile.email) }
    var phone by remember { mutableStateOf(userProfile.phone) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = { Text("Name") },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(errorMessage) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        showError = false
                    },
                    label = { Text("Email") },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(errorMessage) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        showError = false
                    },
                    label = { Text("Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(errorMessage) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updatedProfile = UserProfile(name, email, phone)
                    // Add validation logic
                    onProfileUpdated(updatedProfile)
                }
            ) {
                Text("Update Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
