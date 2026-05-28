fun printColorFloat() {
    val input = readLine()!!.split(" ")
    val red = input[0].toInt()
    val green = input[1].toInt()
    val blue = input[2].toInt()

    if (red < 0 || red > 255 || green < 0 || green > 255 || blue < 0 || blue > 255) {
        println("Invalid input")
    } else {
        val color = Color(red, green, blue)
        println("${color.redFloat} ${color.greenFloat} ${color.blueFloat}")
    }
}

data class Color(val red: Int, val green: Int, val blue: Int) {
    val redFloat: Float = red / 255.0f
    val greenFloat: Float = green / 255.0f
    val blueFloat: Float = blue / 255.0f
}