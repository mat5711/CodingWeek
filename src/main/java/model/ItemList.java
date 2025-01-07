package model;

/**
 * Classe abstraite représentant les données du jeu qui seront jouée. En l'occurance une liste de mot
 * ou une list d'image
 */
public abstract class ItemList {

    /**
     * Le titre de la wordlist
     */
    protected String title;

    protected ItemList(String title) {
        this.title = title;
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
}
