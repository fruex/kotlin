import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths
import java.util.concurrent.TimeUnit
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.system.exitProcess
import kotlin.system.measureTimeMillis // For easy timing

// --- Helper Function: Extract Name ---
/**
 * Extracts the name part from a directory entry string.
 * Assumes format "<number> <name>". Returns empty string if format is wrong.
 */
fun getNameFromEntry(entry: String): String {
    val firstSpaceIndex = entry.indexOf(' ')
    return if (firstSpaceIndex != -1 && firstSpaceIndex < entry.length - 1) {
        entry.substring(firstSpaceIndex + 1)
    } else {
        // Consider logging a warning for malformed lines if needed
        "" // Return empty string for comparison purposes if malformed
    }
}

// --- Helper Function: Format Time ---
/**
 * Formats milliseconds duration into "X min. Y sec. Z ms." string.
 */
fun formatTime(durationMs: Long): String {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs)
    val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs) % 60
    val milliseconds = durationMs % 1000
    return "$minutes min. $seconds sec. $milliseconds ms."
}

// --- Swap Helper (for sorting algorithms) ---
fun MutableList<String>.swap(index1: Int, index2: Int) {
    val temp = this[index1]
    this[index1] = this[index2]
    this[index2] = temp
    // Alternative Kotlin idiomatic swap (slightly less readable maybe):
    // this[index1] = this[index2].also { this[index2] = this[index1] }
}


// --- Linear Search Implementation ---
/**
 * Performs linear search on the directory list for target names.
 * Returns a Pair: (number of entries found, time taken in ms).
 */
fun linearSearch(directory: List<String>, targets: List<String>): Pair<Int, Long> {
    var foundCount = 0
    val timeTaken = measureTimeMillis {
        for (targetName in targets) {
            // Use find {} for slightly more idiomatic Kotlin, though loop is fine
            directory.find { getNameFromEntry(it) == targetName }?.let {
                foundCount++
                // No need to continue searching the directory for this target
            }
            // Original loop implementation (also perfectly valid):
            /*
            for (directoryEntry in directory) {
                if (getNameFromEntry(directoryEntry) == targetName) {
                    foundCount++
                    break // Found, move to next target
                }
            }
            */
        }
    }
    return Pair(foundCount, timeTaken)
}

// --- Bubble Sort Implementation ---
/**
 * Sorts the list in place using bubble sort based on names.
 * Stops if sorting exceeds the timeout.
 * Returns a Pair: (time taken for sorting in ms, boolean indicating if stopped due to timeout).
 */
fun bubbleSort(list: MutableList<String>, timeoutMs: Long): Pair<Long, Boolean> {
    val n = list.size
    var stopped = false
    val startTime = System.currentTimeMillis()

    try {
        for (i in 0 until n - 1) {
            for (j in 0 until n - i - 1) {
                // Check timeout frequently
                if (System.currentTimeMillis() - startTime > timeoutMs) {
                    stopped = true
                    // Capture time accurately *before* returning
                    val elapsed = System.currentTimeMillis() - startTime
                    return Pair(elapsed, true)
                }

                val name1 = getNameFromEntry(list[j])
                val name2 = getNameFromEntry(list[j + 1])

                if (name1 > name2) {
                    list.swap(j, j + 1)
                }
            }
            // Optional: Check timeout less frequently (outer loop)
        }
    } finally {
        // Code here would execute even if timeout return happens within try
    }

    val sortTimeMs = System.currentTimeMillis() - startTime
    return Pair(sortTimeMs, stopped)
}

// --- Jump Search Implementation ---
/**
 * Performs jump search on a pre-sorted list.
 * Returns true if the targetName is found, false otherwise.
 */
fun jumpSearch(sortedList: List<String>, targetName: String): Boolean {
    val n = sortedList.size
    if (n == 0) return false

    val step = sqrt(n.toDouble()).toInt()
    var prev = 0

    // --- Jumping Phase ---
    while (prev < n) {
        val current = min(prev + step, n) - 1 // Calculate potential end of block
        if (current < 0) return false // Should not happen with n>0 and step >= 1 but safe check

        val currentName = getNameFromEntry(sortedList[current])

        if (currentName == targetName) return true // Found at block boundary
        if (currentName > targetName) break // Target must be in the block ending at 'current' or before 'prev'

        prev += step // Move to the next block start
        if (prev > current && prev < n) { // Handle edge case where step jumps over last element
            // Check the very last element if previous jump overshot
            if (getNameFromEntry(sortedList[n-1]) == targetName) return true
        }
    }


    // --- Linear Search Phase ---
    // Search linearly backwards from 'current' (which is min(prev + step, n) -1 )
    // down to the start of the block 'prev'
    val linearStart = min(prev + step, n) -1 // End of the potential block
    val linearEnd = prev // Start of the potential block
    for (i in linearStart downTo linearEnd) {
        // Ensure index is valid, though logic should prevent out of bounds
        if (i < 0 || i >= n) continue

        val entryName = getNameFromEntry(sortedList[i])
        if (entryName == targetName) {
            return true
        }
        // Optimization: If we encounter a name smaller than target in this sorted block (scanning backwards)
        if (entryName < targetName) {
            return false // Target would have been after this point
        }
    }

    return false
}


// --- Quick Sort Implementation ---
/**
 * Sorts the list in place using quick sort based on names.
 * Returns the time taken for sorting in ms.
 */
fun quickSort(list: MutableList<String>): Long {
    val timeTaken = measureTimeMillis {
        quickSortRecursive(list, 0, list.size - 1)
    }
    return timeTaken
}

