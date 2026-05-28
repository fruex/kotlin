fun main() {
    val n = readln().toInt()
    val numbers = mutableListOf<Int>()
    for (i in 0 until n) {
        numbers.add(readln().toInt())
    }
    val m = readln().toInt()
    if (m in numbers) {
        println("YES")
    } else {
        println("NO")
    }
}