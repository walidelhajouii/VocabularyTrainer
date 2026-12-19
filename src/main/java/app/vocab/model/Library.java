package app.vocab.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** All decks plus the user's settings. This is what gets saved. */
public class Library {
    private List<Deck> decks = new ArrayList<>();
    private String theme = "sunny";

    public List<Deck> getDecks() { return decks; }

    public String getTheme() { return theme == null ? "sunny" : theme; }

    public void setTheme(String theme) { this.theme = theme; }

    public Optional<Deck> find(String deckId) {
        return decks.stream().filter(d -> d.getId().equals(deckId)).findFirst();
    }

    public void addDeck(Deck deck) {
        boolean duplicate = decks.stream().anyMatch(d -> d.getName().equalsIgnoreCase(deck.getName()));
        if (duplicate) {
            throw new IllegalArgumentException("A deck called '" + deck.getName() + "' already exists.");
        }
        decks.add(deck);
    }

    public void removeDeck(String deckId) {
        decks.removeIf(d -> d.getId().equals(deckId));
    }

    public int totalWords() {
        return decks.stream().mapToInt(d -> d.getWords().size()).sum();
    }

    public int totalDue(LocalDate today) {
        return decks.stream().mapToInt(d -> d.dueCount(today)).sum();
    }

    public int totalMastered() {
        return decks.stream().mapToInt(Deck::masteredCount).sum();
    }
}
