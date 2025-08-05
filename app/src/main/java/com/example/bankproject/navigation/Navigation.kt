package com.example.bankproject.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home", "Home", Icons.Default.Home)
    object Cards : BottomNavItem("cards", "Cards", Icons.Default.CreditCard)
    object Transactions : BottomNavItem("transactions", "History", Icons.AutoMirrored.Filled.List)
    object Profile : BottomNavItem("profile", "Profile", Icons.Default.Person)
}

sealed class Screen(val route: String) {
    object AccountCreation : Screen("account_creation")
    object Home : Screen("home")
    object Cards : Screen("cards")
    object Transactions : Screen("transactions")
    object Profile : Screen("profile")
    object TransactionDetail : Screen("transaction_detail/{transactionId}") {
        fun createRoute(transactionId: String) = "transaction_detail/$transactionId"
    }
    object Transfer : Screen("transfer")
    object BillPayment : Screen("bill_payment")
    object Settings : Screen("settings")
}
