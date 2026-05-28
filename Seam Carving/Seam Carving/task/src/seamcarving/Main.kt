package seamcarving

import java.awt.Color
import java.awt.Graphics2D
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import java.io.File
import java.io.IOException
import kotlin.math.sqrt
import kotlin.math.pow // Using pow for clarity, can switch to manual multiply
import kotlin.math.min
import kotlin.math.max
import kotlin.system.exitProcess

// --- Data Structures ---
data class Pixel(val x: Int, val y: Int)

data class Arguments(
    val inputFile: String,
    val outputFile: String,
    val removeWidth: Int,
    val removeHeight: Int
) // Corrected: Removed extra lines after this

// --- Argument Parsing ---
fun parseArgs(args: Array<String>): Arguments? {
    var inputFile: String? = null; var outputFile: String? = null
    var removeWidth: Int? = null; var removeHeight: Int? = null; var i = 0
    try {
        while (i < args.size) {
            when (args[i]) {
                "-in" -> { if (i + 1 < args.size) { inputFile = args[i + 1]; i += 2 } else throw IllegalArgumentException("Missing value for -in") }
                "-out" -> { if (i + 1 < args.size) { outputFile = args[i + 1]; i += 2 } else throw IllegalArgumentException("Missing value for -out") }
                "-width" -> { if (i + 1 < args.size) { removeWidth = args[i + 1].toIntOrNull() ?: throw IllegalArgumentException("Invalid integer value for -width"); if (removeWidth < 0) throw IllegalArgumentException("-width cannot be negative"); i += 2 } else throw IllegalArgumentException("Missing value for -width") }
                "-height" -> { if (i + 1 < args.size) { removeHeight = args[i + 1].toIntOrNull() ?: throw IllegalArgumentException("Invalid integer value for -height"); if (removeHeight < 0) throw IllegalArgumentException("-height cannot be negative"); i += 2 } else throw IllegalArgumentException("Missing value for -height") }
                else -> throw IllegalArgumentException("Unknown argument ${args[i]}")
            }
        }
        if (inputFile == null || outputFile == null || removeWidth == null || removeHeight == null) { throw IllegalArgumentException("Missing required arguments: -in, -out, -width, -height") }
        return Arguments(inputFile, outputFile, removeWidth, removeHeight)
    } catch (e: IllegalArgumentException) {
        println("Error: ${e.message}"); println("Usage: java Main -in <input_file> -out <output_file> -width <pixels> -height <pixels>"); return null
    }
}

// --- Gradient Calculation ---
fun deltaXSquared(x: Int, y: Int, image: BufferedImage): Double {
    val width = image.width; if (width <= 1) return 0.0
    val xN = when (x) { 0 -> 1; width - 1 -> width - 2; else -> x }
    // Ensure neighbor indices are valid before accessing pixels
    val xM1 = xN - 1
    val xP1 = xN + 1
    if (xM1 < 0 || xP1 >= width) return 0.0 // Should not happen with the 'when' logic, but safe

    val cM = Color(image.getRGB(xM1, y)); val cP = Color(image.getRGB(xP1, y))
    val r = (cP.red - cM.red).toDouble(); val g = (cP.green - cM.green).toDouble(); val b = (cP.blue - cM.blue).toDouble()
    return r*r + g*g + b*b // Using manual squaring is fine and avoids Double cast early
}
fun deltaYSquared(x: Int, y: Int, image: BufferedImage): Double {
    val height = image.height; if (height <= 1) return 0.0
    val yN = when (y) { 0 -> 1; height - 1 -> height - 2; else -> y }
    // Ensure neighbor indices are valid before accessing pixels
    val yM1 = yN - 1
    val yP1 = yN + 1
    if (yM1 < 0 || yP1 >= height) return 0.0 // Should not happen

    val cM = Color(image.getRGB(x, yM1)); val cP = Color(image.getRGB(x, yP1))
    val r = (cP.red - cM.red).toDouble(); val g = (cP.green - cM.green).toDouble(); val b = (cP.blue - cM.blue).toDouble()
    return r*r + g*g + b*b
}
fun calculatePixelEnergy(x: Int, y: Int, image: BufferedImage): Double {
    val dX2 = deltaXSquared(x, y, image)
    val dY2 = deltaYSquared(x, y, image)
    // Handle case where image is 1 pixel wide or high - energy should be max
    if (image.width == 1 || image.height == 1) {
        // Use a standard high energy value based on max possible gradient squared
        // Max diff is 255, squared is 65025. Max grad^2 is 3 * 65025 = 195075.
        // Max energy is sqrt(2 * 195075) approx 624. Let's use a value like 1000^2 as max energy equivalent.
        // Or simply use the definition from the description (max color value = 255)
        return sqrt( (3 * 255.0*255.0) + (3 * 255.0*255.0) ) // Energy based on max possible gradient difference
    }

    return sqrt(dX2 + dY2)
}

