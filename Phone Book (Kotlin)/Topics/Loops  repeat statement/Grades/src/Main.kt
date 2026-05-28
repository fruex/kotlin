fun main() {
    var gradeA = 0
    var gradeB = 0
    var gradeC = 0
    var gradeD = 0
    val grades = readln().toInt()
    repeat(grades)
    {
        val grade = readln().toInt()
        when(grade){
            2->gradeD++
            3->gradeC++
            4->gradeB++
            5->gradeA++
        }
    }
    println("$gradeD $gradeC $gradeB $gradeA")
}
