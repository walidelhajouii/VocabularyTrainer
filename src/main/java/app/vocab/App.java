package app.vocab;

import app.vocab.model.Deck;
import app.vocab.model.Library;
import app.vocab.model.Session;
import app.vocab.model.Word;
import app.vocab.storage.Storage;
import app.vocab.ui.Confetti;
import app.vocab.ui.DeckScreen;
import app.vocab.ui.HomeScreen;
import app.vocab.ui.PracticeScreen;
import app.vocab.ui.SummaryScreen;
import app.vocab.ui.Theme;
import app.vocab.ui.Ui;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The application: holds the data, switches screens and shows popups and messages. */
public class App extends Application {

    private final Storage storage = Storage.forCurrentUser();
    private Library library;
    private Theme theme;
    private Stage stage;

    private final StackPane root = new StackPane();
    private final StackPane screenLayer = new StackPane();
    private final StackPane modalLayer = new StackPane();
    private final StackPane toastLayer = new StackPane();
    private final Confetti confetti = new Confetti();

    private Supplier<Parent> currentScreen;
    private Consumer<KeyEvent> keyHandler;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        library = storage.load();
        theme = Theme.of(library.getTheme());

        toastLayer.setMouseTransparent(true);
        toastLayer.setPickOnBounds(false);
        toastLayer.setAlignment(Pos.BOTTOM_CENTER);
        toastLayer.setPadding(new Insets(0, 0, 28, 0));
        modalLayer.setVisible(false);
        root.getChildren().addAll(screenLayer, confetti, modalLayer, toastLayer);
        root.setStyle(theme.rootStyle());

        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(App.class.getResource("styles.css").toExternalForm());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::onKey);

        stage.setTitle("Vocabulary Trainer");
        stage.setMinWidth(980);
        stage.setMinHeight(700);
        try (InputStream icon = App.class.getResourceAsStream("icon.png")) {
            if (icon != null) {
                stage.getIcons().add(new Image(icon));
            }
        } catch (IOException ignored) {
            // the app works fine without an icon
        }
        stage.setScene(scene);
        showHome();
        stage.show();
    }

    // ================= Data =================

    public Library library() { return library; }

    public Theme theme() { return theme; }

    public Stage stage() { return stage; }

    public LocalDate today() {
        String fake = System.getProperty("vocab.today"); // for screenshots and testing
        return fake != null ? LocalDate.parse(fake) : LocalDate.now();
    }

    public void save() {
        try {
            storage.save(library);
        } catch (IOException e) {
            toast("Couldn't save: " + e.getMessage(), "error");
        }
    }

    // ================= Screens =================

    public void showHome() {
        show(() -> new HomeScreen(this).build(), null);
    }

    public void showDeck(Deck deck) {
        show(() -> new DeckScreen(this, deck).build(), null);
    }

    public void startPractice(Deck deck, Session.Mode mode, List<Word> words) {
        if (words.isEmpty()) {
            toast("Add some words to this deck first.", "error");
            return;
        }
        if (mode == Session.Mode.CHOICE && deck.getWords().size() < 4) {
            toast("Multiple choice needs at least 4 words in the deck.", "error");
            return;
        }
        Session session = new Session(deck, words, mode, today(), new Random());
        PracticeScreen screen = new PracticeScreen(this, session);
        show(screen::build, screen::onKey);
    }

    public void showSummary(Session session) {
        save();
        SummaryScreen screen = new SummaryScreen(this, session);
        show(screen::build, null);
        if (session.scorePercent() >= 70) {
            celebrate();
        }
    }

    private void show(Supplier<Parent> screen, Consumer<KeyEvent> keys) {
        currentScreen = screen;
        keyHandler = keys;
        closeModal();
        confetti.clear();
        Parent node = screen.get();
        screenLayer.getChildren().setAll(node);
        FadeTransition fade = new FadeTransition(Duration.millis(220), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private void onKey(KeyEvent event) {
        if (modalLayer.isVisible()) {
            if (event.getCode() == KeyCode.ESCAPE) {
                closeModal();
                event.consume();
            }
            return;
        }
        if (keyHandler != null) {
            keyHandler.accept(event);
        }
    }

    public void toggleTheme() {
        theme = Theme.of(theme.isNight() ? "sunny" : "night");
        library.setTheme(theme.name());
        root.setStyle(theme.rootStyle());
        save();
        if (currentScreen != null) {
            screenLayer.getChildren().setAll(currentScreen.get());
        }
    }

    // ================= Popups and messages =================

    public void showModal(Node content) {
        Region dim = new Region();
        dim.getStyleClass().add("dim");
        dim.setOnMouseClicked(e -> closeModal());
        StackPane holder = new StackPane(content);
        holder.setPickOnBounds(false);
        holder.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        modalLayer.getChildren().setAll(dim, holder);
        modalLayer.setVisible(true);
        FadeTransition fade = new FadeTransition(Duration.millis(150), modalLayer);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    public void closeModal() {
        modalLayer.setVisible(false);
        modalLayer.getChildren().clear();
    }

    /** A yes/no question in a friendly popup. */
    public void confirm(String title, String message, String yesLabel, Runnable onYes) {
        VBox box = new VBox(10);
        box.getStyleClass().add("modal");
        box.setPrefWidth(420);
        Label text = Ui.label(message, "subtext");
        text.setWrapText(true);
        HBox buttons = new HBox(10, Ui.spacer(),
                Ui.pill("Cancel", "secondary", this::closeModal),
                Ui.pill(yesLabel, "danger", () -> {
                    closeModal();
                    onYes.run();
                }));
        buttons.setPadding(new Insets(12, 0, 0, 0));
        box.getChildren().addAll(Ui.label(title, "h2"), text, buttons);
        showModal(box);
    }

    /** A message at the bottom. kind: "info", "success" or "error". */
    public void toast(String message, String kind) {
        Label label = Ui.label(message, "toast");
        if (!"info".equals(kind)) {
            label.getStyleClass().add("toast-" + kind);
        }
        label.setMaxWidth(Region.USE_PREF_SIZE);
        toastLayer.getChildren().setAll(label);
        label.setTranslateY(30);
        label.setOpacity(0);
        TranslateTransition up = new TranslateTransition(Duration.millis(200), label);
        up.setToY(0);
        FadeTransition in = new FadeTransition(Duration.millis(200), label);
        in.setToValue(1);
        PauseTransition wait = new PauseTransition(Duration.millis(2600));
        FadeTransition out = new FadeTransition(Duration.millis(300), label);
        out.setToValue(0);
        up.play();
        SequentialTransition sequence = new SequentialTransition(in, wait, out);
        sequence.setOnFinished(e -> toastLayer.getChildren().remove(label));
        sequence.play();
    }

    public void celebrate() {
        confetti.burst(theme.confettiColors());
    }
}
