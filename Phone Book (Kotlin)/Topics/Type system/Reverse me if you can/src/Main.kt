fun reverse(input: Int?): Int {
    if (input == null) {
        return -1
    } else {
        return input.toString().reversed().toInt()
    }
}