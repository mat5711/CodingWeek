package model;

import common.GameParameters;

import javax.smartcardio.Card;
import java.util.ArrayList;
import java.util.List;
import java.util.TimerTask;

public class Game extends Observable {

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
     * Indique de quel côté la partie est actuellement
     */
    private boolean isSpyTurn;

    /**
     * Vrai si (il y a un temps limite) & (le temps du tour actuel est écoulé)
     */
    private boolean isTimeElapsed;

    public Game(GameParameters parameters) {
        super();
        teams = new ArrayList<>(List.of(new Team(CardType.BLUE_AGENT), new Team(CardType.RED_AGENT)));

        playingTeam = teams.get(0);
        this.parameters = parameters;

        int gridSize = parameters.getGridSizeInt();
        String thematic = parameters.getThemeListText();
        grid = new GameGrid(gridSize, gridSize, thematic);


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
        GameCard card = grid.getCell(row, col);
        notifyObservers();

        if (card == null) {
            throw new RuntimeException("Cellule vide en position " + row + ", " + col);
        }

        if (card.getIsChosen() != null) {
            return -1;
        }

        // renvoie null (carte mal choisie) si la carte est mal choisie ET que ce n'est pas un neutral
        Integer verify = card.verify(playingTeam) == null && card.getCardType() != CardType.NEUTRAL ? null : playingTeam.getId();
        notifyObservers();
        return verify;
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

    /**
     * Permet de savoir l'état de fin de la partie selon les règles suivantes :
     * - Si la carte assassin est retournée, l'équipe qui NE L'A PAS retournée gagne
     * - Si l'équipe 1 a trouvé tous ses mots, elle gagne
     * - Sinon si l'équipe 2 a trouvé tous ses mots, elle gagne
     * - Sinon si l'équipe 1 a utilisé toutes ses cartes, l'équipe 2 gagne
     * - Sinon si l'équipe 2 a utilisé toutes ses cartes, l'équipe 1 gagne
     * @return null si la partie n'est pas terminée, -1 si la partie est terminée mais qu'il n'y a pas de gagnant, 1 si l'équipe 1 a gagné, 2 si l'équipe 2 a gagné
     */
    public Integer isGameOver() {
        System.out.println("Game.isGameOver: getCardByTeam1 = " + grid.getWellPlacedCardsByTeam(1).size() + " && blue agents : " + grid.getBlueAgents() + " && red agents : " + grid.getRedAgents());
        if (grid.getCardByType(CardType.ASSASSIN).get(0).getIsChosen() != null) {
            System.out.println("Game.isGameOver: assassin = " + grid.getCardByType(CardType.ASSASSIN).get(0).getIsChosen());
            return grid.getCardByType(CardType.ASSASSIN).get(0).getIsChosen() == 1 ? 2 : 1;
        } else if (grid.getWellPlacedCardsByTeam(1).size() == grid.getBlueAgents()) {
            return 1;
        } else if (grid.getWellPlacedCardsByTeam(2).size() == grid.getRedAgents()) {
            System.out.println("Game.isGameOver: getCardByTeam2 = " + grid.getWellPlacedCardsByTeam(2).size());
            return 2;
        }// else if (grid.getCardByTeam(1).size() == 0) {
        //    return 2;
        //} else if (grid.getCardByTeam(2).size() == 0) {
        //    return 1;
        //}
        return null;
    }

    public List<Team> getTeams() {
        return teams;
    }
}
