package com.example.bankproject.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.bankproject.model.*
import com.example.bankproject.CardDetails

class BankingViewModel : ViewModel() {
    var account by mutableStateOf<BankAccount?>(null)
        private set

    var transactions by mutableStateOf<List<Transaction>>(emptyList())
        private set

    var cards by mutableStateOf<List<BankCard>>(emptyList())
        private set

    var userProfile by mutableStateOf(UserProfile())
        private set

    var isAccountCreated by mutableStateOf(false)
        private set

    fun createAccount(type: AccountType, profile: UserProfile) {
        val initialBalance = (0..1000).random()
        account = BankAccount(
            type = type,
            balance = initialBalance,
            accountHolderName = profile.name
        )
        userProfile = profile
        isAccountCreated = true

        // Create default cards with user's name
        val debitCard = BankCard(type = CardType.DEBIT, holderName = profile.name)
        val creditCard = if (type != AccountType.DEBIT) BankCard(type = CardType.CREDIT, holderName = profile.name) else null
        cards = listOfNotNull(debitCard, creditCard)

        addTransaction(TransactionType.ACCOUNT_CREATED, 0, initialBalance, "Account opened")
    }

    fun withdraw(amount: Int, description: String = "Cash withdrawal"): Boolean {
        val currentAccount = account ?: return false

        return when (currentAccount.type) {
            AccountType.DEBIT -> debitWithdraw(amount, description)
            AccountType.CREDIT, AccountType.CHECKING -> {
                if (amount > 0) {
                    val newBalance = currentAccount.balance - amount
                    account = currentAccount.copy(balance = newBalance)
                    addTransaction(TransactionType.WITHDRAW, amount, newBalance, description)
                    true
                } else false
            }
        }
    }

    private fun debitWithdraw(amount: Int, description: String): Boolean {
        val currentAccount = account ?: return false

        return when {
            currentAccount.balance == 0 -> false
            currentAccount.balance < amount -> false
            amount > 0 -> {
                val newBalance = currentAccount.balance - amount
                account = currentAccount.copy(balance = newBalance)
                addTransaction(TransactionType.WITHDRAW, amount, newBalance, description)
                true
            }
            else -> false
        }
    }

    fun deposit(amount: Int, description: String = "Cash deposit"): Boolean {
        val currentAccount = account ?: return false

        return when (currentAccount.type) {
            AccountType.CREDIT -> creditDeposit(amount, description)
            AccountType.DEBIT, AccountType.CHECKING -> {
                if (amount > 0) {
                    val newBalance = currentAccount.balance + amount
                    account = currentAccount.copy(balance = newBalance)
                    addTransaction(TransactionType.DEPOSIT, amount, newBalance, description)
                    true
                } else false
            }
        }
    }

    private fun creditDeposit(amount: Int, description: String): Boolean {
        val currentAccount = account ?: return false

        return when {
            currentAccount.balance == 0 -> false
            currentAccount.balance + amount > 0 -> false
            amount == -currentAccount.balance -> {
                account = currentAccount.copy(balance = 0)
                addTransaction(TransactionType.PAYMENT, amount, 0, description)
                true
            }
            amount > 0 -> {
                val newBalance = currentAccount.balance + amount
                account = currentAccount.copy(balance = newBalance)
                addTransaction(TransactionType.PAYMENT, amount, newBalance, description)
                true
            }
            else -> false
        }
    }

    fun transfer(amount: Int, toAccount: String): Boolean {
        val currentAccount = account ?: return false
        if (amount <= 0 || currentAccount.balance < amount) return false

        val newBalance = currentAccount.balance - amount
        account = currentAccount.copy(balance = newBalance)
        addTransaction(TransactionType.TRANSFER, amount, newBalance, "Transfer to $toAccount")
        return true
    }

    fun payBill(amount: Int, billType: String): Boolean {
        val currentAccount = account ?: return false
        if (amount <= 0 || currentAccount.balance < amount) return false

        val newBalance = currentAccount.balance - amount
        account = currentAccount.copy(balance = newBalance)
        addTransaction(TransactionType.PAYMENT, amount, newBalance, "$billType payment")
        return true
    }

    private fun addTransaction(type: TransactionType, amount: Int, balanceAfter: Int, description: String) {
        val transaction = Transaction(
            type = type,
            amount = amount,
            balanceAfter = balanceAfter,
            description = description,
            category = getCategoryFromType(type)
        )
        transactions = transactions + transaction
    }

    private fun getCategoryFromType(type: TransactionType): String {
        return when (type) {
            TransactionType.DEPOSIT -> "Income"
            TransactionType.WITHDRAW -> "Cash"
            TransactionType.TRANSFER -> "Transfer"
            TransactionType.PAYMENT -> "Bills"
            TransactionType.ACCOUNT_CREATED -> "Account"
        }
    }

    fun toggleCardStatus(cardId: String) {
        cards = cards.map { card ->
            if (card.id == cardId) {
                card.copy(isActive = !card.isActive)
            } else card
        }
    }

    fun updateProfile(newProfile: UserProfile) {
        userProfile = newProfile
    }

    fun addCard(cardDetails: CardDetails) {
        val newCard = BankCard(
            type = CardType.CREDIT, // Default to credit card, could be made configurable
            cardNumber = cardDetails.cardNumber,
            holderName = cardDetails.holderName,
            expiryDate = cardDetails.expiryDate,
            cvv = cardDetails.cvv,
            isActive = true,
            cardLimit = if (CardType.CREDIT == CardType.CREDIT) 50000 else 0
        )
        cards = cards + newCard
    }

    fun getBalance(): Int = account?.balance ?: 0
    fun getAccountType(): AccountType? = account?.type
    fun getTransactionHistory(): List<Transaction> = transactions

    fun resetAccount() {
        account = null
        transactions = emptyList()
        cards = emptyList()
        isAccountCreated = false
        userProfile = UserProfile()
    }

    // Card Settings Functions
    fun updateCardLimit(cardId: String, newLimit: Int): Boolean {
        if (newLimit <= 0) return false

        cards = cards.map { card ->
            if (card.id == cardId && card.type == CardType.CREDIT) {
                card.copy(cardLimit = newLimit)
            } else card
        }
        return true
    }

    fun changeCardPIN(cardId: String, newPIN: String): Boolean {
        if (newPIN.length != 4 || !newPIN.all { it.isDigit() }) return false

        // In a real app, this would securely store the PIN
        // For demo purposes, we'll just return success
        return true
    }

    fun reportCardIssue(cardId: String, issueDescription: String): Boolean {
        if (issueDescription.isBlank()) return false

        // In a real app, this would send the report to customer service
        // For demo purposes, we'll create a transaction record
        addTransaction(
            TransactionType.PAYMENT,
            0,
            getBalance(),
            "Card issue reported: $issueDescription"
        )
        return true
    }

    fun downloadStatement(cardId: String): Boolean {
        // In a real app, this would generate and download a PDF statement
        // For demo purposes, we'll create a transaction record
        addTransaction(
            TransactionType.PAYMENT,
            0,
            getBalance(),
            "Statement downloaded for card ending ${getCardById(cardId)?.cardNumber?.takeLast(4) ?: "****"}"
        )
        return true
    }

    private fun getCardById(cardId: String): BankCard? {
        return cards.find { it.id == cardId }
    }
}
