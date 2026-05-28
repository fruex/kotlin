fun main() {
    val input = readln().toInt()
//    if (input > 0 && input < 10)
    if (input in 1..9)
        println("true")
    else
        println("false")
}