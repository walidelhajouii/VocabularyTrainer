package app.vocab.model;

import java.time.LocalDate;

/**
 * The Leitner system: every word sits in one of 5 boxes.
 * A correct answer moves it up one box, a wrong answer sends it back to box 1.
 * Higher boxes are reviewed less often, so you spend time on the words you don't know yet.
 */
public final class Leitner {
    public static final int BOXES = 5;

    /** Days until the next review, for box 1..5. */
    private static final int[] INTERVALS = {1, 2, 4, 7, 14};

    private Leitner() {
    }

    public static int intervalDays(int box) {
        return INTERVALS[Math.max(1, Math.min(BOXES, box)) - 1];
    }

    /** New words (no due date yet) are due right away. */
    public static boolean isDue(Word word, LocalDate today) {
        LocalDate due = word.getDueDate();
        return due == null || !due.isAfter(today);
    }

    /** Record an answer. Returns the word's new box. */
    public static int answer(Word word, boolean correct, LocalDate today) {
        int box = correct ? Math.min(BOXES, word.getBox() + 1) : 1;
        word.setBox(box);
        word.setDueDate(today.plusDays(intervalDays(box)));
        word.countAnswer(correct);
        return box;
    }
}
