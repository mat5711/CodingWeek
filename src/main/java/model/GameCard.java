package model;

import javafx.scene.image.Image;

public class GameCard {
    private int row;
    private int col;
    private String word;
    private Image image;
    private CardType cardType;
    private boolean isChosen; // true si la carte a été choisie, et validée à un tour





    public GameCard(int row, int col, String word, CardType cardType) {
        this.row = row;
        this.col = col;
        this.word = word;
        this.cardType = cardType;
        this.image = null;
        isChosen = false;
    }

    public int getRow() {return row;}
    public void setRow(int row) {this.row = row;}

    public int getCol() {return col;}
    public void setCol(int col) {this.col = col;}

    public String getWord() {return word;}
    public void setWord(String word) {this.word = word;}

    public CardType getCardType() {return cardType;}
    public void setCardType(CardType cardType) {this.cardType = cardType;}

    public Image getImage() {return image;}
    public void setImage(Image image) {this.image = image;}

    public boolean getIsChosen() {return isChosen;}
    public void setIsChosen(boolean isChosen) {this.isChosen = isChosen;}
}
