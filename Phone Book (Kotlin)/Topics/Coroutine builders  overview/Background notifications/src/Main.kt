import kotlinx.coroutines.*
import kotlin.system.measureTimeMillis

fun doAllTheJob() {
    // put your code here
    // use suspending functions
    // printProgress() and loadData()
    val progressJob = GlobalScope.launch {
        printProgress()
    }

    val loadJob = GlobalScope.launch {
        loadData()
    }

    runBlocking {
        loadJob.join()  // join() suspends until the job is done
    }
    progressJob.cancel()
}