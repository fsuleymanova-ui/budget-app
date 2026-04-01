import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

interface Categorizable {
    fun getCategory(): String
    fun setCategory(category: String)
}

abstract class Transaction(
    private var amount: Double,
    private var date: LocalDate,
    private var description: String,
    private var category: String
) : Categorizable {

    override fun getCategory(): String = category
    override fun setCategory(category: String) { this.category = category }

    fun getAmount(): Double = amount
    fun setAmount(amount: Double) { this.amount = amount }

    fun getDate(): LocalDate = date
    fun setDate(date: LocalDate) { this.date = date }

    fun getDescription(): String = description
    fun setDescription(description: String) { this.description = description }

    abstract fun display()
}

class Expense(
    amount: Double,
    date: LocalDate,
    description: String,
    category: String,
    private var methodOfPayment: String,
    private var location: String
) : Transaction(amount, date, description, category) {

    fun getMethodOfPayment(): String = methodOfPayment
    fun setMethodOfPayment(method: String) { methodOfPayment = method }

    fun getLocation(): String = location
    fun setLocation(location: String) { this.location = location }

    override fun display() {
        println("Expense: ${getAmount()} AZN, ${getDescription()}, ${getDate()}, ${getCategory()}, $methodOfPayment, $location")
    }
}

class Income(
    amount: Double,
    date: LocalDate,
    description: String,
    category: String,
    private var sourceOfIncome: String
) : Transaction(amount, date, description, category) {

    fun getSourceOfIncome(): String = sourceOfIncome
    fun setSourceOfIncome(source: String) { sourceOfIncome = source }

    override fun display() {
        println("Income: ${getAmount()} AZN, ${getDescription()}, ${getDate()}, ${getCategory()}, $sourceOfIncome")
    }
}

class Budget {
    private val incomeList = mutableListOf<Income>()
    private val expenseList = mutableListOf<Expense>()

    fun addIncome(income: Income) { incomeList.add(income) }
    fun addExpense(expense: Expense) { expenseList.add(expense) }

    fun removeIncome(amount: Double, date: LocalDate, description: String) {
        val toRemove = incomeList.find {
            it.getAmount() == amount && it.getDate() == date && it.getDescription() == description
        }
        if (toRemove != null) {
            incomeList.remove(toRemove)
            println("Income removed!")
        } else println("Income not found!")
    }

    fun removeExpense(amount: Double, date: LocalDate, description: String) {
        val toRemove = expenseList.find {
            it.getAmount() == amount && it.getDate() == date && it.getDescription() == description
        }
        if (toRemove != null) {
            expenseList.remove(toRemove)
            println("Expense removed!")
        } else println("Expense not found!")
    }

    fun viewAllTransactions() {
        println("---- Income ----")
        incomeList.forEach { it.display() }

        println("---- Expense ----")
        expenseList.forEach { it.display() }
    }

    fun showSummary() {
        val totalIncome = incomeList.sumOf { it.getAmount() }
        val totalExpense = expenseList.sumOf { it.getAmount() }
        println("Total Income: $totalIncome AZN")
        println("Total Expense: $totalExpense AZN")
        println("Balance: ${totalIncome - totalExpense} AZN")
    }
}

fun main() {
    val budget = Budget()
    val scanner = java.util.Scanner(System.`in`)
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    while (true) {
        println("\n=== Budget App ===")
        println("1. Add Income")
        println("2. Add Expense")
        println("3. Remove Income")
        println("4. Remove Expense")
        println("5. View All Transactions")
        println("6. Show Summary")
        println("7. Exit")
        print("Choose an option: ")
        val choice = scanner.nextLine()

        when (choice) {
            "1" -> {
                print("Enter amount: ")
                val amount = scanner.nextLine().toDouble()
                val date = readDate(scanner, formatter)
                print("Enter description: ")
                val description = scanner.nextLine()
                print("Enter category: ")
                val category = scanner.nextLine()
                print("Enter source of income: ")
                val source = scanner.nextLine()
                budget.addIncome(Income(amount, date, description, category, source))
                println("Income added successfully!")
            }

            "2" -> {
                print("Enter amount: ")
                val amount = scanner.nextLine().toDouble()
                val date = readDate(scanner, formatter)
                print("Enter description: ")
                val description = scanner.nextLine()
                print("Enter category: ")
                val category = scanner.nextLine()
                print("Enter method of payment: ")
                val method = scanner.nextLine()
                print("Enter location: ")
                val location = scanner.nextLine()
                budget.addExpense(Expense(amount, date, description, category, method, location))
                println("Expense added successfully!")
            }

            "3" -> {
                print("Enter amount of income to remove: ")
                val amount = scanner.nextLine().toDouble()
                val date = readDate(scanner, formatter)
                print("Enter description of income to remove: ")
                val desc = scanner.nextLine()
                budget.removeIncome(amount, date, desc)
            }

            "4" -> {
                print("Enter amount of expense to remove: ")
                val amount = scanner.nextLine().toDouble()
                val date = readDate(scanner, formatter)
                print("Enter description of expense to remove: ")
                val desc = scanner.nextLine()
                budget.removeExpense(amount, date, desc)
            }

            "5" -> budget.viewAllTransactions()
            "6" -> budget.showSummary()
            "7" -> {
                println("Exiting... Bye!")
                break
            }

            else -> println("Invalid option! Try again.")
        }
    }
}

// Helper function to safely read LocalDate
fun readDate(scanner: java.util.Scanner, formatter: DateTimeFormatter): LocalDate {
    while (true) {
        print("Enter date (yyyy-MM-dd): ")
        val input = scanner.nextLine()
        try {
            return LocalDate.parse(input, formatter)
        } catch (e: DateTimeParseException) {
            println("Invalid date format! Please enter as yyyy-MM-dd.")
        }
    }
}