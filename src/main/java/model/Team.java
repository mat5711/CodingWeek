package model;

import javax.smartcardio.Card;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Team implements Serializable {
    private static final long serialVersionUID = 2L;

    private String name;
    private CardType teamColor;
    private List<Player> players;

    /**
     * On a par défaut équipe bleue = 1, équipe rouge = 2
     */
    int id;

    /**
     * Correspond aux cartes qui peuvent être posées par l'équipe sur le plateau.
     */
    private int amountOfCards;


    public Team(String name, List<Player> players, CardType teamColor) {

        if (name == null) {
            throw new IllegalArgumentException("Team name cannot be null");
        }
        if (players == null) {
            throw new IllegalArgumentException("Players list cannot be null");
        }
        if (players.contains(null)) {
            throw new IllegalArgumentException("Players list cannot contain null elements");
        }
        if (teamColor == null) {
            throw new IllegalArgumentException("Team color cannot be null");
        }

        this.name = name;
        this.players = players;

        this.teamColor = teamColor;
        long spymasterCount = players.stream()
                .filter(player -> player != null && player.isSpymaster())
                .count();
        if (spymasterCount == 0) {
            throw new IllegalArgumentException("There must be at least one spymaster in a team");
        }
        this.players.forEach(player -> player.setTeam(this));
        this.amountOfCards = -1;
        this.id = teamColor == CardType.BLUE_AGENT ? 1 : (teamColor == CardType.RED_AGENT ? 2 : -1);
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

    public String getColor(){
        if (this.id == 1){
            return "bleu";
        }
        else{
            return "rouge";
        }
    }

    public CardType getTeamColor() {
        return teamColor;
    }

    public int getAmountOfCards() {
        return amountOfCards;
    }

    /**
     * faire gagner chaque joueur
     */
    public void win() {
        if (players != null) {
            players.forEach(Player::win);
        }
    }

    /**
     * faire perdre chaque joueur
     */
    public void lose() {
        if (players != null) {
            players.forEach(Player::lose);
        }
    }
}
