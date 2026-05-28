fun main() {
    val rows = listOf(1, 2, 3, 4, 5)
    val cols = listOf(1, 2, 3, 4, 5)

    val occupiedRows = mutableSetOf<Int>()
    val occupiedCols = mutableSetOf<Int>()

    repeat(3) {
        val (x, y) = readln().split(" ").map { it.toInt() }
        occupiedRows.add(x)
        occupiedCols.add(y)
    }

    val emptyRows = rows.filter { it !in occupiedRows }
    val emptyCols = rows.filter { it !in occupiedCols }

    println(emptyRows.joinToString(" "))
    println(emptyCols.joinToString(" "))
}