//fun main() {
//    val ticket = readln()
//    val leftPart = ticket.substring(0,3)
//    val rightPart = ticket.substring(3,6)
//    var sum1 = 0
//    var sum2 = 0
//    for (char in leftPart) {
//        sum1 += char.digitToInt()
//    }
//    for (char in rightPart) {
//        sum2 += char.digitToInt()
//    }
//    if (sum1 == sum2) {
//        println("Lucky")
//    } else {
//        println("Regular")
//    }
//}

fun main() {
    readln().toList().map { it.digitToInt() }.let {
        println((if (it.subList(0, 3).sum() == it.subList(3, 6).sum()) "Lucky" else "Regular"))
    }
}