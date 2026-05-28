package first_project

fun main() {
//    println("Prices:")
//    println("Bubblegum: $2")
//    println("Toffee: $0.2")
//    println("Ice cream: $5")
//    println("Milk chocolate: $4")
//    println("Doughnut: $2.5")
//    println("Pancake: $3.2")

//    println("What's your name?")
//    val name = readln()
//    println("Hello $name!")

    println("Earned amount:")
    println("Bubblegum: $202")
    println("Toffee: $118")
    println("Ice cream: $2250")
    println("Milk chocolate: $1680")
    println("Doughnut: $1075")
    println("Pancake: $80")
    println("")
    val income = 202+118+2250+1680+1075+80
    println("Income: $income")

    println("Staff expenses:")
    val staffExpenses = readln().toInt()
    println("Other expenses:")
    val otherExpenses: Int = readln().toInt()
    println("Net income: ${income - staffExpenses - otherExpenses}")
}