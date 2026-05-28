package processor

import java.util.Scanner
import kotlin.math.pow
import kotlin.math.abs // For checking determinant close to zero

// Data class to hold matrix dimensions and data
data class MatrixData(val rows: Int, val cols: Int, val data: Array<DoubleArray>)

/**
 * Reads a matrix from the Scanner, prompting with the given message prefix.
 * Returns MatrixData object or null if input is invalid.
 */
fun readMatrix(scanner: Scanner, matrixName: String): MatrixData? {
    val sizePrompt = if (matrixName.isEmpty()) "Enter matrix size:" else "Enter size of $matrixName matrix:"
    print("$sizePrompt ")
    return try {
        val dimensions = scanner.nextLine().split(" ")
        if (dimensions.size != 2) return null
        val rows = dimensions[0].toIntOrNull() ?: return null
        val cols = dimensions[1].toIntOrNull() ?: return null
        if (rows <= 0 || cols <= 0) return null

        val dataPrompt = if (matrixName.isEmpty()) "Enter matrix:" else "Enter $matrixName matrix:"
        println(dataPrompt)
        val data = Array(rows) { DoubleArray(cols) }
        for (i in 0 until rows) {
            val rowValues = scanner.nextLine().split(" ")
            if (rowValues.size != cols) return null
            for (j in 0 until cols) {
                data[i][j] = rowValues[j].toDoubleOrNull() ?: return null
            }
        }
        MatrixData(rows, cols, data)
    } catch (e: Exception) {
        null
    }
}

/**
 * Adds two matrices. Returns null if not possible.
 */
fun addMatrices(matrixA: MatrixData, matrixB: MatrixData): MatrixData? {
    if (matrixA.rows != matrixB.rows || matrixA.cols != matrixB.cols) return null
    val rows = matrixA.rows; val cols = matrixA.cols
    val resultData = Array(rows) { DoubleArray(cols) }
    for (i in 0 until rows) for (j in 0 until cols) resultData[i][j] = matrixA.data[i][j] + matrixB.data[i][j]
    return MatrixData(rows, cols, resultData)
}

/**
 * Multiplies a matrix by a constant scalar.
 */
fun multiplyMatrixByConstant(matrix: MatrixData, constant: Double): MatrixData {
    val rows = matrix.rows; val cols = matrix.cols
    val resultData = Array(rows) { DoubleArray(cols) }
    for (i in 0 until rows) for (j in 0 until cols) resultData[i][j] = matrix.data[i][j] * constant
    return MatrixData(rows, cols, resultData)
}

/**
 * Multiplies matrix A by matrix B. Returns null if not possible.
 */
fun multiplyMatrices(matrixA: MatrixData, matrixB: MatrixData): MatrixData? {
    if (matrixA.cols != matrixB.rows) return null
    val n = matrixA.rows; val m = matrixA.cols; val k = matrixB.cols
    val resultData = Array(n) { DoubleArray(k) }
    for (i in 0 until n) for (j in 0 until k) {
        var sum = 0.0
        for (l in 0 until m) sum += matrixA.data[i][l] * matrixB.data[l][j]
        resultData[i][j] = sum
    }
    return MatrixData(n, k, resultData)
}

/**
 * Transposes a matrix based on the specified type.
 */
fun transposeMatrix(matrix: MatrixData, transposeType: Int): MatrixData {
    val rows = matrix.rows; val cols = matrix.cols
    val resultRows = if (transposeType == 1 || transposeType == 2) cols else rows
    val resultCols = if (transposeType == 1 || transposeType == 2) rows else cols
    val resultData = Array(resultRows) { DoubleArray(resultCols) }
    for (i in 0 until rows) for (j in 0 until cols) {
        when (transposeType) {
            1 -> resultData[j][i] = matrix.data[i][j] // Main diagonal
            2 -> resultData[cols - 1 - j][rows - 1 - i] = matrix.data[i][j] // Side diagonal
            3 -> resultData[i][cols - 1 - j] = matrix.data[i][j] // Vertical line
            4 -> resultData[rows - 1 - i][j] = matrix.data[i][j] // Horizontal line
        }
    }
    return MatrixData(resultRows, resultCols, resultData)
}

// --- Determinant Calculation ---

/**
 * Calculates the determinant of a square matrix using cofactor expansion.
 * Returns the determinant as a Double, or null if the matrix is not square.
 */
fun calculateDeterminant(matrix: MatrixData): Double? {
    if (matrix.rows != matrix.cols) return null
    return determinantRecursive(matrix.data)
}

private fun determinantRecursive(matrixData: Array<DoubleArray>): Double {
    val n = matrixData.size
    if (n == 1) return matrixData[0][0]
    if (n == 2) return matrixData[0][0] * matrixData[1][1] - matrixData[0][1] * matrixData[1][0]

    var determinant = 0.0
    for (j in 0 until n) {
        determinant += matrixData[0][j] * getCofactor(matrixData, 0, j)
    }
    return determinant
}

private fun getCofactor(matrixData: Array<DoubleArray>, row: Int, col: Int): Double {
    val sign = (-1.0).pow(row + col)
    val minorMatrixData = getMinorMatrix(matrixData, row, col)
    val minorDeterminant = determinantRecursive(minorMatrixData)
    return sign * minorDeterminant
}

private fun getMinorMatrix(matrixData: Array<DoubleArray>, rowToRemove: Int, colToRemove: Int): Array<DoubleArray> {
    val n = matrixData.size
    val minorSize = n - 1
    val minorData = Array(minorSize) { DoubleArray(minorSize) }
    var minorRow = 0
    for (i in 0 until n) {
        if (i == rowToRemove) continue
        var minorCol = 0
        for (j in 0 until n) {
            if (j == colToRemove) continue
            minorData[minorRow][minorCol] = matrixData[i][j]
            minorCol++
        }
        minorRow++
    }
    return minorData
}

