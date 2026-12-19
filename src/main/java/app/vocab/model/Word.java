package app.vocab.model;

import java.time.LocalDate;

/** One vocabulary entry: a term, its translation, and its learning progress. */
public class Word {
    private String id = Ids.newId();
    private String term;
    private String translation;
    private String example = "";
    private int box = 1;             // Leitner box 1..5
    private String due = "";         // ISO date; empty = due right away
    private int timesCorrect;
    private int timesWrong;

    public Word() {
        // for Gson
    }

    public Word(String term, String translation, String example) {
        this.term = term.strip();
        this.translation = translation.strip();
        this.example = example == null ? "" : example.strip();
    }

    public String getId() { return id; }
    public String getTerm() { return term; }
    public String getTranslation() { return translation; }
    public String getExample() { return example == null ? "" : example; }
    public int getBox() { return box; }
    public int getTimesCorrect() { return timesCorrect; }
    public int getTimesWrong() { return timesWrong; }

    public void setTerm(String term) { this.term = term.strip(); }
    public void setTranslation(String translation) { this.translation = translation.strip(); }
    public void setExample(String example) { this.example = example == null ? "" : example.strip(); }
    void setBox(int box) { this.box = box; }

    public LocalDate getDueDate() {
        return due == null || due.isEmpty() ? null : LocalDate.parse(due);
    }

    void setDueDate(LocalDate date) {
        this.due = date == null ? "" : date.toString();
    }

    void countAnswer(boolean correct) {
        if (correct) {
            timesCorrect++;
        } else {
            timesWrong++;
        }
    }

    /** Forget all progress (used by "Reset progress"). */
    public void reset() {
        box = 1;
        due = "";
        timesCorrect = 0;
        timesWrong = 0;
    }
}
