package app.vocab.ui;

import app.vocab.App;
import app.vocab.model.Deck;
import app.vocab.model.Session;
import app.vocab.model.Word;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

/** Results after a practice session. */
public class SummaryScreen {
    private final App app;
    private final Session session;

    public SummaryScreen(App app, Session session) {
        this.app = app;
        this.session = session;
    }

    public Parent build() {
        Theme th = app.theme();
        Deck deck = session.getDeck();
        String[] colors = th.deckColors(deck.getColor());
        int score = session.scorePercent();

        ProgressRing ring = new ProgressRing(170, score / 100.0, Color.web(colors[1]),
                Color.web(colors[0]), th.color("text"), "correct");

        String title = score == 100 ? "Perfect score!" : score >= 90 ? "Amazing!"
                : score >= 70 ? "Great job!" : score >= 50 ? "Good effort!" : "Keep practicing!";
        String subtitle = "You got " + session.getCorrect() + " of " + session.getTotal()
                + " right on the first try.";

        HBox tiles = new HBox(14,
                tile("Correct", session.getCorrect(), "success"),
                tile("To review", session.getMistakes().size(), "danger"),
                tile("Moved up a box", session.getMovedUp(), "info"));
        tiles.setMaxWidth(640);

        VBox page = new VBox(18, ring, Ui.label(title, "h1"), Ui.label(subtitle, "subtext"), tiles);
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(48, 36, 40, 36));

        List<Word> mistakes = session.getMistakes();
        if (!mistakes.isEmpty()) {
            VBox list = new VBox(6);
            for (Word w : mistakes) {
                Label term = Ui.label(w.getTerm(), "h3");
                Label translation = Ui.label(w.getTranslation());
                translation.setStyle("-fx-text-fill: " + colors[1] + "; -fx-font-weight: bold;");
                HBox row = new HBox(10, term, Ui.label("→", "muted"), translation);
                row.setAlignment(Pos.CENTER_LEFT);
                row.getStyleClass().add("word-row");
                list.getChildren().add(row);
            }
            VBox card = new VBox(12, Ui.label("Words to review", "h2"), list);
            card.getStyleClass().add("card");
            card.setMaxWidth(640);
            page.getChildren().add(card);
        }

        HBox buttons = new HBox(12);
        buttons.setAlignment(Pos.CENTER);
        if (!mistakes.isEmpty()) {
            Label retry = Ui.pill("Practice these " + mistakes.size() + " again", "primary",
                    () -> app.startPractice(deck, session.getMode(), List.copyOf(mistakes)));
            retry.getStyleClass().add("pill-big");
            buttons.getChildren().add(retry);
        }
        Label again = Ui.pill("Practice again", mistakes.isEmpty() ? "primary" : "secondary",
                () -> app.startPractice(deck, session.getMode(),
                        Session.pickWords(deck, app.today(), false)));
        again.getStyleClass().add("pill-big");
        Label back = Ui.pill("Back to deck", "secondary", () -> app.showDeck(deck));
        back.getStyleClass().add("pill-big");
        Label home = Ui.pill("Home", "secondary", app::showHome);
        home.getStyleClass().add("pill-big");
        buttons.getChildren().addAll(again, back, home);
        page.getChildren().add(buttons);

        StackPane center = new StackPane(page);
        ScrollPane scroll = new ScrollPane(center);
        scroll.setFitToWidth(true);
        return scroll;
    }

    private VBox tile(String title, int value, String kind) {
        Label number = Ui.label(String.valueOf(value), "big-number");
        number.setStyle("-fx-text-fill: -" + kind + ";");
        Label label = Ui.label(title);
        label.setStyle("-fx-text-fill: -" + kind + ";");
        VBox tile = new VBox(2, number, label);
        tile.getStyleClass().add("tile");
        tile.setStyle("-fx-background-color: -" + kind + "-soft;");
        tile.setAlignment(Pos.CENTER);
        HBox.setHgrow(tile, Priority.ALWAYS);
        tile.setPrefWidth(200);              // same starting width, so all tiles grow equally
        tile.setMaxWidth(Double.MAX_VALUE);
        return tile;
    }
}
