package app.vocab.ui;

import app.vocab.App;
import app.vocab.model.AnswerChecker;
import app.vocab.model.Deck;
import app.vocab.model.Session;
import app.vocab.model.Word;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/** The practice screen: one big card in the middle, controls below it. */
public class PracticeScreen {
    private final App app;
    private final Session session;
    private final Deck deck;
    private final String[] colors;

    private final StackPane card = new StackPane();
    private final VBox cardContent = new VBox(14);
    private final Label feedback = Ui.label("", "feedback");
    private final VBox controls = new VBox(14);
    private final Region progressFill = new Region();
    private final Label counter = Ui.label("", "subtext");

    private Word word;
    private int questionNumber;      // increases with every new question
    private boolean answered;
    private boolean flipped;
    private TextField answerField;
    private final List<Label> choiceButtons = new ArrayList<>();
    private List<String> choices = List.of();

    public PracticeScreen(App app, Session session) {
        this.app = app;
        this.session = session;
        this.deck = session.getDeck();
        this.colors = app.theme().deckColors(deck.getColor());
    }

    public Parent build() {
        // ----- Top bar: end, progress, counter -----
        StackPane track = new StackPane(progressFill);
        track.getStyleClass().add("track");
        track.setPrefHeight(14);
        track.setMaxHeight(14);
        track.setAlignment(Pos.CENTER_LEFT);
        progressFill.getStyleClass().add("track-fill");
        progressFill.setStyle("-fx-background-color: " + colors[1] + ";");
        progressFill.setMaxWidth(0);
        progressFill.setPrefHeight(14);
        HBox.setHgrow(track, Priority.ALWAYS);
        track.widthProperty().addListener((obs, a, b) -> updateProgress());

        Label end = Ui.link("✕  End", this::end);
        Label deckName = Ui.label(deck.getName() + " · " + modeName(), "subtext");
        HBox top = new HBox(18, end, deckName, track, counter);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(24, 36, 10, 36));

        // ----- The card -----
        card.getStyleClass().add("flashcard");
        card.setRotationAxis(Rotate.Y_AXIS);
        card.setPrefSize(620, 330);
        card.setMaxSize(620, 330);
        cardContent.setAlignment(Pos.CENTER);
        cardContent.setPadding(new Insets(30));
        card.getChildren().add(cardContent);
        card.setOnMouseClicked(e -> {
            if (session.getMode() == Session.Mode.FLASHCARDS && !flipped) {
                flip();
            }
        });

