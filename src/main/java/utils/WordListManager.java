package utils;

import model.Observable;
import model.WordList;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe permettant de gérer l'ensemble des WordLists afin de faciliter les interactions avec ces
 * dernières
 */
public class WordListManager extends Observable {

    /**
     * Collection des wordlists
     */
    private List<WordList> wordlists;

    private static WordListManager instance = new WordListManager();

    /**
     * Constructeur par défaut
     */
    private WordListManager() {
        wordlists = new ArrayList<>();
        loadAllSavedWordlists();
        notifyObservers();
    }

    /**
     * Permet de récupèrer la liste des titres des wordlists connues par le WordListManager
     * @return La liste des titres du wordlist manager
     */
    public List<String> getTitles(){
        ArrayList<String> titles = new ArrayList<>();
        for(WordList wordlist : wordlists){
            titles.add(wordlist.getTitle());
        }
        return titles;
    }

    /**
     * Donne l'instance unique de WordListManager
     * @return L'instance de WordListManager
     */
    public static WordListManager getInstance() {
        return instance;
    }

    /**
     * Donne la liste des wordlists
     * @return La liste des wordlists
     */
    public List<WordList> getWordlists(){
        return wordlists;
    }

    /**
     * Charge toutes les wordlists sauvegardées dans le dossier src/main/resources/wordlists
     * dans le WordListManager
     */
    public void loadAllSavedWordlists(){
        wordlists.clear();
        File wordlistDirectory = new File("src/main/resources/wordlists/");
        File[] files = wordlistDirectory.listFiles();
        for (File file : files) {
            String filePath = wordlistDirectory.getPath() + '/' +  file.getName();
            WordList wl = WordList.loadWordList(filePath);
            wordlists.add(wl);
        }
        notifyObservers();
    }

    /**
     * Charge toutes les wordlists sauvegardées dans le dossier src/main/resources/wordlists
     * dans le WordListManager
     */
    public void loadAllSavedWordlistsTest(){
        File wordlistDirectory = new File("src/main/resources/wordlistsTests/");
        File[] files = wordlistDirectory.listFiles();
        for (File file : files) {
            String filePath = wordlistDirectory.getPath() + '/' +  file.getName();
            WordList wl = WordList.loadWordList(filePath);
            wordlists.add(wl);
        }
        notifyObservers();
    }

    /**
     * Vérifie si il existe une liste avec ce titre dans le WordListManager
     * @param title Le titre que l'on veut vérifier
     * @return Vrai si une liste avec ce nom existe déjà, faux sinon
     */
    public boolean containWordListWithThisTitle(String title){
        for(WordList wordlist : wordlists){
            if(wordlist.getTitle().equals(title)){
                return true;
            }
        }
        return false;
    }

    /**
     * Ajoute une nouvelle wordlist dans la liste de wordlists
     * @param title Nom de la nouvelle wordlist
     * @throw IllegalArgumentException S'il existe déjà une wordlsit avec ce nom.
     */
    public void addWordlist(String title){
        if(!containWordListWithThisTitle(title)){
            System.out.println("Blablabla");
            wordlists.add(new WordList(title));
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("Une wordlist avec ce titre existe déjà.");
        }
    }

    /**
     * Ajoute une nouvelle wordlist dans la liste de wordlists
     * @param title Nom de la nouvelle wordlist
     * @param words Les mots initiaux de la nouvelle wordlist
     */
    public void addWordlist(String title, List<String> words){
        if(!containWordListWithThisTitle(title)){
            wordlists.add(new WordList(title,words));
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("Une wordlist avec ce titre existe déjà.");
        }
    }

    /**
     * Ajoute la wordlist dans le WordListManager
     * @param wordlist La wordlist que l'on veut ajouter
     */
    public void addWordlist(WordList wordlist){
        if(!wordlists.contains(wordlist)){
            wordlists.add(wordlist);
            notifyObservers();
        }
    }

    /**
     * Récupère la wordlist correspondant au titre passé en paramètre
     * @param title Le titre dont on veut la wordlist correspondante
     * @return La wordlist correspondante
     * @throw IllegalArgumentException Si aucune wordlist ne correspond au titre donné en paramètre
     */
    public WordList getWordList(String title){
        if(!containWordListWithThisTitle(title)){
            throw new IllegalArgumentException("Il n'y a pas de wordlist avec ce titre: " + title + ".");
        }
        else{
            for(WordList wl : wordlists){
                if(wl.getTitle().equals(title)){
                    return wl;
                }
            }
        }
        return null;
    }

