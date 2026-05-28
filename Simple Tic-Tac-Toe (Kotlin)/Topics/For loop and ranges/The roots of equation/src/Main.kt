package tictactoe

fun main() {
//    val input = "O_OXXO_XX"
    val input = readln()

    println("---------")
    print("| ")
    print("${input[0]} ${input[1]} ${input[2]}")
    println(" |")
    print("| ")
    print("${input[3]} ${input[4]} ${input[5]}")
    println(" |")
    print("| ")
    print("${input[6]} ${input[7]} ${input[8]}")
    println(" |")
    println("---------")
}