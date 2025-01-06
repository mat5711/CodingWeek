package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import model.Game;
import model.GameGrid;
import views.PlayerModeGameView;
import javafx.scene.control.Label;

public class MasterModeGameController {


    private MainApp mainApp;
    private Game game;

    public MasterModeGameController(MainApp mainApp, Game game) {
        this.mainApp = mainApp;
        this.game = game;
    }

    @FXML
    ImageView hourglassImageView;

    @FXML
    GridPane gameGridPane;

    @FXML
    public void initialize() {
        hourglassImageView.setImage(new Image(getClass().getResource("/assets/sablier.jpg").toString()));
        GameGrid grid = game.getGrid();
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                final int row = i;
                final int col = j;
                Label label = new Label(grid.getCell(i, j).getWord());
                // add a border
                label.setStyle("-fx-border-color: #000");
                gameGridPane.add(label, j, i);

            }
        }
        game.notifyObservers();
    }

    @FXML
    void onPlayerTurnClicked() {
        if (PopupUtil.showConfirmationDialog("Tour des joueurs", "Passer aux joueurs de l'équipe " + game.getPlayingTeam(), "Confirmez lorsque les joueurs ont l'ordinateur en main.")) {
            PlayerModeGameView playerModeGameView = new PlayerModeGameView(mainApp, game);
            mainApp.setSceneContent(playerModeGameView.create());
            game.notifyObservers();

        }

    }
}