private fun quickSortRecursive(list: MutableList<String>, low: Int, high: Int) {
    if (low < high) {
        val pi = partition(list, low, high)
        quickSortRecursive(list, low, pi - 1)
        quickSortRecursive(list, pi + 1, high)
    }
}

private fun partition(list: MutableList<String>, low: Int, high: Int): Int {
    // Use the last element as pivot
    val pivotName = getNameFromEntry(list[high])
    var i = low - 1 // Index of smaller element

    for (j in low until high) {
        val currentName = getNameFromEntry(list[j])
        // If current element is smaller than or equal to pivot
        if (currentName <= pivotName) {
            i++
            list.swap(i, j)
        }
    }
    // Swap pivot (list[high]) with the element at i + 1
    list.swap(i + 1, high)
    return i + 1 // Return partitioning index
}

// --- Binary Search Implementation ---
/**
 * Performs binary search on a pre-sorted list.
 * Returns true if the targetName is found, false otherwise.
 */
fun binarySearch(sortedList: List<String>, targetName: String): Boolean {
    var low = 0
    var high = sortedList.size - 1

    while (low <= high) {
        val mid = low + (high - low) / 2 // Avoids potential overflow
        val midName = getNameFromEntry(sortedList[mid])

        when {
            midName == targetName -> return true // Found
            midName < targetName -> low = mid + 1 // Search right half
            else -> high = mid - 1 // Search left half
        }
    }
    return false // Not found
}


// --- Main Function ---
fun main() {
    val directoryFilePath = "directory.txt"
    val findFilePath = "find.txt"

    var directoryLines: List<String> = emptyList()
    var findLines: List<String> = emptyList()

    // --- Load Data ---
    try {
        directoryLines = Files.readAllLines(Paths.get(directoryFilePath))
        findLines = Files.readAllLines(Paths.get(findFilePath))
    } catch (e: IOException) {
        System.err.println("Error reading input files: ${e.message}")
        exitProcess(1)
    }

    if (findLines.isEmpty()) {
        println("Find file is empty. Nothing to search for.")
        // Handle empty find list case for all stages
        println("\nStart searching (linear search)...")
        println("Found 0 / 0 entries. Time taken: 0 min. 0 sec. 0 ms.")
        println("\nStart searching (bubble sort + jump search)...")
        println("Found 0 / 0 entries. Time taken: 0 min. 0 sec. 0 ms.")
        println("Sorting time: 0 min. 0 sec. 0 ms.")
        println("Searching time: 0 min. 0 sec. 0 ms.")
        println("\nStart searching (quick sort + binary search)...")
        println("Found 0 / 0 entries. Time taken: 0 min. 0 sec. 0 ms.")
        println("Sorting time: 0 min. 0 sec. 0 ms.")
        println("Searching time: 0 min. 0 sec. 0 ms.")
        return
    }
    val totalToFind = findLines.size

    // --- Stage 1: Linear Search ---
    println("Start searching (linear search)...")
    val (foundCountLinear, linearSearchTimeMs) = linearSearch(directoryLines, findLines)
    println("Found $foundCountLinear / $totalToFind entries. Time taken: ${formatTime(linearSearchTimeMs)}")
    println() // Blank line

    // --- Stage 2: Bubble Sort + Jump Search (or Linear Fallback) ---
    println("Start searching (bubble sort + jump search)...")
    val directoryBubbleSort = directoryLines.toMutableList() // Copy for bubble sort
    val sortTimeoutMs = linearSearchTimeMs * 10
    val (bubbleSortTimeMs, bubbleSortStopped) = bubbleSort(directoryBubbleSort, sortTimeoutMs)

    var foundCountBubbleJump = 0
    var jumpSearchTimeMs: Long = 0

    if (bubbleSortStopped) {
        // Fallback to linear search on original data
        val (count, time) = linearSearch(directoryLines, findLines)
        foundCountBubbleJump = count
        jumpSearchTimeMs = time // Time taken is linear search time
    } else {
        // Use Jump Search on bubble-sorted data
        jumpSearchTimeMs = measureTimeMillis {
            for (targetName in findLines) {
                if (jumpSearch(directoryBubbleSort, targetName)) {
                    foundCountBubbleJump++
                }
            }
        }
    }
    val totalTimeBubbleJump = bubbleSortTimeMs + jumpSearchTimeMs
    println("Found $foundCountBubbleJump / $totalToFind entries. Time taken: ${formatTime(totalTimeBubbleJump)}")
    print("Sorting time: ${formatTime(bubbleSortTimeMs)}")
    if (bubbleSortStopped) {
        print(" - STOPPED, moved to linear search")
    }
    println()
    println("Searching time: ${formatTime(jumpSearchTimeMs)}")
    println() // Blank line

    // --- Stage 3: Quick Sort + Binary Search ---
    println("Start searching (quick sort + binary search)...")
    val directoryQuickSort = directoryLines.toMutableList() // Fresh copy for quick sort

    // Perform Quick Sort (timed)
    val quickSortTimeMs = quickSort(directoryQuickSort) // Sort the copy

    // Perform Binary Search (timed)
    var foundCountQuickBinary = 0
    val binarySearchTimeMs = measureTimeMillis {
        for (targetName in findLines) {
            if (binarySearch(directoryQuickSort, targetName)) {
                foundCountQuickBinary++
            }
        }
    }

    // Calculate total time for this stage
    val totalTimeQuickBinary = quickSortTimeMs + binarySearchTimeMs

    // Output Results for Stage 3
    println("Found $foundCountQuickBinary / $totalToFind entries. Time taken: ${formatTime(totalTimeQuickBinary)}")
    println("Sorting time: ${formatTime(quickSortTimeMs)}")
    println("Searching time: ${formatTime(binarySearchTimeMs)}")
}