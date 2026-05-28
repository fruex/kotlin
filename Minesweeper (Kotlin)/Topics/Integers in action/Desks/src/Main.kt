fun main() {
    val numberOfStudens1 = readln().toUInt()
    val numberOfStudens2 = readln().toUInt()
    val numberOfStudens3 = readln().toUInt()

    val uInt1 = numberOfStudens1 / 2u + numberOfStudens1 % 2u
    val uInt2 = numberOfStudens2 / 2u + numberOfStudens2 % 2u
    val uInt3 = numberOfStudens3 / 2u + numberOfStudens3 % 2u

    println(uInt1+uInt2+uInt3)
}