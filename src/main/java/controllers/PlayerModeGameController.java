package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import model.Game;
import views.MasterModeGameView;

public class PlayerModeGameController {


    private MainApp mainApp;
    private Game game;

    public PlayerModeGameController(MainApp mainApp, Game game) {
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
    void onEndTurnClicked() {
        game.switchPlayingTeam();
        if (PopupUtil.showConfirmationDialog("Tour des espions", "Passer aux espions", "Confirmez lorsque les espsions ont l'ordinateur en main.")) {
            MasterModeGameView masterModeGameView = new MasterModeGameView(mainApp, game);
            mainApp.setSceneContent(masterModeGameView.create());
        }

    }
}
