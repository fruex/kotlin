fun main() {
    var toInt = readln().toInt()
    print("$toInt")
    while (toInt != 1) {
        if (toInt % 2 == 0) {
            toInt /= 2
        } else {
            toInt = toInt * 3 + 1
        }
        print(" $toInt")
    }
}
