package model;

import javafx.scene.image.Image;

import java.io.Serializable;
import java.util.List;

public class DuoGameCard implements Serializable {
    private static final long serialVersionUID = 7L;

    private int row;
    private int col;
    private String word;
    /**
     * null si non choisie,
     * sinon si la carte a été choisie par un joueur pour qui la carte était neutre, alors - (numéro du joueur dont la clé a été utilisée)
     * sinon si la carte a été choisie par un joueur pour qui la carte était verte, alors + (numéro du joueur)
     */
    private Integer isChosen; // null si non choisie, sinon le numéro du joueur qui l'a choisie


    public DuoGameCard(int row, int col, String word) {
        this.row = row;
        this.col = col;
        this.word = word;
        isChosen = null;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }



    public Integer getIsChosen() {
        return isChosen;
    }

    public void setIsChosen(Integer isChosen) {
            this.isChosen = isChosen;
    }


}
