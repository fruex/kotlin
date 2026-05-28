package gitinternals

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.FileInputStream
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.zip.DataFormatException
import java.util.zip.Inflater

// --- Data Classes ---
data class ParsedCommit(
    val hash: String,
    val tree: String?,
    val committer: UserTimestamp?,
    val message: String,
    val parents: List<String>
)

data class UserTimestamp(
    val name: String,
    val email: String,
    val timestamp: Long,
    val timezoneOffset: String
) {
    fun formatTimestamp(): String {
        try {
            val instant = Instant.ofEpochSecond(timestamp)
            val zoneOffset = ZoneOffset.of(timezoneOffset)
            val zonedDateTime = instant.atZone(zoneOffset)
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss ZZZZZ", Locale.US)
            return zonedDateTime.format(formatter)
        } catch (e: Exception) {
            return "$timestamp $timezoneOffset (format error)"
        }
    }
}

data class TreeEntry(
    val permissions: String,
    val name: String,
    val hash: String
) {
    val isTree: Boolean
        get() = permissions.endsWith("40000")
}

// --- Main Logic ---

fun main() {
    val gitDir = getValidGitDirectory() ?: return
    println("Enter command:")
    val command = readlnOrNull()?.trim()
    when (command) {
        "list-branches" -> executeListBranches(gitDir)
        "cat-file" -> executeCatFile(gitDir)
        "log" -> executeLog(gitDir)
        "commit-tree" -> executeCommitTree(gitDir)
        else -> println("Error: Unknown command '$command'. Available commands: list-branches, cat-file, log, commit-tree")
    }
}

// --- Command Execution Functions ---

fun executeListBranches(gitDir: File) {
    val refsHeadsDir = gitDir.resolve("refs").resolve("heads")
    if (!refsHeadsDir.exists() || !refsHeadsDir.isDirectory) {
        println("Error: Cannot find branches directory at '${refsHeadsDir.path}'")
        return
    }
    val headFile = gitDir.resolve("HEAD")
    var currentBranchName: String? = null
    if (headFile.exists() && headFile.isFile) {
        try {
            val headContent = headFile.readText(Charsets.UTF_8).trim()
            val prefix = "ref: refs/heads/"
            if (headContent.startsWith(prefix)) {
                currentBranchName = headContent.substring(prefix.length)
            }
        } catch (e: IOException) { /* Suppress */ }
    }
    val branches = refsHeadsDir.listFiles { file -> file.isFile }
        ?.map { it.name }
        ?.sorted()
        ?: emptyList()
    branches.forEach { branchName ->
        if (branchName == currentBranchName) println("* $branchName") else println("  $branchName")
    }
}

fun executeCatFile(gitDir: File) {
    println("Enter git object hash:")
    val objectHash = getValidObjectHash() ?: return
    val objectFile = buildObjectPath(gitDir, objectHash)
    if (!objectFile.exists() || !objectFile.isFile) {
        println("Error: Object file not found at '${objectFile.path}' for hash '$objectHash'")
        return
    }
    try {
        val decompressedBytes = readAndDecompressObject(objectFile)
        if (decompressedBytes == null) {
            println("Error: Failed to read or decompress object '$objectHash'.")
            return
        }
        processAndPrintGitObject(decompressedBytes)
    } catch (e: Exception) {
        println("An unexpected error occurred while processing object '$objectHash': ${e.message}")
    }
}

fun executeLog(gitDir: File) {
    println("Enter branch name:")
    val branchName = readlnOrNull()?.trim()
    if (branchName.isNullOrBlank()) { println("Error: Branch name cannot be empty."); return }
    val branchFile = gitDir.resolve("refs").resolve("heads").resolve(branchName)
    if (!branchFile.exists() || !branchFile.isFile) { println("Error: Branch '$branchName' not found."); return }
    val startCommitHash: String
    try {
        startCommitHash = branchFile.readText(Charsets.UTF_8).trim()
        if (startCommitHash.length != 40 || !startCommitHash.all { it.isDigit() || it in 'a'..'f' }) {
            println("Error: Invalid commit hash in branch file '$branchName'."); return
        }
    } catch (e: IOException) { println("Error reading branch file '$branchName'."); return }

    val visitedCommits = mutableSetOf<String>()
    var isFirstLogEntry = true
    try {
        processLogCommit(startCommitHash, gitDir, visitedCommits, false, isFirstLogEntry) { firstEntry -> isFirstLogEntry = firstEntry }
    } catch (e: Exception) { println("An unexpected error occurred during log processing: ${e.message}") }
}

