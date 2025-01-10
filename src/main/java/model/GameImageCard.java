package model;



import common.sql.ImageDataManager;
import common.sql.StoredImage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.ByteArrayInputStream;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.Objects;

public class GameImageCard extends AbstrGameCard implements Serializable {
    //private static final long serialVersionUID = 7L;


    private Long imageId;


    public GameImageCard(int row, int col, Long imageId, CardType cardType) {
        super(row, col, cardType);

        this.imageId = imageId;

    }



    public Long getImageId() {
        return imageId;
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
            StoredImage storedImage = ImageDataManager.getInstance().getImage(imageId);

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
