package com.github.davenathanael.meterlog

import com.github.davenathanael.meterlog.meter.fromNEM12Records
import com.github.davenathanael.meterlog.meter.parseCSV

fun main() {
    listOf("/csv/valid.csv").forEach { fileName ->
        val input = object {}.javaClass.getResourceAsStream(fileName)

        input?.use {
            parseCSV(it.reader())
                .map(::fromNEM12Records)
                .map { readings -> generateInsertStatements(DbSettings.db, readings) }
                .onFailure { throwable -> println("exception occurred: $throwable") }
                .onSuccess { result ->
                    println(result.joinToString(";\n"))
                    // you can also use println(result.toPrettyDebugString()) after commenting some steps to inspect the value up to that particular step
                }
        }
    }
}

// credit to github/teenriot, taken from https://gist.github.com/mayankmkh/92084bdf2b59288d3e74c3735cccbf9f?permalink_comment_id=5355537#gistcomment-5355537
fun Any.toPrettyDebugString(indentWidth: Int = 4) = buildString {
    fun StringBuilder.indent(level: Int) = append("".padStart(level * indentWidth))
    var ignoreSpace = false
    var indentLevel = 0
    this@toPrettyDebugString.toString().onEach {
        when (it) {
            '(', '[', '{' -> appendLine(it).indent(++indentLevel)
            ')', ']', '}' -> appendLine().indent(--indentLevel).append(it)
            ',' -> appendLine(it).indent(indentLevel).also { ignoreSpace = true }
            ' ' -> if (ignoreSpace) ignoreSpace = false else append(it)
            '=' -> append(" = ")
            else -> append(it)
        }
    }
}