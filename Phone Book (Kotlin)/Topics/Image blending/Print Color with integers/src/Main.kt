fun printColorInt() = readln().split(' ').map { it.toFloat() }.let {
    try {
        Color(it[0], it[1], it[2]).apply { print("${this.red} ${this.green} ${this.blue}") }
    } catch (_: Exception) {
        print("Invalid input")
    }
}