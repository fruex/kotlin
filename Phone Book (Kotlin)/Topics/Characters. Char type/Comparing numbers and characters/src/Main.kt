fun main() {
    // write your code here
    // Read inputs
    val number = readln().toInt()
    val character = readln().first()

    // Check if the number corresponds to the Unicode value of the character
    if (number == character.code) {
        println("true")
    } else {
        println("false")
    }
}