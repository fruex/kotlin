fun main() {
    var list = readln().split(" ")
    // write your code
    val wordCounts = mutableMapOf<String, Int>()
    for (word in list) {
        wordCounts[word] = wordCounts.getOrDefault(word, 0) + 1
    }
    for (word in wordCounts) {
        println("${word.key} ${word.value}")
    }
}