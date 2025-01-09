package common.sql.services;

import common.sql.DataManager;
import model.WordList;

import java.util.ArrayList;
import java.util.List;

/**
 * Service pour gérer les opérations liées aux listes de mots (WordList) dans la base de données.
 * Ce service permet de récupérer, sauvegarder, supprimer et vérifier l'existence de WordLists.
 *
 * Utilise le gestionnaire de données {@link DataManager} pour interagir avec la base de données.
 */
public class WordListService {
    private static DataManager manager = DataManager.getInstance();

    public WordListService() {
        manager = DataManager.getInstance();
    }

    /**
     * Récupère toutes les listes de mots (WordLists) de la base de données.
     *
     * @return Une liste contenant toutes les WordLists de la base de données.
     */
    private static List<WordList> getAllWordList() {
        return manager.fetch(WordList.class);
    }



    /**
     * Récupère une liste de mots (WordList) par son titre.
     *
     * @param title Le titre de la liste de mots à rechercher.
     * @return L'objet WordList correspondant au titre, ou {@code null} si aucun n'est trouvé.
     */
    public static WordList getWordListByTitle(String title) {
        List<WordList> wordLists = getAllWordList();
        for (WordList wordList : wordLists) {
            if (wordList.getTitle().equals(title)) {
                return wordList;
            }
        }
        return null;
    }




    /**
     * Vérifie si une liste de mots (WordList) avec un titre donné existe déjà dans la base de données.
     *
     * @param title Le titre de la liste de mots à vérifier.
     * @return {@code true} si une liste de mots avec ce titre existe, {@code false} sinon.
     */
    public static boolean alreadyContains(String title) {
        List<WordList> wordLists = getAllWordList();
        for (WordList wordList : wordLists) {
            if (wordList.getTitle().equals(title)) {
                return true;
            }
        }
        return false;
    }


    /**
     * Récupère les titres de toutes les listes de mots dans la base de données.
     *
     * @return Une liste contenant tous les titres des WordLists.
     */
    public static List<String> getAllWordListTitles() {
        List<WordList> wordLists = getAllWordList();
        List<String> titles = new ArrayList<>();
        for (WordList wordList : wordLists) {
            titles.add(wordList.getTitle());
        }
        return titles;
    }

    /**
     * Sauvegarde une nouvelle liste de mots (WordList) dans la base de données.
     *
     * @param wordList L'objet WordList à sauvegarder.
     */
    public static void saveWordList(WordList wordList) {
        manager.save(wordList);
    }


    /**
     * Supprime une liste de mots (WordList) de la base de données.
     * La suppression est effectuée en utilisant l'ID de la WordList.
     *
     * @param wordList L'objet WordList à supprimer.
     */
    public static void deleteWordList(WordList wordList) {
        //Long id = wordList.getId();
        //manager.delete(WordList.classgit, id);
    }



}

