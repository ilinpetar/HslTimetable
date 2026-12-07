package com.ddnsgeek.ilinpetar.hsltimetable.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Values with display labels for a picker. File format: one entry per line, either
 * "value&lt;TAB&gt;label" or just "value" (the value is then also the label).
 */
public final class ChoiceList {

    private final String[] values;
    private final String[] labels;

    private ChoiceList(String[] values, String[] labels) {
        this.values = values;
        this.labels = labels;
    }

    public static ChoiceList parse(Reader reader) throws IOException {
        var values = new ArrayList<String>();
        var labels = new ArrayList<String>();
        var buffered = reader instanceof BufferedReader b ? b : new BufferedReader(reader);
        String line;
        while ((line = buffered.readLine()) != null) {
            if (line.isBlank()) {
                continue;
            }
            int tab = line.indexOf('\t');
            values.add(tab < 0 ? line : line.substring(0, tab));
            labels.add(tab < 0 ? line : line.substring(tab + 1));
        }
        return new ChoiceList(values.toArray(new String[0]), labels.toArray(new String[0]));
    }

    public static ChoiceList parse(InputStream stream) throws IOException {
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return parse(reader);
        }
    }

    public int size() {
        return values.length;
    }

    public String value(int index) {
        return values[index];
    }

    public String label(int index) {
        return labels[index];
    }
}
