package model;

import javax.smartcardio.Card;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Team implements Serializable {
    private static final long serialVersionUID = 2L;

    private String name;
    private CardType teamColor;
    private List<Player> players;
    private Player spymaster;

    /**
     * On a par défaut équipe bleue = 1, équipe rouge = 2
     */
    int id;

    /**
     * Correspond aux cartes qui peuvent être posées par l'équipe sur le plateau.
     */
    private int amountOfCards;


    public Team(String name, List<Player> players, CardType teamColor) {
        this.name = name;
        this.players = players;
        this.teamColor = teamColor;
        this.spymaster = players.stream()
                .filter(Player::isSpymaster)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No spymaster in team"));
        this.players.forEach(player -> player.setTeam(this));
        this.amountOfCards = -1;
        this.id = teamColor == CardType.BLUE_AGENT ? 1 : (teamColor == CardType.RED_AGENT ? 2 : -1);
    }

    /**
     * Crée une team basique fonctionnelle
     *
     * @param teamColor
     */
    public Team(CardType teamColor) {
        this("Default", new ArrayList<>(List.of(new Player("NoName", true))), teamColor);
    }

    public void setAmountOfCards(int amountOfCards) {
        this.amountOfCards = amountOfCards;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public int getId() {
        return id;
    }

    public CardType getTeamColor() {
        return teamColor;
    }

    public int getAmountOfCards() {
        return amountOfCards;
    }
}
