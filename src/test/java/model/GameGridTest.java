package model;


import common.GameParameters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;


import static model.CardType.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test pour GameGrid
 */
class GameGridTest {

    private GameGrid gameGrid;
    private WordList wordList;

//    @BeforeEach
//    void setUp() {
//        // Initialisation d'une grille avec des dimensions 4x4 et une thématique "TestThematic"
//        wordList = WordList.load("src/main/resources/wordlists/Animaux.json");
//        gameGrid = new GameGrid(4, 4, "Animaux", new Game(new GameParameters(4,4,"Animaux",false,false,400,400,new Hourglass(400000),new Hourglass(400000),true)));
//        gameGrid.displayCards();
//
//
//    }

//    @Test
//    public void testGridDimensions() {
//        assertEquals(4, gameGrid.getRows(), "Le nombre de rangées doit être 4.");
//        assertEquals(4, gameGrid.getCols(), "Le nombre de colonnes doit être 4.");
//    }
//
//    @Test
//    public void testGridInitialization() {
//        List<List<GameCard>> grid = gameGrid.getGrid();
//        assertNotNull(grid, "La grille ne doit pas être null.");
//        assertEquals(4, grid.size(), "La grille doit avoir 4 rangées.");
//        assertEquals(4, grid.get(0).size(), "Chaque rangée doit avoir 4 colonnes.");
//
//        // Vérifie que chaque cellule contient une carte
//        for (List<GameCard> row : grid) {
//            for (GameCard card : row) {
//                assertNotNull(card, "Chaque cellule doit contenir une carte.");
//            }
//        }
//    }
//
//    @Test
//    public void testCardTypesDistribution() {
//        List<List<GameCard>> grid = gameGrid.getGrid();
//
//        int redAgentCount = 0;
//        int blueAgentCount = 0;
//        int neutralCount = 0;
//        int assassinCount = 0;
//
//        for (List<GameCard> row : grid) {
//            for (GameCard card : row) {
//                switch (card.getCardType()) {
//                    case RED_AGENT -> redAgentCount++;
//                    case BLUE_AGENT -> blueAgentCount++;
//                    case NEUTRAL -> neutralCount++;
//                    case ASSASSIN -> assassinCount++;
//                }
//            }
//        }
//
//        int totalCards = 4 * 4;
//        int expectedRedAgents = (int) (totalCards * 0.3);
//        int expectedBlueAgents = (int) (totalCards * 0.3);
//        int expectedNeutrals = totalCards - expectedRedAgents - expectedBlueAgents - 1; // 1 assassin
//
//        assertEquals(expectedRedAgents, redAgentCount, "Le nombre d'agents rouges est incorrect.");
//        assertEquals(expectedBlueAgents, blueAgentCount, "Le nombre d'agents bleus est incorrect.");
//        assertEquals(1, assassinCount, "Le nombre d'assassins doit être 1.");
//        assertEquals(expectedNeutrals, neutralCount, "Le nombre de cartes neutres est incorrect.");
//    }
//
//    @Test
//    public void testUniqueWords() {
//        List<List<GameCard>> grid = gameGrid.getGrid();
//        List<String> words = grid.stream()
//                .flatMap(List::stream)
//                .map(GameCard::getWord)
//                .toList();
//
//        assertEquals(words.size(), words.stream().distinct().count(), "Les mots des cartes doivent être uniques.");
//    }
//
//    @Test
//    public void testGetCell() {
//        GameCard card = gameGrid.getCell(1, 1);
//        assertNotNull(card, "La cellule (1, 1) ne doit pas être null.");
//        assertEquals(1, card.getRow(), "La rangée de la carte est incorrecte.");
//        assertEquals(1, card.getCol(), "La colonne de la carte est incorrecte.");
//    }
}
