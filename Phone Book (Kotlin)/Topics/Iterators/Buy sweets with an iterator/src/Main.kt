fun countSum(sweets: Map<String, Int>): Int {
    var sum = 0
    val iterator = sweets.iterator()
    while (iterator.hasNext()) {
        val entry = iterator.next()
        sum += entry.value
    }
    return sum
}

fun main() {
    var cart = mutableMapOf<String, Int>()
    val n = readln().toInt()
    for (i in 1..n) {
        val line = readln().split(" ")
        val name = line[0]
        val price = line[1].toInt()
        cart[name] = price
    }
    println(countSum(cart)) // do not change this line
}