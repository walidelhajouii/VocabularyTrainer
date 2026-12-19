package app.vocab.model;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Checks typed answers in a friendly way:
 * case, extra spaces and punctuation don't matter, a translation can list
 * several right answers ("car, automobile"), and a small typo is "almost right".
 */
public final class AnswerChecker {

    public enum Result { CORRECT, ALMOST, WRONG }

    private AnswerChecker() {
    }

    public static Result check(String typed, String expected) {
        String answer = normalize(typed);
        if (answer.isEmpty()) {
            return Result.WRONG;
        }
        Result best = Result.WRONG;
        for (String option : options(expected)) {
            String target = normalize(option);
            if (answer.equals(target) || stripAccents(answer).equals(stripAccents(target))) {
                return Result.CORRECT;
            }
            if (distance(answer, target) <= allowedTypos(target)) {
                best = Result.ALMOST;
            }
        }
        return best;
    }

    /** "car, automobile; auto" -> [car, automobile, auto] */
    public static List<String> options(String expected) {
        return Arrays.stream(expected.split("[,;/]"))
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String lower = text.toLowerCase(Locale.ROOT).strip();
        lower = lower.replaceAll("\\(.*?\\)", " ");          // "(to) run" -> "run"
        lower = lower.replaceAll("[\\p{Punct}&&[^'-]]", " "); // keep apostrophes and hyphens
        lower = lower.replaceAll("^(to|the|a|an) ", "");      // "to run" == "run"
        return lower.replaceAll("\\s+", " ").strip();
    }

    static String stripAccents(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    static int allowedTypos(String target) {
        if (target.length() <= 3) {
            return 0;
        }
        return target.length() <= 7 ? 1 : 2;
    }

    /** Levenshtein distance: the number of single-letter edits between two words. */
    static int distance(String a, String b) {
        int[] previous = new int[b.length() + 1];
        int[] current = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            previous[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                current[j] = Math.min(Math.min(current[j - 1] + 1, previous[j] + 1),
                        previous[j - 1] + cost);
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[b.length()];
    }
}
