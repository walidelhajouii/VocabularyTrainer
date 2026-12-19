package app.vocab.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LeitnerTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 17);

    @Test
    void newWordsAreDueRightAway() {
        assertTrue(Leitner.isDue(new Word("dog", "chien", ""), TODAY));
    }

    @Test
    void correctAnswerMovesUpAndSchedulesLater() {
        Word word = new Word("dog", "chien", "");
        assertEquals(2, Leitner.answer(word, true, TODAY));
        assertEquals(TODAY.plusDays(2), word.getDueDate());
        assertFalse(Leitner.isDue(word, TODAY.plusDays(1)));
        assertTrue(Leitner.isDue(word, TODAY.plusDays(2)));
    }

    @Test
    void wrongAnswerGoesBackToBoxOne() {
        Word word = new Word("dog", "chien", "");
        Leitner.answer(word, true, TODAY);
        Leitner.answer(word, true, TODAY);
        assertEquals(1, Leitner.answer(word, false, TODAY));
        assertEquals(TODAY.plusDays(1), word.getDueDate());
        assertEquals(2, word.getTimesCorrect());
        assertEquals(1, word.getTimesWrong());
    }

    @Test
    void boxFiveIsTheTop() {
        Word word = new Word("dog", "chien", "");
        for (int i = 0; i < 10; i++) {
            Leitner.answer(word, true, TODAY);
        }
        assertEquals(5, word.getBox());
        assertEquals(TODAY.plusDays(14), word.getDueDate());
    }

    @Test
    void deckProgressAndCounts() {
        Deck deck = new Deck("Test", "English", "French", "blue");
        Word a = deck.addWord("a", "1", "");
        deck.addWord("b", "2", "");
        for (int i = 0; i < 4; i++) {
            Leitner.answer(a, true, TODAY);
        }
        assertEquals(0.5, deck.progress(), 1e-9);
        assertEquals(1, deck.masteredCount());
        assertEquals(1, deck.dueCount(TODAY));
        assertArrayEquals(new int[]{1, 0, 0, 0, 1}, deck.boxCounts());
    }

    @Test
    void deckNeedsAName() {
        assertThrows(IllegalArgumentException.class, () -> new Deck("  ", "", "", "blue"));
    }

    @Test
    void wordNeedsBothSides() {
        Deck deck = new Deck("Test", "", "", "blue");
        assertThrows(IllegalArgumentException.class, () -> deck.addWord("dog", " ", ""));
    }

    @Test
    void languageBadge() {
        assertEquals("EN→FR", new Deck("x", "English", "French", "blue").languageBadge());
        assertEquals("BI", new Deck("Biology", "", "", "blue").languageBadge());
    }
}
