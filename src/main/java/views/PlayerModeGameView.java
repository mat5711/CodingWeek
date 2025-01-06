package views;


import common.SceneLoader;
import common.SubjectObserver;
import controllers.PlayerModeGameController;
import gameInterface.MainApp;
import javafx.scene.Parent;
import javafx.scene.layout.GridPane;
import model.Game;
import model.GameCard;
import model.InterfaceConfiguration;
import javafx.scene.control.Label;

import java.util.List;

/**
 * Vue représentant la vue du jeu lorsque c'est au joueur qui doit trouver les mots à trouver
 */
public class PlayerModeGameView implements SubjectObserver {

    /**
     * Le jeu
     */
    private Game game;

    /**
     * Le parent
     */
    private Parent root = null;


    /**
     * Constructeur par défaut
     * @param mainApp L'application principale
     * @param game Le jeu
     */
    public PlayerModeGameView(MainApp mainApp, Game game) {
        this.game = game;
        game.removeObserverByClass(this.getClass());

        game.addObserver(this);

        root = SceneLoader.loadFXML("playerModeGameView.fxml", new PlayerModeGameController(mainApp, game));

    }

    public void update() {
        if (root == null) {
            return;
        }
        GridPane gameGridPane = (GridPane) root.lookup("#gameGridPane");

        System.out.println("PlayerModeGameView.update");

        // Cartes déjà jouées

        for (List<GameCard> row : game.getGrid().getGrid()) {
            for (GameCard gameCard : row) {
                if (gameCard.getIsChosen()) {
                    int rowNumber = gameCard.getRow();
                    int colNumber = gameCard.getCol();
                    // change the color of the border of the button
                    String newColor = InterfaceConfiguration.getShared().getStringColorBasedOnCardType(gameCard.getCardType());
                    gameGridPane.getChildren().get(rowNumber * game.getGrid().getCols() + colNumber).setStyle("-fx-border-color: "+newColor+";");

                }
            }
        }

        // Cartes actuellement sélectionnées

        List<GameCard> playedCards = game.getPlayedCards();
        if (!playedCards.isEmpty()) {
            for (GameCard card : playedCards) {
                //System.out.println(card.getWord());
                int row = card.getRow();
                int col = card.getCol();
                // change the color of the border of the button
                String newColor = game.getPlayingTeam() == 1 ? "#0000ff" : "#ff0000";
                gameGridPane.getChildren().get(row * game.getGrid().getCols() + col).setStyle("-fx-border-color: "+newColor+";");
            }
        }

        // Mettre à jour l'indice et le nombre de mot à deviner
        Label hintLabel = (Label) root.lookup("#hintLabel");
        Label amountOfWordsLabel = (Label) root.lookup("#amountOfWords");
        hintLabel.setText(game.getCurrentHint());
        amountOfWordsLabel.setText(game.getCurrentHintCount() + "");
    }

    public Parent create() {
        return root;
    }
}

