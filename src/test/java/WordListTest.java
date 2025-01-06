import model.WordList;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de test pour la wordlist
 */
class WordListTest {
    private WordList wl;
    private WordList wl2;

    @BeforeEach
    void setUp() {
        wl = new WordList("Prenoms");
        wl.addWord("Mathieu");
        wl.addWord("Ewan");
        wl.addWord("Lancelot");
        wl.addWord("Marc");
        wl.saveWordList();
        wl2 = new WordList("Prenoms_copie",wl);
    }

    @Test
    public void testTitle1(){
        Assertions.assertEquals(wl.getTitle(),"Prenoms");
    }

    @Test
    public void testTitle2(){
        Assertions.assertEquals(wl2.getTitle(),"Prenoms_copie");
    }

    @Test
    public void testWords1(){
        List<String> words = wl.getWords();
        Assertions.assertEquals(words.size(),4);
        Assertions.assertEquals(words.get(0),"Mathieu");
        Assertions.assertEquals(words.get(1),"Ewan");
        Assertions.assertEquals(words.get(2),"Lancelot");
        Assertions.assertEquals(words.get(3),"Marc");
    }

    @Test
    public void testWords2(){
        List<String> words = wl2.getWords();
        Assertions.assertEquals(words.size(),4);
        Assertions.assertEquals(words.get(0),"Mathieu");
        Assertions.assertEquals(words.get(1),"Ewan");
        Assertions.assertEquals(words.get(2),"Lancelot");
        Assertions.assertEquals(words.get(3),"Marc");
    }

    @Test
    public void testAddWord(){
        wl.addWord("Vincent");
        assertTrue(wl.getWords().contains("Vincent"));
        Assertions.assertEquals(wl.getWords().size(),5);
    }

    @Test
    public void testRemoveWordWhenExisting(){
        assertTrue(wl.getWords().contains("Marc"));
        Assertions.assertEquals(wl.getWords().size(),4);
        wl.removeWord("Marc");
        Assertions.assertFalse(wl.getWords().contains("Marc"));
        Assertions.assertEquals(wl.getWords().size(),3);
    }

    @Test
    public void testRemoveWordWhenNotExisting(){
        Assertions.assertFalse(wl.getWords().contains("Emmanuel"));
        Assertions.assertEquals(wl.getWords().size(),4);
        Assertions.assertThrows(IllegalArgumentException.class,()->wl.removeWord("Emmanuel"));
    }

    @Test
    public void testSaveWordList() throws IOException {
        Path filePath = Paths.get("src/main/resources/wordlists/Prenoms.json");
        if(Files.exists(filePath)){
            Files.delete(filePath);
        }
        wl.saveWordList();
        assertTrue(Files.exists(filePath));
        String expectedContent = "{\n" +
                "  \"words\": [\n" +
                "    \"Mathieu\",\n" +
                "    \"Ewan\",\n" +
                "    \"Lancelot\",\n" +
                "    \"Marc\"\n" +
                "  ],\n" +
                "  \"title\": \"Prenoms\"\n" +
                "}";
        String actualContent = Files.readString(filePath);
        assertEquals(expectedContent,actualContent);
    }

    @Test
    public void testLoadWordList() throws IOException {
        Path filePath = Paths.get("src/main/resources/wordlists/Prenoms.json");
        if(Files.exists(filePath)){
            Files.delete(filePath);
        }
        wl.saveWordList();
        WordList loadedWl = WordList.loadWordList(filePath.toString());
        assertEquals(loadedWl.getTitle(),"Prenoms");
        assertEquals(loadedWl.getWords().size(),4);
        assertEquals(loadedWl.getWords().get(0),"Mathieu");
        assertEquals(loadedWl.getWords().get(1),"Ewan");
        assertEquals(loadedWl.getWords().get(2),"Lancelot");
        assertEquals(loadedWl.getWords().get(3),"Marc");
    }
}