// --- Energy Map Calculation ---
fun calculateEnergyMap(image: BufferedImage): Array<DoubleArray> {
    val width = image.width; val height = image.height
    val energyMap = Array(width) { DoubleArray(height) }
    for (x in 0 until width) for (y in 0 until height) energyMap[x][y] = calculatePixelEnergy(x, y, image)
    return energyMap
}

// --- Transpose Image ---
fun transposeImage(image: BufferedImage): BufferedImage {
    val width = image.width; val height = image.height
    val tImage = BufferedImage(height, width, image.type)
    for (x in 0 until width) for (y in 0 until height) tImage.setRGB(y, x, image.getRGB(x, y))
    return tImage
}

// --- Seam Finding ---
fun findVerticalSeam(energyMap: Array<DoubleArray>): List<Pixel> {
    val width = energyMap.size; if (width == 0) return emptyList()
    val height = energyMap[0].size; if (height == 0) return emptyList()
    val dp = Array(width) { DoubleArray(height) }
    for (x in 0 until width) dp[x][0] = energyMap[x][0]
    for (y in 1 until height) {
        for (x in 0 until width) {
            val eA = dp[x][y - 1]
            val eL = if (x > 0) dp[x - 1][y - 1] else Double.POSITIVE_INFINITY
            val eR = if (x < width - 1) dp[x + 1][y - 1] else Double.POSITIVE_INFINITY
            dp[x][y] = energyMap[x][y] + min(eL, min(eA, eR))
        }
    }
    var minX = 0
    for (x in 1 until width) if (dp[x][height - 1] < dp[minX][height - 1]) minX = x
    val path = Array<Pixel?>(height) { null }; var curX = minX
    path[height - 1] = Pixel(curX, height - 1)
    for (y in height - 2 downTo 0) {
        val eM = dp[curX][y]
        val eL = if (curX > 0) dp[curX - 1][y] else Double.POSITIVE_INFINITY
        val eR = if (curX < width - 1) dp[curX + 1][y] else Double.POSITIVE_INFINITY
        curX = when (min(eL, min(eM, eR))) { eM -> curX; eL -> curX - 1; else -> curX + 1 }
        path[y] = Pixel(curX, y)
    }
    return path.filterNotNull()
}

