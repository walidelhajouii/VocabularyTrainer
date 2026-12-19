package app.vocab.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static app.vocab.model.AnswerChecker.Result.ALMOST;
import static app.vocab.model.AnswerChecker.Result.CORRECT;
import static app.vocab.model.AnswerChecker.Result.WRONG;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AnswerCheckerTest {

    @ParameterizedTest(name = "{0} vs {1} -> {2}")
    @CsvSource(delimiter = '|', value = {
            "maison      | maison           | CORRECT",
            "  MAISON!   | maison           | CORRECT",
            "ecole       | école            | CORRECT",
            "amie        | ami, amie        | CORRECT",
            "run         | to run           | CORRECT",
            "to run      | run              | CORRECT",
            "la cuenta   | la cuenta        | CORRECT",
            "maisn       | maison           | ALMOST",
            "aeropuero   | aeropuerto       | ALMOST",
            "chat        | chien            | WRONG",
            "eua         | eau              | WRONG",
            "''          | maison           | WRONG",
    })
    void check(String typed, String expected, AnswerChecker.Result result) {
        assertEquals(result, AnswerChecker.check(typed, expected));
    }

    @ParameterizedTest
    @CsvSource({"kitten,sitting,3", "flaw,lawn,2", "same,same,0", "'',abc,3"})
    void distance(String a, String b, int expected) {
        assertEquals(expected, AnswerChecker.distance(a, b));
    }

    @org.junit.jupiter.api.Test
    void options() {
        assertEquals(java.util.List.of("car", "automobile", "auto"),
                AnswerChecker.options("car, automobile; auto"));
        assertEquals(WRONG, AnswerChecker.check("x", "car"));
        assertEquals(CORRECT, AnswerChecker.check("Auto", "car / auto"));
        assertEquals(ALMOST, AnswerChecker.check("automobil", "car, automobile"));
    }
}
