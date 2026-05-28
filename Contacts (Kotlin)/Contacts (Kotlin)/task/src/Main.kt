package contacts

import kotlin.system.exitProcess

class Contact(var name: String, var surname: String, var number: String)

class Book {
    private fun isPhoneNumberValid(inputNumber: String): Boolean {
        val regex = Regex("\\(?[\\d]{3}\\)?-?[\\d]{3}-?[\\d]{4}")
        return regex.matches(inputNumber)
    }

    private val records: MutableList<Contact> = mutableListOf()

    private fun addContact(contact: Contact) {
        records.add(contact)
    }

    private fun editContact(contactId: Int, fieldName: String, newValue: String) {
        val contact = records[contactId - 1]
        when (fieldName) {
            "name" -> contact.name = newValue
            "surname" -> contact.surname = newValue
            "number" -> contact.number = newValue
        }
    }

    private fun removeContact(contactId: Int) {
        records.removeAt(contactId - 1)
    }

    fun start() {
        while (true) {
            println("Enter action (add, remove, edit, count, list, exit):")
            val inputCommand = readln()
            when (inputCommand) {
                "add" -> {
                    addContact()
                }

                "remove" -> {
                    if (records.isNotEmpty()) {
                        listContacts()
                        println("Select a record:")
                        val inputRecordId = readln().toInt()
                        removeContact(inputRecordId)
                        println("The record removed!")
                    } else {
                        println("No records to remove!")
                    }
                }

                "edit" -> {
                    if (records.isNotEmpty()) {
                        listContacts()
                        println("Select a record:")
                        val inputRecordId = readln().toInt()
                        println("Select a field (name, surname, number):")
                        val inputFieldName = readln()
                        when (inputFieldName) {
                            "name" -> println(" Enter name")
                            "surname" -> println(" Enter surname")
                            "number" -> println(" Enter number")
                        }
                        val inputNewValue = readln()
                        editContact(inputRecordId, inputFieldName, inputNewValue)
                        println("The record updated!")
                    } else {
                        println("No records to edit!")
                    }
                }

                "count" -> {
                    countContacts()
                }

                "list" -> {
                    listContacts()
                }

                "exit" -> {
                    break
//                    exitProcess(0)
                }
            }
        }
    }

    private fun addContact() {
        println("Enter the name:")
        val inputName = readln()
        println("Enter the surname:")
        val inputSurname = readln()
        println("Enter the number:")
        val inputNumber = readln()
        if (isPhoneNumberValid(inputNumber)) {
            addContact(Contact(inputName, inputSurname, inputNumber))
            println("The record added.")
        } else {
            addContact(Contact(inputName, inputSurname, "[no number]"))
            println("Wrong number format!")
        }
    }

    private fun listContacts() {
        for (contact in records.indices) {
            println("${contact + 1}. ${records[contact].name} ${records[contact].surname}, ${records[contact].number}")
        }
    }

    private fun countContacts() {
        println("Phone Book has: ${records.size} records.")
    }
}

fun main() {
    val book = Book()
    book.start()
}