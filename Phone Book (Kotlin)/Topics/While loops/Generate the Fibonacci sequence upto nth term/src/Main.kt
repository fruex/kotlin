// import required libraries
import java.util.*

// main function
fun main(args: Array<String>) {
    val scanner = Scanner(System.`in`)

    // take input
    val n = scanner.nextInt()

    //  initialize the first two integers of the Fibonacci series to 0 and 1 respectively
    var t1 = 0
    var t2 = 1
    val sequence = mutableListOf(0, 1)

    // Write your "while" loop code here to complete the series
    while (sequence.size<n) {
        val next = sequence[sequence.size - 1] + sequence[sequence.size - 2]
        sequence.add(next)
    }

    // print the series
    println(sequence.joinToString(separator = ", "))
}
