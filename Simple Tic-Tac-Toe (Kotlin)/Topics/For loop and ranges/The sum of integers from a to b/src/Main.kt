fun main() {
    var sum = 0
    val toInt1 = readln().toInt()
    val toInt2 = readln().toInt()
    for (i in toInt1..toInt2) {
        sum +=i
    }
    println(sum)
}