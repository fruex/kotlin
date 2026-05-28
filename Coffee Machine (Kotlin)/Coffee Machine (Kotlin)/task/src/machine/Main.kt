package machine

fun main() {

    val coffeeMachine = CoffeeMachine()
    while (true) {
        val machineAction = coffeeMachine.getActionInput()
        when (machineAction) {
            CoffeeMachine.MachineAction.BUY -> coffeeMachine.buyCoffee()
            CoffeeMachine.MachineAction.FILL -> coffeeMachine.fillMachine()
            CoffeeMachine.MachineAction.TAKE -> coffeeMachine.takeMoney()
            CoffeeMachine.MachineAction.REMAINING -> coffeeMachine.remaining()
            CoffeeMachine.MachineAction.EXIT -> break
        }
    }
}

class CoffeeMachine {
    class State {
        companion object {
            var WATER = 400
            var MILK = 540
            var COFFEE_BEANS = 120
            var DISPOSABLE_CUPS = 9
            var MONEY = 550
        }
    }

    enum class CoffeeType(
        val index: Int,
        val type: String,
        val water: Int,
        val milk: Int,
        val coffeeBeans: Int,
        val cost: Int
    ) {
        ESPRESSO(1, "espresso", 250, 0, 16, 4),
        LATTE(2, "latte", 350, 75, 20, 7),
        CAPPUCCINO(3, "cappuccino", 200, 100, 12, 6)
    }

    private fun printOptions() {
        print(CoffeeType.entries.joinToString(", ") { "${it.index} - ${it.type}" })
        print(", back - to main menu:")
    }

    enum class MachineAction(val action: String) {
        BUY("buy"),
        FILL("fill"),
        TAKE("take"),
        REMAINING("remaining"),
        EXIT("exit"),
    }

    fun getActionInput(): MachineAction {
        println("Write action (${MachineAction.entries.joinToString(", ") { it.action }}):")
        val action = readln()
        val machineAction = MachineAction.entries.find { it.action == action }

        return machineAction!!
    }

    fun takeMoney() {
        println("I gave you ${State.MONEY}")
        State.MONEY = 0
    }

    fun fillMachine() {
        println("Write how many ml of water you want to add:")
        val inputWater = readln()
        State.WATER += inputWater.toInt()
        println("Write how many ml of milk you want to add:")
        val inputMilk = readln()
        State.MILK += inputMilk.toInt()
        println("Write how many grams of coffee beans you want to add:")
        val inputCoffeeBeans = readln()
        State.COFFEE_BEANS += inputCoffeeBeans.toInt()
        println("Write how many disposable cups you want to add:")
        val inputDisposableCups = readln()
        State.DISPOSABLE_CUPS += inputDisposableCups.toInt()
    }

    fun buyCoffee() {
        print("What do you want to buy? ")
        printOptions()

        val selectedAction = readln()
        if (selectedAction == "back")         {
            return
        } else {
            val selectedCoffeeType = CoffeeType.entries.find { it.index == selectedAction.toInt() }!!

            val checkIfEnoughResources = checkIfEnoughResources(selectedCoffeeType)
            if (checkIfEnoughResources.first) {
                println("I have enough resources, making you a coffee!")
                makeCoffee(selectedCoffeeType)
            } else {
                println(checkIfEnoughResources.second)
            }
        }
    }

    private fun checkIfEnoughResources(selectedCoffeeType: CoffeeType): Pair<Boolean, String> {
        if (State.WATER <= selectedCoffeeType.water)
            return Pair(false, "Sorry, not enough water!")
        if (State.MILK <= selectedCoffeeType.milk)
            return Pair(false, "Sorry, not enough milk!")
        if (State.COFFEE_BEANS <= selectedCoffeeType.coffeeBeans)
            return Pair(false, "Sorry, not enough coffee beans!")
        if (State.DISPOSABLE_CUPS <= 1)
            return Pair(false, "Sorry, not enough DISPOSABLE_CUPS!")
        return Pair(true, "")
    }

    private fun makeCoffee(selectedCoffeeType: CoffeeType) {
        State.WATER -= selectedCoffeeType.water
        State.MILK -= selectedCoffeeType.milk
        State.COFFEE_BEANS -= selectedCoffeeType.coffeeBeans
        State.DISPOSABLE_CUPS -= 1
        State.MONEY += selectedCoffeeType.cost
    }

    fun remaining() {
        println("The coffee machine has:")
        println("${State.WATER} ml of water")
        println("${State.MILK} ml of milk")
        println("${State.COFFEE_BEANS} g of coffee beans")
        println("${State.DISPOSABLE_CUPS} disposable cups")
        println("$${State.MONEY} of money")
    }
}