/* Do not change code below */
fun main() {
    val list = readln().split(" ")
    // write your code here
    val groupedSpells = list.groupBy { it.first() }
    val res = groupedSpells.mapValues { (_, spellList) ->
        spellList.sumOf { it.length }
    }

    println(res)
}