fun executeCommitTree(gitDir: File) {
    println("Enter commit-hash:")
    val commitHash = getValidObjectHash() ?: return
    val commitObjectFile = buildObjectPath(gitDir, commitHash)
    if (!commitObjectFile.exists()) { println("Error: Commit object file not found for hash '$commitHash'."); return }
    val commitBytes = readAndDecompressObject(commitObjectFile)
    if (commitBytes == null) { println("Error: Failed to read or decompress commit object '$commitHash'."); return }

    val commitTypeContent = getObjectTypeAndContent(commitBytes)
    if (commitTypeContent == null) { println("Error: Invalid object format or content length mismatch for commit '$commitHash'."); return }
    if (commitTypeContent.first != "commit") { println("Error: Object $commitHash is not a commit object (type: ${commitTypeContent.first})."); return }

    val parsedCommit = parseCommitContent(commitHash, commitBytes)
    if (parsedCommit == null) { println("Error: Could not fully parse commit object '$commitHash' or tree reference missing."); return }
    val rootTreeHash = parsedCommit.tree!!

    try {
        printFullTree(rootTreeHash, "", gitDir)
    } catch (e: Exception) { /* Suppress recursive errors */ }
}


// --- Recursive Tree Traversal (Fail Silently) ---

fun printFullTree(treeHash: String, currentPathPrefix: String, gitDir: File) {
    val treeObjectFile = buildObjectPath(gitDir, treeHash)
    if (!treeObjectFile.exists()) return

    val decompressedBytes = readAndDecompressObject(treeObjectFile) ?: return

    val treeTypeContent = getObjectTypeAndContent(decompressedBytes) // Use stricter version
    if (treeTypeContent == null || treeTypeContent.first != "tree") return

    val contentBytes = treeTypeContent.second // Get validated content
    val entries = parseTreeContent(contentBytes) ?: return // Use stricter parser

    for (entry in entries.sortedBy { it.name }) {
        val entryFullPath = if (currentPathPrefix.isEmpty()) entry.name else "$currentPathPrefix/${entry.name}"
        if (entry.isTree) {
            printFullTree(entry.hash, entryFullPath, gitDir)
        } else {
            println(entryFullPath)
        }
    }
}

// --- Parsing Functions (Stricter, Fail Silently / Return Null) ---

// Final attempt at parseTreeContent - focus on strict index checking
fun parseTreeContent(contentBytes: ByteArray): List<TreeEntry>? {
    val entries = mutableListOf<TreeEntry>()
    var currentIndex = 0
    try {
        while (currentIndex < contentBytes.size) {
            // 1. Find space after permissions
            var spaceIndex = -1
            for (i in currentIndex until contentBytes.size) {
                if (contentBytes[i] == SPACE_BYTE) {
                    spaceIndex = i
                    break
                }
            }
            // Ensure space is found and there's at least one char before it
            if (spaceIndex <= currentIndex) return null
            val permissions = contentBytes.copyOfRange(currentIndex, spaceIndex).toString(Charsets.US_ASCII)

            // 2. Find null after filename (starting search *after* the space)
            val filenameStartIndex = spaceIndex + 1
            var nullIndex = -1
            for (i in filenameStartIndex until contentBytes.size) {
                if (contentBytes[i] == NULL_BYTE) {
                    nullIndex = i
                    break
                }
            }
            // Ensure null is found and there's at least one char before it
            if (nullIndex < filenameStartIndex) return null
            val filename = contentBytes.copyOfRange(filenameStartIndex, nullIndex).toString(Charsets.UTF_8)
            // Git allows empty filenames theoretically, but unlikely in practice/tests. Let's allow it.
            // if (filename.isEmpty()) return null

            // 3. Calculate and validate SHA1 indices
            val sha1StartIndex = nullIndex + 1
            val sha1EndIndex = sha1StartIndex + HASH_BYTE_LENGTH
            // Strict check: exactly 20 bytes must remain for the hash
            if (sha1EndIndex > contentBytes.size) return null // Not enough bytes left
            // Ensure indices are valid for copyOfRange itself
            if (sha1StartIndex >= sha1EndIndex) return null

            // 4. Extract and convert SHA1
            val sha1Bytes = contentBytes.copyOfRange(sha1StartIndex, sha1EndIndex)
            // Check if extracted hash length is correct (redundant due to bounds check, but safe)
            if (sha1Bytes.size != HASH_BYTE_LENGTH) return null
            val sha1HexString = bytesToHexString(sha1Bytes)

            // 5. Add entry and update index
            entries.add(TreeEntry(permissions, filename, sha1HexString))
            currentIndex = sha1EndIndex
        }
        // 6. Final check: Did we consume exactly all bytes?
        if (currentIndex != contentBytes.size) return null

        return entries
    } catch (e: Exception) {
        // Catch IndexOutOfBounds or other runtime errors during parsing
        return null
    }
}


