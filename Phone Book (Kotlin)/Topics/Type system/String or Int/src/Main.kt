fun isNumber(input: String) : Any
{
    val toIntOrNull = input.toIntOrNull()
    if (toIntOrNull == null) {
        return input
    } else {
        return toIntOrNull
    }
}// write this function