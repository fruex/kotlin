fun main() {
     val list = readln().split(" ")
    // write your code here
//    val filteredCodes = list.filter { it.length >= 4 }
//    val res = filteredCodes.sumOf { it.length }
    val res = list.fold(0) { acc, i -> acc + if (i.length >= 4) i.length else 0 }

    println(res)
}