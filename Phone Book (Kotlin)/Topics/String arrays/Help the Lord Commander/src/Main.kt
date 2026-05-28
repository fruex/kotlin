fun main() {  
    val beyondTheWall = readLine()!!.split(',').map { it }.toTypedArray()
    val backFromTheWall = readLine()!!.split(',').map { it }.toTypedArray()    
    // do not touch the lines abovea
    // write your code here
    println(beyondTheWall.contentEquals(backFromTheWall))
}