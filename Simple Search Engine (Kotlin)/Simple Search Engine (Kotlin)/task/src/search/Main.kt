package search

import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

// --- Data Structures ---
lateinit var originalDataLines: List<String>
lateinit var invertedIndex: Map<String, Set<Int>> // Map<Lowercase Word, Set<Line Index>>

// --- Enum for Search Strategy ---
enum class SearchStrategy {
    ALL, ANY, NONE
}

// --- Functions ---

fun printMenu() {
    println("\n=== Menu ===")
    println("1. Find a person")
    println("2. Print all people")
    println("0. Exit")
}

/**
 * Reads data lines from a file.
 */
fun readDataLinesFromFile(filename: String): List<String>? {
    val file = File(filename)
    if (!file.exists() || !file.isFile) {
        println("Error: File not found or is not a regular file: $filename")
        return null
    }
    try {
        return file.readLines(Charsets.UTF_8)
    } catch (e: Exception) { // Catch broader exceptions
        println("Error reading file '$filename': ${e.message}")
        return null
    }
}

/**
 * Builds the inverted index from the list of data lines.
 */
fun buildInvertedIndex(dataLines: List<String>): Map<String, Set<Int>> {
    val index = mutableMapOf<String, MutableSet<Int>>()
    dataLines.forEachIndexed { lineIndex, line ->
        val words = line.split("\\s+".toRegex()).filter { it.isNotEmpty() }
        words.forEach { word ->
            val lowercaseWord = word.lowercase()
            index.getOrPut(lowercaseWord) { mutableSetOf() }.add(lineIndex)
        }
    }
    return index // Return immutable view
}

/**
 * Prompts for and performs search based on selected strategy.
 */
fun findPerson() { // Renamed from searchPeopleUsingIndex for clarity
    println("\nSelect a matching strategy: ALL, ANY, NONE")
    val strategyInput = readlnOrNull()?.uppercase() // Read strategy, convert to uppercase

    // Validate strategy input
    val strategy = try {
        if (strategyInput != null) SearchStrategy.valueOf(strategyInput) else null
    } catch (e: IllegalArgumentException) {
        null // Handle invalid enum conversion
    }

    if (strategy == null) {
        println("Incorrect strategy selected. Please choose ALL, ANY, or NONE.")
        return
    }

    println("\nEnter data to search people.")
    val query = readlnOrNull()
    if (query == null || query.isBlank()) {
        println("No search query entered or query is blank.")
        return
    }

    // Split query into words and normalize
    val queryWords = query.lowercase().split("\\s+".toRegex()).filter { it.isNotEmpty() }
    if (queryWords.isEmpty()) {
        println("Search query contains no valid words.")
        return
    }

    // Perform search based on strategy
    val resultIndices = when (strategy) {
        SearchStrategy.ALL -> findMatchingAll(queryWords)
        SearchStrategy.ANY -> findMatchingAny(queryWords)
        SearchStrategy.NONE -> findMatchingNone(queryWords)
    }

    // Print results
    if (resultIndices.isEmpty()) {
        println("No matching people found.")
    } else {
        println("\n${resultIndices.size} persons found:")
        // Retrieve and print original lines using the resulting indices
        // Sort the indices to print lines in their original order
        resultIndices.sorted().forEach { lineIndex ->
            if (lineIndex in originalDataLines.indices) { // Safe check
                println(originalDataLines[lineIndex])
            }
        }
    }
}

/**
 * Finds line indices containing ALL query words using the inverted index.
 */
fun findMatchingAll(queryWords: List<String>): Set<Int> {
    if (queryWords.isEmpty()) return emptySet()

    // Get the set of indices for the first word
    var commonIndices = invertedIndex[queryWords[0]]?.toMutableSet() ?: return emptySet() // If first word not found, result is empty

    // Intersect with indices of subsequent words
    for (i in 1 until queryWords.size) {
        val currentWordIndices = invertedIndex[queryWords[i]]
        if (currentWordIndices == null) {
            // If any word is not found in the index, the intersection is empty
            return emptySet()
        }
        // Keep only the indices present in both sets
        commonIndices.retainAll(currentWordIndices)
        // If intersection becomes empty, no need to continue
        if (commonIndices.isEmpty()) break
    }

    return commonIndices
}

/**
 * Finds line indices containing ANY query word using the inverted index.
 */
fun findMatchingAny(queryWords: List<String>): Set<Int> {
    val matchingIndices = mutableSetOf<Int>()
    for (word in queryWords) {
        // Add all indices found for the current word
        invertedIndex[word]?.let { indices -> // If word exists in index...
            matchingIndices.addAll(indices)
        }
    }
    return matchingIndices
}

/**
 * Finds line indices containing NONE of the query words using the inverted index.
 */
fun findMatchingNone(queryWords: List<String>): Set<Int> {
    // Start with all possible line indices
    val allIndices = originalDataLines.indices.toMutableSet() // 0..N-1

    // Remove indices that contain *any* of the query words
    for (word in queryWords) {
        invertedIndex[word]?.let { indicesToExclude ->
            allIndices.removeAll(indicesToExclude)
        }
        // If all indices are already removed, no need to check further
        if (allIndices.isEmpty()) break
    }

    return allIndices
}


/**
 * Prints all original data lines.
 */
fun printAllPeople() {
    println("\n=== List of people ===")
    if (!::originalDataLines.isInitialized || originalDataLines.isEmpty()) {
        println("No people data loaded.")
    } else {
        originalDataLines.forEach { println(it) }
    }
}

/**
 * Main function: Parses args, builds index, runs menu loop.
 */
fun main(args: Array<String>) {
    // 1. Parse command-line arguments
    var dataFilename: String? = null
    var i = 0
    while (i < args.size) {
        when (args[i]) {
            "--data" -> {
                if (i + 1 < args.size) {
                    dataFilename = args[i + 1]; i += 2
                } else { println("Error: --data flag requires a filename argument."); return }
            }
            else -> i += 1
        }
    }
    if (dataFilename == null) { println("Error: Data file not specified. Use --data <filename>"); return }

    // 2. Read data and initialize global list
    val linesFromFile = readDataLinesFromFile(dataFilename)
    if (linesFromFile == null) return // Error printed in function
    originalDataLines = linesFromFile

    // 3. Build the inverted index and initialize global index
    invertedIndex = buildInvertedIndex(originalDataLines)

    // 4. Main menu loop
    while (true) {
        printMenu()
        val choice = readlnOrNull()?.toIntOrNull()
        when (choice) {
            1 -> findPerson() // Call the updated search function
            2 -> printAllPeople()
            0 -> { println("\nBye!"); break }
            else -> println("\nIncorrect option! Try again.")
        }
    }
}