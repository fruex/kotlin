fun main() {
    val color = readln()
    Rainbow.entries.find { it.name.equals(color, true) }?.let { println(it.color) }
}

enum class Rainbow(val color: Int) {
    RED(1),
    ORANGE(2),
    YELLOW(3),
    GREEN(4),
    BLUE(5),
    INDIGO(6),
    VIOLET(7)
}