// --- Inverse Matrix Calculation ---

/**
 * Calculates the matrix of cofactors for the input matrix.
 */
fun getCofactorMatrix(matrix: MatrixData): MatrixData {
    val rows = matrix.rows
    val cols = matrix.cols
    val cofactorData = Array(rows) { DoubleArray(cols) }

    for (i in 0 until rows) {
        for (j in 0 until cols) {
            cofactorData[i][j] = getCofactor(matrix.data, i, j)
        }
    }
    return MatrixData(rows, cols, cofactorData)
}

/**
 * Calculates the inverse of a square matrix.
 * Returns the inverse MatrixData, or null if the inverse doesn't exist (det=0 or not square).
 */
fun inverseMatrix(matrix: MatrixData): MatrixData? {
    // 1. Calculate the determinant
    val determinant = calculateDeterminant(matrix)

    // 2. Check if determinant is null (not square) or zero (not invertible)
    // Use a small epsilon for floating point comparison
    val epsilon = 1E-10
    if (determinant == null || abs(determinant) < epsilon) {
        return null // Inverse does not exist
    }

    // 3. Calculate the matrix of cofactors
    val cofactorMatrix = getCofactorMatrix(matrix)

    // 4. Transpose the cofactor matrix (Adjugate/Adjoint Matrix)
    // Use transpose type 1 (main diagonal)
    val adjugateMatrix = transposeMatrix(cofactorMatrix, 1)

    // 5. Multiply the adjugate matrix by (1 / determinant)
    val scalar = 1.0 / determinant
    val inverse = multiplyMatrixByConstant(adjugateMatrix, scalar)

    return inverse
}


/**
 * Prints the matrix data without dimensions, formatting doubles.
 */
fun printMatrixData(matrixData: MatrixData) {
    println("The result is:")
    for (i in 0 until matrixData.rows) {
        // Format to 2 decimal places for cleaner output, matching example inverse
        println(matrixData.data[i].joinToString(" ") { "%.2f".format(it) })
    }
}

/**
 * Prints the main menu options.
 */
fun printMainMenu() {
    println("\n1. Add matrices")
    println("2. Multiply matrix by a constant")
    println("3. Multiply matrices")
    println("4. Transpose matrix")
    println("5. Calculate a determinant")
    println("6. Inverse matrix") // Added inverse option
    println("0. Exit")
    print("Your choice: ")
}

/**
 * Prints the transpose type submenu.
 */
fun printTransposeMenu() {
    println("\n1. Main diagonal")
    println("2. Side diagonal")
    println("3. Vertical line")
    println("4. Horizontal line")
    print("Your choice: ")
}

// --- Main Program Loop ---
fun main() {
    val scanner = Scanner(System.`in`)

    while (true) {
        printMainMenu()
        val choice = scanner.nextLine().toIntOrNull()

        when (choice) {
            1 -> { // Add Matrices
                val matrixA = readMatrix(scanner, "first")
                val matrixB = readMatrix(scanner, "second")
                if (matrixA == null || matrixB == null) { println("ERROR") }
                else {
                    val result = addMatrices(matrixA, matrixB)
                    if (result == null) { println("The operation cannot be performed.") }
                    else { printMatrixData(result) }
                }
            }
            2 -> { // Multiply Matrix by Constant
                val matrix = readMatrix(scanner, "")
                if (matrix == null) { println("ERROR") }
                else {
                    print("Enter constant: ")
                    val constant = scanner.nextLine().toDoubleOrNull()
                    if (constant == null) { println("ERROR") }
                    else { printMatrixData(multiplyMatrixByConstant(matrix, constant)) }
                }
            }
            3 -> { // Multiply Matrices
                val matrixA = readMatrix(scanner, "first")
                val matrixB = readMatrix(scanner, "second")
                if (matrixA == null || matrixB == null) { println("ERROR") }
                else {
                    val result = multiplyMatrices(matrixA, matrixB)
                    if (result == null) { println("The operation cannot be performed.") }
                    else { printMatrixData(result) }
                }
            }
            4 -> { // Transpose Matrix
                printTransposeMenu()
                val transposeChoice = scanner.nextLine().toIntOrNull()
                if (transposeChoice == null || transposeChoice !in 1..4) {
                    println("Invalid transpose choice.")
                } else {
                    val matrix = readMatrix(scanner, "")
                    if (matrix == null) { println("ERROR") }
                    else { printMatrixData(transposeMatrix(matrix, transposeChoice)) }
                }
            }
            5 -> { // Calculate Determinant
                val matrix = readMatrix(scanner, "")
                if (matrix == null) { println("ERROR") }
                else {
                    val determinant = calculateDeterminant(matrix)
                    if (determinant == null) {
                        println("The operation cannot be performed.") // Not square
                    } else {
                        println("The result is:")
                        // Format determinant similar to matrix elements
                        println("%.2f".format(determinant))
                    }
                }
            }
            6 -> { // Inverse Matrix
                val matrix = readMatrix(scanner, "") // Use default prompts
                if (matrix == null) { println("ERROR") }
                else {
                    val inverse = inverseMatrix(matrix)
                    if (inverse == null) {
                        // Determinant was 0 or matrix not square
                        println("This matrix doesn't have an inverse.")
                    } else {
                        printMatrixData(inverse)
                    }
                }
            }
            0 -> break // Exit loop
            else -> println("Invalid choice. Please try again.")
        }
    }
}