package utils;

import model.CollectionList;
import model.WordList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class CollectionListManagerTest {

    CollectionListManager collectionListManager;

    @BeforeEach
    void setUp() {
        collectionListManager = CollectionListManager.getInstance();
        collectionListManager.getCollectionLists().clear();
        collectionListManager.loadAllSavedWordlistsTest();
    }

    @Test
    void testLoadWordLists() {
        assertEquals(collectionListManager.getTitles().size(), 5);
        assertTrue(collectionListManager.getTitles().contains("Prenoms"));
        assertTrue(collectionListManager.getTitles().contains("Animaux"));
        assertEquals(collectionListManager.getCollectionLists().size(),5);
    }

    @Test
    public void testAddValidWordlist() {
        ArrayList<String> objets = new ArrayList<>();
        objets.add("Prise");
        objets.add("Multiprise");
        collectionListManager.addWordlist("Objets", objets);
        assertEquals(collectionListManager.getCollectionLists().size(), 6);
        assertEquals(collectionListManager.getCollectionLists().get(5).getTitle(),"Objets");
    }

    @Test
    public void testAddInvalidWordlist() {
        assertThrows(IllegalArgumentException.class,()-> collectionListManager.addWordlist("Prenoms"));
    }

    @Test
    public void testIsValidWord1(){
        assertTrue(collectionListManager.isValidWord("blablabla"));
    }

    @Test
    public void testIsValidWord2(){
        assertFalse(collectionListManager.isValidWord("blabla bla"));
    }

    @Test
    public void testIsValidWord3(){
        assertTrue(collectionListManager.isValidWord("qsfgnjqpkejbgqkbeg"));
    }

    @Test
    public void testIsValidWord4(){
        assertFalse(collectionListManager.isValidWord("bla&bl"));
    }

    @Test
    public void testAddValidWord(){
        WordList prenom = (WordList) collectionListManager.getCollectionLists().get(0);
        assertEquals(prenom.getItems().size(),4);
        collectionListManager.addWord(prenom,"blabla");
        assertEquals(prenom.getItems().size(),5);
        assertEquals(prenom.getItems().get(4),"blabla");
    }

    @Test
    public void testAddInvalidWord(){
        CollectionList prenom = collectionListManager.getCollectionLists().get(0);
        assertThrows(IllegalArgumentException.class,()-> collectionListManager.addWord((WordList) prenom,"bla(bla"));
    }

    @Test
    public void testAddValidWordOnInvalidWordList(){
        WordList a = new WordList("blabla");
        assertThrows(IllegalArgumentException.class,()-> collectionListManager.addWord(a,"blabla"));
    }

    @Test
    public void testRemoveValidWordlist(){
        assertEquals(collectionListManager.getCollectionLists().size(),5);
        collectionListManager.removeCollectionlist("Animaux");
        assertEquals(collectionListManager.getCollectionLists().size(),3);
    }

    @Test
    public void testRemoveInvalidWordlist(){
        assertThrows(IllegalArgumentException.class,()-> collectionListManager.removeCollectionlist("blabla"));
    }

    @Test
    public void testGetInvalidWordlist(){
        assertThrows(IllegalArgumentException.class,()-> collectionListManager.getCollection("blabla"));
    }

    @Test
    public void testSaveInvalidWordlist(){
        assertThrows(IllegalArgumentException.class,()-> collectionListManager.saveCollection(new WordList("blabla")));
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