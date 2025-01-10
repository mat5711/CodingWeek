package controllers;

import common.DuoGameParameters;
import common.GameModes;
import common.PopupUtil;
import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import model.DuoGame;
import model.Game;
import model.Player;
import views.*;

import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.FileInputStream;

public class GameModeController {

    private final MainApp mainApp;

    public GameModeController(MainApp mainApp) {
        this.mainApp = mainApp;
    }



    @FXML
    private Button blitzMode;

    @FXML
    private Button exitButton;

    @FXML
    private Button normalMode;

    @FXML
    private Button previousPageButton;

    @FXML
    private Button soloMode;

    @FXML
    void onBlitzMode(ActionEvent event) {
        SettingsView settingsView = new SettingsView(mainApp, GameModes.BLITZ);
        mainApp.setSceneContent(settingsView.create());
    }

    @FXML
    void onExit(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    void onNormalMode(ActionEvent event) {
        SettingsView settingsView = new SettingsView(mainApp, GameModes.NORMAL);
        mainApp.setSceneContent(settingsView.create());
    }

    @FXML
    void onPreviousPage(ActionEvent event) {
        mainApp.setSceneContent(views.MainMenuView.create(mainApp));

    }

    @FXML
    void onSoloMode(ActionEvent event) {
       DuoSettingsView settingsView = new DuoSettingsView(mainApp, GameModes.SOLO);
       mainApp.setSceneContent(settingsView.create());

    }

    @FXML
    void onLoadGame(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load Game");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Game Files", "*"));
        File file = fileChooser.showOpenDialog(mainApp.getPrimaryStage());
        if (file != null) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
                Game loadedGame = (Game) in.readObject();
                if (loadedGame.isSpyTurn()) {
                    MasterModeGameView masterModeGameView = new MasterModeGameView(mainApp, loadedGame);
                    mainApp.setSceneContent(masterModeGameView.create());
                    loadedGame.notifyObservers();
                } else {
                    PlayerModeGameView playerModeGameView = new PlayerModeGameView(mainApp, loadedGame);
                    mainApp.setSceneContent(playerModeGameView.create());
                    loadedGame.notifyObservers();
                }
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
                PopupUtil.basicInformation("Failed to load the game.");
            }
        }
    }


}
