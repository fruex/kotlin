/* Do not change code below */
fun main() {
    val list = readln().split(" ")
    // write your code here
    val res = list.runningFold(0) { acc, i -> acc + i.length }


    println(res)
}