package app.vocab.ui;

import app.vocab.App;
import app.vocab.model.Deck;
import app.vocab.model.Leitner;
import app.vocab.model.Session;
import app.vocab.model.Word;
import app.vocab.storage.CsvIO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.List;

/** One deck: start practicing, see the learning boxes, and edit the words. */
public class DeckScreen {
    private final App app;
    private final Deck deck;
    private boolean onlyDue = true;
    private Word editing;              // the word being edited, or null when adding

    private VBox page;
    private TextField termField;
    private TextField translationField;
    private TextField exampleField;

    public DeckScreen(App app, Deck deck) {
        this.app = app;
        this.deck = deck;
    }

    public Parent build() {
        page = new VBox(20);
        page.setPadding(new Insets(24, 36, 40, 36));
        page.setMaxWidth(1100);
        refresh();
        StackPane center = new StackPane(page);
        center.setAlignment(Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(center);
        scroll.setFitToWidth(true);
        // Don't let the word field grab focus, which would scroll to the bottom
        javafx.application.Platform.runLater(() -> {
            scroll.requestFocus();
            scroll.setVvalue(0);
        });
        return scroll;
    }

    private void refresh() {
        page.getChildren().setAll(header(), practiceCard(), boxesCard(), wordsCard());
    }

    // ================= Header =================

    private Node header() {
        Theme th = app.theme();
        String[] colors = th.deckColors(deck.getColor());
        Circle circle = new Circle(32, Color.web(colors[0]));
        Label code = Ui.label(deck.languageBadge());
        code.setStyle("-fx-text-fill: " + colors[1] + "; -fx-font-weight: bold;");
        StackPane badge = new StackPane(circle, code);

        String languages = deck.getFromLanguage().isEmpty() ? ""
                : deck.getFromLanguage() + " → " + deck.getToLanguage() + " · ";
        VBox titles = new VBox(2, Ui.label(deck.getName(), "h1"),
                Ui.label(languages + Ui.plural(deck.getWords().size(), "word")
                        + " · " + deck.masteredCount() + " mastered", "subtext"));

        HBox row = new HBox(16, badge, titles, Ui.spacer(),
                Ui.pill("Edit deck", "secondary", () -> DeckDialog.open(app, deck)),
                Ui.pill("Import CSV", "secondary", this::importCsv),
                Ui.pill("Export CSV", "secondary", this::exportCsv),
                Ui.dangerLink("Delete", this::deleteDeck));
        row.setAlignment(Pos.CENTER_LEFT);
        return new VBox(14, Ui.link("‹  All decks", app::showHome), row);
    }

    // ================= Practice =================

    private Node practiceCard() {
        Theme th = app.theme();
        int due = deck.dueCount(app.today());
        Label title = Ui.label("Practice", "h2");
        String hint = deck.getWords().isEmpty() ? "Add words below to start practicing."
                : due > 0 ? Ui.plural(due, "word") + " due today."
                : "Nothing due today. You can still practice all words.";

        HBox scope = new HBox(6);
        Label dueButton = Ui.pill("Due words (" + due + ")", "secondary", () -> setOnlyDue(true));
        Label allButton = Ui.pill("All words (" + deck.getWords().size() + ")", "secondary",
                () -> setOnlyDue(false));
        (onlyDue && due > 0 ? dueButton : allButton).getStyleClass().add("pill-selected");
        scope.getChildren().addAll(dueButton, allButton);

        HBox head = new HBox(12, new VBox(2, title, Ui.label(hint, "subtext")), Ui.spacer(), scope);
        head.setAlignment(Pos.CENTER_LEFT);

        HBox modes = new HBox(14,
                modeCard(Icons.cards(th.color("primary")), "Flashcards",
                        "Flip the card and say if you knew it.", Session.Mode.FLASHCARDS),
                modeCard(Icons.keyboard(th.color("primary")), "Type it",
                        "Type the translation. Small typos are OK.", Session.Mode.TYPING),
                modeCard(Icons.choices(th.color("primary")), "Multiple choice",
                        "Pick the right answer from four.", Session.Mode.CHOICE));

        VBox card = new VBox(16, head, modes);
        card.getStyleClass().add("card");
        return card;
    }

    private void setOnlyDue(boolean value) {
        onlyDue = value;
        refresh();
    }

    private Node modeCard(Node icon, String title, String text, Session.Mode mode) {
        StackPane iconBox = new StackPane(icon);
        iconBox.setMinSize(56, 56);
        iconBox.setMaxSize(56, 56);
        iconBox.setStyle("-fx-background-color: -primary-soft; -fx-background-radius: 16;");
        Label description = Ui.label(text, "subtext", "small");
        description.setWrapText(true);
        VBox card = new VBox(10, iconBox, Ui.label(title, "h3"), description);
        card.getStyleClass().add("mode-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefWidth(240);
        card.setOnMouseClicked(e -> app.startPractice(deck, mode,
                Session.pickWords(deck, app.today(), onlyDue)));
        return card;
    }

    // ================= Leitner boxes =================

    private Node boxesCard() {
        Theme th = app.theme();
        int[] counts = deck.boxCounts();
        int max = 1;
        for (int c : counts) {
            max = Math.max(max, c);
        }
        String[] names = {"New / tricky", "Getting there", "Good", "Strong", "Mastered"};

        HBox columns = new HBox(14);
        columns.setAlignment(Pos.BOTTOM_LEFT);
        for (int box = 1; box <= Leitner.BOXES; box++) {
            int count = counts[box - 1];
            double height = 14 + 96.0 * count / max;
            Region bar = new Region();   // fills the column's width by itself
            bar.setMinHeight(height);
            bar.setPrefHeight(height);
            bar.setMaxWidth(Double.MAX_VALUE);
            bar.setStyle("-fx-background-color: " + toHex(th.boxColor(box)) + "; -fx-background-radius: 12;");
            Label number = Ui.label(String.valueOf(count), "h2");
            int days = Leitner.intervalDays(box);
            Label every = Ui.label(days == 1 ? "every day" : "every " + days + " days", "subtext", "small");
            VBox column = new VBox(6, number, bar, Ui.label("Box " + box + " · " + names[box - 1], "small"),
                    every);
            column.setAlignment(Pos.BOTTOM_LEFT);
            HBox.setHgrow(column, Priority.ALWAYS);
            column.setMaxWidth(Double.MAX_VALUE);
            columns.getChildren().add(column);
        }

        Label explanation = Ui.label("Each right answer moves a word up one box. A wrong answer sends it"
                + " back to box 1. Higher boxes come back less often.", "subtext");
        explanation.setWrapText(true);
        VBox card = new VBox(14, new VBox(2, Ui.label("Learning boxes", "h2"), explanation), columns);
        card.getStyleClass().add("card");
        return card;
    }

    // ================= Words =================

    private Node wordsCard() {
        Theme th = app.theme();
        termField = new TextField(editing == null ? "" : editing.getTerm());
        termField.setPromptText(deck.getFromLanguage().isEmpty() ? "Word" : deck.getFromLanguage());
        translationField = new TextField(editing == null ? "" : editing.getTranslation());
        translationField.setPromptText(deck.getToLanguage().isEmpty() ? "Translation" : deck.getToLanguage());
        exampleField = new TextField(editing == null ? "" : editing.getExample());
        exampleField.setPromptText("Example sentence (optional)");
        HBox.setHgrow(termField, Priority.ALWAYS);
        HBox.setHgrow(translationField, Priority.ALWAYS);
        HBox.setHgrow(exampleField, Priority.ALWAYS);
        exampleField.setPrefWidth(320);
        for (TextField field : List.of(termField, translationField, exampleField)) {
            field.setOnAction(e -> saveWord());
        }

        HBox form = new HBox(10, termField, translationField, exampleField,
                Ui.pill(editing == null ? "+ Add" : "Save", "primary", this::saveWord));
        form.setAlignment(Pos.CENTER_LEFT);
        if (editing != null) {
            form.getChildren().add(Ui.link("Cancel", () -> {
                editing = null;
                refresh();
            }));
        }

        Label tip = Ui.label("Tip: write several right answers with commas, like \"ami, amie\".",
                "muted", "small");
        VBox list = new VBox(6);
        if (deck.getWords().isEmpty()) {
            Label empty = Ui.label("No words yet. Add your first one above, or import a CSV file.",
                    "subtext");
            empty.setPadding(new Insets(16, 0, 8, 0));
            list.getChildren().add(empty);
        }
        for (Word word : deck.getWords()) {
            list.getChildren().add(wordRow(word, th));
        }

        VBox card = new VBox(12, Ui.label("Words (" + deck.getWords().size() + ")", "h2"), form, tip, list);
        card.getStyleClass().add("card");
        if (editing != null) {
            termField.requestFocus();
        }
        return card;
    }

    private Node wordRow(Word word, Theme th) {
        Label term = Ui.label(word.getTerm(), "h3");
        term.setMinWidth(Region.USE_PREF_SIZE);
        Label arrow = Ui.label("→", "muted");
        Label translation = Ui.label(word.getTranslation());
        translation.setStyle("-fx-font-size: 15px;");
        HBox words = new HBox(10, term, arrow, translation);
        words.setAlignment(Pos.CENTER_LEFT);
        VBox text = new VBox(2, words);
        if (!word.getExample().isEmpty()) {
            text.getChildren().add(Ui.label(word.getExample(), "subtext", "small"));
        }
        HBox.setHgrow(text, Priority.ALWAYS);

        Color boxColor = th.boxColor(word.getBox());
        String soft = Theme.mix(toHex(boxColor), th.hex("card"), th.isNight() ? 0.6 : 0.75);
        String strong = th.isNight() ? toHex(boxColor) : Theme.mix(toHex(boxColor), "#000000", 0.45);
        Label box = Ui.chip("Box " + word.getBox(), soft, strong);

        HBox row = new HBox(14, text, box,
                Ui.link("Edit", () -> {
                    editing = word;
                    refresh();
                }),
                Ui.dangerLink("Delete", () -> {
                    deck.removeWord(word.getId());
                    if (editing == word) {
                        editing = null;
                    }
                    app.save();
                    refresh();
                    app.toast("Deleted “" + word.getTerm() + "”.", "info");
                }));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("word-row");
        return row;
    }

    private void saveWord() {
        String term = termField.getText();
        String translation = translationField.getText();
        if (term.isBlank() || translation.isBlank()) {
            app.toast("Type both the word and its translation.", "error");
            (term.isBlank() ? termField : translationField).requestFocus();
            return;
        }
        if (editing == null) {
            deck.addWord(term, translation, exampleField.getText());
            app.save();
            refresh();
            termField.requestFocus();   // ready for the next word
        } else {
            editing.setTerm(term);
            editing.setTranslation(translation);
            editing.setExample(exampleField.getText());
            editing = null;
            app.save();
            refresh();
            app.toast("Word saved.", "info");
        }
    }

    // ================= Deck actions =================

    private void importCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Import words into " + deck.getName());
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("CSV or text files", "*.csv", "*.txt", "*.tsv"),
                new FileChooser.ExtensionFilter("All files", "*.*"));
        File file = chooser.showOpenDialog(app.stage());
        if (file == null) {
            return;
        }
        try {
            List<CsvIO.Row> rows = CsvIO.read(file.toPath());
            int added = 0;
            for (CsvIO.Row row : rows) {
                boolean exists = deck.getWords().stream()
                        .anyMatch(w -> w.getTerm().equalsIgnoreCase(row.term()));
                if (!exists) {
                    deck.addWord(row.term(), row.translation(), row.example());
                    added++;
                }
            }
            app.save();
            refresh();
            app.toast(added == 0 ? "No new words found in that file."
                    : "Imported " + Ui.plural(added, "word") + ".", added == 0 ? "info" : "success");
        } catch (IOException e) {
            app.toast("Couldn't read that file.", "error");
        }
    }

    private void exportCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export " + deck.getName());
        chooser.setInitialFileName(deck.getName().replaceAll("[\\\\/:*?\"<>|]", "") + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV file", "*.csv"));
        File file = chooser.showSaveDialog(app.stage());
        if (file == null) {
            return;
        }
        try {
            CsvIO.write(file.toPath(), deck);
            app.toast("Exported " + Ui.plural(deck.getWords().size(), "word") + ".", "success");
        } catch (IOException e) {
            app.toast("Couldn't save the file.", "error");
        }
    }

    private void deleteDeck() {
        app.confirm("Delete this deck?",
                "“" + deck.getName() + "” and its " + Ui.plural(deck.getWords().size(), "word")
                        + " will be deleted. Tip: export it as CSV first if you want a backup.",
                "Delete deck", () -> {
                    app.library().removeDeck(deck.getId());
                    app.save();
                    app.showHome();
                    app.toast("Deck deleted.", "info");
                });
    }

    static String toHex(Color c) {
        return String.format("#%02x%02x%02x", Math.round(c.getRed() * 255),
                Math.round(c.getGreen() * 255), Math.round(c.getBlue() * 255));
    }
}
