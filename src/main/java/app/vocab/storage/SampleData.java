package app.vocab.storage;

import app.vocab.model.Deck;
import app.vocab.model.Library;

/** Two small decks so the app isn't empty the first time it opens. */
public final class SampleData {

    private SampleData() {
    }

    public static Library create() {
        Library library = new Library();

        Deck french = new Deck("Everyday French", "English", "French", "purple");
        french.addWord("house", "maison", "My house is near the school.");
        french.addWord("dog", "chien", "The dog is sleeping.");
        french.addWord("book", "livre", "I am reading a good book.");
        french.addWord("water", "eau", "Can I have some water?");
        french.addWord("friend", "ami, amie", "She is my best friend.");
        french.addWord("school", "école", "School starts at eight.");
        french.addWord("to eat", "manger", "We eat at noon.");
        french.addWord("tomorrow", "demain", "See you tomorrow!");
        french.addWord("city", "ville", "Paris is a big city.");
        french.addWord("apple", "pomme", "An apple a day.");
        french.addWord("to learn", "apprendre", "I like to learn new words.");
        french.addWord("beautiful", "beau, belle", "What a beautiful day.");
        library.addDeck(french);

        Deck spanish = new Deck("Travel Spanish", "English", "Spanish", "orange");
        spanish.addWord("airport", "aeropuerto", "The airport is far away.");
        spanish.addWord("ticket", "billete", "One ticket, please.");
        spanish.addWord("beach", "playa", "Let's go to the beach.");
        spanish.addWord("train", "tren", "The train leaves at nine.");
        spanish.addWord("street", "calle", "Turn into this street.");
        spanish.addWord("left", "izquierda", "Turn left at the corner.");
        spanish.addWord("right", "derecha", "The hotel is on the right.");
        spanish.addWord("breakfast", "desayuno", "Breakfast is at seven.");
        spanish.addWord("the bill", "la cuenta", "Can we have the bill?");
        spanish.addWord("thank you", "gracias", "Thank you very much!");
        library.addDeck(spanish);

        return library;
    }
}
