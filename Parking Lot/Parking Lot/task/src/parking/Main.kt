package parking

const val PARKING_SIZE = 20

fun main() {
    val parkingLot = ParkingLot(PARKING_SIZE)
    while (true) {
        val input = readlnOrNull()?.split(" ") ?: continue // Use continue to go to the next iteration
//        val input = readln().split(" ")
        if (input.isEmpty() || input[0].uppercase() == "EXIT") {
            break // Exit the loop if input is empty or "exit"
        }
        val command = Command.parse(input[0])

        when (command) {
            Command.PARK -> {
                parkingLot.parkCar(input[2])
            }

            Command.LEAVE -> {
                parkingLot.leaveCar(input[1].toInt())
            }

            Command.EXIT -> break
            Command.UNKNOWN -> println("Unknown command.")
        }
    }
}

class ParkingLot(size: Int) {
    private val spots: MutableList<ParkingSpot?> = MutableList(size) { null }

    fun parkCar(color: String) {
        val emptySpotIndex = spots.indexOfFirst { it == null }
        if (emptySpotIndex == -1) {
            println("Sorry, the parking lot is full.")
            return
        }

        spots[emptySpotIndex] = ParkingSpot(color)
        println("$color car parked in spot ${emptySpotIndex + 1}.")
    }

    fun leaveCar(spotNumber: Int) {
        if (spotNumber !in 1..spots.size) {
            println("Invalid spot number.")
            return
        }
        if (spots[spotNumber - 1] == null) {
            println("There is no car in spot $spotNumber.")

        } else {
            spots[spotNumber - 1] = null
            println("Spot $spotNumber is free.")
        }
    }
}

enum class Command {
    PARK,
    LEAVE,
    EXIT,
    UNKNOWN; // Special value for unknown commands

    companion object {
        fun parse(input: String): Command {
            return try {
                valueOf(input.uppercase())
            } catch (e: IllegalArgumentException) {
                UNKNOWN
            }
        }
    }
}

class ParkingSpot(val color: String) {

}