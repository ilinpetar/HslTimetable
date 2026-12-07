package com.ddnsgeek.ilinpetar.hsltimetable.data

import java.io.InputStream
import java.io.Reader

/**
 * Values with display labels for a picker. File format: one entry per line, either
 * "value<TAB>label" or just "value" (the value is then also the label).
 */
class ChoiceList private constructor(private val values: List<String>, private val labels: List<String>) {

    val size: Int get() = values.size

    fun value(index: Int): String = values[index]

    fun label(index: Int): String = labels[index]

    companion object {
        /** Reads all lines and closes the reader. */
        fun parse(reader: Reader): ChoiceList {
            val values = mutableListOf<String>()
            val labels = mutableListOf<String>()
            reader.buffered().forEachLine { line ->
                if (line.isNotBlank()) {
                    values += line.substringBefore('\t')
                    labels += line.substringAfter('\t')
                }
            }
            return ChoiceList(values, labels)
        }

        fun parse(stream: InputStream) = parse(stream.reader(Charsets.UTF_8))
    }
}
