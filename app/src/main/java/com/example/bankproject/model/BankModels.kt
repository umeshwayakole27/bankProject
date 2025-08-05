package com.example.bankproject.model

enum class AccountType {
    DEBIT, CREDIT, CHECKING
}

enum class TransactionType {
    DEPOSIT, WITHDRAW, TRANSFER, PAYMENT, ACCOUNT_CREATED
}

enum class CardType {
    DEBIT, CREDIT
}

data class BankAccount(
    val type: AccountType,
    val balance: Int,
    val accountNumber: String = generateAccountNumber(),
    val accountHolderName: String = "John Doe"
)

data class Transaction(
    val id: String = generateTransactionId(),
    val type: TransactionType,
    val amount: Int,
    val balanceAfter: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val description: String = "",
    val category: String = "General"
)

data class BankCard(
    val id: String = generateCardId(),
    val type: CardType,
    val cardNumber: String = generateCardNumber(),
    val holderName: String = "John Doe",
    val expiryDate: String = "12/28",
    val cvv: String = "123",
    val isActive: Boolean = true,
    val cardLimit: Int = if (type == CardType.CREDIT) 50000 else 0
)

data class UserProfile(
    val name: String = "John Doe",
    val email: String = "john.doe@example.com",
    val phone: String = "+1 234 567 8900",
    val address: String = "123 Main St, City, State 12345",
    val profileImage: String? = null
)

// Utility functions
private fun generateAccountNumber(): String = "ACC${(100000000..999999999).random()}"
private fun generateTransactionId(): String = "TXN${System.currentTimeMillis()}"
private fun generateCardId(): String = "CARD${(10000..99999).random()}"
private fun generateCardNumber(): String {
    val parts = List(4) { (1000..9999).random() }
    return parts.joinToString(" ")
}
