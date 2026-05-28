fun main() {
    val input = readln().first()
    for (c in 'a'..'z') {
        if (input != c) {
            print(c)
        } else {
            break
        }
    }
}