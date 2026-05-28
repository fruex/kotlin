data class Spell(val name: String, val power: Int){
//    override fun toString(): String {
//        return "Spell(name=$name, power=$power)"
//    }
}

fun main() {
    val input = readln().split(" ")
    val spells = input.map { Spell(it.split("-")[0], it.split("-")[1].toInt()) }

    // write your code here
    println(spells.filter { it.power > 50 })
    println(spells.takeWhile { it.power > 50 })
}