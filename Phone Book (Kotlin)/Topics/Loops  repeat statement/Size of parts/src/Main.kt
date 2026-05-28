fun main() {
    val repeat = readln().toInt()
    var larger = 0
    var smaller = 0
    var perfect = 0
    repeat(repeat) {
        val toInt = readln().toInt()
        when (toInt) {
            -1 -> smaller++
            0 -> perfect++
            1 -> larger++
        }
    }
    print("$perfect $larger $smaller")
}
