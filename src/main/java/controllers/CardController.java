package controllers;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

public class CardController {

    @FXML
    private Label labelCard;
    @FXML
    private Label labelCardReverse;

    @FXML
    private ImageView imageView;

    @FXML
    private AnchorPane card;

    // Méthode pour mettre à jour le texte de la carte
    public void setCardText(String text) {
        labelCard.setText(text);
        labelCardReverse.setText(text);
    }


    private boolean isFlipped = false; // Indique l'état actuel (recto ou verso)

    @FXML
    public void initialize() {
        Rectangle clip = new Rectangle(70, 70); // Mêmes dimensions que l'ImageView
        clip.setArcWidth(20);    // Ajustez ces valeurs pour modifier
        clip.setArcHeight(20);   // le rayon des coins arrondis
        imageView.setClip(clip);
    }




}
