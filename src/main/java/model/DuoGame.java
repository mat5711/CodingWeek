package model;

import common.AiStrategy;
import common.DuoGameParameters;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DuoGame extends Observable implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean isFirstTurn;

    /**
     * L'équipe qui joue actuellement : celui qui choisi une carte (PAS CELUI QUI DONNE L'INDICE)
     */
    private Player playingPlayer;

    private DuoGameParameters parameters;

    List<String> hintHistory = new ArrayList<>();

    /**
     * La grille associée au joueur 1
     */
    private DuoGameGrid grid;


    /**
     * L'indice courant
     */
    private String currentHint;

    /**
     * Le nombre de mot à deviner grâce à l'indice courant
     */
    private int currentHintCount;


    /**
     * Le nombre de tour restant, -1 à chaque tuile blanche trouvée
     */
    private int remainingTurns;


    /**
     * L'équipe bleue (1)
     */
    private Player firstPlayer;


    /**
     * L'équipe rouge (2)
     */
    private Player secondPlayer;


    /**
     * Si un assassin a été retourné : vrai
     */
    private boolean wasAssassinChosen;

    /**
     * Dans le cas d'une IA, sa stratégie
     */
    private AiStrategy aiStrategy;

    public DuoGame(DuoGameParameters parameters) {
        super();
        this.parameters = parameters;
        // player 1 commence toujours
        playingPlayer = parameters.getFirstPlayer();
        firstPlayer = parameters.getFirstPlayer();
        secondPlayer = parameters.getSecondPlayer();

        this.grid = new DuoGameGrid(parameters.getGridSizeInt(), parameters.getGridSizeInt(), parameters.getThemeListText(), this);
        remainingTurns = 9; // pour l'instant on l'hardcode todo

        currentHint = null;
        currentHintCount = -1;

        wasAssassinChosen = false;
        isFirstTurn = true;

        aiStrategy = new AiStrategy(this);

    }

    /**
     * permet de mettre une valeur sur le joueur actuel
     * @return
     */
    public int getNumberPlayingPlayer() {
        return playingPlayer == firstPlayer ? 1 : 2;
    }

    public int getNumberNonPlayingPlayer() {
        return playingPlayer == firstPlayer ? 2 : 1;
    }

    /**
     * Appelée lorsqu'un joueur clique sur une carte désignée par sa ligne/col.
     * Règles :
     * - récupérer le joueur qui a donné l'indice, et celui qui a choisi la carte (playingPlayer)
     * - si carte déjà choisie, null
     * - sinon, regarder dans la grille du donneur d'indice : si assassin : -1, si neutre : 0 les tours restant diminuent, si vert : le joueur peut continuer à jouer
     * @param row
     * @param col
    * @return null si carte mal choisie  (ex: déjà sélectionnée précédemment), -1 si c'est l'assassin, 0 si neutral, 1 si le playingplayer peut continuer
     */
    public Integer onPlayerClicked(int row, int col) {
        DuoGameCard card = grid.getCell(row, col);
        CardType firstCardType = grid.getFirstTypeKey(row,col); // dans la clé 1
        CardType secondCardType = grid.getSecondTypeKey(row,col); // dans la clé 2

        if (card == null) {
            throw new RuntimeException("Cellule vide en position " + row + ", " + col);
        }

        if (card.getIsChosen() != null && card.getIsChosen() >= 0) {
            // carte déjà choisie et verte
            return null;
        }


        Integer res = null;
        switch (getNumberPlayingPlayer()) {
            case 1:
                if (secondCardType == CardType.ASSASSIN) {
                    res = -1;
                } else if (secondCardType == CardType.NEUTRAL) {
                    // switchPlayer(); sera géré ailleurs
                    res = 0;
                } else {
                    res = 1;
                }
                break;
            case 2:
                if (firstCardType == CardType.ASSASSIN) {
                    res = -1;
                } else if (firstCardType == CardType.NEUTRAL) {
                    //switchPlayer();
                    res = 0;
                } else {
                    res = 1;
                }
                break;
            default:
                throw new RuntimeException("Joueur inconnu");
        }

        if (res == -1) {
            wasAssassinChosen = true;
        }
        if (res == 0) {
            card.setIsChosen(-getNumberPlayingPlayer());
        } else {
            card.setIsChosen(getNumberPlayingPlayer());
        }
       // System.out.println("onPlayerClicked row = " + row + ", col = " + col + ", res = " + res);
        return res;
    }

    public int getRemainingTurns() {
        return remainingTurns;
    }
    public void switchPlayer() {
        playingPlayer = playingPlayer == firstPlayer ? secondPlayer : firstPlayer;
    }

    public DuoGameGrid getGrid() {
        return grid;
    }

    /**
     * Récupère la clé active selon le joueur actuel
     * @return
     */
    public List<List<CardType>> getActiveKey() {
       // System.out.println("getActiveKey -> playingPlayer = " + playingPlayer + " number : " + getNumberPlayingPlayer());
        return playingPlayer == firstPlayer ? grid.getFirstKey() : grid.getSecondKey();
    }


    /**
     * Quand le tour change, c'est la fonction appelée
     *
     * @param hint
     * @param count
     */
    public void sendCurrentHint(String hint, int count) {
        //System.out.println("sendCurrentHint");
        //System.out.println("hint = " + hint + ", count = " + count);
        isFirstTurn = false;
        remainingTurns--;
        if (getNumberPlayingPlayer() == 1) {
            aiStrategy.setJustReceivedHint(true);
            aiStrategy.setReceivedHint(hint, count);
        }
        switchPlayer();
        currentHint = hint;
        currentHintCount = count;
        hintHistory.add(0, hint + " (" + count + ")");
    }

    public String getCurrentHint() {
        return currentHint;
    }

    public int getCurrentHintCount() {
        return currentHintCount;
    }

    public void playAsAI() {
        AiStrategy.AiAction aiAction= aiStrategy.act();
        if (!(aiAction.action().equals("nothing") || aiAction.action().equals("boardToHint"))) {
            playAsAI(); // la récursion :)
        }
    }

    public List<String> getHintHistory() {
        return hintHistory;
    }


    /**
     * isOver -> vrai si la partie est terminée, faux sinon
     * message -> message de fin si partie terminée
     */
    public record GameOverResult(boolean isOver, String message) {}

    /**
     * Permet de savoir l'état de fin de la partie selon les règles suivantes :
     * - Si la carte assassin est retournée, l'équipe qui NE L'A PAS retournée gagne
     * - Si l'équipe 1 a trouvé tous ses mots, elle gagne
     * - Sinon si l'équipe 2 a trouvé tous ses mots, elle gagne
     * - Sinon si l'équipe 1 a utilisé toutes ses cartes et l'équipe 2 aussi, et que autant de carte révélées égalité, sinon équipe avec le plus de cartes bien placées gagne
     *
     * @return null si la partie n'est pas terminée, -1 si la partie est terminée mais qu'il n'y a pas de gagnant, 1 si l'équipe 1 a gagné, 2 si l'équipe 2 a gagné
     */
    public GameOverResult isGameOver() {
        //System.out.println("isGameOver");
        if (wasAssassinChosen) {

           // System.out.println("isGameOver -> assassin");
            return new GameOverResult(true, "L'assassin a eu raison de vous");
        } else if (grid.allGreenCardsChecked(1)) {
            //System.out.println("isGameOver -> équipe 1");
            return new GameOverResult(true, "L'équipe 1 a trouvé tous ses mots !");
        } else if (grid.allGreenCardsChecked(2)) {
            //System.out.println("isGameOver -> équipe 2");
            return new GameOverResult(true, "L'équipe 2 a trouvé tous ses mots !");
        } else if (remainingTurns == 0) {
            //System.out.println("isGameOver -> tours finis");
            return new GameOverResult(true, "Vous n'avez plus de tour restant !");
        } else {
            //System.out.println("isGameOver -> rien");
            return new GameOverResult(false, null);
        }
    }

    public DuoGameParameters getParameters() {
        return parameters;
    }

    public boolean isFirstTurn() {
        return isFirstTurn;
    }

    public boolean getAIAsSecondPlayer() {
        return parameters.getAIAsSecondPlayer();
    }

    public boolean getWasAssassinChosen() {
        return wasAssassinChosen;
    }

}
