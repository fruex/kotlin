fun solution(numbers: List<Int>) {
    val mutableListOf = mutableListOf<Int>()
    for (n in numbers) {
        if (n % 2 == 0) {
            mutableListOf.add(n)
        }
    }
    println(mutableListOf.joinToString(" "))
}
