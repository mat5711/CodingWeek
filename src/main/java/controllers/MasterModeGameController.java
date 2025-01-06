package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import model.Game;
import views.PlayerModeGameView;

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
    public void initialize() {
        hourglassImageView.setImage(new Image(getClass().getResource("/assets/sablier.jpg").toString()));
    }

    @FXML
    void onPlayerTurnClicked() {
        if (PopupUtil.showConfirmationDialog("Tour des joueurs", "Passer aux joueurs de l'équipe " + game.getPlayingTeam(), "Confirmez lorsque les joueurs ont l'ordinateur en main.")) {
            PlayerModeGameView playerModeGameView = new PlayerModeGameView(mainApp, game);
            mainApp.setSceneContent(playerModeGameView.create());

        }

    }
}
