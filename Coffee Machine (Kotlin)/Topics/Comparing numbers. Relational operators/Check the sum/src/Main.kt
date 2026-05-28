fun main() {
    val param1 = readln().toInt()
    val param2 = readln().toInt()
    val param3 = readln().toInt()

    val cond1 = param1 + param2 == 20
    val cond2 = param1 + param3 == 20
    val cond3 = param2 + param3 == 20

    println(cond1 || cond2 || cond3)

}