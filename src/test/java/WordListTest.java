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
        wl.addItem("Mathieu");
        wl.addItem("Ewan");
        wl.addItem("Lancelot");
        wl.addItem("Marc");
        wl.saveCollection();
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
        List<String> words = wl.getItems();
        Assertions.assertEquals(words.size(),4);
        Assertions.assertEquals(words.get(0),"Mathieu");
        Assertions.assertEquals(words.get(1),"Ewan");
        Assertions.assertEquals(words.get(2),"Lancelot");
        Assertions.assertEquals(words.get(3),"Marc");
    }

    @Test
    public void testWords2(){
        List<String> words = wl2.getItems();
        Assertions.assertEquals(words.size(),4);
        Assertions.assertEquals(words.get(0),"Mathieu");
        Assertions.assertEquals(words.get(1),"Ewan");
        Assertions.assertEquals(words.get(2),"Lancelot");
        Assertions.assertEquals(words.get(3),"Marc");
    }

    @Test
    public void testAddWord(){
        wl.addItem("Vincent");
        assertTrue(wl.getItems().contains("Vincent"));
        Assertions.assertEquals(wl.getItems().size(),5);
    }

    @Test
    public void testRemoveWordWhenExisting(){
        assertTrue(wl.getItems().contains("Marc"));
        Assertions.assertEquals(wl.getItems().size(),4);
        wl.removeItem("Marc");
        Assertions.assertFalse(wl.getItems().contains("Marc"));
        Assertions.assertEquals(wl.getItems().size(),3);
    }

    @Test
    public void testRemoveWordWhenNotExisting(){
        Assertions.assertFalse(wl.getItems().contains("Emmanuel"));
        Assertions.assertEquals(wl.getItems().size(),4);
        Assertions.assertThrows(IllegalArgumentException.class,()->wl.removeItem("Emmanuel"));
    }

    @Test
    public void testSaveWordList() throws IOException {
        Path filePath = Paths.get("src/main/resources/wordlists/Prenoms.json");
        if(Files.exists(filePath)){
            Files.delete(filePath);
        }
        wl.saveCollection();
        assertTrue(Files.exists(filePath));
        String expectedContent = "{\n" +
                "  \"title\": \"Prenoms\",\n" +
                "  \"items\": [\n" +
                "    \"Mathieu\",\n" +
                "    \"Ewan\",\n" +
                "    \"Lancelot\",\n" +
                "    \"Marc\"\n" +
                "  ]\n" +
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
        wl.saveCollection();
        WordList loadedWl = WordList.loadWordList(filePath.toString());
        assertEquals(loadedWl.getTitle(),"Prenoms");
        assertEquals(loadedWl.getItems().size(),4);
        assertEquals(loadedWl.getItems().get(0),"Mathieu");
        assertEquals(loadedWl.getItems().get(1),"Ewan");
        assertEquals(loadedWl.getItems().get(2),"Lancelot");
        assertEquals(loadedWl.getItems().get(3),"Marc");
    }
}