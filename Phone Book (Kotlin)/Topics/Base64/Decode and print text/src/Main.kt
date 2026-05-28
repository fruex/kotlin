import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@OptIn(ExperimentalEncodingApi::class)
fun main() {
    val text = "Comment vas-tu?!"
    // write your code here
    val encodedText = Base64.Default.encode(text.toByteArray())
    println(encodedText) // SG9sYSE=

}
