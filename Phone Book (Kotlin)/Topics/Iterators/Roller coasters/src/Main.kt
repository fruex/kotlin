fun checkHeight(iterator: Iterator<Int>) {
    // write your code here
    iterator.forEach {
        if (it !in 145..210) {
            println("Sorry, not today")
        } else {
            println("You can go!")
        }
    }
}

fun main() {
    val list = readln().split(" ").map(Integer::parseInt).toList()
    checkHeight(list.iterator())
}