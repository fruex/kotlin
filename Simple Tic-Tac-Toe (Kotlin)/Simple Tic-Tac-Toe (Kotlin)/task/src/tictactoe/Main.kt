package tictactoe

import kotlin.math.abs

fun main() {
    val grid = MutableList(3) { MutableList(3) { ' ' } }
    var player = 'X'
    printGrid(grid)

    while (true) {
        val cord = askForInput(grid)
        player = updateGrid(grid, cord, player)
        printGrid(grid)
        val status = analyzeGameStat(grid)
        if (status != "Game not finished") {
            println(status)
            break
        }
    }
}

fun updateGrid(grid: MutableList<MutableList<Char>>, cord: Pair<Int, Int>, player: Char): Char {
    grid[cord.first-1][cord.second-1] = player
    return if (player == 'X') {
        'O'
    } else {
        'X'
    }
}

fun askForInput(grid: MutableList<MutableList<Char>>) : Pair<Int, Int> {
    while(true) {
        val coords = readln().split(" ")
        if (coords.size != 2) {
            println("You should enter numbers!")
            continue
        }

        try {
            val row = coords[0].toInt()
            val col = coords[1].toInt()
            if (row !in 1..3 || col !in 1..3) {
                println("Coordinates should be from 1 to 3!")
                continue
            }

            if (grid[row-1][col-1] != ' ') {
                println("This cell is occupied! Choose another one!")
                continue
            }

            return Pair(row, col)
        } catch (e: NumberFormatException) {
            println("You should enter numbers!")
        }
    }
}

fun analyzeGameStat(grid: MutableList<MutableList<Char>>): String {
    val xWins = checkWinner(grid, 'X')
    val oWins = checkWinner(grid, 'O')
    val xCount = grid.sumOf { row -> row.count { it == 'X' } }
    val oCount = grid.sumOf { row -> row.count { it == 'O' } }
    val emptyCells = grid.sumOf { row -> row.count { it == '_' || it == ' ' } }

    return when {
        abs(xCount - oCount) >= 2 || (xWins && oWins) -> "Impossible"
        xWins -> "X wins"
        oWins -> "O wins"
        emptyCells > 0 -> "Game not finished"
        else -> "Draw"
    }
}

fun checkWinner(grid: MutableList<MutableList<Char>>, player: Char): Boolean {
    // Check rows
    for (i in 0..2) {
        if (grid[i][0] == player && grid[i][1] == player && grid[i][2] == player) {
            return true
        }
    }

    // Check columns
    for (j in 0..2) {
        if (grid[0][j] == player && grid[1][j] == player && grid[2][j] == player) {
            return true
        }
    }

    // Check diagonals
    if (grid[0][0] == player && grid[1][1] == player && grid[2][2] == player) {
        return true
    }
    if (grid[0][2] == player && grid[1][1] == player && grid[2][0] == player) {
        return true
    }

    return false
}

fun printGrid(grid: MutableList<MutableList<Char>>) {
    println("---------")
    for (row in grid) {
        print("| ")
        for (cell in row) {
            print("$cell ")
        }
        println("|")
    }
    println("---------")
}