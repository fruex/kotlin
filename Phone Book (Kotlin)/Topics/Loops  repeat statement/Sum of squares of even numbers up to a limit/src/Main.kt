import java.util.Scanner

fun main(args: Array<String>) {
    // Create a Scanner object for taking input
    val reader = Scanner(System.`in`)

    // Read an integer input
    val limit = reader.nextInt()
    var sumOfSquares = 0

    if (limit < 0) {
        println("Invalid Input")
    } else {
        for (i in 2..limit step 2) { // Start from 2, increment by 2 for even numbers
            sumOfSquares += i * i
        }
        println(sumOfSquares)
    }
}
