var accountType = ""
var userChoice = 0
var accountBalance =  (0..1000).random()
var money = (0..1000).random()
var isSystemOpen = true
var option = 0


fun withdraw(amount:Int): Int{
    accountBalance -= amount
    println("You successfully withdrew $amount rupees. The current balance is $accountBalance rupees.")
    return amount
}

fun debitWithdraw(amount:Int): Int {
    if(accountBalance == 0){
        println("Can't withdraw, no money on this account!")
        return accountBalance

    }else if(accountBalance < amount){
        println("Not enough money on this account! The checking balance is $accountBalance rupees")
        return 0
    }else{
        return withdraw(amount)
    }
}


fun deposit(amount:Int): Int {
    accountBalance += amount
    println("The money you have deposited is: $amount")
    println("The updated balance is $accountBalance")
    return amount
}


fun creditDeposit(amount:Int): Int {
    if(accountBalance == 0) {
        println("You don't need to deposit anything in order to pay off the account since it has already been paid off.")
        return accountBalance
    }else if(accountBalance +  amount >0){
        println("Deposit failed, you tried to pay off an amount greater than the credit balance. The Checking balance is $accountBalance rupees")
        return 0
    }else if(amount == -accountBalance){
        accountBalance = 0
        println("You have paid off this account!")
        return amount
    }
    else{
        return deposit(amount)
    }
}

fun transfer(mode: String){
    val transferAmount: Int
    when(mode){
        "withdraw" -> if (accountType == "debit"){
            println("Entering withdraw amount")
            money = readLine()!!.toInt()
            transferAmount = debitWithdraw(money)
        }else{
            println("Entering withdraw amount")
            money = readLine()!!.toInt()
            transferAmount = withdraw(money)
            println("The amount you withdrew is $transferAmount rupees")
        }
        "deposit" -> if (accountType == "credit") {
            println("Entering deposit amount")
            money = readLine()!!.toInt()
            transferAmount = creditDeposit(money)
        }else{
            println("Entering deposit amount")
            money = readLine()!!.toInt()
            transferAmount = deposit(money)
            println("The amount you deposited is $transferAmount rupees")
        }
        else -> return
    }
}


fun main(){
    println("Welcome to your banking system")
    println("What type of Account you would like to create?")
    println("""
        1. Debit account
        2. Credit account
        3. Checking account
    """.trimIndent())

    while(accountType == ""){
        println("Choose an option (1, 2 or 3)")
        userChoice = readLine() !!.toInt()
        println("The selected option is... $userChoice")
        accountType = when (userChoice) {
            1 -> "debit"
            2 -> "credit"
            3 -> "checking"
            else -> continue
        }
        println("You have created a $accountType account")
        println("You have $accountBalance balance")

        while(isSystemOpen){
            println("What would you like to do?")
            println("""
            1. Check bank account balance
            2. Withdraw money
            3. Deposit money
            4. Close the app
            """.trimIndent())

            println("Which option do you want to choose? (1, 2, 3 or 4")
            option = readLine()!!.toInt()
            println("The option you have selected is $option")
            when(option){
                1 -> println("your bank balance is $accountBalance")
                2 -> transfer("withdraw")
                3 -> transfer("deposit")
                4 -> {
                    isSystemOpen = false
                    println("The system is closed")
                }
                else -> continue
            }
        }
    }
}