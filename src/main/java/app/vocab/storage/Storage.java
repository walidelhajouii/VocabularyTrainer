package app.vocab.storage;

import app.vocab.model.Deck;
import app.vocab.model.Library;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Saves the library as JSON in the user's own folder:
 * %APPDATA%\VocabularyTrainer on Windows, ~/.vocabulary-trainer elsewhere.
 * (The program folder itself may not be writable after installing.)
 */
public class Storage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;

    public Storage(Path file) {
        this.file = file;
    }

    public static Storage forCurrentUser() {
        String override = System.getProperty("vocab.data");
        if (override != null && !override.isBlank()) {
            return new Storage(Path.of(override));
        }
        String appData = System.getenv("APPDATA");
        Path dir = appData != null && !appData.isBlank()
                ? Path.of(appData, "VocabularyTrainer")
                : Path.of(System.getProperty("user.home"), ".vocabulary-trainer");
        return new Storage(dir.resolve("library.json"));
    }

    public Path getFile() {
        return file;
    }

    /** Load the library. A missing or broken file gives the sample decks instead. */
    public Library load() {
        if (!Files.exists(file)) {
            return SampleData.create();
        }
        try {
            Library library = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Library.class);
            return clean(library);
        } catch (IOException | JsonParseException | IllegalArgumentException e) {
            backupBrokenFile();
            return SampleData.create();
        }
    }

    public void save(Library library) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(tmp, GSON.toJson(library), StandardCharsets.UTF_8);
        // Write-then-rename, so a crash can never leave a half-written file
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    /** Remove anything invalid that might be in a hand-edited file. */
    private static Library clean(Library library) {
        if (library == null) {
            return SampleData.create();
        }
        library.getDecks().removeIf(d -> d == null || d.getName() == null || d.getWords() == null);
        for (Deck deck : library.getDecks()) {
            deck.getWords().removeIf(w -> w == null || w.getTerm() == null || w.getTranslation() == null
                    || w.getBox() < 1 || w.getBox() > 5);
        }
        return library;
    }

    private void backupBrokenFile() {
        try {
            Files.copy(file, file.resolveSibling("library.broken.json"),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // nothing else we can do
        }
    }
}
