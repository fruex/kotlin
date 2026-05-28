fun main() {
    var password = ""
    val input = readln()
    val indexOf = input.indexOf('?')
    val substring = input.substring(indexOf + 1)
    val split = substring.split('&')
    for (param in split) {
        val split1 = param.split('=')
        if (split1[1].isNotEmpty()) {
            if (split1[0] == "pass") {
                password = split1[1]
            }
            println("${split1[0]} : ${split1[1]}")
        } else         {
            println("${split1[0]} : not found")
        }
    }
    if (password.isNotEmpty()) {
        println("password : $password")
    }
}