fun setStringToGreen(str: String): String {
    val greenCode = "\u001B[32m"
    val resetCode = "\u001B[0m"
    return "$greenCode$str$resetCode"
}