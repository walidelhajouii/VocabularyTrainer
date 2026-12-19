package app.vocab.storage;

import app.vocab.model.Deck;
import app.vocab.model.Leitner;
import app.vocab.model.Library;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StorageTest {

    @TempDir
    Path dir;

    @Test
    void missingFileGivesSampleDecks() {
        Library library = new Storage(dir.resolve("library.json")).load();
        assertEquals(2, library.getDecks().size());
    }

    @Test
    void saveAndLoad() throws Exception {
        Storage storage = new Storage(dir.resolve("sub/library.json"));
        Library library = SampleData.create();
        library.setTheme("night");
        Deck deck = library.getDecks().get(0);
        Leitner.answer(deck.getWords().get(0), true, LocalDate.of(2026, 11, 17));
        storage.save(library);

        Library loaded = storage.load();
        assertEquals("night", loaded.getTheme());
        assertEquals(2, loaded.getDecks().get(0).getWords().get(0).getBox());
        assertEquals(LocalDate.of(2026, 11, 19), loaded.getDecks().get(0).getWords().get(0).getDueDate());
    }

    @Test
    void brokenFileIsBackedUp() throws Exception {
        Path file = dir.resolve("library.json");
        Files.writeString(file, "{ not json");
        Library library = new Storage(file).load();
        assertEquals(2, library.getDecks().size());
        assertTrue(Files.exists(dir.resolve("library.broken.json")));
    }

    @Test
    void csvParsing() {
        String text = "﻿term;translation;example\n"
                + "house;maison;\"My house; my rules\"\n"
                + "\"say \"\"hi\"\"\";dire bonjour\n"
                + ";missing term\n";
        List<CsvIO.Row> rows = CsvIO.parse(text);
        assertEquals(2, rows.size());
        assertEquals(new CsvIO.Row("house", "maison", "My house; my rules"), rows.get(0));
        assertEquals("say \"hi\"", rows.get(1).term());
    }

    @Test
    void csvRoundTrip() throws Exception {
        Deck deck = new Deck("Test", "", "", "blue");
        deck.addWord("hello, you", "salut", "He said \"hi\".");
        deck.addWord("tab\tthing", "chose", "");
        Path file = dir.resolve("words.csv");
        CsvIO.write(file, deck);
        List<CsvIO.Row> rows = CsvIO.read(file);
        assertEquals(new CsvIO.Row("hello, you", "salut", "He said \"hi\"."), rows.get(0));
        assertEquals(2, rows.size());
    }

    @Test
    void tabSeparatedFromCopyPaste() {
        List<CsvIO.Row> rows = CsvIO.parse("dog\tchien\ncat\tchat");
        assertEquals(2, rows.size());
        assertEquals("chat", rows.get(1).translation());
    }
}
