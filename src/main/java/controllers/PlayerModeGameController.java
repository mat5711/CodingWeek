package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class PlayerModeGameController {


    private MainApp mainApp;

    public PlayerModeGameController(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    ImageView hourglassImageView;

    @FXML
    public void initialize() {
        hourglassImageView.setImage(new Image(getClass().getResource("/assets/sablier.jpg").toString()));
    }


    @FXML
    void onEndTurnClicked() {
        if (PopupUtil.showConfirmationDialog("Tour des espions", "Passer aux espions", "Confirmez lorsque les espsions ont l'ordinateur en main.")) {
            mainApp.setSceneContent(views.MasterModeGameView.create(mainApp));
        }

    }
}
