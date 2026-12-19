package app.vocab;

/**
 * Starts the app. A separate class (not extending Application) lets the app run
 * from a plain jar or a packaged .exe without "JavaFX runtime components are missing".
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
