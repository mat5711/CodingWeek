package controllers;

import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.GameCard;
import model.GameImageCard;

import java.sql.SQLException;

public class ImageCardController {

    @FXML
    private ImageView imageView;

    @FXML
    private ImageView guessCard;

    @FXML
    private AnchorPane card;

    private ParallelTransition currentAnimation;
    private final Duration animationDuration = Duration.millis(150);

    // Méthode pour mettre à jour le texte de la carte
    public void setCardImage(GameImageCard gameImageCard) {





        Platform.runLater(() -> {
            Image image = null;
            try {
                image = gameImageCard.createImage();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

            System.out.println(image);
            guessCard.setImage(image);
        });

//        Stage popupStage = new Stage();
//        popupStage.initModality(Modality.APPLICATION_MODAL);
//        popupStage.setTitle("Image Popup");
//
//        // Affichage de l'image
//        ImageView imageView = new ImageView(image);
//        imageView.setPreserveRatio(true);
//        imageView.setFitWidth(300); // Taille maximale en largeur
//
//        // Layout du popup
//        VBox popupLayout = new VBox(10, imageView);
//        popupLayout.setStyle("-fx-padding: 20px; -fx-alignment: center;");
//
//        Scene popupScene = new Scene(popupLayout, 350, 350); // Taille du popup
//        popupStage.setScene(popupScene);
//        popupStage.show();
        //imageView.setImage(new Image("image/codeNames.png"));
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


//    private void setCardAnimation() {
//        // Transition pour le mouvement vertical
//        TranslateTransition translateTransition = new TranslateTransition(Duration.millis(150), card);
//
//        // Transition pour l'effet d'ombre
//        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(150), card);
//
//        // Animation au survol
//        card.setOnMouseEntered(event -> {
//            translateTransition.setToY(-10);
//            translateTransition.play();
//
//            scaleTransition.setToX(1.03);
//            scaleTransition.setToY(1.03);
//            scaleTransition.play();
//
//            // Augmente l'ombre
//            card.setEffect(new DropShadow(15, Color.rgb(0, 0, 0, 0.4)));
//        });
//
//        // Animation quand la souris quitte la carte
//        card.setOnMouseExited(event -> {
//            translateTransition.setToY(0);
//            translateTransition.play();
//
//            scaleTransition.setToX(1.0);
//            scaleTransition.setToY(1.0);
//            scaleTransition.play();
//
//            // Réduit l'ombre
//            card.setEffect(new DropShadow(10, Color.rgb(0, 0, 0, 0.2)));
//        });
//    }




}
