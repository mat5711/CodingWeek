package model;

import common.sql.services.WordListService;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DuoGameGrid implements Serializable {
    private static final long serialVersionUID = 4L;

    private int rows;
    private int cols;
    private List<List<DuoGameCard>> grid;
    private String thematic;
    private List<DuoGameCard> gameCards;

    /**
     * Nombre d'agents bleus (équipe 1) sur la grille.
     */
    private int greenAgents;

    /**
     * nombre d'assassins
     */
    private int assassins;

    /**
     * Les cartes clés de chacun des joueurs
     */
    List<List<CardType>> firstKey;
    List<List<CardType>> secondKey;

    /**
     * La partie dont la grille correspond
     */
    private DuoGame game;

    /**
     * Constructeur pour initialiser une grille de jeu avec un nombre de rangées, de colonnes et une thématique spécifique.
     *
     * @param rows     Le nombre de rangées de la grille.
     * @param cols     Le nombre de colonnes de la grille.
     * @param thematic La thématique du jeu, utilisée pour déterminer les types de cartes.
     */
    public DuoGameGrid(int rows, int cols, String thematic, DuoGame game) {
        this.rows = rows;
        this.cols = cols;
        this.thematic = thematic;
        this.gameCards = new ArrayList<>();
        this.grid = new ArrayList<>();
        this.greenAgents = 0;
        this.game = game;
        this.firstKey = new ArrayList<>();
        this.secondKey = new ArrayList<>();

        initializeCards(); // créée les cartes

        distributeCards(); // les distribue sur la grille
        createKeys(); // crée les 2 clés associées


    }

    /**
     * Crée les clés pour chacun des joueurs
     */
    private void createKeys() {
        firstKey = generateKey();
        secondKey = generateKey();
    }

    private List<List<CardType>> generateKey() {
        List<CardType> all = new ArrayList<>();
        for (int i = 0; i < getGreenAgents(); i++) {
            all.add(CardType.DUO_GREEN);
        }
        for (int i = 0; i < assassins; i++) {
            all.add(CardType.ASSASSIN);
        }
        int totalCards = rows * cols;
        for (int i = 0; i < calculateNeutrals(totalCards); i++) {
            all.add(CardType.NEUTRAL);
        }
        Collections.shuffle(all);
        List<List<CardType>> key = new ArrayList<>();
        int index = 0;
        for (int i = 0; i < rows; i++) {
            List<CardType> row = new ArrayList<>();
            for (int j = 0; j < cols; j++) {
                row.add(all.get(index++));
            }
            key.add(row);
        }

        return key;
    }


    /**
     * Initialise les cartes en fonction de la thématique et du nombre total de cartes nécessaires.
     * Cette méthode calcule la distribution des agents rouges, agents bleus et neutres.
     */
    private void initializeCards() {
        int totalCards = rows * cols;
        greenAgents = calculateTeamAgents(totalCards);
        assassins = calculateTeamAgents(totalCards);

        int neutrals = calculateNeutrals(totalCards);


        //List<String> words = CollectionListManager.getWords(thematic);
        try {

            List<String> words = WordListService.getWordListByTitle(thematic).getWords();

            if (words.size() < totalCards) {
                throw new IllegalStateException("Pas assez de mots disponibles pour remplir la grille !");
            }

            Collections.shuffle(words);

            // Création des cartes
            for (int i = 0; i < greenAgents; i++) {
                gameCards.add(new DuoGameCard(-1, -1, words.remove(0)));
            }
            for (int i = 0; i < assassins; i++) {
                gameCards.add(new DuoGameCard(-1, -1, words.remove(0)));
            }
            for (int i = 0; i < neutrals; i++) {
                gameCards.add(new DuoGameCard(-1, -1, words.remove(0)));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }





    }



    /**
     * Distribue les cartes sur la grille.
     * Remplit chaque cellule de la grille avec une carte à la position spécifiée.
     */
    private void distributeCards() {
        int cardIndex = 0;
        for (int row = 0; row < rows; row++) {
            List<DuoGameCard> rowCards = new ArrayList<>();
            for (int col = 0; col < cols; col++) {
                DuoGameCard card = gameCards.get(cardIndex++);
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
     * @return Le nombre d'agents pour l'équipe spécifiée.
     */
    private int calculateTeamAgents(int totalCards) {

        int base = (int) Math.floor(totalCards * 0.3);


        return base; // Distribution par défaut ~30%
    }

    /**
     * Calcule le nombre de cartes neutres.
     *
     * @param totalCards Le nombre total de cartes.
     * @return Le nombre de cartes neutres.
     */
    private int calculateNeutrals(int totalCards) {

        return totalCards - (getGreenAgents()) - assassins;
    }


    /**
     * Affiche toutes les cartes de la grille avec leurs informations,
     * y compris le mot associé, le type de carte, et sa position (row, col).
     */
    public void displayCards() {
        System.out.println("Cartes dans la grille :");
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                DuoGameCard card = getCell(row, col);
                System.out.printf("Carte [%d, %d]: Word='%s', Type=%s%n",
                        row, col, card.getWord());
            }
        }
    }


    public List<List<DuoGameCard>> getGrid() {
        return grid;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public DuoGameCard getCell(int row, int col) {
        return grid.get(row).get(col);
    }




    public List<List<CardType>> getFirstKey() {
        return firstKey;
    }

    public List<List<CardType>> getSecondKey() {
        return secondKey;
    }



    public int getGreenAgents() {
        return greenAgents;
    }


    public int getAssassins() {
        return assassins;
    }

    public CardType getFirstTypeKey(int row, int col) {
        return firstKey.get(row).get(col);
    }

    public CardType getSecondTypeKey(int row, int col) {
        return secondKey.get(row).get(col);
    }

    /**
     * Regarde si toutes les cartes vertes du joueur donné sont retournées
     * @return
     */
    public boolean allGreenCardsChecked(int playerNumber) {
        System.out.println("allGreenCardsChecked");
        boolean res = true;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                //if  (grid.get(i).get(j).getIsChosen() !=null) {System.out.println("i = " + i + ", j = " + j + ", firstKey = " + firstKey.get(i).get(j) + ", isChosen = " + grid.get(i).get(j).getIsChosen());}
                if (playerNumber == 1) {
                    if (firstKey.get(i).get(j) == CardType.DUO_GREEN) {
                        if (grid.get(i).get(j).getIsChosen() == null || grid.get(i).get(j).getIsChosen() < 0) {
                            res = false;
                        }
                    }
                } else {
                    if (secondKey.get(i).get(j) == CardType.DUO_GREEN) {
                        if (grid.get(i).get(j).getIsChosen() == null || grid.get(i).get(j).getIsChosen() < 0) {
                            res = false;
                        }
                    }
                }
            }
        }
        return res;
    }

    /**
     * Tous les noms non associés à une carte prise
     * @return
     */
    public List<String> getAvailableStrings() {
        List<String> res = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (grid.get(i).get(j).getIsChosen() == null || grid.get(i).get(j).getIsChosen() < 0) {
                    res.add(grid.get(i).get(j).getWord());
                }
            }
        }
        return res;
    }

    /**
     * Fonction utile pour l'IA qui permet de sélectionner les mots qu'elle doit utiliser pour générer des indices
     * @param i
     * @return
     */
    public List<String> getGreenStringsByNumberNotRevealed(int i) {
        List<String> res = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (grid.get(row).get(col).getIsChosen() == null || grid.get(row).get(col).getIsChosen() < 0) {
                    if (i == 1) {
                        if (firstKey.get(row).get(col) == CardType.DUO_GREEN) {
                            res.add(grid.get(row).get(col).getWord());
                        }
                    } else {
                        if (secondKey.get(row).get(col) == CardType.DUO_GREEN) {
                            res.add(grid.get(row).get(col).getWord());
                        }
                    }
                }
            }
        }
        return res;
    }
}
