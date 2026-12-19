package app.vocab.ui;

import javafx.scene.paint.Color;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The two color themes. Colors are handed to the CSS file as "looked-up colors"
 * (like -primary), so the whole app changes theme by setting one style on the root.
 */
public final class Theme {

    private static final Map<String, String> SUNNY = new LinkedHashMap<>();
    private static final Map<String, String> NIGHT = new LinkedHashMap<>();

    /** Deck colors as {soft background, strong foreground} for the sunny theme. */
    private static final Map<String, String[]> DECK_COLORS = new LinkedHashMap<>();

    /** Colors of Leitner boxes 1..5, from "still learning" to "mastered". */
    private static final List<String> BOX_COLORS =
            List.of("#ff7a6b", "#ffa94d", "#ffd43b", "#5c9cff", "#2fbf71");

    static {
        SUNNY.put("bg", "#fff8ef");
        SUNNY.put("card", "#ffffff");
        SUNNY.put("card-border", "#f1e6d8");
        SUNNY.put("text", "#3b3355");
        SUNNY.put("subtext", "#7a7090");
        SUNNY.put("muted", "#b3aac4");
        SUNNY.put("primary", "#7c5cff");
        SUNNY.put("primary-hover", "#6b4bf0");
        SUNNY.put("on-primary", "#ffffff");
        SUNNY.put("primary-soft", "#efe6ff");
        SUNNY.put("input", "#fbf5ee");
        SUNNY.put("input-border", "#eadfce");
        SUNNY.put("danger", "#c4303f");
        SUNNY.put("danger-soft", "#ffe1dc");
        SUNNY.put("success", "#17784a");
        SUNNY.put("success-soft", "#d6f5e3");
        SUNNY.put("warn", "#8a5a00");
        SUNNY.put("warn-soft", "#fff0b8");
        SUNNY.put("info", "#1d5bb5");
        SUNNY.put("info-soft", "#dcecff");
        SUNNY.put("shadow", "rgba(80,60,40,0.10)");
        SUNNY.put("dim", "rgba(40,30,60,0.35)");

        NIGHT.put("bg", "#1f1b2e");
        NIGHT.put("card", "#2a2540");
        NIGHT.put("card-border", "#3a3355");
        NIGHT.put("text", "#efeaff");
        NIGHT.put("subtext", "#a9a2c4");
        NIGHT.put("muted", "#6f6890");
        NIGHT.put("primary", "#9d85ff");
        NIGHT.put("primary-hover", "#b09dff");
        NIGHT.put("on-primary", "#1f1b2e");
        NIGHT.put("primary-soft", "#3a3160");
        NIGHT.put("input", "#241f38");
        NIGHT.put("input-border", "#3a3355");
        NIGHT.put("danger", "#ff9aa5");
        NIGHT.put("danger-soft", "#4a2330");
        NIGHT.put("success", "#7fe0a8");
        NIGHT.put("success-soft", "#1c3d2c");
        NIGHT.put("warn", "#ffd66b");
        NIGHT.put("warn-soft", "#4a3b14");
        NIGHT.put("info", "#8cc1ff");
        NIGHT.put("info-soft", "#1e3352");
        NIGHT.put("shadow", "rgba(0,0,0,0.35)");
        NIGHT.put("dim", "rgba(0,0,0,0.55)");

        DECK_COLORS.put("purple", new String[]{"#ece4ff", "#6741d9"});
        DECK_COLORS.put("blue", new String[]{"#dcecff", "#1d5bb5"});
        DECK_COLORS.put("coral", new String[]{"#ffe1dc", "#c2412d"});
        DECK_COLORS.put("green", new String[]{"#d6f5e3", "#17784a"});
        DECK_COLORS.put("yellow", new String[]{"#fff0b8", "#8a5a00"});
        DECK_COLORS.put("pink", new String[]{"#ffe0f0", "#b02a6b"});
        DECK_COLORS.put("teal", new String[]{"#d2f4f1", "#0f766e"});
        DECK_COLORS.put("orange", new String[]{"#ffe7cc", "#b45309"});
    }

    private final String name;
    private final Map<String, String> colors;

    private Theme(String name, Map<String, String> colors) {
        this.name = name;
        this.colors = colors;
    }

    public static Theme of(String name) {
        return "night".equals(name) ? new Theme("night", NIGHT) : new Theme("sunny", SUNNY);
    }

    public String name() { return name; }

    public boolean isNight() { return "night".equals(name); }

    public String hex(String key) { return colors.get(key); }

    public Color color(String key) { return Color.web(colors.get(key)); }

    /** Inline style for the root: defines every -color the CSS file uses. */
    public String rootStyle() {
        StringBuilder style = new StringBuilder();
        colors.forEach((k, v) -> style.append('-').append(k).append(": ").append(v).append("; "));
        return style.toString();
    }

    /** {soft, strong} colors of a deck in this theme. */
    public String[] deckColors(String deckColor) {
        String[] pair = DECK_COLORS.getOrDefault(deckColor, DECK_COLORS.get("purple"));
        if (isNight()) {
            return new String[]{mix(pair[1], colors.get("card"), 0.55), pair[0]};
        }
        return pair;
    }

    public static List<String> deckColorNames() {
        return List.copyOf(DECK_COLORS.keySet());
    }

    public Color boxColor(int box) {
        return Color.web(BOX_COLORS.get(box - 1));
    }

    public List<Color> confettiColors() {
        return List.of(color("primary"), Color.web("#ff6b6b"), Color.web("#ffc93c"),
                Color.web("#3b82f6"), Color.web("#22c55e"), Color.web("#ec4899"), Color.web("#14b8a6"));
    }

    /** Blend color a toward color b (amount 0..1), as a hex string. */
    public static String mix(String a, String b, double amount) {
        Color ca = Color.web(a);
        Color cb = Color.web(b);
        Color c = ca.interpolate(cb, amount);
        return String.format("#%02x%02x%02x", Math.round(c.getRed() * 255),
                Math.round(c.getGreen() * 255), Math.round(c.getBlue() * 255));
    }
}
