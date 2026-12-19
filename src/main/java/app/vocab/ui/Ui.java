package app.vocab.ui;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/** Small helpers to build common controls with less code. */
public final class Ui {

    private Ui() {
    }

    public static Label label(String text, String... styleClasses) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    /** A rounded button. style: "primary", "secondary", "success" or "danger". */
    public static Label pill(String text, String style, Runnable action) {
        Label pill = label(text, "pill", "pill-" + style);
        pill.setOnMouseClicked(e -> action.run());
        pill.setMinWidth(Region.USE_PREF_SIZE);
        return pill;
    }

    public static Label link(String text, Runnable action) {
        Label link = label(text, "link");
        link.setOnMouseClicked(e -> action.run());
        return link;
    }

    public static Label dangerLink(String text, Runnable action) {
        Label link = label(text, "link-danger");
        link.setOnMouseClicked(e -> action.run());
        return link;
    }

    /** A small colored label, e.g. "8 due". */
    public static Label chip(String text, String background, String foreground) {
        Label chip = label(text, "chip");
        chip.setStyle("-fx-background-color: " + background + "; -fx-text-fill: " + foreground + ";");
        chip.setMinWidth(Region.USE_PREF_SIZE);
        return chip;
    }

    public static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    public static String plural(int n, String word) {
        return n + " " + word + (n == 1 ? "" : "s");
    }
}
