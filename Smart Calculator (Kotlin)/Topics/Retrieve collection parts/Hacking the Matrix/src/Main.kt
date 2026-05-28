fun main() {
    val list = readln().split(" ").map { it.toInt() }.toMutableList()

    // write your code here
    while(list.isNotEmpty() && list.last() %2==0) {
        list.removeLast()
    }
    val res = list

    println(res)
}