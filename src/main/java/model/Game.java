package model;

import common.GameParameters;

import javax.smartcardio.Card;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.TimerTask;

public class Game extends Observable implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Les équipes qui jouent
     */
    private List<Team> teams;

    /**
     * L'équipe qui joue actuellement (DANS TEAMS)
     */
    private Team playingTeam;

    private GameParameters parameters;
    private GameGrid grid;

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
     * L'équipe bleue (1)
     */
    private Team blueTeam;


    /**
     * L'équipe rouge (2)
     */
    private Team redTeam;

    /**
     * Indique de quel côté la partie est actuellement
     */
    private boolean isSpyTurn;

    /**
     * Vrai si (il y a un temps limite) & (le temps du tour actuel est écoulé)
     */
    private boolean isTimeElapsed;

    /**
     * Vaut vrai s'il s'agit d'une partie en mode mot
     * Faux s'il s'agit d'une partie en mode image
     */
    private final boolean wordMode;

    /**
     *  Historique des indices donnés
     */
    private List<String> hintHistory;

    public Game(GameParameters parameters) {
        super();
        Team blueTeam = new Team("Blue team", parameters.getBluePlayers(), CardType.BLUE_AGENT);
        Team redTeam = new Team("Red team", parameters.getRedPlayers(), CardType.RED_AGENT);
        this.blueTeam = blueTeam;
        this.redTeam = redTeam;

        teams = new ArrayList<>(List.of(blueTeam, redTeam));
        hintHistory = new ArrayList<>();



        this.parameters = parameters;

        int gridSize = parameters.getGridSizeInt();
        String thematic = parameters.getThemeListText();
        wordMode = parameters.getWordMode();
        grid = new GameGrid(gridSize, gridSize, thematic, this);
        CardType startingColor = grid.getStartingColor();
        playingTeam = teams.stream()
                .filter(team -> team.getTeamColor() == startingColor)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No team with color " + startingColor));


        blueTeam.setAmountOfCards(grid.getBlueAgents());
        redTeam.setAmountOfCards(grid.getRedAgents());

        currentHint = null;
        currentHintCount = -1;

        isSpyTurn = true;

    }

    public Team getPlayingTeam() {
        return playingTeam;
    }

    /**
     * Permet de changer l'équipe qui joue actuellement
     * @return la nouvelle équipe entrain de jouer
     */
    public Team switchPlayingTeam() {
        // cycle through the list
        int index = teams.indexOf(playingTeam);
        playingTeam = teams.get((index + 1) % teams.size());
        return playingTeam;
    }


    /**
     * Appelée lorsqu'un joueur clique sur une carte désignée par
     * @param row sa ligne
     * @param col et sa colonne
    * @return null si carte mal choisie, 1/2 selon que l'équipe 1/2 a le droit de continuer a jouer
     */
    public Integer onPlayerClicked(int row, int col) {
        if (isWordModeOn()) {

            GameCard card = grid.getCell(row, col);
            notifyObservers();

            if (card == null) {
                throw new RuntimeException("Cellule vide en position " + row + ", " + col);
            }

            if (card.getIsChosen() != null) {
                return -1;
            }

            // renvoie null (carte mal choisie) si la carte est mal choisie ET que ce n'est pas un neutral
            Integer verify = card.verify(playingTeam) == null  ? null : playingTeam.getId();
            notifyObservers();
            return verify;
        } else {
            GameImageCard card = grid.getImageCell(row, col);
            notifyObservers();

            if (card == null) {
                throw new RuntimeException("Cellule vide en position " + row + ", " + col);
            }

            if (card.getIsChosen() != null) {
                return -1;
            }

            // renvoie null (carte mal choisie) si la carte est mal choisie ET que ce n'est pas un neutral
            Integer verify = card.verify(playingTeam) == null  ? null : playingTeam.getId();
            notifyObservers();
            return verify;
        }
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
    private void runHourglass(boolean hasModeChanged) {
       // System.out.println("Game.runHourglass");
        isTimeElapsed = false;

        if (hasModeChanged && hourglass != null) {
            hourglass.stop();
        }

        if (isSpyTurn) {
            hourglass = parameters.getHourglassSpy();
        } else {
            hourglass = parameters.getHourglassPlayer();
        }
        //System.out.println("Game.runHourglass: hourglass = " + hourglass);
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
     * @param hasModeChanged vrai si le mode a changé, faux sinon (càd que il y a eu player -> player)
     */
    public void playerTurn(boolean hasModeChanged) {
        isSpyTurn = false;
        runHourglass(hasModeChanged);
    }

    /**
     * Quand c'est le tour de l'espion, les cartes sélectionnées passent de la couleur qu'elles doivent être
     */
    public void spyTurn(boolean hasModeChanged) {
        isSpyTurn = true;
        runHourglass(hasModeChanged);
        notifyObservers();
    }

    public void setCurrentHint(String hint, int count) {
        currentHint = hint;
        currentHintCount = count;
        hintHistory.add(0,"Equipe " + getPlayingTeam().getColor() + " : " + hint + " (" + count + ")");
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

    /**
     * When the game is over, this function is called
     */
    public void endGame() {
        if (hourglass != null) {
            hourglass.stop();
        }
        // modiifer les stats des joueurs
        GameOverResult gameOver = isGameOver();
        if (gameOver != null) {
            if (gameOver.winningTeam == blueTeam) {
                blueTeam.win();
                redTeam.lose();
            } else if (gameOver.winningTeam == redTeam) {
                redTeam.win();
                blueTeam.lose();
            }
        } else {
           // System.out.println("Game.endGame: no winner ni draw-> mais game over quand même");

        }

    }

    // je laisse le draw au cas où en mode blitz
    public record GameOverResult(Team winningTeam, boolean isDraw, String message, boolean isVictory) {}

    /**
     * Permet de savoir l'état de fin de la partie selon les règles suivantes :
     * - Si la carte assassin est retournée, l'équipe qui NE L'A PAS retournée gagne
     * - Si l'équipe 1 a trouvé tous ses mots, elle gagne
     * - Sinon si l'équipe 2 a trouvé tous ses mots, elle gagne
     * - Sinon si l'équipe 1 a utilisé toutes ses cartes et l'équipe 2 aussi, et que autant de carte révélées égalité, sinon équipe avec le plus de cartes bien placées gagne
     * @return null si la partie n'est pas terminée, -1 si la partie est terminée mais qu'il n'y a pas de gagnant, 1 si l'équipe 1 a gagné, 2 si l'équipe 2 a gagné
     */
    public GameOverResult isGameOver() {
        if (wordMode) {

            int revealedBlue = grid.getRevealedCards(CardType.BLUE_AGENT).size();
            int revealedRed = grid.getRevealedCards(CardType.RED_AGENT).size();

            int remainingCardsBlue = grid.getBlueAgents() - revealedBlue;
            int remainingCardsRed = grid.getRedAgents() - revealedRed;

            boolean isAssassinPresent = grid.getCardByType(CardType.ASSASSIN).size() > 0;


            if (isAssassinPresent && grid.getCardByType(CardType.ASSASSIN).get(0).getIsChosen() != null) {
               // System.out.println("Game.isGameOver: assassin = " + grid.getCardByType(CardType.ASSASSIN).get(0).getIsChosen());
                return grid.getCardByType(CardType.ASSASSIN).get(0).getIsChosen() == 1 ? new GameOverResult(redTeam, false, "L'assassin a eu raison de l'équipe " + blueTeam.getColor(), false) : new GameOverResult(blueTeam, false, "L'assassin a eu raison de l'équipe " + redTeam.getColor(), false);
            } else if (remainingCardsBlue == 0) {
                return new GameOverResult(blueTeam, false, "L'équipe " + blueTeam.getColor() + " a trouvé toutes ses cartes !", true);
            } else if (remainingCardsRed == 0) {
                return new GameOverResult(redTeam, false, "L'équipe " + redTeam.getColor() + " a trouvé toutes ses cartes !", true);
            }
        } else {
            int revealedBlue = grid.getRevealedImageCards(CardType.BLUE_AGENT).size();
            int revealedRed = grid.getRevealedImageCards(CardType.RED_AGENT).size();

            int remainingCardsBlue = grid.getBlueAgents() - revealedBlue;
            int remainingCardsRed = grid.getRedAgents() - revealedRed;

            boolean isAssassinPresent = grid.getGameImageCardsByType(CardType.ASSASSIN).size() > 0;


            if (isAssassinPresent && grid.getGameImageCardsByType(CardType.ASSASSIN).get(0).getIsChosen() != null) {
                //System.out.println("Game.isGameOver: assassin = " + grid.getGameImageCardsByType(CardType.ASSASSIN).get(0).getIsChosen());
                return grid.getGameImageCardsByType(CardType.ASSASSIN).get(0).getIsChosen() == 1 ? new GameOverResult(redTeam, false, "L'assassin a eu raison de l'équipe " + blueTeam.getId(), false) : new GameOverResult(blueTeam, false, "L'assassin a eu raison de l'équipe " + redTeam.getId(), false);
            } else if (remainingCardsBlue == 0) {
                return new GameOverResult(blueTeam, false, "L'équipe " + blueTeam.getColor() + " a trouvé toutes ses cartes !", true);
            } else if (remainingCardsRed == 0) {
                return new GameOverResult(redTeam, false, "L'équipe " + redTeam.getColor() + " a trouvé toutes ses cartes !", true);
            }
        }
        //    return 2;
        //} else if (grid.getCardByTeam(2).size() == 0) {
        //    return 1;
        //}
        return null;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public Team getBlueTeam() {
        return blueTeam;
    }

    public Team getRedTeam() {
        return redTeam;
    }

    public boolean isSpyTurn() {
        return isSpyTurn;
    }

    public GameParameters getParameters() {
        return parameters;
    }
    /**
     * Permet de savoir si la partie est en mode mot
     * @return Vrai si la partie est en mode mot, faux sinon
     */
    public final boolean isWordModeOn(){
        return wordMode;
    }

    public List<String> getHintHistory() {
        return hintHistory;
    }
}
