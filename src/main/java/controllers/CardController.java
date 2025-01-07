package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class CardController {

    @FXML
    private Label labelCard;

    // Méthode pour mettre à jour le texte de la carte
    public void setCardText(String text) {
        labelCard.setText(text);
    }
}
