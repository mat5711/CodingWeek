package model;

import java.util.ArrayList;

/**
 * Classe abstraite représentant une collection d'éléments (mots ou chemins de fichiers).
 * Cette classe fournit des méthodes communes pour gérer une collection d'éléments.
 */
public abstract class CollectionList {

    /**
     * Le titre de la collection
     */
    protected String title;

    /**
     * La liste des items de la liste
     */
    protected ArrayList<String> items;

    /**
     * Constructeur pour initialiser le titre et la liste d'éléments.
     *
     * @param title Le titre de la collection.
     */
    public CollectionList(String title) {
        this.title = title;
        this.items = new ArrayList<>();
    }

    /**
     * Constructeur qui permet de directement instancier l'object avec une liste d'items passé
     * en paramètre
     * @param title Le titre
     * @param items la liste d'item avec laquelle instancier la liste
     */
    public CollectionList(String title, ArrayList<String> items) {
        this.title = title;
        this.items = items;
    }

    /**
     * Constructeur copie d'une CollectionList existante
     * @param collectionList La collectionList que l'on veut copier
     */
    public CollectionList(CollectionList collectionList) {
        this.title = collectionList.title;
        this.items = new ArrayList<>(collectionList.items);
    }

    /**
     * Ajoute un item à la collection.
     *
     * @param item L'item' à ajouter.
     */
    public void addWord(String item) {
        items.add(item);
    }

    /**
     * Retire un item de la collection.
     *
     * @param item L'item à retirer.
     * @throws IllegalArgumentException Si l'item n'est pas dans la liste.
     */
    public void removeWord(String item) {
        if (items.contains(item)) {
            items.remove(item);
        } else {
            throw new IllegalArgumentException("L'item que l'on souhaite retirer n'est pas dans la liste.");
        }
    }

    /**
     * Récupère le titre de la collection.
     *
     * @return Le titre de la collection.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Définit le titre de la collection.
     *
     * @param title Le nouveau titre de la collection.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Récupère la liste des éléments de la collection.
     *
     * @return La liste des éléments.
     */
    public ArrayList<String> getItems() {
        return items;
    }

    /**
     * Ajoute un élément dans la collection.
     *
     * @param item L'élément à ajouter dans la collection.
     */
    public void addItem(String item) {
        items.add(item);
    }

    /**
     * Retire un élément de la collection.
     *
     * @param item L'élément à retirer de la collection.
     */
    public void removeItem(String item) {
        items.remove(item);
    }

    /**
     * Permet de modifier tous les items d'un coup d'une collection
     * @param items Les nouveaux items
     */
    public void setItems(ArrayList<String> items) {
        this.items = items;
    }

    /**
     * Méthode abstraite permettant de sauvegarder la collection dans un fichier au format JSON.
     * Chaque sous-classe doit implémenter cette méthode pour la sérialisation de ses éléments.
     *
     * @param filepath Le chemin du fichier où la collection sera sauvegardée.
     */
    public abstract void saveCollection(String filepath);

    /**
     * Sauvegarde la collection dans un fichier JSON.
     * La collection sera automatiquement sauvegardée dans le dossier approprié :
     * - WordList dans le dossier "wordlists"
     * - ImageList dans le dossier "imagelists"
     */
    public abstract void saveCollection();
}