    /**
     * Vérifie que le mot passé en paramètre soit un mot valide.
     * C'est-à-dire qu'il ne contienne pas d'espace, aucun caractère spécial et qu'il ne soit pas
     * vide ou nul
     * @param word Le mot sur lequel on fait les vérifications
     * @return Vrai si le mot est valide, faux sinon
     */
    public static boolean isValidWord(String word){
        if(word == null || word.isEmpty()){
            return false;
        }
        else{
            return word.matches("[a-zA-Zéèçàêâô]+");
        }
    }

    /**
     * Ajoute un mot dans la wordlist
     * @param wordlist La wordlist dans laquelle on ajoute un mot
     * @param word Le mot que l'on veut ajouter dans la wordlist
     * @throw IllegalArgumentException Si le mot que l'on veut ajouter est invalide ou que la wordlist dans
     * laquelle on veut ajouter le mot n'existe pas
     */
    public void addWord(WordList wordlist, String word){
        if(!wordlists.contains(wordlist)){
            throw new IllegalArgumentException("La wordlist dans laquelle on essaie d'ajouter un mot n'existe pas.");
        }
        if(isValidWord(word)){
            if(wordlist.getWords().contains(word)){
                throw new IllegalArgumentException("Ce mot est déja présent dans la liste de mot.");
            }
            wordlist.addWord(word);
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("Le mot que l'on essaye d'ajouter est invalide.");
        }
    }

    /**
     * Supprime le mot de la wordlist
     * @param wordlist La wordlist dans laquelle on va supprimer le mot
     * @param word Le mot que l'on veut supprimer
     * @throw IllegalArgumentException Si le mot n'est pas dans la wordlist
     */
    public void removeWord(WordList wordlist, String word){
        if(wordlist.getWords().contains(word)){
            wordlist.removeWord(word);
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("Le mot que l'on essaye de supprimer n'est pas dans la wordlist.");
        }
    }

    /**
     * Retire la wordlist de la liste des wordlists
     * @param title Le titre de la wordlist que l'on essaye de supprimer
     * @throw IllegalArgumentException Si on essaye de supprimer une wordlist qui ne
     * fait pas partie de la liste
     */
    public void removeWordlist(String title){
        if(containWordListWithThisTitle(title)){
            for(WordList wl : wordlists){
                if(wl.getTitle().equals(title)){
                    wordlists.remove(wl);
                }
            }
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("La wordlist que l'on essaye de supprimer n'existe pas.");
        }
    }

    /**
     * Permet de retirer une wordlist du WordListManager
     * @param wordlist La wordlist que l'on veut supprimer
     */
    public void removeWordlist(WordList wordlist){
        if(wordlists.contains(wordlist)){
            wordlists.remove(wordlist);
        }
        else{
            throw new IllegalArgumentException("La wordlist que l'on veut supprimé n'existe pas.");
        }
    }

    /**
     * Sauvegarde la wordlist
     * @param wordlist La wordlist que l'on veut sauvegarder
     * @throw IllegalArgumentException Si la wordlist que l'on veut sauvegarder n'existe pas
     */
    public void saveWordlist(WordList wordlist){
        if(!wordlists.contains(wordlist)){
            throw new IllegalArgumentException("La wordlist que l'on veut sauvegarder n'existe pas.");
        }
        else{
            wordlist.saveWordList();
            notifyObservers();
        }
    }

    /**
     * Permet de supprimer la wordlist
     * @param wordlist La wordlist que l'on veut supprimer
     */
    public void deleteWordList(WordList wordlist){
        if(wordlists.contains(wordlist)){
            WordListManager.getInstance().getWordList(wordlist.getTitle());
            removeWordlist(wordlist);
            File file = new File("src/main/resources/wordlists/" + wordlist.getTitle() + ".json");
            if(file.exists()){
                if(!file.delete()){
                   throw new RuntimeException("Erreur, la wordlist n'a pas pu être supprimée.");
                }
                else{
                    notifyObservers();
                }
            }
        }
    }

    /**
     * Met à jour les mots de la wordlist par rapport à celle que le WordListManager connaît
     * @param wordList La wordlist à partir de laquelle on met à jour ses mots
     */
    public void updateWordList(WordList wordList){
        for(WordList wl : wordlists){
            if(wl.getTitle().equals(wordList.getTitle())){
                wl.setTitle(wordList.getTitle());
                wl.setWords(wordList.getWords());
            }
        }
        notifyObservers();
    }
}
