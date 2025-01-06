package model;

import javafx.scene.image.Image;

public class GameGridCell {
    private int row;
    private int col;
    private String word;
    private Image image;
    private CardType cardType;
    private boolean isSelected;





    public GameGridCell(int row, int col, String word) {
        this.row = row;
        this.col = col;
        this.word = word;
        this.cardType = null;
        this.image = null;
        this.isSelected = false;
    }

    public int getRow() {return row;}
    public int getCol() {return col;}
    public String getWord() {return word;}
    public void setWord(String word) {this.word = word;}
    public Image getImage() {return image;}
    public void setImage(Image image) {this.image = image;}
    public boolean isSelected() {return isSelected;}
    public void setSelected(boolean isSelected) {this.isSelected = isSelected;}

}
