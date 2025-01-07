package controllers;

import common.PopupUtil;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import model.Game;
import model.GameGrid;
import model.Hourglass;
import views.MasterModeGameView;
import javafx.geometry.Insets;

public class PlayerModeGameController {


    private MainApp mainApp;
    private Game game;

    /**
     * Vrai si une fenêtre de dialogue est ouverte
     */
    private boolean isPrompting;

    public PlayerModeGameController(MainApp mainApp, Game game) {
        this.mainApp = mainApp;
        this.game = game;
        isPrompting = false;
    }

    @FXML
    ImageView hourglassImageView;

    @FXML
    AnchorPane mainPane;

    @FXML
    public void initialize() {
        hourglassImageView.setImage(new Image(getClass().getResource("/assets/sablier.jpg").toString()));
        GameGrid grid = game.getGrid();
        GridPane gameGridPane = new GridPane();
        gameGridPane.setPrefSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
        gameGridPane.setHgap(10);
        gameGridPane.setVgap(10);
        gameGridPane.setPadding(new Insets(20, 150, 10, 10));
        gameGridPane.setId("gameGridPane");
        mainPane.getChildren().add(gameGridPane);

        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                final int row = i;
                final int col = j;
                Button button = new Button(grid.getCell(i, j).getWord());
                gameGridPane.add(button, j, i);
                button.setOnAction(event -> {
                    game.onPlayerClicked(row, col);
                });
            }
        }
        game.notifyObservers();
    }


    @FXML
    public void onEndTurnClicked() {
        System.out.println("PlayerModeGameController.onEndTurnClicked");
        isPrompting = true;
        Hourglass currentHourglass = game.getHourglass();
        if (currentHourglass != null) {
            currentHourglass.pause();
        }
        PopupUtil.showConfirmationDialog("Tour des espions", "Passer aux espions", "Confirmez lorsque les espions ont l'ordinateur en main.", confirmed -> {

            if (confirmed) {
                System.out.println("PlayerModeGameController.onEndTurnClicked and checked");
                game.switchPlayingTeam();
                game.spyTurn();
                MasterModeGameView masterModeGameView = new MasterModeGameView(mainApp, game);
                mainApp.setSceneContent(masterModeGameView.create());
                game.notifyObservers();
                return;
            } else {
                if (currentHourglass != null) {
                    currentHourglass.resume();
                }
                isPrompting = false;
            }
        });
    }


    public boolean getIsPrompting() {
        return isPrompting;
    }

}
