data class Employee(val name: String, val age: Int, val salary: Int) : Comparable<Employee> {
    // write your code here
    override fun compareTo(other: Employee): Int {
        return this.salary.compareTo(other.salary)
    }
}