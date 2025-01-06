package model;

import common.SubjectObserver;

import java.util.ArrayList;

/**
 * Classe héritée par les différentes classe qui forment le modèle afin de mettre à jour les vues
 */
public abstract class Observable {

    /**
     * La liste des observateurs
     */
    private ArrayList<SubjectObserver> observators;

    /**
     * Constructeur par défaut
     */
    public Observable() {
        observators = new ArrayList<>();
    }

    /**
     * Ajoute un observateur à la liste des observateurs
     * @param observator L'observateur que l'on veut ajouter
     */
    public void addObserver(SubjectObserver observator) {
        observators.add(observator);
    }

    /**
     * Retire l'observateur de la liste des observateurs
     * @param observator L'observateur que l'on veut retirer
     */
    public void removeObserver(SubjectObserver observator) {
        observators.remove(observator);
    }

    /**
     * Notifie les observateurs
     */
    public void notifyObservers() {
        for (SubjectObserver observator : observators) {
            observator.update();
        }
    }
}
