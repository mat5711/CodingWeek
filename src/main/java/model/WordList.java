package model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe représentant une liste de mots dans laquelle seront tirés les mots lors de la partie.
 * Cette classe étend la classe {@link CollectionList} et permet de gérer une collection de mots.
 */
public class WordList extends CollectionList {
    /**
     * Constructeur par défaut d'une WordList avec un titre.
     *
     * @param title Le titre de la WordList.
     */
    public WordList(String title) {
        super(title);
    }

    /**
     * Constructeur permettant de créer une WordList avec un titre et une liste de mots.
     *
     * @param title Le titre de la WordList.
     */
    public WordList(String title, ArrayList<String> words) {
        super(title,words);
    }

    /**
     * Constructeur par copie d'une WordList existante.
     *
     * @param title Le titre de la nouvelle WordList.
     * @param wordlist La WordList à copier.
     */
    public WordList(String title, WordList wordlist) {
        super(title);
        items.addAll(wordlist.items);
    }

    /**
     * Sauvegarde la WordList dans un fichier JSON.
     *
     * @param filepath Le chemin du fichier où la WordList sera sauvegardée.
     */
    @Override
    public void saveCollection(String filepath) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Map<String, Object> wordListData = new HashMap<>();
        wordListData.put("title", getTitle());
        wordListData.put("items", items);

        try (FileWriter writer = new FileWriter(filepath)) {
            gson.toJson(wordListData, writer);
            System.out.println("Wordlist sauvegardée avec succès.");
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de la wordlist : " + e.getMessage());
        }
    }

    /**
     * Charge une WordList depuis un fichier JSON.
     *
     * @param filepath Le chemin du fichier à charger.
     * @return La WordList chargée depuis le fichier.
     */
    public static WordList loadWordList(String filepath) {
        Gson gson = new GsonBuilder().create();
        try (FileReader reader = new FileReader(filepath)) {
            return gson.fromJson(reader, WordList.class);
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de la wordlist : " + e.getMessage());
            return null;
        }
    }

    /**
     * Sauvegarde la collection dans un fichier JSON.
     * La collection sera automatiquement sauvegardée dans le dossier approprié :
     * - WordList dans le dossier "wordlists"
     * - ImageList dans le dossier "imagelists"
     */
    public void saveCollection(){
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Map<String, Object> collectionData = new HashMap<>();
        collectionData.put("title", title);
        collectionData.put("items", items);
        String directory = "src/main/resources/wordlists/";
        String filepath = directory + title + ".json";
        try (FileWriter writer = new FileWriter(filepath)) {
            gson.toJson(collectionData, writer);
            System.out.println("Collection sauvegardée avec succès dans '" + filepath + "'.");
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de la collection : " + e.getMessage());
        }
    }
}