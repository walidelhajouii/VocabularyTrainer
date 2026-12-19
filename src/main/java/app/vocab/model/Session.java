package app.vocab.model;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * One practice session: a shuffled queue of words.
 * A word answered wrong comes back once at the end, so you see it again.
 * Only the first answer to each word counts for the score and the Leitner box.
 */
public class Session {

    public enum Mode { FLASHCARDS, TYPING, CHOICE }

    public static final int MAX_WORDS = 20;

    private final Deck deck;
    private final Mode mode;
    private final LocalDate today;
    private final Random random;
    private final Deque<Word> queue = new ArrayDeque<>();
    private final Set<String> answered = new LinkedHashSet<>();
    private final Set<String> retried = new LinkedHashSet<>();
    private final List<Word> mistakes = new ArrayList<>();
    private final int total;
    private int correct;
    private int movedUp;

    public Session(Deck deck, List<Word> words, Mode mode, LocalDate today, Random random) {
        this.deck = deck;
        this.mode = mode;
        this.today = today;
        this.random = random;
        List<Word> shuffled = new ArrayList<>(words);
        Collections.shuffle(shuffled, random);
        queue.addAll(shuffled.subList(0, Math.min(MAX_WORDS, shuffled.size())));
        total = queue.size();
    }

    /** Words to practice: the due ones, or all of them if nothing is due. */
    public static List<Word> pickWords(Deck deck, LocalDate today, boolean onlyDue) {
        List<Word> due = deck.getWords().stream().filter(w -> Leitner.isDue(w, today)).toList();
        return onlyDue && !due.isEmpty() ? due : new ArrayList<>(deck.getWords());
    }

    public Deck getDeck() { return deck; }
    public Mode getMode() { return mode; }
    public int getTotal() { return total; }
    public int getCorrect() { return correct; }
    public int getMovedUp() { return movedUp; }
    public List<Word> getMistakes() { return mistakes; }

    public boolean isFinished() { return queue.isEmpty(); }

    public Word current() { return queue.peek(); }

    /** Number of different words answered so far (for the progress bar). */
    public int getAnsweredCount() { return answered.size(); }

    public boolean isRetry() {
        Word word = current();
        return word != null && answered.contains(word.getId());
    }

    /**
     * Record the answer to the current word and move on.
     * Returns the word's new box, or 0 when this was a retry (retries don't change the box).
     */
    public int answer(boolean right) {
        Word word = queue.poll();
        if (word == null) {
            throw new IllegalStateException("The session is finished.");
        }
        if (answered.contains(word.getId())) {
            return 0;
        }
        answered.add(word.getId());
        int oldBox = word.getBox();
        int newBox = Leitner.answer(word, right, today);
        if (right) {
            correct++;
            if (newBox > oldBox) {
                movedUp++;
            }
        } else {
            mistakes.add(word);
            if (retried.add(word.getId())) {
                queue.addLast(word); // see it once more at the end
            }
        }
        return newBox;
    }

    /** Four answer options (the right one plus up to three others), shuffled. */
    public List<String> choices(Word word) {
        List<String> others = new ArrayList<>();
        for (Word w : deck.getWords()) {
            if (!w.getId().equals(word.getId())
                    && !w.getTranslation().equalsIgnoreCase(word.getTranslation())
                    && !others.contains(w.getTranslation())) {
                others.add(w.getTranslation());
            }
        }
        Collections.shuffle(others, random);
        List<String> result = new ArrayList<>(others.subList(0, Math.min(3, others.size())));
        result.add(word.getTranslation());
        Collections.shuffle(result, random);
        return result;
    }

    public int scorePercent() {
        return total == 0 ? 0 : Math.round(100f * correct / total);
    }
}
