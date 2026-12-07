package com.ddnsgeek.ilinpetar.hsltimetable.data

import java.io.StringReader
import java.nio.file.Files
import java.nio.file.Path
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChoiceListTest {

    @Test
    fun parsesValueAndLabel() {
        val list = ChoiceList.parse(StringReader("HSL:1\tKamppi H1\nHSL:2\tPasila H2\n"))

        assertEquals(2, list.size)
        assertEquals("HSL:1", list.value(0))
        assertEquals("Kamppi H1", list.label(0))
        assertEquals("Pasila H2", list.label(1))
    }

    @Test
    fun valueIsAlsoLabelWhenThereIsNoTab_andBlankLinesAreSkipped() {
        val list = ChoiceList.parse(StringReader("55\n\n  \n10H\n"))

        assertEquals(2, list.size)
        assertEquals("55", list.value(0))
        assertEquals("55", list.label(0))
        assertEquals("10H", list.value(1))
    }

    @Test
    fun labelMayContainFurtherTabsOrColons() {
        val list = ChoiceList.parse(StringReader("a\tb\tc: d\n"))

        assertEquals("a", list.value(0))
        assertEquals("b\tc: d", list.label(0))
    }

    // guards the bundled data files against accidental edits
    @Test
    fun bundledStopsFileIsWellFormed() {
        val list = parseAsset("stops.tsv")

        assertTrue(list.size > 8000)
        val seen = HashSet<String>()
        for (i in 0 until list.size) {
            assertTrue("stop id: ${list.value(i)}", ":" in list.value(i))
            assertFalse("missing name for ${list.value(i)}", list.label(i).isBlank())
            assertTrue("duplicate ${list.value(i)}", seen.add(list.value(i)))
        }
    }

    @Test
    fun bundledRoutesFileIsWellFormed() {
        val list = parseAsset("routes.txt")

        assertTrue(list.size > 400)
        val seen = HashSet<String>()
        for (i in 0 until list.size) {
            assertTrue("duplicate ${list.value(i)}", seen.add(list.value(i)))
        }
    }

    // unit tests run with the module directory as working directory
    private fun parseAsset(name: String) = Files.newInputStream(Path.of("src/main/assets", name)).use { ChoiceList.parse(it) }
}
