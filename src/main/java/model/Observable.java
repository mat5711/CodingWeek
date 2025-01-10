package model;

import common.SubjectObserver;

import java.util.ArrayList;
import java.util.Iterator;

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
        try {
            observators.remove(observator);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Retire tous les observateurs ayant une certaine classe
     * @param la classe en question
     */
    public void removeObserverByClass(Class<?> clazz) {
       // System.out.println("Observable.removeObserverByClass");
        Iterator<SubjectObserver> iterator = observators.iterator();
        while (iterator.hasNext()) {
            SubjectObserver observator = iterator.next();
            if (clazz.isInstance(observator)) {
                iterator.remove();
            }
        }
    }
    /**
     * Notifie les observateurs
     */
    public void notifyObservers() {
        // iterate on a copy of the list to avoid ConcurrentModificationException
        ArrayList<SubjectObserver> observatorsCopy = new ArrayList<>(this.observators);

        for (SubjectObserver observator : observatorsCopy) {
            observator.update();
        }
    }

    /**
     * Récupère les observers
     */
    public ArrayList<SubjectObserver> getObservators() {
        return observators;
    }
}
