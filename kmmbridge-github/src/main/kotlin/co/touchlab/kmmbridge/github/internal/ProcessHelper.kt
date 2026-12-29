package co.touchlab.kmmbridge.github.internal

import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import org.gradle.api.GradleException
import org.gradle.api.logging.Logger

internal fun procRun(vararg params: String, dir: File?, stdin: File? = null, processLines: (String, Int) -> Unit) {
    val processBuilder =
        ProcessBuilder(*params)
            .redirectErrorStream(true)
    if (stdin != null) {
        processBuilder.redirectInput(stdin)
    }
    if (dir != null) {
        println("*** Running proc in ${dir.path}")
        processBuilder.directory(dir)
    }

    val process =
        processBuilder
            .start()

    val streamReader = InputStreamReader(process.inputStream)
    val bufferedReader = BufferedReader(streamReader)
    var lineCount = 1

    bufferedReader.forEachLine { line ->
        processLines(line, lineCount)
        lineCount++
    }

    bufferedReader.close()
    val returnValue = process.waitFor()
    if (returnValue != 0) {
        throw GradleException("Process failed with exit code $returnValue: ${params.joinToString(" ")}")
    }
}

internal fun Logger.procRunFailLog(vararg params: String, dir: File? = null, stdin: File? = null): List<String> {
    val output = mutableListOf<String>()
    try {
        this.info("procRunFailLog: ${params.joinToString(" ")}")
        procRun(*params, dir = dir, stdin = stdin) { line, _ -> output.add(line) }
    } catch (e: Exception) {
        output.forEach { this.error("error: $it") }
        throw e
    }
    return output
}
