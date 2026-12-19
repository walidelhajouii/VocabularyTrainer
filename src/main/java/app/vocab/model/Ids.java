package app.vocab.model;

import java.util.concurrent.ThreadLocalRandom;

/** Short random ids for decks and words, like "3f9a1c07". */
final class Ids {

    private Ids() {
    }

    /**
     * A plain random generator is enough here: these ids only need to be different
     * from each other, not secret. (UUID.randomUUID() uses a secure generator,
     * which is slower to start.)
     */
    static String newId() {
        return String.format("%08x", ThreadLocalRandom.current().nextInt());
    }
}
