data class Spell(val name: String, val power: Int)

fun main() {
    val input = readln().split(" ")
    val spells = input.map { Spell(it.split("-")[0], it.split("-")[1].toInt()) }

    // write your code here
    val max = spells.maxBy { it.power }
    val min = spells.minBy { it.power }

    println("Most powerful: $max-Least powerful: $min")
}