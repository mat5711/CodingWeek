package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameGrid {
    private int rows;
    private int cols;
    private List<List<GameCard>> grid;
    private String thematic;
    private List<GameCard> gameCards;

    public GameGrid(int rows, int cols, String thematic) {
        this.rows = rows;
        this.cols = cols;
        this.thematic = thematic;
        this.gameCards = new ArrayList<>();
        this.grid = new ArrayList<>();

        initializeCards();
        distributeCards();


    }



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

    private void initializeCards() {
        int totalCards = rows * cols;
        int redAgents = calculateTeamAgents(totalCards, true);
        int blueAgents = calculateTeamAgents(totalCards, false);
        int neutrals = calculateNeutrals(totalCards);
        //TODO: get words from thematic
        //List<String> words = getWordsFromThematic(thematic, totalCards);

//        // Création des cartes
//        for (int i = 0; i < redAgents; i++) {
//            gameCards.add(new GameCard(-1, -1, words.get(gameCards.size()), CardType.RED_AGENT));
//        }
//        for (int i = 0; i < blueAgents; i++) {
//            gameCards.add(new GameCard(-1, -1, words.get(gameCards.size()), CardType.BLUE_AGENT));
//        }
//        gameCards.add(new GameCard(-1, -1, words.get(gameCards.size()), CardType.ASSASSIN));
//        for (int i = 0; i < neutrals; i++) {
//            gameCards.add(new GameCard(-1, -1, words.get(gameCards.size()), CardType.NEUTRAL));
//        }
//
//        Collections.shuffle(gameCards);
    }


    private int calculateTeamAgents(int totalCards, boolean isFirstTeam) {
        return (int)(totalCards * 0.3); // Distribution par défaut ~30%
    }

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
