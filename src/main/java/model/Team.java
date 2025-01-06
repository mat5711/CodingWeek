package model;

import java.util.List;

public class Team {
    private String name;
    private CardType teamColor;
    private List<Player> players;
    private Player spymaster;


    public Team(String name, List<Player> players, CardType teamColor) {
        this.name = name;
        this.players = players;
        this.teamColor = teamColor;
        this.spymaster = players.stream()
                .filter(Player::isSpymaster)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No spymaster in team"));


    }

    public List<Player> getPlayers() {return players;}


}
