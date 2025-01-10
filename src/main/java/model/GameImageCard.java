package model;



import common.sql.DataManager;
import common.sql.ImageDataManager;
import common.sql.StoredImage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.ByteArrayInputStream;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.Objects;

public class GameImageCard implements Serializable {
    //private static final long serialVersionUID = 7L;

    private int row;
    private int col;
    private Long imageId;
    private CardType cardType;
    private Integer isChosen; // null si non choisie, sinon le numéro de l'équipe qui l'a choisie


    public GameImageCard(int row, int col, Long imageId, CardType cardType) {
        this.row = row;
        this.col = col;
        this.imageId = imageId;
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

    public Long getImageId() {
        return imageId;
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
    public Image createImage() throws SQLException {
        // TODO : vérifier que path est une image valide
        // example of word : src/main/resources/imagesPourTests/red_agent_1.png
        //Image image = new Image(getClass().getResource(word.substring(18)).toExternalForm());

        try {
            StoredImage storedImage = DataManager.getInstance().getImage(imageId);

            if(storedImage != null) {
                ByteArrayInputStream bis = new ByteArrayInputStream(storedImage.getData());
                Image image = new Image(bis);
                return image;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


        return null;
    }
}
