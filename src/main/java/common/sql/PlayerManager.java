package common.sql;

import model.Player;

import java.util.List;

/**
 * L'interface avec DataManager qui permet d'avoir pleins de fonctions utiles pour gérer les utilisateurs
 */
public class PlayerManager {

    public static List<Player> getAllPlayers() {
        List<Player> players = DataManager.shared().fetch(Player.class);
        return players;
    }

    public static int getNextAvailableId() {
        List<Player> players =getAllPlayers();
        int maxId = 0;
        for (Player player : players) {
            if (player.getId() > maxId) {
                maxId = player.getId();
            }
        }
        return maxId + 1;
    }

}
