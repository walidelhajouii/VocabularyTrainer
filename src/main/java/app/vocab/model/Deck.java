package app.vocab.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** A word list, like "English Unit 4". */
public class Deck {
    public static final List<String> COLORS =
            List.of("purple", "blue", "coral", "green", "yellow", "pink", "teal", "orange");

    private String id = Ids.newId();
    private String name;
    private String fromLanguage;
    private String toLanguage;
    private String color = "purple";
    private List<Word> words = new ArrayList<>();

    public Deck() {
        // for Gson
    }

    public Deck(String name, String fromLanguage, String toLanguage, String color) {
        update(name, fromLanguage, toLanguage, color);
    }

    public final void update(String name, String fromLanguage, String toLanguage, String color) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Give the deck a name.");
        }
        this.name = name.strip();
        this.fromLanguage = fromLanguage == null ? "" : fromLanguage.strip();
        this.toLanguage = toLanguage == null ? "" : toLanguage.strip();
        this.color = COLORS.contains(color) ? color : "purple";
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getFromLanguage() { return fromLanguage == null ? "" : fromLanguage; }
    public String getToLanguage() { return toLanguage == null ? "" : toLanguage; }
    public String getColor() { return color; }
    public List<Word> getWords() { return words; }

    /** "EN → FR" style label, built from the first two letters of each language. */
    public String languageBadge() {
        String from = shortName(getFromLanguage());
        String to = shortName(getToLanguage());
        if (from.isEmpty() && to.isEmpty()) {
            return name.substring(0, Math.min(2, name.length())).toUpperCase();
        }
        return from + "→" + to;
    }

    private static String shortName(String language) {
        String letters = language.replaceAll("[^\\p{L}]", "");
        return letters.substring(0, Math.min(2, letters.length())).toUpperCase();
    }

    public Word addWord(String term, String translation, String example) {
        if (term == null || term.isBlank() || translation == null || translation.isBlank()) {
            throw new IllegalArgumentException("A word needs both a term and a translation.");
        }
        Word word = new Word(term, translation, example);
        words.add(word);
        return word;
    }

    public void removeWord(String wordId) {
        words.removeIf(w -> w.getId().equals(wordId));
    }

    public int dueCount(LocalDate today) {
        return (int) words.stream().filter(w -> Leitner.isDue(w, today)).count();
    }

    public int masteredCount() {
        return (int) words.stream().filter(w -> w.getBox() == Leitner.BOXES).count();
    }

    /** Overall progress 0..1: every box step counts, so progress grows smoothly. */
    public double progress() {
        if (words.isEmpty()) {
            return 0;
        }
        double steps = words.stream().mapToInt(w -> w.getBox() - 1).sum();
        return steps / (words.size() * (Leitner.BOXES - 1.0));
    }

    /** How many words are in each box (index 0 = box 1). */
    public int[] boxCounts() {
        int[] counts = new int[Leitner.BOXES];
        for (Word w : words) {
            counts[w.getBox() - 1]++;
        }
        return counts;
    }
}
