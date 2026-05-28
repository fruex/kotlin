data class Student(val name: String, val grade: Int) : Comparable<Student> {
    override fun compareTo(other: Student): Int {
        // put your code here
        return grade.compareTo(other.grade)
    }
}