fun main(args: Array<String>) {
    val users = mutableMapOf<Int, String>()
    while (true) {
        val input = readln()
        val parts = input.split(" ")
        val command = parts[0]
        if (command == "end") {
            break
        }
        val userId = parts[1].toInt()

        when (command) {
            "add" -> {
                val userName = parts[2]
                if (users.containsKey(userId)) {
                    println("ID exists")
                } else {
                    users[userId] = userName
                }
            }

            "remove" -> {
                if (users.containsKey(userId)) {
                    users.remove(userId)
                }
            }
        }
    }

    for (user in users) {
        println("${user.key} ${user.value}")
    }
}