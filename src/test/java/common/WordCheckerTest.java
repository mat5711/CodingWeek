package common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WordCheckerTest {

    @Test
    void testValidWords() {
        // Mots valides avec des caractères normaux
        assertTrue(WordChecker.isValidWord("Bonjour"), "Should accept standard word");
        assertTrue(WordChecker.isValidWord("mot"), "Should accept lowercase word");
        assertTrue(WordChecker.isValidWord("École"), "Should accept word with capital and accent");
    }

    @Test
    void testValidWordsWithAccents() {
        // Mots valides avec des accents ou caractères spéciaux autorisés
        assertTrue(WordChecker.isValidWord("éàçèâêë"), "Should accept word with multiple accents");
        assertTrue(WordChecker.isValidWord("élégance"), "Should accept word with é and lowercase");
        assertTrue(WordChecker.isValidWord("Àlors"), "Should accept word starting with À");
    }

    @Test
    void testInvalidWordsWithSpaces() {
        // Mots invalides contenant des espaces
        assertFalse(WordChecker.isValidWord("mot avec espace"), "Should reject word with spaces");
        assertFalse(WordChecker.isValidWord(" deux mots "), "Should reject word with leading/trailing spaces");
    }

    @Test
    void testInvalidWordsWithNumbers() {
        // Mots invalides contenant des chiffres
        assertFalse(WordChecker.isValidWord("Bonjour123"), "Should reject word with numbers");
        assertFalse(WordChecker.isValidWord("12345"), "Should reject string with only numbers");
        assertFalse(WordChecker.isValidWord("mot2mot"), "Should reject word with embedded numbers");
    }

    @Test
    void testInvalidWordsWithSpecialCharacters() {
        // Mots invalides contenant des caractères spéciaux
        assertFalse(WordChecker.isValidWord("mot@avec@symboles"), "Should reject word with @");
        assertFalse(WordChecker.isValidWord("mot-hyphens"), "Should reject word with hyphen");
        assertFalse(WordChecker.isValidWord("mot#hashtag"), "Should reject word with #");
        assertFalse(WordChecker.isValidWord("mot!exclamation"), "Should reject word with !");
    }

    @Test
    void testEmptyAndNullStrings() {
        // Chaînes vides ou nulles
        assertFalse(WordChecker.isValidWord(""), "Should reject empty string");
        assertFalse(WordChecker.isValidWord(null), "Should reject null string");
    }

    @Test
    void testEdgeCases() {
        // Cas limites
        assertTrue(WordChecker.isValidWord("é"), "Should accept single accented character");
        assertTrue(WordChecker.isValidWord("A"), "Should accept single capital letter");
        assertTrue(WordChecker.isValidWord("z"), "Should accept single lowercase letter");
        assertFalse(WordChecker.isValidWord(" "), "Should reject single space");
        assertFalse(WordChecker.isValidWord("123"), "Should reject only numbers");
    }

    @Test
    void testEdgeCases2(){
        assertTrue(WordChecker.isValidWord("œuvre"));
    }

}