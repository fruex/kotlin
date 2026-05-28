fun main() {
    val input = readln()
    for (c in input) {
        if (c.isDigit()) {
            println(c)
            break
        }
    }
}