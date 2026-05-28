fun solution(names: List<String>): Int {
    for (i in 1 until names.size step 2) {
        if (names[i].startsWith("T")) {
            return i
        }
    }
    return -1  // This should never happen as per the problem statement
}
