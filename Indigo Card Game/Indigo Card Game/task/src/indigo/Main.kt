package indigo

fun main() {
    val virtualCardDeck = VirtualCardDeck()
    virtualCardDeck.play()
}


class VirtualCardDeck {
    data class Card(val rank: String, val suit: String) {
        override fun toString(): String {
            return "$rank$suit"
        }
    }

    private val ranks = arrayOf("A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K")
    private val suits = arrayOf("♦", "♥", "♠", "♣")


    private fun printWelcome() {
        println("Indigo Card Game")
    }

    private fun calculatePoints(cards: List<Card>): Int {
        var points = 0
        for (card in cards) {
            if (card.rank in listOf("A", "10", "J", "Q", "K")) {
                points++
            }
        }
        return points
    }

    fun play() {
        printWelcome()
        val playFirst: Boolean
        while (true) {
            println("Play first?")
            when (readln()) {
                "yes" -> {
                    playFirst = true
                    break
                }

                "no" -> {
                    playFirst = false
                    break
                }
            }
        }

        val deck = generateDeck()
        val table = mutableListOf<Card>()
        val playerHand = mutableListOf<Card>()
        val computerHand = mutableListOf<Card>()
        val playerWonCards = mutableListOf<Card>()
        val computerWonCards = mutableListOf<Card>()

        printInitialCards(table, deck)

        dealCards(deck, playerHand, computerHand)

        var isPlayerTurn = playFirst
        var lastWinnerIsPlayer = playFirst
        var cardsOnTable = 4

        loop@ while (deck.isNotEmpty() || playerHand.isNotEmpty() || computerHand.isNotEmpty()) {
            if (table.isNotEmpty()) {
                println("\n$cardsOnTable cards on the table, and the top card is ${table.last()}")
                println(computerHand.joinToString(" "))
            } else {
                println("\nNo cards on the table")
            }

            if (isPlayerTurn) {
                println(
                    "Cards in hand: ${
                        playerHand.mapIndexed { index, card -> "${index + 1})$card" }.joinToString(" ")
                    }"
                )
                while (true) {
                    println("Choose a card to play (1-${playerHand.size}):")
                    val input = readln()
                    if (input == "exit") {
                        println("Game Over")
                        break@loop
                    }
                    try {
                        val cardIndex = input.toInt() - 1
                        if (cardIndex in playerHand.indices) {
                            val card = playerHand.removeAt(cardIndex)
                            table.add(card)
                            cardsOnTable++

                            if (table.size > 1 && (card.rank == table[table.lastIndex - 1].rank || card.suit == table[table.lastIndex - 1].suit)) {
                                playerWonCards.addAll(table)
                                table.clear()
                                lastWinnerIsPlayer = true
                                cardsOnTable = 0
                                println("Player wins cards")
                                println(
                                    "Score: Player ${calculatePoints(playerWonCards)} - Computer ${
                                        calculatePoints(
                                            computerWonCards
                                        )
                                    }"
                                )
                                println("Cards: Player ${playerWonCards.size} - Computer ${computerWonCards.size}")
                            }
                            break
                        }
                    } catch (e: NumberFormatException) {
                    }
                }
            } else {
                val card = chooseComputerCard(computerHand.toList(), deck.last())
                println("Computer plays $card")
                table.add(card)
                cardsOnTable++

                if (table.size > 1 && (card.rank == table[table.lastIndex - 1].rank || card.suit == table[table.lastIndex - 1].suit)) {
                    computerWonCards.addAll(table)
                    table.clear()
                    lastWinnerIsPlayer = false
                    cardsOnTable = 0
                    println("Computer wins cards")
                    println(
                        "Score: Player ${calculatePoints(playerWonCards)} - Computer ${
                            calculatePoints(
                                computerWonCards
                            )
                        }"
                    )
                    println("Cards: Player ${playerWonCards.size} - Computer ${computerWonCards.size}")
                }
            }

            if (playerHand.isEmpty() && computerHand.isEmpty() && deck.isNotEmpty()) {
                dealCards(deck, playerHand, computerHand)
            }

            isPlayerTurn = !isPlayerTurn

            if (deck.isEmpty() && playerHand.isEmpty() && computerHand.isEmpty()) {
                println("\n$cardsOnTable cards on the table, and the top card is ${table.last()}")
                break
            }
        }

        if (table.isNotEmpty()) {
            if (lastWinnerIsPlayer) {
                playerWonCards.addAll(table)
            } else {
                computerWonCards.addAll(table)
            }
        }

        if (!playFirst && playerWonCards.size == computerWonCards.size) {
            computerWonCards.addAll(table)
        } else if (playerWonCards.size == computerWonCards.size) {
            playerWonCards.addAll(table)
        }

        table.clear()

        var playerPoints = calculatePoints(playerWonCards)
        var computerPoints = calculatePoints(computerWonCards)

        if (playerWonCards.size > computerWonCards.size) {
            playerPoints += 3
        } else if (computerWonCards.size > playerWonCards.size) {
            computerPoints += 3
        }

        println("Score: Player $playerPoints - Computer $computerPoints")
        println("Cards: Player ${playerWonCards.size} - Computer ${computerWonCards.size}")
        println("Game Over")
    }

    fun getCandidateCards(hand: List<Card>, topCard: Card?): List<Card> {
        if (topCard == null) {
            return hand
        }
        return hand.filter { card -> card.rank == topCard.rank || card.suit == topCard.suit }
    }

    fun chooseComputerCard(hand: List<Card>, topCard: Card?): Card {
        println(hand.joinToString(" "))

        if (hand.size == 1) {
            return hand.first()
        }

        val candidateCards = getCandidateCards(hand, topCard)

        if (candidateCards.size == 1) {
            return candidateCards[0]
        }

        if (candidateCards.isEmpty()) {
            val suitsCount = mutableMapOf<String, Int>()
            val ranksCount = mutableMapOf<String, Int>()
            for (card in hand) {
                suitsCount[card.suit] = suitsCount.getOrDefault(card.suit, 0) + 1
                ranksCount[card.rank] = ranksCount.getOrDefault(card.rank, 0) + 1
            }

            val maxSuit = suitsCount.maxByOrNull { it.value }?.key
            if (maxSuit != null && suitsCount[maxSuit]!! > 1) {
                val sameSuitCards = hand.filter { it.suit == maxSuit }
                return sameSuitCards.random()
            }

            val maxRank = ranksCount.maxByOrNull { it.value }?.key
            if (maxRank != null && ranksCount[maxRank]!! > 1) {
                val sameRankCards = hand.filter { it.rank == maxRank }
                return sameRankCards.random()
            }

            return hand.random()
        } else {
            val suitsCount = mutableMapOf<String, Int>()
            val ranksCount = mutableMapOf<String, Int>()

            val topSuit = topCard?.suit
            val topRank = topCard?.rank

            for (card in candidateCards) {
                val suit = card.suit
                val rank = card.rank

                if (suit == topSuit) {
                    suitsCount[suit] = suitsCount.getOrDefault(suit, 0) + 1
                }
                if (rank == topRank) {
                    ranksCount[rank] = ranksCount.getOrDefault(rank, 0) + 1
                }
            }

            if (topSuit != null && suitsCount.getOrDefault(topSuit, 0) >= 2) {
                val sameSuitCandidates = candidateCards.filter { it.suit == topSuit }
                return sameSuitCandidates.random()
            }

            if (topRank != null && ranksCount.getOrDefault(topRank, 0) >= 2) {
                val sameRankCandidates = candidateCards.filter { it.rank == topRank }
                return sameRankCandidates.random()
            }

            return candidateCards.random()
        }
    }

    private fun dealCards(deck: MutableList<Card>, playerHand: MutableList<Card>, computerHand: MutableList<Card>) {
        repeat(6) {
            playerHand.add(deck.removeFirst())
            computerHand.add(deck.removeFirst())
        }
    }

    private fun printInitialCards(table: MutableList<Card>, deck: MutableList<Card>) {
        repeat(4) {
            table.add(deck.removeFirst())
        }
        println("Initial cards on the table: ${table.joinToString(" ")}")
    }

    private fun generateDeck(): MutableList<Card> {
        val deck = mutableListOf<Card>()
        for (rank in ranks) {
            for (suit in suits) {
                deck.add(Card(rank, suit))
            }
        }
        deck.shuffle()
        return deck
    }
}