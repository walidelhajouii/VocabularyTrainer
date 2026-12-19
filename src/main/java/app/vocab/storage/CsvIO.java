package app.vocab.storage;

import app.vocab.model.Deck;
import app.vocab.model.Word;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Import and export word lists as CSV: term, translation, example (optional).
 * Works with commas, semicolons (Excel in many countries) or tabs, and with quoted fields.
 */
public final class CsvIO {

    private CsvIO() {
    }

    /** One imported row. */
    public record Row(String term, String translation, String example) {
    }

    public static List<Row> read(Path path) throws IOException {
        return parse(Files.readString(path, StandardCharsets.UTF_8));
    }

    public static List<Row> parse(String text) {
        if (text.startsWith("﻿")) {
            text = text.substring(1); // byte order mark written by Excel
        }
        String firstLine = text.lines().findFirst().orElse("");
        char separator = guessSeparator(firstLine);

        List<Row> rows = new ArrayList<>();
        for (List<String> fields : splitRecords(text, separator)) {
            if (fields.size() < 2) {
                continue;
            }
            String term = fields.get(0).strip();
            String translation = fields.get(1).strip();
            String example = fields.size() > 2 ? fields.get(2).strip() : "";
            if (term.isEmpty() || translation.isEmpty()) {
                continue;
            }
            if (rows.isEmpty() && looksLikeHeader(term, translation)) {
                continue;
            }
            rows.add(new Row(term, translation, example));
        }
        return rows;
    }

    public static void write(Path path, Deck deck) throws IOException {
        StringBuilder out = new StringBuilder("﻿"); // so Excel opens it as UTF-8
        out.append("term,translation,example\r\n");
        for (Word w : deck.getWords()) {
            out.append(quote(w.getTerm())).append(',')
                    .append(quote(w.getTranslation())).append(',')
                    .append(quote(w.getExample())).append("\r\n");
        }
        Files.writeString(path, out.toString(), StandardCharsets.UTF_8);
    }

    // ----- helpers -----

    static char guessSeparator(String line) {
        long tabs = line.chars().filter(c -> c == '\t').count();
        long semicolons = line.chars().filter(c -> c == ';').count();
        long commas = line.chars().filter(c -> c == ',').count();
        if (tabs > 0 && tabs >= semicolons && tabs >= commas) {
            return '\t';
        }
        return semicolons > commas ? ';' : ',';
    }

    private static boolean looksLikeHeader(String a, String b) {
        String first = a.toLowerCase();
        String second = b.toLowerCase();
        return (first.equals("term") || first.equals("word") || first.equals("front"))
                && (second.equals("translation") || second.equals("meaning") || second.equals("back"));
    }

    /** Split CSV text into records, handling quotes ("a, b" and "say ""hi""") and line breaks. */
    static List<List<String>> splitRecords(String text, char separator) {
        List<List<String>> records = new ArrayList<>();
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted) {
                if (c == '"' && i + 1 < text.length() && text.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else if (c == '"') {
                    quoted = false;
                } else {
                    field.append(c);
                }
            } else if (c == '"') {
                quoted = true;
            } else if (c == separator) {
                fields.add(field.toString());
                field.setLength(0);
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
                fields.add(field.toString());
                field.setLength(0);
                records.add(fields);
                fields = new ArrayList<>();
            } else {
                field.append(c);
            }
        }
        if (field.length() > 0 || !fields.isEmpty()) {
            fields.add(field.toString());
            records.add(fields);
        }
        return records;
    }

    static String quote(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains(";")) {
            return '"' + value.replace("\"", "\"\"") + '"';
        }
        return value;
    }
}
