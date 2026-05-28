fun main() {
    val toInt = readln().toInt()
    var sum = 0
    repeat(toInt) {
        sum += readln().toInt();
    }
    println(sum)
}