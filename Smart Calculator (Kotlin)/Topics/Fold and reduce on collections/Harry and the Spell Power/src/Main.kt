data class Spell(val name: String, val power: Int)

fun main() {
    val input = readln().split(" ")
    val spells = input.map { Spell(it.split("-")[0], it.split("-")[1].toInt()) }

    // write your code here
    val res = spells.fold(0) { acc, spell -> acc + if (spell.power >= 40) spell.power else 0 }

    println(res)
}