// processLogCommit unchanged from previous working version
fun processLogCommit(
    commitHash: String?,
    gitDir: File,
    visitedCommits: MutableSet<String>,
    isMerged: Boolean,
    isFirstEntryInOutput: Boolean,
    updateFirstEntryFlag: (Boolean) -> Unit
) {
    if (commitHash.isNullOrBlank() || commitHash in visitedCommits) return
    visitedCommits.add(commitHash)

    val objectFile = buildObjectPath(gitDir, commitHash)
    if (!objectFile.exists()) return

    val decompressedBytes = readAndDecompressObject(objectFile) ?: return
    val typeContent = getObjectTypeAndContent(decompressedBytes)
    if (typeContent == null || typeContent.first != "commit") return

    val parsedCommit = parseCommitContent(commitHash, decompressedBytes) ?: return

    if (!isFirstEntryInOutput) println()
    printCommitLogEntry(parsedCommit, isMerged)
    updateFirstEntryFlag(false)

    when (parsedCommit.parents.size) {
        0 -> {}
        1 -> { processLogCommit(parsedCommit.parents[0], gitDir, visitedCommits, false, false, updateFirstEntryFlag) }
        2 -> {
            val mergedParentHash = parsedCommit.parents[1]
            if (mergedParentHash !in visitedCommits) {
                val mergedParentFile = buildObjectPath(gitDir, mergedParentHash)
                if (mergedParentFile.exists()) {
                    val mergedBytes = readAndDecompressObject(mergedParentFile)
                    if(mergedBytes != null) {
                        val mergedTypeContent = getObjectTypeAndContent(mergedBytes)
                        if (mergedTypeContent?.first == "commit") {
                            val mergedParsed = parseCommitContent(mergedParentHash, mergedBytes)
                            if (mergedParsed != null) {
                                println(); printCommitLogEntry(mergedParsed, isMerged = true); visitedCommits.add(mergedParentHash); updateFirstEntryFlag(false)
                            }
                        }
                    }
                }
            }
            processLogCommit(parsedCommit.parents[0], gitDir, visitedCommits, false, false, updateFirstEntryFlag)
        }
        else -> { processLogCommit(parsedCommit.parents[0], gitDir, visitedCommits, false, false, updateFirstEntryFlag) }
    }
}

// printCommitLogEntry unchanged
fun printCommitLogEntry(commit: ParsedCommit, isMerged: Boolean) {
    print("Commit: ${commit.hash}")
    if (isMerged) print(" (merged)")
    println()
    if (commit.committer != null) {
        println("${commit.committer.name} ${commit.committer.email} commit timestamp: ${commit.committer.formatTimestamp()}")
    }
    println(commit.message.trimEnd())
}

// --- Helper Functions ---
fun getValidGitDirectory(): File? {
    println("Enter .git directory location:")
    val location = readlnOrNull()
    if (location.isNullOrBlank()) { println("Error: Git directory location cannot be empty."); return null }
    val dir = File(location)
    if (!dir.exists() || !dir.isDirectory) { println("Error: Path '$location' is not a valid directory."); return null }
    return dir
}

fun getValidObjectHash(): String? {
    val hash = readlnOrNull()
    if (hash.isNullOrBlank() || hash.length != 40 || !hash.all { it.isDigit() || it in 'a'..'f' }) {
        println("Error: Invalid git object hash format '$hash'. Must be 40 hexadecimal characters.")
        return null
    }
    return hash
}

