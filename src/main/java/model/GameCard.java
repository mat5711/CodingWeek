package model;

import javafx.scene.image.Image;

import java.io.Serializable;
import java.util.Objects;

public class GameCard implements Serializable {
    private static final long serialVersionUID = 7L;

    private int row;
    private int col;
    private String word;
    private CardType cardType;
    private Integer isChosen; // null si non choisie, sinon le numéro de l'équipe qui l'a choisie


    public GameCard(int row, int col, String word, CardType cardType) {
        this.row = row;
        this.col = col;
        this.word = word;
        this.cardType = cardType;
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

    public CardType getCardType() {
        return cardType;
    }

    public void setCardType(CardType cardType) {
        this.cardType = cardType;
    }

    public Integer getIsChosen() {
        return isChosen;
    }

    public void setIsChosen(Integer isChosen) {
        this.isChosen = isChosen;
    }

    /**
     * Lorsqu'une équipe clique sur une carte et est validée, la carte est alors "chosen"
     * Il faut aussi renvoyer l'information : est-elle de la bonne équipe, ou bien est-ce l'assassin ?
     * - Assassin : -1
     * - Bonne équipe : 1 ou 2
     * - Mauvaise équipe : null
     *
     * @param playingTeam l'équipe courante. Permet de savoir si la carte est de la bonne couleur
     */
    public Integer verify(Team playingTeam) {

        if (isChosen == null) {
            isChosen = playingTeam.getId();
        }
        if (cardType == CardType.ASSASSIN) {
            return -1;
        } else if (cardType == CardType.BLUE_AGENT && playingTeam.getTeamColor() == CardType.BLUE_AGENT) {
            return 1;
        } else if (cardType == CardType.RED_AGENT && playingTeam.getTeamColor() == CardType.RED_AGENT) {
            return 2;
        } else {
            return null;
        }
    }

    /**
     * Génère une image associée au path dans word
     * @return
     */
    public Image createImage() {
        // TODO : vérifier que path est une image valide
        // example of word : src/main/resources/imagesPourTests/red_agent_1.png
        Image image = new Image(getClass().getResource(word.substring(18)).toExternalForm());
        return image;
    }
}
