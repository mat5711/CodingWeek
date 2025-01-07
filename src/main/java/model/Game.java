package model;

import common.GameParameters;

import javax.smartcardio.Card;
import java.util.ArrayList;
import java.util.List;
import java.util.TimerTask;

public class Game extends Observable {
    private int playingTeam;

    private GameParameters parameters;
    private GameGrid grid;
    List<GameCard> playedCards; // Cartes déjà sélectionnées au tour actuel

    /**
     * L'indice courant
     */
    private String currentHint;

    /**
     * Le nombre de mot à deviner grâce à l'indice courant
     */
    private int currentHintCount;


    /**
     * S'il y a un temps limite, ce ne sera pas null
     */
    private Hourglass hourglass;



    /**
     * Indique de quel côté la partie est actuellement
     */
    private boolean isSpyTurn;

    /**
     * Vrai si (il y a un temps limite) & (le temps du tour actuel est écoulé)
     */
    private boolean isTimeElapsed;

    public Game(GameParameters parameters) {
        super();
        playingTeam = 1;
        this.parameters = parameters;

        int gridSize = parameters.getGridSizeInt();
        String thematic = parameters.getThemeListText();
        grid = new GameGrid(gridSize, gridSize, thematic);

        playedCards = new ArrayList<>();

        currentHint = null;
        currentHintCount = -1;

        isSpyTurn = true;
    }

    public int getPlayingTeam() {
        return playingTeam;
    }

    public int switchPlayingTeam() {
        playingTeam = playingTeam == 1 ? 2 : 1;
        //notifyObservers();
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

        if (card.getIsChosen()) {
            return;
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
     * Fonction appelée quand un sablier est écoulé
     */
    public void timeElapsed() {

            isTimeElapsed = true;
            notifyObservers();

    }

    /**
     * Permet de lancer le sablier qui à la fin de son temps appelle la fonction timeElapsed()
     * S'il n'y a pas de sablier associé au type de player actuel, ne rien faire
     */
    private void runHourglass() {
        System.out.println("Game.runHourglass");
        isTimeElapsed = false;
        if (isSpyTurn) {
            hourglass = parameters.getHourglassSpy();
        } else {
            hourglass = parameters.getHourglassPlayer();
        }
        System.out.println("Game.runHourglass: hourglass = " + hourglass);
        if (hourglass == null) {
            return;
        }
        hourglass.reset();

        TimerTask mainHourGlassTask = new TimerTask() {
            @Override
            public void run() {
                timeElapsed();
            }
        };
        hourglass.start(mainHourGlassTask);
    }

    /**
     * Quand c'est le tour des joueurs, on remet le sablier à 0
     */
    public void playerTurn() {
        isSpyTurn = false;
        runHourglass();
    }

    /**
     * Quand c'est le tour de l'espion, les cartes sélectionnées passent de la couleur qu'elles doivent être
     */
    public void spyTurn() {
        isSpyTurn = true;
        runHourglass();
        if (playedCards.isEmpty()) return;
        for (GameCard gameCard : playedCards) {
            //CardType currentTeam = playingTeam == 1 ? CardType.BLUE_AGENT : CardType.RED_AGENT;
            //if (grid.getCardByType(currentTeam).contains())
            gameCard.setIsChosen(true);
        }
        playedCards.clear();
    }

    public void setCurrentHint(String hint, int count) {
        currentHint = hint;
        currentHintCount = count;
        notifyObservers();
    }

    public String getCurrentHint() {
        return currentHint;
    }

    public int getCurrentHintCount() {
        return currentHintCount;
    }

    public Hourglass getHourglass() {
        return hourglass;
    }


    public boolean isTimeElapsed() {
        return isTimeElapsed;
    }

}
