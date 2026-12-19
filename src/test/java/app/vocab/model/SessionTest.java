package app.vocab.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SessionTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 17);
    private Deck deck;

    @BeforeEach
    void setUp() {
        deck = new Deck("Test", "English", "French", "blue");
        String[][] words = {{"house", "maison"}, {"dog", "chien"}, {"book", "livre"},
                {"water", "eau"}, {"cat", "chat"}};
        for (String[] w : words) {
            deck.addWord(w[0], w[1], "");
        }
    }

    private Session session(List<Word> words) {
        return new Session(deck, words, Session.Mode.TYPING, TODAY, new Random(1));
    }

    @Test
    void allCorrect() {
        Session s = session(deck.getWords());
        while (!s.isFinished()) {
            s.answer(true);
        }
        assertEquals(5, s.getTotal());
        assertEquals(100, s.scorePercent());
        assertEquals(5, s.getMovedUp());
        assertTrue(s.getMistakes().isEmpty());
    }

    @Test
    void wrongWordComesBackOnceAndDoesNotCountTwice() {
        Session s = session(deck.getWords());
        Word first = s.current();
        s.answer(false);                    // wrong: goes to the end of the queue
        int answers = 1;
        while (!s.isFinished()) {
            boolean retry = s.isRetry();
            int box = s.answer(true);
            if (retry) {
                assertEquals(0, box);       // retries don't change the box
            }
            answers++;
        }
        assertEquals(6, answers);           // 5 words + 1 retry
        assertEquals(4, s.getCorrect());
        assertEquals(80, s.scorePercent());
        assertEquals(List.of(first), s.getMistakes());
        assertEquals(1, first.getBox());
    }

    @Test
    void pickWordsPrefersDueWords() {
        Word dog = deck.getWords().get(1);
        for (Word w : deck.getWords()) {
            if (w != dog) {
                Leitner.answer(w, true, TODAY);  // not due tomorrow
            }
        }
        assertEquals(List.of(dog), Session.pickWords(deck, TODAY.plusDays(1), true));
        assertEquals(5, Session.pickWords(deck, TODAY.plusDays(1), false).size());
    }

    @Test
    void choicesContainTheAnswerAndAreUnique() {
        Session s = session(deck.getWords());
        Word word = deck.getWords().get(0);
        List<String> choices = s.choices(word);
        assertEquals(4, choices.size());
        assertTrue(choices.contains("maison"));
        assertEquals(4, new HashSet<>(choices).size());
    }

    @Test
    void sessionIsLimited() {
        for (int i = 0; i < 30; i++) {
            deck.addWord("w" + i, "t" + i, "");
        }
        assertEquals(Session.MAX_WORDS, session(deck.getWords()).getTotal());
    }
}
