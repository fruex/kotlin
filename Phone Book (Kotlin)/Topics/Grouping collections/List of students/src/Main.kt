fun main() {
    val list = readln().split(" ")
    // write your code here
    val res = list.groupBy { it.first() }
        .mapValues { (_, studentList) ->
            studentList.maxByOrNull { it.length } ?: ""
        }

    println(res)
}