package model;

public class Game {
    private GameGrid gameGrid;
    private Hourglass hourglass;
    private String clue;
    private int wordNumber; //Nombre de mot lié à l'indice. CF les règles


    public Game(GameGrid gameGrid, Hourglass hourglass, String clue, int wordNumber) {
        this.gameGrid = gameGrid;
        this.hourglass = hourglass;
        this.clue = clue;
        this.wordNumber = wordNumber;

    }

    public GameGrid getGameGrid() {return gameGrid;}
    public Hourglass getHourglass() {return hourglass;}
    public String getClue() {return clue;}
    public int getWordNumber() {return wordNumber;}


}
