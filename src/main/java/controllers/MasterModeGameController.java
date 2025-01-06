package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class MasterModeGameController {


    private MainApp mainApp;

    public MasterModeGameController(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    ImageView hourglassImageView;

    @FXML
    public void initialize() {
        hourglassImageView.setImage(new Image(getClass().getResource("/assets/sablier.jpg").toString()));
    }

    @FXML
    void onPlayerTurnClicked() {
        if (PopupUtil.showConfirmationDialog("Tour des joueurs", "Passer aux joueurs de l'équipe [todo]", "Confirmez lorsque les joueurs ont l'ordinateur en main.")) {
            mainApp.setSceneContent(views.PlayerModeGameView.create(mainApp));

        }

    }
}
