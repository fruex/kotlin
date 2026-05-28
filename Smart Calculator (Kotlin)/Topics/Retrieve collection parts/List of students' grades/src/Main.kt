fun main() {
    val list = readln().split(" ").map { it.toDouble() }
    // write your code here
    val result = mutableListOf<List<Double>>()
    for (i in 0 until list.size step 2) {
        if (i + 1 < list.size) {
            result.add(listOf(list[i], list[i + 1]))
        } else {
            result.add(listOf(list[i]))
        }
    }
    println(result)
}