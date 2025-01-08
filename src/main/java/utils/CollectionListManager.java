package utils;

import model.CollectionList;
import model.ImageList;
import model.Observable;
import model.WordList;

import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Classe permettant de gérer l'ensemble des WordLists afin de faciliter les interactions avec ces
 * dernières
 */
public class CollectionListManager extends Observable {

    /**
     * Collection des wordlists
     */
    private ArrayList<CollectionList> collectionLists;

    private static CollectionListManager instance = new CollectionListManager();

    /**
     * Constructeur par défaut
     */
    private CollectionListManager() {
        collectionLists = new ArrayList<>();
        loadAllCollectionLists();
        notifyObservers();
    }

    /**
     * Permet de récupèrer la liste des titres des wordlists connues par le WordListManager
     * @return La liste des titres du wordlist manager
     */
    public List<String> getTitles(){
        ArrayList<String> titles = new ArrayList<>();
        for(CollectionList collection : collectionLists){
            titles.add(collection.getTitle());
        }
        return titles;
    }

    /**
     * Récupère les noms des titres des wordlists
     * @return La liste des titres des wordlists
     */
    public List<String> getWordsTitles(){
        ArrayList<String> wordsTitles = new ArrayList<>();
        for(CollectionList collection : collectionLists){
            if(collection instanceof WordList){
                wordsTitles.add(((WordList) collection).getTitle());
            }
        }
        return wordsTitles;
    }

    /**
     * Récupère les noms des titres des imagelists
     * @return La liste des titres des imagelists
     */
    public List<String> getImagesTitles(){
        ArrayList<String> imageTitles = new ArrayList<>();
        for(CollectionList collection : collectionLists){
            if(collection instanceof ImageList){
                imageTitles.add(((ImageList) collection).getTitle());
            }
        }
        return imageTitles;
    }

    /**
     * Donne l'instance unique de WordListManager
     * @return L'instance de WordListManager
     */
    public static CollectionListManager getInstance() {
        return instance;
    }

    /**
     * Donne la liste des wordlists
     * @return La liste des wordlists
     */
    public List<CollectionList> getCollectionLists(){
        return collectionLists;
    }

    /**
     * Charge toutes les wordlists sauvegardées dans le dossier src/main/resources/wordlists
     * dans le WordListManager
     */
    public void loadAllSavedWordlists(){
        collectionLists.clear();
        File wordlistDirectory = new File("src/main/resources/wordlists/");
        File[] files = wordlistDirectory.listFiles();
        for (File file : files) {
            String filePath = wordlistDirectory.getPath() + '/' +  file.getName();
            WordList wl = WordList.loadWordList(filePath);
            collectionLists.add(wl);
        }
        notifyObservers();
    }

    /**
     * Charge toutes les wordlists sauvegardées dans le dossier src/main/resources/wordlists
     * dans le WordListManager
     */
    public void loadAllSavedImageLists(){
        File wordlistDirectory = new File("src/main/resources/imagelists/");
        File[] files = wordlistDirectory.listFiles();
        for (File file : files) {
            String filePath = wordlistDirectory.getPath() + '/' +  file.getName();
            ImageList wl = ImageList.loadImageList(filePath);
            collectionLists.add(wl);
        }
        notifyObservers();
    }

