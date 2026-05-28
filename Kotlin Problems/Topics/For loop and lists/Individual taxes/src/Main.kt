fun main() {
    val companies = readln().toInt()
    val mutableListOfIncome = mutableListOf<Int>()
    val mutableListOfTax = mutableListOf<Int>()
    val tax = mutableListOf<Int>()
    repeat(companies) {
        mutableListOfIncome.add(readln().toInt())
    }
    repeat(companies) {
        mutableListOfTax.add(readln().toInt())
    }
    for (index in mutableListOfIncome.indices) {
        tax.add(mutableListOfIncome[index] * mutableListOfTax[index])
    }
    for (index in mutableListOfTax.indices) {
        if (tax[index] == tax.max()) {
            println(index + 1)
            break
        }
    }
}