fun buildObjectPath(gitDir: File, objectHash: String): File {
    val objectSubDir = objectHash.substring(0, 2)
    val objectFileName = objectHash.substring(2)
    return gitDir.resolve("objects").resolve(objectSubDir).resolve(objectFileName)
}

// readAndDecompressObject unchanged from stricter version
fun readAndDecompressObject(objectFile: File): ByteArray? {
    val inflater = Inflater()
    val outputStream = ByteArrayOutputStream()
    val buffer = ByteArray(1024)
    try {
        FileInputStream(objectFile).use { fis ->
            val compressedBytes = fis.readBytes()
            inflater.setInput(compressedBytes)
            while (!inflater.finished()) {
                val count = inflater.inflate(buffer)
                if (count > 0) {
                    outputStream.write(buffer, 0, count)
                } else {
                    if (!inflater.finished()) {
                        if (inflater.needsInput()) return null
                        if (inflater.needsDictionary()) return null
                        return null // Unknown state
                    }
                    break // Finished
                }
            }
        }
        return outputStream.toByteArray()
    } catch (e: Exception) {
        return null
    } finally {
        inflater.end()
    }
}

// getObjectTypeAndContent unchanged from stricter version
fun getObjectTypeAndContent(decompressedBytes: ByteArray): Pair<String, ByteArray>? {
    val nullTerminatorIndex = indexOfByte(decompressedBytes, NULL_BYTE, 0)
    if (nullTerminatorIndex < 3) return null
    val headerBytes = decompressedBytes.copyOfRange(0, nullTerminatorIndex)
    val contentStartIndex = nullTerminatorIndex + 1
    if (contentStartIndex > decompressedBytes.size) return null
    val contentBytes = decompressedBytes.copyOfRange(contentStartIndex, decompressedBytes.size)

    val headerString = headerBytes.toString(Charsets.UTF_8)
    val headerParts = headerString.split(' ', limit = 2)
    if (headerParts.size != 2) return null
    val objectType = headerParts[0]
    val objectLengthStr = headerParts[1]
    val expectedLength = objectLengthStr.toLongOrNull()
    if (expectedLength == null || expectedLength < 0) return null
    if (contentBytes.size.toLong() != expectedLength) return null // Strict length check
    return Pair(objectType, contentBytes)
}

// processAndPrintGitObject unchanged
fun processAndPrintGitObject(decompressedBytes: ByteArray) {
    val result = getObjectTypeAndContent(decompressedBytes) ?: return
    val (objectType, contentBytes) = result
    when (objectType) {
        "blob" -> printBlob(contentBytes)
        "commit" -> printCommitDetails(contentBytes)
        "tree" -> printTreeForCatFile(contentBytes)
    }
}

// printBlob unchanged
fun printBlob(contentBytes: ByteArray) {
    println("*BLOB*")
    println(contentBytes.toString(Charsets.UTF_8))
}

// printCommitDetails unchanged
fun printCommitDetails(contentBytes: ByteArray) {
    println("*COMMIT*")
    val contentString = contentBytes.toString(Charsets.UTF_8)
    val lines = contentString.lines()
    var tree: String? = null
    val parents = mutableListOf<String>()
    var author: UserTimestamp? = null
    var committer: UserTimestamp? = null
    val messageLines = mutableListOf<String>()
    var messageStarted = false
    for (line in lines) {
        if (messageStarted) { messageLines.add(line) }
        else if (line.startsWith("tree ")) { tree = line.substring("tree ".length) }
        else if (line.startsWith("parent ")) { parents.add(line.substring("parent ".length)) }
        else if (line.startsWith("author ")) { author = parseUserTimestampLine(line, "author") }
        else if (line.startsWith("committer ")) { committer = parseUserTimestampLine(line, "committer") }
        else if (line.isBlank() && tree != null && author != null && committer != null) { messageStarted = true }
        else if (line.isBlank() && tree != null && parents.isEmpty() && author!= null && committer != null) { messageStarted = true }
    }
    if(tree != null) println("tree: $tree")
    if (parents.isNotEmpty()) { println("parents: ${parents.joinToString(" | ")}") }
    if(author != null) println("author: ${author.name} ${author.email} original timestamp: ${author.formatTimestamp()}")
    if(committer != null) println("committer: ${committer.name} ${committer.email} commit timestamp: ${committer.formatTimestamp()}")
    println("commit message:")
    println(messageLines.joinToString("\n").trimEnd())
}

