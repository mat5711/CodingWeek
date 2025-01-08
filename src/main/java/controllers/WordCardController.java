package controllers;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class WordCardController {

    @FXML
    private Label labelCard;
    @FXML
    private Label labelCardReverse;

    @FXML
    private ImageView imageView;

    @FXML
    private AnchorPane card;

    private ParallelTransition currentAnimation;
    private final Duration animationDuration = Duration.millis(150);

    // Méthode pour mettre à jour le texte de la carte
    public void setCardText(String text) {
        labelCard.setText(text);
        labelCardReverse.setText(text);
    }




    @FXML
    public void initialize() {
        setUpRoundedImage();
        setupCardAnimations();

    }







    private void setUpRoundedImage() {
        Rectangle clip = new Rectangle(70, 70); // Mêmes dimensions que l'ImageView
        clip.setArcWidth(20);    // Ajustez ces valeurs pour modifier
        clip.setArcHeight(20);   // le rayon des coins arrondis
        imageView.setClip(clip);
    }

    private void setupCardAnimations() {
        card.setOnMouseEntered(event -> playHoverAnimation(true));
        card.setOnMouseExited(event -> playHoverAnimation(false));
    }

    
    private void playHoverAnimation(boolean hovering) {
        // Arrêter l'animation en cours si elle existe
        if (currentAnimation != null) {
            currentAnimation.stop();
        }

        // Créer de nouvelles transitions
        TranslateTransition translateTransition = new TranslateTransition(animationDuration, card);
        ScaleTransition scaleTransition = new ScaleTransition(animationDuration, card);

        // Définir les valeurs cibles selon l'état
        translateTransition.setToY(hovering ? -10 : 0);
        scaleTransition.setToX(hovering ? 1.03 : 1.0);
        scaleTransition.setToY(hovering ? 1.03 : 1.0);

        // Créer et configurer la transition parallèle
        currentAnimation = new ParallelTransition(
                translateTransition,
                scaleTransition
        );

        // Configurer l'effet d'ombre
        currentAnimation.setOnFinished(e -> {
            if (hovering) {
                card.setEffect(new DropShadow(15, Color.rgb(0, 0, 0, 0.4)));
            } else {
                card.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.2)));
            }
        });

        // Démarrer l'animation
        currentAnimation.play();
    }







}