    /**
     *
     */
    public void loadAllCollectionLists(){
        collectionLists.clear();
        loadAllSavedWordlists();
        loadAllSavedImageLists();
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
            collectionLists.add(wl);
        }
        notifyObservers();
    }

    /**
     * Vérifie si il existe une liste avec ce titre dans le WordListManager
     * @param title Le titre que l'on veut vérifier
     * @return Vrai si une liste avec ce nom existe déjà, faux sinon
     */
    public boolean containCollectionListWithThisTitle(String title){
        for(CollectionList collection : collectionLists){
            if(collection.getTitle().equals(title)){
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
        if(!containCollectionListWithThisTitle(title)){
            collectionLists.add(new WordList(title));
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("Une wordlist avec ce titre existe déjà.");
        }
    }

    /**
     * Ajoute une nouvelle wordlist dans la liste de imagelists
     * @param title Nom de la nouvelle imagelists
     * @throw IllegalArgumentException S'il existe déjà une imagelists avec ce nom.
     */
    public void addImagelist(String title){
        if(!containCollectionListWithThisTitle(title)){
            collectionLists.add(new WordList(title));
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("Une imagelist avec ce titre existe déjà.");
        }
    }

    /**
     * Ajoute une nouvelle wordlist dans la liste de wordlists
     * @param title Nom de la nouvelle wordlist
     * @param words Les mots initiaux de la nouvelle wordlist
     */
    public void addWordlist(String title, ArrayList<String> words){
        if(!containCollectionListWithThisTitle(title)){
            collectionLists.add(new WordList(title,words));
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("Une wordlist avec ce titre existe déjà.");
        }
    }

    /**
     * Ajoute une nouvelle wordlist dans la liste de imagelists
     * @param title Nom de la nouvelle imagelist
     * @param filepaths Les chemins initiaux vers les images de la nouvelle imagelist
     */
    public void addImagelist(String title, ArrayList<String> filepaths){
        if(!containCollectionListWithThisTitle(title)){
            collectionLists.add(new ImageList(title,filepaths));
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
        if(!collectionLists.contains(wordlist)){
            collectionLists.add(wordlist);
            notifyObservers();
        }
    }

    /**
     * Ajoute l'imagelist dans le CollectionListManager
     * @param imagelist L'imagelist que l'on veut ajouter
     */
    public void addImageList(ImageList imagelist){
        if(!collectionLists.contains(imagelist)){
            collectionLists.add(imagelist);
            notifyObservers();
        }
    }

    /**
     * Récupère la wordlist correspondant au titre passé en paramètre
     * @param title Le titre dont on veut la wordlist correspondante
     * @return La wordlist correspondante
     * @throw IllegalArgumentException Si aucune wordlist ne correspond au titre donné en paramètre
     */
    public CollectionList getCollection(String title){
        if(!containCollectionListWithThisTitle(title)){
            throw new IllegalArgumentException("Il n'y a pas de collection avec ce titre: " + title + ".");
        }
        else{
            for(CollectionList cl : collectionLists){
                if(cl.getTitle().equals(title)){
                    return cl;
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
        if(!collectionLists.contains(wordlist)){
            throw new IllegalArgumentException("La wordlist dans laquelle on essaie d'ajouter un mot n'existe pas.");
        }
        if(isValidWord(word)){
            if(wordlist.getItems().contains(word)){
                throw new IllegalArgumentException("Ce mot est déja présent dans la liste de mot.");
            }
            wordlist.addItem(word);
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("Le mot que l'on essaye d'ajouter est invalide.");
        }
    }

    /**
     * Ajoute une image dans l'imagelist
     * @param imagelist L'imagelist dans laquelle on ajoute une image
     * @param filepath Le chemin vers l'image que l'on veut ajouter dans l'imagelist
     * @throw IllegalArgumentException Si le chemin vers l'image que l'on veut ajouter est invalide ou que l'imagelist dans
     * laquelle on veut ajouter l'image n'existe pas
     */
    public void addImage(ImageList imagelist, String filepath){
        if(!collectionLists.contains(imagelist)){
            throw new IllegalArgumentException("La wordlist dans laquelle on essaie d'ajouter un mot n'existe pas.");
        }
        if(imagelist.getItems().contains(filepath)){
            throw new IllegalArgumentException("Ce mot est déja présent dans la liste de mot.");
        }
        imagelist.addItem(filepath);
        notifyObservers();
    }

    /**
     * Supprime le mot de la wordlist
     * @param wordlist La wordlist dans laquelle on va supprimer le mot
     * @param word Le mot que l'on veut supprimer
     * @throw IllegalArgumentException Si le mot n'est pas dans la wordlist
     */
    public void removeWord(WordList wordlist, String word){
        if(wordlist.getItems().contains(word)){
            wordlist.removeItem(word);
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("Le mot que l'on essaye de supprimer n'est pas dans la wordlist.");
        }
    }

    /**
     * Supprime l'image de l'imagelist
     * @param filepath L'imagelist dans laquelle on va supprimer l'image
     * @param filepath Le chemin vers l'image que l'on veut supprimer
     * @throw IllegalArgumentException Si l'image n'est pas dans l'imagelist
     */
    public void removeImage(ImageList imageList, String filepath){
        if(imageList.getItems().contains(filepath)){
            imageList.removeItem(filepath);
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("L'image que l'on essaye de supprimer n'est pas dans l'imagelist.");
        }
    }

    /**
     * Retire la collection de la liste des collections
     * @param title Le titre de la collection que l'on essaye de supprimer
     * @throw IllegalArgumentException Si on essaye de supprimer une collection qui ne
     * fait pas partie du CollectionListManager
     */
    public void removeCollectionlist(String title){
        if(containCollectionListWithThisTitle(title)){
            collectionLists.removeIf(collectionList -> collectionList.getTitle().equals(title));
            notifyObservers();
        }
        else{
            throw new IllegalArgumentException("La collection que l'on essaye de supprimer n'existe pas: "+title+".");
        }
    }

    /**
     * Permet de retirer une collection du CollectionListManager
     * @param collection La collection que l'on veut supprimer
     */
    public void removeCollectionlist(CollectionList collection){
        if(collectionLists.contains(collection)){
            collectionLists.remove(collection);
        }
        else{
            throw new IllegalArgumentException("La collection que l'on veut supprimé n'existe pas: " + collection.getTitle()+".");
        }
    }

    /**
     * Sauvegarde la collection
     * @param collection La collection que l'on veut sauvegarder
     * @throw IllegalArgumentException Si la collection que l'on veut sauvegarder n'existe pas
     */
    public void saveCollection(CollectionList collection){
        if(!collectionLists.contains(collection)){
            throw new IllegalArgumentException("La wordlist que l'on veut sauvegarder n'existe pas.");
        }
        else{
            collection.getItems();
            notifyObservers();
        }
    }

    /**
     * Permet de supprimer la collection
     * @param collection La collection que l'on veut supprimer
     */
    public void deleteCollection(CollectionList collection){
        if(collectionLists.contains(collection)){
            CollectionListManager.getInstance().getCollection(collection.getTitle());
            removeCollectionlist(collection);
            String directory;
            if(collection instanceof WordList){
                directory = "/wordlists/";
            }
            else{
                directory = "/imagelists/";
            }
            File file = new File("src/main/resources" + directory + collection.getTitle() + ".json");
            if(file.exists()){
                if(!file.delete()){
                   throw new RuntimeException("Erreur, la collection n'a pas pu être supprimée.");
                }
                else{
                    notifyObservers();
                }
            }
        }
    }

}
