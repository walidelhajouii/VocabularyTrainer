package app.vocab.ui;

import app.vocab.App;
import app.vocab.model.Deck;
import app.vocab.model.Session;
import app.vocab.storage.CsvIO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.time.LocalTime;
import java.util.List;

/** The start screen: greeting, totals and a card for every deck. */
public class HomeScreen {
    private static final double CARD_W = 330;

    private final App app;

    public HomeScreen(App app) {
        this.app = app;
    }

    public Parent build() {
        Theme th = app.theme();
        VBox page = new VBox(22);
        page.setPadding(new Insets(30, 36, 40, 36));

        // ----- Header -----
        int hour = LocalTime.now().getHour();
        String greeting = hour < 12 ? "Good morning!" : hour < 18 ? "Good afternoon!" : "Good evening!";
        int due = app.library().totalDue(app.today());
        String subtitle = app.library().getDecks().isEmpty() ? "Create a deck to start learning."
                : due == 0 ? "All caught up. Want to practice anyway?"
                : Ui.plural(due, "word") + " to review today. Let's go!";
        VBox titles = new VBox(2, Ui.label(greeting, "h1"), Ui.label(subtitle, "subtext"));
        HBox header = new HBox(10, titles, Ui.spacer(),
                Ui.pill("Import CSV", "secondary", this::importCsv),
                Ui.pill(th.isNight() ? "☀ Sunny" : "☾ Night", "secondary", app::toggleTheme),
                Ui.pill("+ New deck", "primary", () -> DeckDialog.open(app, null)));
        header.setAlignment(Pos.CENTER_LEFT);

        // ----- Totals -----
        HBox tiles = new HBox(14,
                tile("Words", app.library().totalWords(), "info"),
                tile("Due today", due, "warn"),
                tile("Mastered", app.library().totalMastered(), "success"));

        // ----- Decks -----
        FlowPane decks = new FlowPane(18, 18);
        for (Deck deck : app.library().getDecks()) {
            decks.getChildren().add(deckCard(deck));
        }
        decks.getChildren().add(addCard());

        page.getChildren().addAll(header, tiles, Ui.label("Your decks", "h2"), decks);
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        return scroll;
    }

    private VBox tile(String title, int value, String kind) {
        VBox tile = new VBox(2);
        tile.getStyleClass().add("tile");
        tile.setStyle("-fx-background-color: -" + kind + "-soft;");
        Label number = Ui.label(String.valueOf(value), "big-number");
        number.setStyle("-fx-text-fill: -" + kind + ";");
        Label label = Ui.label(title);
        label.setStyle("-fx-text-fill: -" + kind + ";");
        tile.getChildren().addAll(number, label);
        HBox.setHgrow(tile, Priority.ALWAYS);
        tile.setPrefWidth(200);              // same starting width, so all tiles grow equally
        tile.setMaxWidth(Double.MAX_VALUE);
        return tile;
    }

    private VBox deckCard(Deck deck) {
        Theme th = app.theme();
        String[] colors = th.deckColors(deck.getColor());

        // Badge with the language codes
        Circle circle = new Circle(26, javafx.scene.paint.Color.web(colors[0]));
        Label code = Ui.label(deck.languageBadge());
        code.setStyle("-fx-text-fill: " + colors[1] + "; -fx-font-weight: bold; -fx-font-size: 12px;");
        StackPane badge = new StackPane(circle, code);

        Label name = Ui.label(deck.getName(), "h3");
        name.setWrapText(true);
        String languages = deck.getFromLanguage().isEmpty() ? ""
                : " · " + deck.getFromLanguage() + " → " + deck.getToLanguage();
        Label info = Ui.label(Ui.plural(deck.getWords().size(), "word") + languages, "subtext", "small");
        info.setWrapText(true);
        VBox names = new VBox(3, name, info);
        HBox.setHgrow(names, Priority.ALWAYS);

        ProgressRing ring = new ProgressRing(62, deck.progress(),
                javafx.scene.paint.Color.web(colors[1]), javafx.scene.paint.Color.web(colors[0]),
                th.color("text"), null);
        HBox top = new HBox(14, badge, names, ring);
        top.setAlignment(Pos.CENTER_LEFT);

        int due = deck.dueCount(app.today());
        Label status = deck.getWords().isEmpty()
                ? Ui.chip("No words yet", th.hex("input"), th.hex("subtext"))
                : due > 0 ? Ui.chip(due + " due today", th.hex("warn-soft"), th.hex("warn"))
                : Ui.chip("All caught up ✓", th.hex("success-soft"), th.hex("success"));
        Label mastered = Ui.label(deck.masteredCount() + " mastered", "subtext", "small");
        HBox middle = new HBox(10, status, mastered);
        middle.setAlignment(Pos.CENTER_LEFT);

        Label practice = Ui.pill("Practice", "primary", () -> app.startPractice(
                deck, Session.Mode.FLASHCARDS, Session.pickWords(deck, app.today(), true)));
        practice.setStyle("-fx-background-color: " + colors[1] + "; -fx-text-fill: "
                + (th.isNight() ? th.hex("bg") : "#ffffff") + ";");
        HBox bottom = new HBox(10, practice, Ui.pill("Open", "secondary", () -> app.showDeck(deck)));

        VBox card = new VBox(16, top, middle, bottom);
        card.getStyleClass().addAll("card", "deck-card");
        card.setPrefWidth(CARD_W);
        card.setOnMouseClicked(e -> app.showDeck(deck));
        practice.setOnMouseClicked(e -> {
            e.consume(); // don't also open the deck
            app.startPractice(deck, Session.Mode.FLASHCARDS, Session.pickWords(deck, app.today(), true));
        });
        return card;
    }

    private VBox addCard() {
        Label plus = Ui.label("+", "h1");
        plus.setStyle("-fx-text-fill: -primary;");
        VBox card = new VBox(4, plus, Ui.label("New deck", "h3"),
                Ui.label("Make a word list for any subject", "subtext", "small"));
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("add-card");
        card.setPrefSize(CARD_W, 196);
        card.setOnMouseClicked(e -> DeckDialog.open(app, null));
        return card;
    }

    /** Import a CSV file as a new deck named after the file. */
    private void importCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Import a word list");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("CSV or text files", "*.csv", "*.txt", "*.tsv"),
                new FileChooser.ExtensionFilter("All files", "*.*"));
        File file = chooser.showOpenDialog(app.stage());
        if (file == null) {
            return;
        }
        try {
            List<CsvIO.Row> rows = CsvIO.read(file.toPath());
            if (rows.isEmpty()) {
                app.toast("No words found. Use: term, translation, example", "error");
                return;
            }
            String unique = uniqueName(file.getName().replaceFirst("\\.[^.]+$", ""));
            Deck deck = new Deck(unique, "", "", "teal");
            rows.forEach(r -> deck.addWord(r.term(), r.translation(), r.example()));
            app.library().addDeck(deck);
            app.save();
            app.toast("Imported " + Ui.plural(rows.size(), "word") + " into " + unique + ".", "success");
            app.showDeck(deck);
        } catch (IOException e) {
            app.toast("Couldn't read that file.", "error");
        }
    }

    private String uniqueName(String base) {
        String name = base;
        int i = 2;
        while (true) {
            String candidate = name;
            boolean taken = app.library().getDecks().stream()
                    .anyMatch(d -> d.getName().equalsIgnoreCase(candidate));
            if (!taken) {
                return name;
            }
            name = base + " " + i++;
        }
    }
}
