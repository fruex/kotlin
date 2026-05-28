import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel

suspend fun simulateFactory(): List<Int> {
    // List to store processed items
    val processedItems = mutableListOf<Int>()

    // Create a channel to act as the production line (rendezvous channel)
    val channel = Channel<Int>()

    // Producer coroutine
    val producer = GlobalScope.launch {
        for (i in 1..10) {
            delay(100) // Simulate time taken to produce an item
            channel.send(i) // Send item to the channel
        }
        channel.close() // Close the channel after all items have been produced
    }

    // Consumer coroutine
    val consumer = GlobalScope.launch {
        for (item in channel) {
            processedItems.add(item) // Process the item by adding it to the list
        }
    }

    // Wait for both producer and consumer to finish their work
    producer.join()
    consumer.join()

    // Return the list of processed items
    return processedItems
}