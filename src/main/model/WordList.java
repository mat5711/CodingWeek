package main.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe représentant une liste de mot dans laquelle seront tirés les mots lors de la partie
 */
public class WordList {

    /**
     * La liste de mot
     */
    private List<String> words;

    /**
     * Constructeur par défaut d'une wordlist
     */
    public WordList() {
        words = new ArrayList<>();
    }

    /**
     * Constructeur par copie d'une wordlist existante
     * @param wordlist La wordlist que l'on veut copier
     */
    public WordList(WordList wordlist) {
        this();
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
}
