package app.vocab.ui;

import app.vocab.App;
import app.vocab.model.Deck;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/** Popup for creating or editing a deck: name, languages and color. */
public final class DeckDialog {

    private DeckDialog() {
    }

    public static void open(App app, Deck deck) {
        Theme th = app.theme();
        boolean isNew = deck == null;
        String[] chosenColor = {isNew ? "purple" : deck.getColor()};

        TextField name = new TextField(isNew ? "" : deck.getName());
        name.setPromptText("e.g. English Unit 4");
        TextField from = new TextField(isNew ? "English" : deck.getFromLanguage());
        from.setPromptText("From, e.g. English");
        TextField to = new TextField(isNew ? "" : deck.getToLanguage());
        to.setPromptText("To, e.g. French");
        HBox languages = new HBox(10, from, Ui.label("→", "h3"), to);
        languages.setAlignment(Pos.CENTER_LEFT);

        HBox swatches = new HBox(10);
        Runnable[] drawSwatches = new Runnable[1];
        drawSwatches[0] = () -> {
            swatches.getChildren().clear();
            for (String color : Theme.deckColorNames()) {
                String[] pair = th.deckColors(color);
                Circle dot = new Circle(14, Color.web(pair[1]));
                Circle ring = new Circle(19, Color.TRANSPARENT);
                if (color.equals(chosenColor[0])) {
                    ring.setStroke(th.color("text"));
                    ring.setStrokeWidth(2);
                }
                StackPane swatch = new StackPane(ring, dot);
                swatch.setStyle("-fx-cursor: hand;");
                swatch.setOnMouseClicked(e -> {
                    chosenColor[0] = color;
                    drawSwatches[0].run();
                });
                swatches.getChildren().add(swatch);
            }
        };
        drawSwatches[0].run();

        Label error = Ui.label("", "small");
        error.setStyle("-fx-text-fill: -danger;");

        Runnable save = () -> {
            try {
                if (isNew) {
                    Deck created = new Deck(name.getText(), from.getText(), to.getText(), chosenColor[0]);
                    app.library().addDeck(created);
                    app.save();
                    app.toast("Deck created. Now add some words!", "success");
                    app.showDeck(created);
                } else {
                    String newName = name.getText().strip();
                    boolean taken = app.library().getDecks().stream()
                            .anyMatch(d -> d != deck && d.getName().equalsIgnoreCase(newName));
                    if (taken) {
                        throw new IllegalArgumentException("A deck called '" + newName + "' already exists.");
                    }
                    deck.update(newName, from.getText(), to.getText(), chosenColor[0]);
                    app.save();
                    app.toast("Deck saved.", "info");
                    app.showDeck(deck);
                }
            } catch (IllegalArgumentException e) {
                error.setText(e.getMessage());
            }
        };
        name.setOnAction(e -> save.run());
        to.setOnAction(e -> save.run());

        HBox buttons = new HBox(10, Ui.spacer(),
                Ui.pill("Cancel", "secondary", app::closeModal),
                Ui.pill(isNew ? "Create deck" : "Save", "primary", save));
        buttons.setPadding(new Insets(10, 0, 0, 0));

        VBox box = new VBox(8,
                Ui.label(isNew ? "New deck" : "Edit deck", "h2"),
                Ui.label("Name", "subtext", "small"), name,
                Ui.label("Languages (optional)", "subtext", "small"), languages,
                Ui.label("Color", "subtext", "small"), swatches,
                error, buttons);
        box.getStyleClass().add("modal");
        box.setPrefWidth(470);
        app.showModal(box);
        name.requestFocus();
    }
}
