package model;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Classe représentant une liste de mot dans laquelle seront tirés les mots lors de la partie
 */
public class WordList {

    /**
     * Le titre de la wordlist
     */
    private String title;

    /**
     * La liste de mot
     */
    private List<String> words;

    /**
     * Constructeur par défaut d'une wordlist
     */
    public WordList(String title) {
        this.title = title;
        words = new ArrayList<>();
    }

    /**
     * Constructeur permettant de créer une wordlist et de lui donner directement une
     * list de mots
     * @param title Le titre de la wordlist
     * @param words les mots de la wordlists
     */
    public WordList(String title, List<String> words) {
        this(title);
        this.words = words;
    }

    /**
     * Constructeur par copie d'une wordlist existante
     * @param wordlist La wordlist que l'on veut copier
     */
    public WordList(String title, WordList wordlist) {
        this(title);
        words.addAll(wordlist.words);
    }

    /**
     * Permet d'ajouter un mot dans la liste de mots
     * @param word le mot que l'on souhaite ajouter
     */
    public void addWord(String word) {
        words.add(word);
    }

    /**
     * Permet d'ajouter des mots dans la liste de mots
     * @param words la liste de mots que l'on souhaite ajouter
     */
    public void addWords(List<String> words) {this.words.addAll(words);}

    /**
     * Permet de retirer un mot dans la liste
     * @param word Le mot que l'on souhaite retirer de la wordlist
     * @throws IllegalArgumentException Si le mot n'est pas dans la liste
     */
    public void removeWord(String word) {
        if (words.contains(word)) {
            words.remove(word);
        }
        else{
            throw new IllegalArgumentException("Le mot que l'on souhaite retirer n'est pas dans la liste.");
        }
    }

    /**
     * Donne le titre de la wordlist
     * @return Le titre de la wordlist
     */
    public String getTitle() {
        return title;
    }

    /**
     * Change le titre
     * @param title Le nouveau titre
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Donne la liste de mots de la wordlist
     * @return La liste de mots
     */
    public List<String> getWords() {
        return words;
    }

    /**
     * Sauvegarde la wordlist dans le dossier /resources/wordlists au format JSON
     */
    public void saveWordList(){
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String path = "src/main/resources/wordlists/";
        Map<String, Object> wordListData = new HashMap<>();
        wordListData.put("title", title);
        wordListData.put("words", words);
        try (FileWriter writer = new FileWriter(  path + title + ".json")) {
            gson.toJson(wordListData,writer);
            System.out.println("Wordlist sauvegardée avec succès dans 'wordlist.json'.");
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de la wordlist : " + e.getMessage());
        }
    }

    /**
     * Sauvegarde la wordlist dans le dossier passé en paramètre au format JSON
     */
    public void saveWordListInDirectory(String filepath){
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Map<String, Object> wordListData = new HashMap<>();
        wordListData.put("title", title);
        wordListData.put("words", words);
        try (FileWriter writer = new FileWriter(filepath)) {
            gson.toJson(wordListData,writer);
            System.out.println("Wordlist sauvegardée avec succès dans 'wordlist.json'.");
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de la wordlist : " + e.getMessage());
        }
    }

    /**
     * Sauvegarde la wordlist dans le dossier /resources/wordlistsTests au format JSON
     */
    public void saveWordListTest(){
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String path = "src/main/resources/wordlistsTests/";
        Map<String, Object> wordListData = new HashMap<>();
        wordListData.put("title", title);
        wordListData.put("words", words);
        try (FileWriter writer = new FileWriter(  path + title + ".json")) {
            gson.toJson(wordListData,writer);
            System.out.println("Wordlist sauvegardée avec succès dans 'wordlist.json'.");
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de la wordlist : " + e.getMessage());
        }
    }

    /**
     * Génére une wordlist à partir du fichier JSON correspondant
     * @return La wordlist chargée depuis le fichier JSON
     */
    public static WordList loadWordList(String filepath) {
        Gson gson = new GsonBuilder().create();
        try (FileReader reader = new FileReader(filepath)) {
            WordList wordList = gson.fromJson(reader,WordList.class);
            return wordList;

        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de la wordlist : " + e.getMessage());
            return null;
        }
    }

    /**
     * Change l'ensemble des mots de la wordlist
     * @param words Le nouvel ensemble de mots de la wordlist
     */
    public void setWords(List<String> words) {
        this.words.clear();
        this.words = words;
    }
}
