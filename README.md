# Vocabulary Trainer

A bright, friendly desktop app for learning vocabulary, written in **Java** with **JavaFX**.

Make word lists, practice with flashcards, typing or multiple choice, and let the **Leitner system** decide which words you need to see again. Words you know come back less often, and words you miss come back sooner.

![Home screen](screenshots/home.png)

## Features

- **Decks:** word lists with a name, a language pair and a color
- **Three ways to practice**
  - **Flashcards:** flip the card, then say if you knew it
  - **Type it:** type the translation. Case, accents and small typos are handled kindly ("Almost! It's spelled …").
  - **Multiple choice:** pick the right answer from four
- **Learning boxes (Leitner system):** a right answer moves a word up one of 5 boxes; a wrong answer sends it back to box 1. Box 1 comes back every day, box 5 every two weeks.
- **Smart sessions:** due words first, up to 20 per session. Missed words come back once at the end.
- **Results:** score ring, words to review, "practice these again", and confetti for a great result
- **Several right answers:** write `ami, amie` and both count
- **CSV import and export:** works with commas, semicolons (Excel) or tabs
- **Sunny and Night themes**
- **Keyboard shortcuts** for fast practice
- **Automatic saving** to your user folder

| Deck | Flashcards |
| --- | --- |
| ![Deck screen](screenshots/deck.png) | ![Flashcard](screenshots/flash-back.png) |

| Multiple choice | Results |
| --- | --- |
| ![Multiple choice](screenshots/choice.png) | ![Results with confetti](screenshots/summary.png) |

![Night theme](screenshots/home-night.png)

## Download and run (Windows)

No Java needed: the app carries its own.

1. Go to the **Releases** page of this repository (or the **Actions** tab → latest run → *Artifacts*).
2. Download `VocabularyTrainer-windows.zip` and unzip it.
3. Double-click `VocabularyTrainer.exe`.

Your words are saved in `%APPDATA%\VocabularyTrainer\library.json`.

## Build it yourself

### One-time setup (about 2 minutes)

Install Java 21 (JDK) by opening a terminal and running:

```bat
winget install EclipseAdoptium.Temurin.21.JDK
```

That's all. Maven is downloaded automatically by the included Maven Wrapper (`mvnw.cmd`), and JavaFX by Maven.

### Run from source

```bat
mvnw.cmd javafx:run
```

The first run downloads the libraries (1–2 minutes). After that it starts in seconds.

### Make the Windows app

Double-click **`build-windows.bat`**. It compiles, runs the tests, and creates:

- `dist\VocabularyTrainer\VocabularyTrainer.exe`: the app, with Java inside (about 60 MB)
- `dist\VocabularyTrainer-windows.zip`: the same folder, ready to share

### Automatic builds on GitHub

`.github/workflows/build-windows.yml` builds the Windows app on GitHub's own Windows machines on every push. To publish a release:

```bat
git tag v1.0.0
git push origin v1.0.0
```

The zip then appears on the Releases page.

### Build the Windows app on Linux or macOS

No Windows PC needed. Install the MinGW cross-compiler (`sudo apt install gcc-mingw-w64-x86-64 zip`), then:

```bash
packaging/windows-launcher/build-exe.sh
```

It downloads matching Windows and Linux JDKs (only the first time), builds a small Windows Java runtime with `jlink`, compiles a tiny 64-bit launcher (`launcher.c`) with the app icon, and puts everything in `dist/VocabularyTrainer-windows.zip` (about 40 MB).

### macOS / Linux

```bash
./mvnw javafx:run
```

## Keyboard shortcuts

| Mode | Keys |
| --- | --- |
| Flashcards | **Space** flip · **1** didn't know · **2** knew it |
| Type it | **Enter** check · **Enter** next |
| Multiple choice | **1–4** pick · **Enter** next |
| Everywhere in practice | **Esc** end |

## CSV format

```csv
term,translation,example
house,maison,My house is near the school.
friend,"ami, amie",She is my best friend.
```

The header line and the example column are optional. Semicolon-separated files from Excel and tab-separated text work too.

## Project structure

```
vocabulary-trainer/
├── pom.xml                       # Maven: JavaFX, Gson, JUnit
├── mvnw, mvnw.cmd, .mvn/         # Maven Wrapper (no Maven install needed)
├── build-windows.bat             # one-click Windows build
├── .github/workflows/            # automatic Windows build on GitHub
├── packaging/icon.ico            # app icon
└── src/
    ├── main/java/app/vocab/
    │   ├── App.java              # screens, popups, messages, themes
    │   ├── Launcher.java         # entry point for the .exe
    │   ├── model/                # Word, Deck, Leitner, AnswerChecker, Session, Library
    │   ├── storage/              # JSON saving, CSV import/export, sample decks
    │   └── ui/                   # Home, Deck, Practice and Summary screens + components
    ├── main/resources/app/vocab/ # styles.css, icon.png
    └── test/java/app/vocab/      # JUnit 5 tests
```

The `model` package has no JavaFX code, so the learning logic is tested on its own. The colors live in `Theme.java` and are passed to `styles.css` as variables, so one stylesheet serves both themes.

## Running the tests

```bat
mvnw.cmd test
```

## What I learned

- Java classes, packages, records, enums and switch expressions
- Maven, dependencies and the Maven Wrapper
- JavaFX layouts, CSS styling, Canvas drawing and animations (flip, shake, confetti)
- The Leitner system for spaced repetition
- Edit distance (Levenshtein) for typo-friendly answer checking
- Packaging a desktop app with its own Java runtime using `jpackage`
- Automatic builds with GitHub Actions
- Unit tests with JUnit 5

## License

Released under the MIT License. See [LICENSE](LICENSE).
