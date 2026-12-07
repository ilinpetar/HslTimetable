package com.ddnsgeek.ilinpetar.hsltimetable.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import org.junit.Test;

public class ChoiceListTest {

    @Test
    public void parsesValueAndLabel() throws IOException {
        var list = ChoiceList.parse(new StringReader("HSL:1\tKamppi H1\nHSL:2\tPasila H2\n"));

        assertEquals(2, list.size());
        assertEquals("HSL:1", list.value(0));
        assertEquals("Kamppi H1", list.label(0));
        assertEquals("Pasila H2", list.label(1));
    }

    @Test
    public void valueIsAlsoLabelWhenThereIsNoTab_andBlankLinesAreSkipped() throws IOException {
        var list = ChoiceList.parse(new StringReader("55\n\n  \n10H\n"));

        assertEquals(2, list.size());
        assertEquals("55", list.value(0));
        assertEquals("55", list.label(0));
        assertEquals("10H", list.value(1));
    }

    @Test
    public void labelMayContainFurtherTabsOrColons() throws IOException {
        var list = ChoiceList.parse(new StringReader("a\tb\tc: d\n"));

        assertEquals("a", list.value(0));
        assertEquals("b\tc: d", list.label(0));
    }

    // guards the bundled data files against accidental edits
    @Test
    public void bundledStopsFileIsWellFormed() throws IOException {
        var list = parseAsset("stops.tsv");

        assertTrue(list.size() > 8000);
        var seen = new HashSet<String>();
        for (int i = 0; i < list.size(); i++) {
            assertTrue("stop id: " + list.value(i), list.value(i).contains(":"));
            assertFalse("missing name for " + list.value(i), list.label(i).isBlank());
            assertTrue("duplicate " + list.value(i), seen.add(list.value(i)));
        }
    }

    @Test
    public void bundledRoutesFileIsWellFormed() throws IOException {
        var list = parseAsset("routes.txt");

        assertTrue(list.size() > 400);
        var seen = new HashSet<String>();
        for (int i = 0; i < list.size(); i++) {
            assertTrue("duplicate " + list.value(i), seen.add(list.value(i)));
        }
    }

    private static ChoiceList parseAsset(String name) throws IOException {
        // unit tests run with the module directory as working directory
        try (var stream = Files.newInputStream(Path.of("src/main/assets", name))) {
            return ChoiceList.parse(stream);
        }
    }
}
