import java.util.Scanner
import java.util.Stack
import kotlin.system.exitProcess

fun main() {
    val scanner = Scanner(System.`in`)
    val variables = mutableMapOf<String, Int>()

    while (true) {
        val input = scanner.nextLine().trim()

        if (input.isEmpty()) continue  // Skip empty inputs

        if (input.startsWith("/")) {
            when (input) {
                "/help" -> println("The program calculates the sum and difference of numbers.")
                "/exit" -> {
                    println("Bye!")
                    exitProcess(0)
                }
                else -> println("Unknown command")
            }
        } else if (input.contains("=")) {
            try {
                handleAssignment(input, variables)
            } catch (e: Exception) {
                println(e.message)
            }
        } else if (isValidIdentifier(input) && variables.containsKey(input)) {
            println(variables[input])
        } else {
            try {
                val result = evaluateExpression(input, variables)
                println(result)
            } catch (e: Exception) {
                println(e.message)
            }
        }
    }
}

fun handleAssignment(input: String, variables: MutableMap<String, Int>) {
    val parts = input.split("=").map { it.trim() }
    if (parts.size != 2) {
        throw Exception("Invalid assignment")
    }

    val variableName = parts[0]
    val variableValue = parts[1]

    if (!isValidIdentifier(variableName)) {
        throw Exception("Invalid identifier")
    }

    if (isValidIdentifier(variableValue)) {
        if (!variables.containsKey(variableValue)) {
            throw Exception("Unknown variable")
        }
        variables[variableName] = variables[variableValue]!!
    } else {
        try {
            variables[variableName] = variableValue.toInt()
        } catch (e: NumberFormatException) {
            throw Exception("Invalid assignment")
        }
    }
}

fun isValidIdentifier(identifier: String): Boolean {
    return identifier.matches(Regex("[a-zA-Z]+"))
}

fun evaluateExpression(expression: String, variables: Map<String, Int>): Int {
    val tokens = tokenize(expression)
    val postfix = infixToPostfix(tokens)
    return evaluatePostfix(postfix, variables)
}

fun tokenize(expression: String): List<String> {
    val tokens = mutableListOf<String>()
    var currentNumber = ""

    for (char in expression) {
        when {
            char.isDigit() -> currentNumber += char
            char.isLetter() -> currentNumber += char
            char == '+' || char == '-' || char == '*' || char == '/' || char == '(' || char == ')' -> {
                if (currentNumber.isNotEmpty()) {
                    tokens.add(currentNumber)
                    currentNumber = ""
                }
                tokens.add(char.toString())
            }
            char.isWhitespace() -> {
                if (currentNumber.isNotEmpty()) {
                    tokens.add(currentNumber)
                    currentNumber = ""
                }
            }
            else -> throw Exception("Invalid expression")
        }
    }

    if (currentNumber.isNotEmpty()) {
        tokens.add(currentNumber)
    }

    // Handle multiple +/- signs
    val simplifiedTokens = mutableListOf<String>()
    var i = 0
    while (i < tokens.size) {
        if (tokens[i] == "+" || tokens[i] == "-") {
            var count = 0
            while (i < tokens.size && (tokens[i] == "+" || tokens[i] == "-")) {
                if (tokens[i] == "-") {
                    count++
                }
                i++
            }
            simplifiedTokens.add(if (count % 2 == 0) "+" else "-")
            i--
        } else {
            simplifiedTokens.add(tokens[i])
        }
        i++
    }
    return simplifiedTokens
}

fun infixToPostfix(tokens: List<String>): List<String> {
    val output = mutableListOf<String>()
    val stack = Stack<String>()

    fun precedence(op: String): Int {
        return when (op) {
            "+", "-" -> 1
            "*", "/" -> 2
            else -> 0
        }
    }

    for (token in tokens) {
        when {
            token.toIntOrNull() != null || isValidIdentifier(token) -> output.add(token)
            token == "(" -> stack.push(token)
            token == ")" -> {
                while (stack.isNotEmpty() && stack.peek() != "(") {
                    output.add(stack.pop())
                }
                if (stack.isNotEmpty() && stack.peek() == "(") {
                    stack.pop()
                } else {
                    throw Exception("Invalid expression")
                }
            }
            token == "+" || token == "-" || token == "*" || token == "/" -> {
                while (stack.isNotEmpty() && precedence(token) <= precedence(stack.peek())) {
                    output.add(stack.pop())
                }
                stack.push(token)
            }
            else -> throw Exception("Invalid expression")
        }
    }

    while (stack.isNotEmpty()) {
        if (stack.peek() == "(" || stack.peek() == ")") {
            throw Exception("Invalid expression")
        }
        output.add(stack.pop())
    }

    return output
}

fun evaluatePostfix(postfix: List<String>, variables: Map<String, Int>): Int {
    val stack = Stack<Int>()

    for (token in postfix) {
        when {
            token.toIntOrNull() != null -> stack.push(token.toInt())
            isValidIdentifier(token) -> {
                if (!variables.containsKey(token)) {
                    throw Exception("Unknown variable")
                }
                stack.push(variables[token]!!)
            }
            token == "+" || token == "-" || token == "*" || token == "/" -> {
                if (stack.size < 2) {
                    throw Exception("Invalid expression")
                }
                val operand2 = stack.pop()
                val operand1 = stack.pop()
                val result = when (token) {
                    "+" -> operand1 + operand2
                    "-" -> operand1 - operand2
                    "*" -> operand1 * operand2
                    "/" -> {
                        if (operand2 == 0) {
                            throw Exception("Division by zero")
                        }
                        operand1 / operand2
                    }
                    else -> throw Exception("Invalid expression")
                }
                stack.push(result)
            }
            else -> throw Exception("Invalid expression")
        }
    }

    if (stack.size != 1) {
        throw Exception("Invalid expression")
    }

    return stack.pop()
}