// --- Seam Removal ---
fun removeVerticalSeam(image: BufferedImage, seamPath: List<Pixel>): BufferedImage {
    val width = image.width; val height = image.height
    if (width <= 1) return image // Cannot remove from 1-pixel wide image
    val out = BufferedImage(width - 1, height, image.type)
    val seamX = seamPath.associate { it.y to it.x }
    for (y in 0 until height) {
        val sx = seamX[y] ?: continue // Should exist
        var dx = 0
        for (sxSrc in 0 until width) {
            if (sxSrc == sx) continue
            // Ensure destination x is within bounds before writing
            if (dx < out.width) { // Check against out.width which is width - 1
                out.setRGB(dx, y, image.getRGB(sxSrc, y))
            } // else { // Optional: Log or handle error if dx goes out of bounds unexpectedly }
            dx++ // Increment dx even if pixel wasn't written (if dx >= out.width)
            // Or should increment only when written? Let's increment only when written.
            // Correction: dx should track the destination column index. Increment it after successful write.
            // Let's rewrite the inner loop for clarity:
        }
    }
    // Rewritten inner loop:
    for (y in 0 until height) {
        val sxToRemove = seamX[y] ?: continue // Seam x-coord for this row
        var destinationX = 0
        for (sourceX in 0 until width) {
            if (sourceX != sxToRemove) { // If not the pixel to remove
                if (destinationX < out.width) { // Check destination bounds
                    out.setRGB(destinationX, y, image.getRGB(sourceX, y))
                    destinationX++ // Move to next destination column *only after writing*
                } else {
                    // This case should ideally not be reached if logic is correct
                    break // Stop writing to this row if destination width is exceeded
                }
            }
            // If sourceX == sxToRemove, do nothing, just proceed to next sourceX
        }
    }
    return out
}

// --- File I/O ---
fun readImage(filename: String): BufferedImage? {
    return try { File(filename).takeIf { it.exists() }?.let { ImageIO.read(it) } }
    catch (e: Exception) { println("Error reading $filename: ${e.message}"); null }
}
fun saveImage(image: BufferedImage, filename: String): Boolean {
    return try {
        val f = File(if (!filename.endsWith(".png", true)) "$filename.png" else filename)
        ImageIO.write(image, "png", f)
    } catch (e: Exception) { println("Error writing $filename: ${e.message}"); false }
}

// --- Main Orchestration ---
fun main(args: Array<String>) {
    val parsedArgs = parseArgs(args)
    if (parsedArgs == null) { exitProcess(1) }
    val (inputFilename, outputFilename, removeWidth, removeHeight) = parsedArgs

    val initialImage: BufferedImage? = readImage(inputFilename)
    if (initialImage == null) { exitProcess(1) }
    var currentImage: BufferedImage = initialImage

    // Remove Vertical Seams
    // println("Removing $removeWidth vertical seams...") // Optional progress
    repeat(removeWidth) {
        if (currentImage.width <= 1) return@repeat
        val energyMap = calculateEnergyMap(currentImage)
        val verticalSeam = findVerticalSeam(energyMap)
        if (verticalSeam.isEmpty() && currentImage.width > 0) { /* Optional: print warning */ return@repeat }
        if (verticalSeam.isNotEmpty()) { // Only remove if a seam was found
            currentImage = removeVerticalSeam(currentImage, verticalSeam)
        }
    }
    // println("Vertical removal complete. Width: ${currentImage.width}")

    // Remove Horizontal Seams
    // println("Removing $removeHeight horizontal seams...")
    var workingImage = transposeImage(currentImage) // Transpose once
    repeat(removeHeight) {
        if (workingImage.width <= 1) return@repeat // Check original height
        val transposedEnergyMap = calculateEnergyMap(workingImage)
        val verticalSeamOnTransposed = findVerticalSeam(transposedEnergyMap)
        if (verticalSeamOnTransposed.isEmpty() && workingImage.width > 0) { return@repeat }
        if (verticalSeamOnTransposed.isNotEmpty()) {
            workingImage = removeVerticalSeam(workingImage, verticalSeamOnTransposed)
        }
    }
    currentImage = transposeImage(workingImage) // Transpose back once
    // println("Horizontal removal complete. Height: ${currentImage.height}")

    // Save Final Image
    // println("Saving final image...")
    val saved = saveImage(currentImage, outputFilename)
    if (!saved) { exitProcess(1) }
    // println("Image saved successfully.")
}

// --- Utility Functions --- (indexOfByte, bytesToHexString not needed here)
fun indexOfByte(data: ByteArray, byteToFind: Byte, startIndex: Int): Int {
    if (startIndex < 0 || startIndex >= data.size) return -1
    for (i in startIndex until data.size) if (data[i] == byteToFind) return i
    return -1
}
// Corrected: Removed duplicate utility functions and misplaced comment block