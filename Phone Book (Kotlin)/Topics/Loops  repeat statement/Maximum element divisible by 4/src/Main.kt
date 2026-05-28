fun main() {
    // put your code here
    val inputLinesCount = readln()
    var maxNumber = 0
    repeat(inputLinesCount.toInt()) {
        val value = readln().toInt()
        if (value % 4 == 0 && value > maxNumber) {
            maxNumber = value
        }
    }

    println(maxNumber)
}