// parseCommitContent unchanged from stricter version
fun parseCommitContent(commitHash: String, decompressedBytes: ByteArray): ParsedCommit? {
    val result = getObjectTypeAndContent(decompressedBytes)
    if (result == null || result.first != "commit") { return null }
    val (_, contentBytes) = result
    val contentString = contentBytes.toString(Charsets.UTF_8)
    val lines = contentString.lines()
    var treeHash: String? = null
    val parents = mutableListOf<String>()
    var author: UserTimestamp? = null
    var committer: UserTimestamp? = null
    val messageLines = mutableListOf<String>()
    var messageStarted = false
    for (line in lines) {
        if (messageStarted) { messageLines.add(line) }
        else if (line.startsWith("tree ")) { treeHash = line.substring("tree ".length) }
        else if (line.startsWith("parent ")) { parents.add(line.substring("parent ".length)) }
        else if (line.startsWith("author ")) { author = parseUserTimestampLine(line, "author") }
        else if (line.startsWith("committer ")) { committer = parseUserTimestampLine(line, "committer") }
        else if (line.isBlank() && treeHash != null && author != null && committer != null) { messageStarted = true }
        else if (line.isBlank() && treeHash != null && parents.isEmpty() && author!= null && committer != null) { messageStarted = true }
    }
    if (treeHash == null) return null
    val fullMessage = messageLines.joinToString("\n")
    return ParsedCommit(commitHash, treeHash, committer, fullMessage, parents)
}

// parseUserTimestampLine unchanged
fun parseUserTimestampLine(line: String, type: String): UserTimestamp? {
    try {
        val prefix = "$type "
        if (!line.startsWith(prefix)) return null
        val data = line.substring(prefix.length)
        val emailEndIndex = data.lastIndexOf('>')
        if (emailEndIndex <= 0 || emailEndIndex == data.length - 1) return null
        val emailStartIndex = data.lastIndexOf('<', startIndex = emailEndIndex - 1)
        if (emailStartIndex < 0) return null
        val email = data.substring(emailStartIndex + 1, emailEndIndex)
        val name = data.substring(0, emailStartIndex).trim()
        val timestampAndTimezonePart = data.substring(emailEndIndex + 1).trim()
        val parts = timestampAndTimezonePart.split(' ', limit = 2)
        if (parts.size != 2) return null
        val timestampStr = parts[0]
        val timezone = parts[1]
        val timestamp = timestampStr.toLong()
        if (name.isBlank() || email.isBlank()) return null
        if (timezone.length != 5 || !(timezone.startsWith('+') || timezone.startsWith('-'))) return null
        return UserTimestamp(name, email, timestamp, timezone)
    } catch (e: Exception) { return null }
}

// printTreeForCatFile unchanged
fun printTreeForCatFile(contentBytes: ByteArray) {
    println("*TREE*")
    val entries = parseTreeContent(contentBytes) // Use stricter parser
    if (entries == null) { println("(Parsing failed)"); return }
    entries.sortedBy { it.name }.forEach { entry ->
        println("${entry.permissions} ${entry.hash} ${entry.name}")
    }
}

// --- Utility Functions ---

// indexOfByte - minor change to use explicit loop, maybe more robust?
fun indexOfByte(data: ByteArray, byteToFind: Byte, startIndex: Int): Int {
    if (startIndex < 0 || startIndex >= data.size) return -1 // Check start index bounds
    for (i in startIndex until data.size) {
        if (data[i] == byteToFind) {
            return i
        }
    }
    return -1
}

// bytesToHexString unchanged
fun bytesToHexString(bytes: ByteArray): String {
    val hexChars = StringBuilder(bytes.size * 2)
    for (byte in bytes) {
        hexChars.append(String.format("%02x", byte))
    }
    return hexChars.toString()
}

// --- Constants ---
const val SPACE_BYTE: Byte = ' '.code.toByte()
const val NULL_BYTE: Byte = 0.toByte()
const val HASH_BYTE_LENGTH = 20