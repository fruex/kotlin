fun main() {
    val theDate = readln()
    val split = theDate.split('-')
    println("${split[1]}/${split[2]}/${split[0]}")
}