        feedback.setVisible(false);
        controls.setAlignment(Pos.CENTER);
        VBox center = new VBox(26, card, feedback, controls);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(10, 36, 40, 36));

        BorderPane page = new BorderPane(center);
        page.setTop(top);
        showQuestion();
        return page;
    }

    private String modeName() {
        return switch (session.getMode()) {
            case FLASHCARDS -> "Flashcards";
            case TYPING -> "Type it";
            case CHOICE -> "Multiple choice";
        };
    }

    // ================= Showing a question =================

    private void showQuestion() {
        if (session.isFinished()) {
            app.showSummary(session);
            return;
        }
        word = session.current();
        questionNumber++;
        answered = false;
        flipped = false;
        updateProgress();
        setCardColors(false);

        Label language = Ui.label(deck.getFromLanguage().isEmpty() ? "WORD"
                : deck.getFromLanguage().toUpperCase(), "subtext", "small");
        language.setStyle("-fx-font-weight: bold;");
        HBox labels = new HBox(8, language);
        labels.setAlignment(Pos.CENTER);
        if (session.isRetry()) {
            labels.getChildren().add(Ui.chip("Second try", app.theme().hex("warn-soft"),
                    app.theme().hex("warn")));
        }
        Label term = Ui.label(word.getTerm(), "term");
        term.setWrapText(true);
        cardContent.getChildren().setAll(labels, term);

        feedback.setVisible(false);
        controls.getChildren().clear();
        switch (session.getMode()) {
            case FLASHCARDS -> {
                cardContent.getChildren().add(Ui.label("Click the card or press Space to flip", "muted", "small"));
                Label show = Ui.pill("Show answer", "primary", this::flip);
                show.getStyleClass().add("pill-big");
                controls.getChildren().add(show);
            }
            case TYPING -> {
                answerField = new TextField();
                answerField.getStyleClass().add("answer-field");
                answerField.setPromptText(deck.getToLanguage().isEmpty() ? "Type the translation"
                        : "Type it in " + deck.getToLanguage());
                answerField.setMaxWidth(460);
                answerField.setOnAction(e -> {
                    if (answered) {
                        next();
                    } else {
                        checkTyped();
                    }
                });
                Label check = Ui.pill("Check", "primary", this::checkTyped);
                check.getStyleClass().add("pill-big");
                controls.getChildren().addAll(answerField, check);
                answerField.requestFocus();
                javafx.application.Platform.runLater(answerField::requestFocus);
            }
            case CHOICE -> {
                choices = session.choices(word);
                choiceButtons.clear();
                GridPane grid = new GridPane();
                grid.setHgap(14);
                grid.setVgap(14);
                grid.setAlignment(Pos.CENTER);
                for (int i = 0; i < choices.size(); i++) {
                    int index = i;
                    Label choice = Ui.label((i + 1) + "   " + choices.get(i), "choice");
                    choice.setPrefWidth(300);
                    choice.setOnMouseClicked(e -> pickChoice(index));
                    choiceButtons.add(choice);
                    grid.add(choice, i % 2, i / 2);
                }
                controls.getChildren().add(grid);
            }
        }
        popIn();
    }

    private void updateProgress() {
        int done = session.getAnsweredCount();
        int total = session.getTotal();
        counter.setText(Math.min(done + 1, total) + " / " + total);
        Region track = (Region) progressFill.getParent();
        if (track != null) {
            progressFill.setMaxWidth(track.getWidth() * done / Math.max(1, total));
        }
    }

    private void setCardColors(boolean back) {
        String background = back ? colors[0] : app.theme().hex("card");
        card.setStyle("-fx-background-color: " + background + "; -fx-border-color: " + colors[1] + ";");
    }

    // ================= Answers =================

    private void flip() {
        if (flipped) {
            return;
        }
        flipped = true;
        RotateTransition half = new RotateTransition(Duration.millis(160), card);
        half.setFromAngle(0);
        half.setToAngle(90);
        half.setOnFinished(e -> {
            showAnswerOnCard();
            setCardColors(true);
            RotateTransition back = new RotateTransition(Duration.millis(160), card);
            back.setFromAngle(-90);
            back.setToAngle(0);
            back.play();
        });
        half.play();

        Label no = Ui.pill("✗  Didn't know   (1)", "danger", () -> record(false, null));
        Label yes = Ui.pill("✓  Knew it   (2)", "success", () -> record(true, null));
        no.getStyleClass().add("pill-big");
        yes.getStyleClass().add("pill-big");
        HBox buttons = new HBox(14, no, yes);
        buttons.setAlignment(Pos.CENTER);
        controls.getChildren().setAll(buttons);
    }

    private void showAnswerOnCard() {
        Label term = Ui.label(word.getTerm(), "subtext");
        term.setStyle("-fx-font-size: 18px;");
        Label translation = Ui.label(word.getTranslation(), "term");
        translation.setStyle("-fx-text-fill: " + colors[1] + ";");
        translation.setWrapText(true);
        cardContent.getChildren().setAll(term, translation);
        if (!word.getExample().isEmpty()) {
            Label example = Ui.label("“" + word.getExample() + "”", "example");
            example.setWrapText(true);
            cardContent.getChildren().add(example);
        }
    }

    private void checkTyped() {
        if (answered) {
            next();
            return;
        }
        String typed = answerField.getText();
        if (typed.isBlank()) {
            shake();
            return;
        }
        AnswerChecker.Result result = AnswerChecker.check(typed, word.getTranslation());
        showAnswerOnCard();
        setCardColors(true);
        answerField.setEditable(false);
        switch (result) {
            case CORRECT -> record(true, null);
            case ALMOST -> record(true, "Almost! It's spelled “" + word.getTranslation() + "”.");
            case WRONG -> record(false, "Not quite. The answer is “" + word.getTranslation() + "”.");
        }
    }

    private void pickChoice(int index) {
        if (answered) {
            return;
        }
        boolean right = choices.get(index).equals(word.getTranslation());
        for (int i = 0; i < choiceButtons.size(); i++) {
            if (choices.get(i).equals(word.getTranslation())) {
                choiceButtons.get(i).getStyleClass().add("choice-correct");
            } else if (i == index) {
                choiceButtons.get(i).getStyleClass().add("choice-wrong");
            }
        }
        record(right, right ? null : "The answer is “" + word.getTranslation() + "”.");
    }

    /** Save the answer, show feedback, and offer "Next". */
    private void record(boolean right, String message) {
        if (answered) {
            return;
        }
        answered = true;
        boolean retry = session.isRetry();
        int oldBox = word.getBox();
        int newBox = session.answer(right);
        app.save();
        updateProgress();

        String boxNote = retry ? "" : right
                ? (newBox > oldBox ? "  ·  Box " + oldBox + " → " + newBox : "  ·  Stays in box 5")
                : "  ·  Back to box 1";
        String text = message != null ? message : right ? cheer() : "Keep going, you'll get it next time.";
        boolean almost = right && message != null;
        feedback.setText(text + boxNote);
        feedback.getStyleClass().removeAll("feedback-correct", "feedback-almost", "feedback-wrong");
        feedback.getStyleClass().add(almost ? "feedback-almost" : right ? "feedback-correct" : "feedback-wrong");
        feedback.setVisible(true);

        if (session.getMode() != Session.Mode.FLASHCARDS) {
            if (right) {
                pulse();
            } else {
                shake();
            }
        }

        if (session.getMode() == Session.Mode.FLASHCARDS) {
            next();   // the buttons were the answer, go straight on
            feedbackFlash();
            return;
        }
        if (session.getMode() == Session.Mode.CHOICE && right) {
            int thisQuestion = questionNumber;
            PauseTransition wait = new PauseTransition(Duration.millis(900));
            wait.setOnFinished(e -> {
                if (questionNumber == thisQuestion) {   // the user hasn't moved on already
                    next();
                }
            });
            wait.play();
        }
        Label next = Ui.pill(session.isFinished() ? "See results  →" : "Next  →", "primary", this::next);
        next.getStyleClass().add("pill-big");
        if (session.getMode() == Session.Mode.TYPING) {
            controls.getChildren().set(1, next);
            answerField.requestFocus();
        } else {
            controls.getChildren().add(next);
        }
    }

    private void next() {
        if (!answered) {
            return;
        }
        answered = false;   // so a second click or timer can't skip a question
        word = null;
        showQuestion();
    }

    private String cheer() {
        String[] cheers = {"Correct!", "Great job!", "Nailed it!", "Well done!", "Yes, that's it!"};
        return cheers[(int) (Math.random() * cheers.length)];
    }

    private void end() {
        app.toast("Progress saved.", "info");
        app.showDeck(deck);
    }

    // ================= Keyboard =================

    public void onKey(KeyEvent e) {
        KeyCode code = e.getCode();
        if (code == KeyCode.ESCAPE) {
            end();
            e.consume();
            return;
        }
        switch (session.getMode()) {
            case FLASHCARDS -> {
                if ((code == KeyCode.SPACE || code == KeyCode.ENTER) && !flipped) {
                    flip();
                    e.consume();
                } else if (flipped && (code == KeyCode.DIGIT1 || code == KeyCode.NUMPAD1)) {
                    record(false, null);
                    e.consume();
                } else if (flipped && (code == KeyCode.DIGIT2 || code == KeyCode.NUMPAD2)) {
                    record(true, null);
                    e.consume();
                }
            }
            case CHOICE -> {
                int index = switch (code) {
                    case DIGIT1, NUMPAD1 -> 0;
                    case DIGIT2, NUMPAD2 -> 1;
                    case DIGIT3, NUMPAD3 -> 2;
                    case DIGIT4, NUMPAD4 -> 3;
                    default -> -1;
                };
                if (index >= 0 && index < choices.size()) {
                    pickChoice(index);
                    e.consume();
                } else if (code == KeyCode.ENTER && answered) {
                    next();
                    e.consume();
                }
            }
            case TYPING -> {
                // Enter is handled by the text field
            }
        }
    }

    // ================= Animations =================

    private void popIn() {
        card.setScaleX(0.94);
        card.setScaleY(0.94);
        card.setOpacity(0);
        ScaleTransition scale = new ScaleTransition(Duration.millis(200), card);
        scale.setToX(1);
        scale.setToY(1);
        FadeTransition fade = new FadeTransition(Duration.millis(200), card);
        fade.setToValue(1);
        new ParallelTransition(scale, fade).play();
    }

    private void pulse() {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(130), card);
        pulse.setFromX(1);
        pulse.setFromY(1);
        pulse.setToX(1.05);
        pulse.setToY(1.05);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(2);
        pulse.play();
    }

    private void shake() {
        TranslateTransition shake = new TranslateTransition(Duration.millis(55), card);
        shake.setFromX(0);
        shake.setByX(12);
        shake.setAutoReverse(true);
        shake.setCycleCount(6);
        shake.setOnFinished(e -> card.setTranslateX(0));
        shake.play();
    }

    /** In flashcard mode the next card is already showing: keep the feedback briefly visible. */
    private void feedbackFlash() {
        feedback.setVisible(true);
        PauseTransition wait = new PauseTransition(Duration.millis(1400));
        String shown = feedback.getText();
        wait.setOnFinished(e -> {
            if (feedback.getText().equals(shown) && !answered) {
                feedback.setVisible(false);
            }
        });
        wait.play();
    }
}
