package model;

import utils.WordListManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameGrid {
    private int rows;
    private int cols;
    private List<List<GameCard>> grid;
    private String thematic;
    private List<GameCard> gameCards;

    /**
     * Constructeur pour initialiser une grille de jeu avec un nombre de rangées, de colonnes et une thématique spécifique.
     *
     * @param rows     Le nombre de rangées de la grille.
     * @param cols     Le nombre de colonnes de la grille.
     * @param thematic La thématique du jeu, utilisée pour déterminer les types de cartes.
     */
    public GameGrid(int rows, int cols, String thematic) {
        this.rows = rows;
        this.cols = cols;
        this.thematic = thematic;
        this.gameCards = new ArrayList<>();
        this.grid = new ArrayList<>();

        initializeCards();
        distributeCards();


    }




    /**
     * Initialise les cartes en fonction de la thématique et du nombre total de cartes nécessaires.
     * Cette méthode calcule la distribution des agents rouges, agents bleus et neutres.
     */
    private void initializeCards() {
        int totalCards = rows * cols;
        int redAgents = calculateTeamAgents(totalCards, true); // Agent rouge (~30% par défaut).
        int blueAgents = calculateTeamAgents(totalCards, false); // Agent bleu (~30% par défaut).
        int neutrals = calculateNeutrals(totalCards);
        //TODO: get words from thematic
        List<String> words = WordListManager.getInstance().getWordList(thematic).getWords();

        // Création des cartes
        for (int i = 0; i < redAgents; i++) {
            gameCards.add(new GameCard(-1, -1, words.get(gameCards.size()), CardType.RED_AGENT));
        }
        for (int i = 0; i < blueAgents; i++) {
            gameCards.add(new GameCard(-1, -1, words.get(gameCards.size()), CardType.BLUE_AGENT));
        }
        gameCards.add(new GameCard(-1, -1, words.get(gameCards.size()), CardType.ASSASSIN));
        for (int i = 0; i < neutrals; i++) {
            gameCards.add(new GameCard(-1, -1, words.get(gameCards.size()), CardType.NEUTRAL));
        }

        Collections.shuffle(gameCards);
    }

    /**
     * Distribue les cartes sur la grille.
     * Remplit chaque cellule de la grille avec une carte à la position spécifiée.
     */
    private void distributeCards() {
        int cardIndex = 0;
        for (int row = 0; row < rows; row++) {
            List<GameCard> rowCards = new ArrayList<>();
            for (int col = 0; col < cols; col++) {
                GameCard card = gameCards.get(cardIndex++);
                card.setRow(row);
                card.setCol(col);
                rowCards.add(card);
            }
            grid.add(rowCards);
        }
    }


    /**
     * Calcule le nombre d'agents d'une équipe sur la grille.
     *
     * @param totalCards  Le nombre total de cartes.
     * @param isFirstTeam  Si c'est la première équipe (agents rouges).
     * @return Le nombre d'agents pour l'équipe spécifiée.
     */
    private int calculateTeamAgents(int totalCards, boolean isFirstTeam) {
        return (int)(totalCards * 0.3); // Distribution par défaut ~30%
    }

    /**
     * Calcule le nombre de cartes neutres.
     *
     * @param totalCards Le nombre total de cartes.
     * @return Le nombre de cartes neutres.
     */
    private int calculateNeutrals(int totalCards) {
        int assassins = 1;
        int teamAgents = calculateTeamAgents(totalCards, true) +
                calculateTeamAgents(totalCards, false);
        return totalCards - teamAgents - assassins;
    }




    public List<List<GameCard>> getGrid() {return grid;}

    public int getRows() {return rows;}

    public int getCols() {return cols;}

    public GameCard getCell(int row, int col) {return grid.get(row).get(col);}






}
