fun main() {
    val input = readln()
    val split = input.split(' ')
    if (split[1].toInt()>=split[0].length || split[1].toInt() < 0) {
        println(split[0])
    } else {
        val sub1 = split[0].substring(0, split[1].toInt())
        val sub2 = split[0].substring(split[1].toInt())
        println(sub2 + sub1)
    }
}

//fun main() {
//    val input = readln().split(" ")
//    val s = input[0]
//    val n = input[1].toInt()
//
//    if (n >= s.length || n < 0) {
//        println(s)
//    } else {
//        val movedPart = s.substring(0, n)
//        val remainingPart = s.substring(n)
//        println(remainingPart + movedPart)
//    }
//}