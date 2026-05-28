fun processIterator(list: List<String>): List<String> {
    val mutableListOf = list.toMutableList()
    val iterator = mutableListOf.iterator()
    while (iterator.hasNext()){
        if (!iterator.next().startsWith("hyper")) {
            iterator.remove()
        }
    }

    return mutableListOf.reversed().toList()
}

fun main() {
    var list = processIterator(readln().split(" "))
    // output the list

    for (word in list){
        println(word)
    }
}