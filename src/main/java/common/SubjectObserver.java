package common;

import java.sql.SQLException;

/**
 * Classe implémentée par les vues qui permettent de les mettres à jour lorsque le modele
 * a été modifié
 */
public interface SubjectObserver {

    /**
     * Permet de notifier les observateurs afin qu'ils se mettent à jour
     * lorsque le modele est modifié
     */
    public void update();
}
