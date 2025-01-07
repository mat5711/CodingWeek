package controllers;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

public class CardController {

    @FXML
    private Label labelCard;
    @FXML
    private Label labelCardReverse;

    @FXML
    private AnchorPane card;

    // Méthode pour mettre à jour le texte de la carte
    public void setCardText(String text) {
        labelCard.setText(text);
        labelCardReverse.setText(text);
    }


    private boolean isFlipped = false; // Indique l'état actuel (recto ou verso)

    @FXML
    private void initialize() {

    }




}
