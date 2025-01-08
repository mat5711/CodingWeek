package model;

import javafx.scene.image.Image;
import utils.CollectionListManager;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameGrid implements Serializable {
    private static final long serialVersionUID = 4L;

    private int rows;
    private int cols;
    private List<List<GameCard>> grid;
    private String thematic;
    private List<GameCard> gameCards;
    private CardType startingColor;

    /**
     * Nombre d'agents bleus (équipe 1) sur la grille.
     */
    private int blueAgents;

    /**
     * Nombre d'agents rouges (équipe 2) sur la grille.
     */
    private int redAgents;

    /**
     * La partie dont la grille correspond
     */
    private Game game;

    /**
     * Constructeur pour initialiser une grille de jeu avec un nombre de rangées, de colonnes et une thématique spécifique.
     *
     * @param rows     Le nombre de rangées de la grille.
     * @param cols     Le nombre de colonnes de la grille.
     * @param thematic La thématique du jeu, utilisée pour déterminer les types de cartes.
     */
    public GameGrid(int rows, int cols, String thematic, Game game) {
        this.rows = rows;
        this.cols = cols;
        this.thematic = thematic;
        this.gameCards = new ArrayList<>();
        this.grid = new ArrayList<>();
        this.blueAgents = 0;
        this.redAgents = 0;
        // 50/50 chance de commencer avec l'équipe bleue ou rouge
        this.startingColor = Math.random() < 0.5 ? CardType.BLUE_AGENT : CardType.RED_AGENT;
        this.game = game;

        initializeCards();

        distributeCards();


    }


    /**
     * Initialise les cartes en fonction de la thématique et du nombre total de cartes nécessaires.
     * Cette méthode calcule la distribution des agents rouges, agents bleus et neutres.
     */
    private void initializeCards() {
        int totalCards = rows * cols;
        redAgents = calculateTeamAgents(totalCards, startingColor.equals(CardType.RED_AGENT)); // Agent rouge (~30% par défaut).
        blueAgents = calculateTeamAgents(totalCards, startingColor.equals(CardType.BLUE_AGENT)); // Agent bleu (~30% par défaut).

        int neutrals = calculateNeutrals(totalCards);


        List<String> words = CollectionListManager.getInstance().getCollection(thematic).getItems();

        if (words.size() < totalCards) {
            throw new IllegalStateException("Pas assez de mots disponibles pour remplir la grille !");
        }

        Collections.shuffle(words);


        // Création des cartes
        for (int i = 0; i < redAgents; i++) {
            gameCards.add(new GameCard(-1, -1, words.remove(0), CardType.RED_AGENT));
        }
        for (int i = 0; i < blueAgents; i++) {
            gameCards.add(new GameCard(-1, -1, words.remove(0), CardType.BLUE_AGENT));
        }
        gameCards.add(new GameCard(-1, -1, words.remove(0), CardType.ASSASSIN));
        for (int i = 0; i < neutrals; i++) {
            gameCards.add(new GameCard(-1, -1, words.remove(0), CardType.NEUTRAL));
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
     * @param isFirstTeam Si c'est la première équipe (agents rouges).
     * @return Le nombre d'agents pour l'équipe spécifiée.
     */
    private int calculateTeamAgents(int totalCards, boolean isFirstTeam) {
        System.out.println("Total cards: " + totalCards);
        System.out.println("Total cards * 0.3: " + totalCards * 0.3);
        System.out.println("Floor: " + Math.floor(totalCards * 0.3));
        System.out.println("(int)Floor: " + (int) Math.floor(totalCards * 0.3));
        System.out.println("isFirstTeam ? 1 : 0: " + (isFirstTeam ? 1 : 0));
        int base = (int) Math.floor(totalCards * 0.3);
        int bonus = (isFirstTeam ? 1 : 0);
        int total = base + bonus;
        System.out.println("Distribution par défaut ~30%: " + total);
        return total; // Distribution par défaut ~30%
    }

    /**
     * Calcule le nombre de cartes neutres.
     *
     * @param totalCards Le nombre total de cartes.
     * @return Le nombre de cartes neutres.
     */
    private int calculateNeutrals(int totalCards) {
        int assassins = 1;

        return totalCards - (getRedAgents() + getBlueAgents()) - assassins;
    }


    /**
     * Affiche toutes les cartes de la grille avec leurs informations,
     * y compris le mot associé, le type de carte, et sa position (row, col).
     */
    public void displayCards() {
        System.out.println("Cartes dans la grille :");
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                GameCard card = getCell(row, col);
                System.out.printf("Carte [%d, %d]: Word='%s', Type=%s%n",
                        row, col, card.getWord(), card.getCardType());
            }
        }
    }


    public List<List<GameCard>> getGrid() {
        return grid;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public GameCard getCell(int row, int col) {
        return grid.get(row).get(col);
    }

    /**
     * Retourne toutes les cartes d'un type donné
     *
     * @param type
     * @return
     */
    public List<GameCard> getCardByType(CardType type) {
        List<GameCard> cards = new ArrayList<>();
        for (List<GameCard> row : grid) {
            for (GameCard card : row) {
                if (card.getCardType() == type) {
                    cards.add(card);
                }
            }
        }
        return cards;
    }

    public List<GameCard> getWellPlacedCardsByTeam(Team team) {
        List<GameCard> cards = new ArrayList<>();
        for (List<GameCard> row : grid) {
            for (GameCard card : row) {
                if (card.getIsChosen() != null && card.getIsChosen() == team.getId() && card.getCardType() == team.getTeamColor()) {
                    cards.add(card);
                }
            }
        }
        return cards;
    }

    /**
     * Retourne toutes les cartes d'une équipe donnée
     *
     * @param team
     * @return
     */
    public List<GameCard> getCardByTeam(Team team) {
        List<GameCard> cards = new ArrayList<>();
        for (List<GameCard> row : grid) {
            for (GameCard card : row) {
                if (card.getIsChosen() != null && card.getIsChosen() == team.getId()) {
                    cards.add(card);
                }
            }
        }
        return cards;
    }


    public int getRedAgents() {
        return redAgents;
    }

    public int getBlueAgents() {
        return blueAgents;
    }

    public CardType getStartingColor() {
        return startingColor;
    }

    /**
     * Récupère la liste des cartes d'une couleur qui sont révélées, peu importe par qui
     */
    public List<GameCard> getRevealedCards(CardType type) {
        List<GameCard> revealedCards = new ArrayList<>();
        for (List<GameCard> row : grid) {
            for (GameCard card : row) {
                if (card.getIsChosen() != null && card.getCardType() == type) {
                    revealedCards.add(card);
                }
            }
        }
        return revealedCards;
    }


}
