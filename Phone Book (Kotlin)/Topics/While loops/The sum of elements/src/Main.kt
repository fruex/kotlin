fun main() {
    var sum = 0
    while (true) {
        val toInt = readln().toInt()
        if (toInt == 0)
            break
        
        sum += toInt
    }
    println(sum)
}
