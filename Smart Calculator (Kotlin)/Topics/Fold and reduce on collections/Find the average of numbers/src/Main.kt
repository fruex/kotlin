fun main() {
    val list = readln().split(" ").map { it.toDouble() }
    // write your code here
//    val res = list.average()
    val res = list.reduce { acc, i -> acc + i } / list.size


    println(res)
}