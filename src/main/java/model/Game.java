package model;

import common.GameParameters;

import javax.smartcardio.Card;
import java.util.ArrayList;
import java.util.List;

public class Game extends Observable {
    private int playingTeam;

    private GameParameters parameters;
    private GameGrid grid;
    List<GameCard> playedCards; // Cartes déjà sélectionnées au tour actuel

    public Game(GameParameters parameters) {
        super();
        playingTeam = 1;
        this.parameters = parameters;

        int gridSize = parameters.getGridSizeInt();
        String thematic = parameters.getThemeListText();
        grid = new GameGrid(gridSize, gridSize, thematic);

        playedCards = new ArrayList<>();
    }

    public int getPlayingTeam() {
        return playingTeam;
    }

    public int switchPlayingTeam() {
        playingTeam = playingTeam == 1 ? 2 : 1;
        notifyObservers();
        return playingTeam;
    }


    /**
     * Appelée lorsqu'un joueur clique sur une carte, désignée par
     * @param row sa ligne
     * @param col et sa colonne
     */
    public void onPlayerClicked(int row, int col) {
        GameCard card = grid.getCell(row, col);
        if (card == null) {
            throw new RuntimeException("Cellule vide en position " + row + ", " + col);
        }

        if (playedCards.contains(card)) {
            playedCards.remove(card);
        } else {
            playedCards.add(card);
        }

        notifyObservers();
    }

    public List<GameCard> getPlayedCards() {
        return playedCards;
    }

    public GameGrid getGrid() {
        return grid;
    }


    /**
     * Quand c'est le tour de l'espion, les cartes sélectionnées passent de la couleur qu'elles doivent être
     */
    public void spyTurn() {
        if (playedCards.isEmpty()) return;
        for (GameCard gameCard : playedCards) {
            //CardType currentTeam = playingTeam == 1 ? CardType.BLUE_AGENT : CardType.RED_AGENT;
            //if (grid.getCardByType(currentTeam).contains())
            gameCard.setIsChosen(true);
        }
        playedCards.clear();
    }

}
