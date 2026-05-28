package cinema

fun main() {
    println("Enter the number of rows:")
    val rows = readln().toInt()
    println("Enter the number of seats in each row:")
    val seatsPerRow = readln().toInt()
    val cinema = CinemaBuilding(rows, seatsPerRow)

    var exit = false
    while (!exit) {
        println("")
        println("1. Show the seats")
        println("2. Buy a ticket")
        println("3. Statistics")
        println("0. Exit")

        when (readln().toInt()) {
            1 -> cinema.printMap()
            2 -> cinema.buyTicket()
            3 -> cinema.statistics()
            0 -> exit = true
            else -> println("Invalid option!")
        }
    }
}

class CinemaBuilding(rows: Int, seatsPerRow: Int) {
    private val grid = MutableList(rows) { MutableList(seatsPerRow) { 'S' } }
    var soldTicket = 0
    var currentIncome = 0

    fun printMap() {
        println("Cinema:")
//        println(" " + grid.indices.joinToString(" ") { "${it+1}" })
        print(" ")
        for (i in 1..grid[0].size) {
            print(" $i")
        }
        println()

        for (row in grid.indices) {
            print("${row + 1}")
            for (seat in grid[row].indices) {
                print(" ${grid[row][seat]}")
            }
            println()
        }
    }

    private fun bookSeat(row: Int, seat: Int): Boolean {
        if (grid[row - 1][seat - 1] == 'B')
            return false
        else {
            grid[row - 1][seat - 1] = 'B'
            return true
        }
    }

    private fun calculateTicketPrice(rowNumber: Int): Int {
        val totalSeats = grid.size * grid[0].size
        return if (totalSeats <= 60) {
            10
        } else {
            val frontHalfRows = grid.size / 2
            if (rowNumber <= frontHalfRows) {
                10
            } else {
                8
            }
        }
    }

    fun buyTicket() {
        while (true) {
            println("")
            println("Enter a row number:")
            val bookedRow = readln().toInt()
            println("Enter a seat number in that row:")
            val bookedSeat = readln().toInt()
            println()
            if (bookedRow > grid.size || bookedSeat > grid[0].size) {
                println("Wrong input!")
            } else {
                val bookSeat = bookSeat(bookedRow, bookedSeat)
                if (bookSeat) {
                    val calculateTicketPrice = calculateTicketPrice(bookedRow)
                    println("Ticket price: $$calculateTicketPrice")
                    soldTicket++
                    currentIncome += calculateTicketPrice
                    break
                } else {
                    println("That ticket has already been purchased!")
                }
            }
        }
    }

    fun statistics() {
        println("")
        println("Number of purchased tickets: $soldTicket")
        var percentage = 0.0
        if (soldTicket > 0) {
            percentage = (soldTicket.toDouble() / (grid.size * grid[0].size)) * 100
        }

        val formatPercentage = "%.2f".format(percentage)
        println("Percentage: $formatPercentage%") // 0.00
//        println("Percentage: 5.56%")
        println("Current income: $$currentIncome")
        println("Total income: $${calculateTotalIncome()}")
    }

    fun calculateTotalIncome(): Int {
        var totalIncome = 0
        for (row in grid.indices) {
            val calculateTicketPrice = calculateTicketPrice(row + 1)
            totalIncome += calculateTicketPrice * (grid[0].size)
        }

        return totalIncome
    }
}