package utils;

import model.WordList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class WordListManagerTest {

    WordListManager wordListManager;

    @BeforeEach
    void setUp() {
        wordListManager = WordListManager.getInstance();
        wordListManager.clearWordlists();
        wordListManager.loadAllSavedWordlistsTest();
    }

    @Test
    void testLoadWordLists() {
        assertEquals(wordListManager.getTitles().size(), 2);
        assertEquals(wordListManager.getTitles().get(0),"Prenoms");
        assertEquals(wordListManager.getTitles().get(1),"Animaux");
        assertEquals(wordListManager.getWordlists().size(),2);
        WordList prenoms = wordListManager.getWordlists().get(0);
        assertEquals(prenoms.getTitle(), "Prenoms");
        assertEquals(prenoms.getWords().size(), 4);
        assertEquals(prenoms.getWords().get(0),"Mathieu");
    }

    @Test
    public void testAddValidWordlist() {
        ArrayList<String> objets = new ArrayList<>();
        objets.add("Prise");
        objets.add("Multiprise");
        wordListManager.addWordlist("Objets", objets);
        assertEquals(wordListManager.getWordlists().size(), 3);
        assertEquals(wordListManager.getWordlists().get(2).getTitle(),"Objets");
    }

    @Test
    public void testAddInvalidWordlist() {
        assertThrows(IllegalArgumentException.class,()->wordListManager.addWordlist("Prenoms"));
    }

    @Test
    public void testIsValidWord1(){
        assertTrue(wordListManager.isValidWord("blablabla"));
    }

    @Test
    public void testIsValidWord2(){
        assertFalse(wordListManager.isValidWord("blabla bla"));
    }

    @Test
    public void testIsValidWord3(){
        assertTrue(wordListManager.isValidWord("qsfgnjqpkejbgqkbeg"));
    }

    @Test
    public void testIsValidWord4(){
        assertFalse(wordListManager.isValidWord("bla&bl"));
    }

    @Test
    public void testAddValidWord(){
        WordList prenom = wordListManager.getWordlists().get(0);
        assertEquals(prenom.getWords().size(),4);
        wordListManager.addWord(prenom,"blabla");
        assertEquals(prenom.getWords().size(),5);
        assertEquals(prenom.getWords().get(4),"blabla");
    }

    @Test
    public void testAddInvalidWord(){
        WordList prenom = wordListManager.getWordlists().get(0);
        assertThrows(IllegalArgumentException.class,()->wordListManager.addWord(prenom,"bla(bla"));
    }

    @Test
    public void testAddValidWordOnInvalidWordList(){
        WordList a = new WordList("blabla");
        assertThrows(IllegalArgumentException.class,()->wordListManager.addWord(a,"blabla"));
    }

    @Test
    public void testRemoveValidWordlist(){
        assertEquals(wordListManager.getWordlists().size(),2);
        assertEquals(wordListManager.getWordlists().get(0).getTitle(),"Prenoms");
        wordListManager.removeWordlist("Prenoms");
        assertEquals(wordListManager.getWordlists().size(),1);
        assertTrue(!wordListManager.getTitles().contains("Prenoms"));
    }

    @Test
    public void testRemoveInvalidWordlist(){
        assertThrows(IllegalArgumentException.class,()->wordListManager.removeWordlist("blabla"));
    }

    @Test
    public void testGetValidWordlist(){
        WordList prenom = wordListManager.getWordlists().get(0);
        assertEquals(wordListManager.getWordList("Prenoms"),prenom);
    }

    @Test
    public void testGetInvalidWordlist(){
        assertThrows(IllegalArgumentException.class,()->wordListManager.getWordList("blabla"));
    }

    @Test
    public void testSaveInvalidWordlist(){
        assertThrows(IllegalArgumentException.class,()->wordListManager.saveWordlist(new WordList("blabla")));
    }

//    @Test
//    public void testSaveValidWordlist(){
//        ArrayList<String> jours = new ArrayList<>();
//        jours.add("Lundi");
//        jours.add("Mardi");
//        jours.add("Mercredi");
//        wordListManager.addWordlist("Jours",jours);
//        WordList jour = wordListManager.getWordList("Jours");
//        wordListManager.saveWordlist(jour);
//    }

}