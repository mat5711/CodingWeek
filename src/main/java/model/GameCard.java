package model;

import javafx.scene.image.Image;

import java.io.Serializable;
import java.util.Objects;

public class GameCard extends AbstrGameCard implements Serializable {
    private static final long serialVersionUID = 7L;


    private String word;

    public GameCard(int row, int col, String word, CardType cardType) {
        super(row, col, word, cardType);

        this.word = word;

    }


    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }



}
