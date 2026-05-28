fun main() {
    var count = 0
    while (true) {
        val input = readln().toInt() // Read a line from the input and convert it to an integer
        if (input == 0) {
            break // If the input is 0, exit the loop
        }
        count++ // Otherwise, increment the counter
    }
    println(count) // Print the length of the sequence
}