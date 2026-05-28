package minesweeper

import kotlin.random.Random

fun main() {
    val battleField = BattleField()
    val inputMines = battleField.initialize()
    battleField.generateMines(inputMines)
    battleField.print()
}

class BattleField {
    companion object {
        const val SIZE = 9
        const val MINE_ICON = 'X'
        const val EMPTY_ICON = '.'
    }

    private val field = MutableList(SIZE) {
        MutableList(SIZE) { EMPTY_ICON }
    }

    fun generateMines(inputMines: Int) {
        var minesLeft = inputMines
        while (minesLeft >= 1) {
            val defaultGenerator = Random.Default
            val row = defaultGenerator.nextInt(0, 9)
            val col = defaultGenerator.nextInt(0, 9)
            if (field[row][col] == EMPTY_ICON) {
                field[row][col] = MINE_ICON
                minesLeft--
            }
        }
    }

    fun print() {
//        for (i in field.indices) {
//            for (j in field[i].indices) {
//                print(field[i][j])
//            }
//            println("")
//        }
        for (row in field) {
            println(row.joinToString(""))
        }
    }

    fun initialize(): Int {
        println("How many mines do you want on the field?")
        return readln().toInt()
    }
}
