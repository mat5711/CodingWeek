package controllers;



import common.sql.DataManager;
import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import model.Player;

import java.io.IOException;
import java.util.List;

public class PlayerCardController {
    private MainApp mainApp;

    public PlayerCardController(MainApp mainApp) {
        this.mainApp = mainApp;
    }
    @FXML
    private Label nameLabel;
    @FXML
    private Label teamLabel;
    @FXML
    private Label gamesPlayedLabel;
    @FXML
    private Label gamesWonAsSpyLabel;
    @FXML
    private Label gamesWonAsPlayerLabel;

    @FXML
    public void initialize() {
        List<Player> players = DataManager.getInstance().fetch(Player.class);
        displayPlayerCards(players);
    }


    public void setPlayerData(Player player) {
        nameLabel.setText(player.getName());
        teamLabel.setText(player.getTeam() != null ? player.getTeam().toString() : "Aucune équipe");
        //gamesPlayedLabel.setText("Parties jouées: " + player.getAmountOfGamesPlayed());
        //gamesWonAsSpyLabel.setText("Gagnées comme espion: " + player.getWonGamesAsSpy());
        //gamesWonAsPlayerLabel.setText("Gagnées comme joueur: " + player.getWonGamesAsPlayer());
    }

    private void displayPlayerCards(List<Player> players) {
        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        int col = 0;
        int row = 0;
        for (Player player : players) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/playerCard.fxml"));
            AnchorPane playerCard = null;
            try {
                playerCard = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            PlayerCardController controller = loader.getController();
            controller.setPlayerData(player);

            gridPane.add(playerCard, col, row);
            col++;
            if (col >= 3) { // Par exemple, 3 colonnes par ligne
                col = 0;
                row++;
            }
        }

        //mainApp.getChildren().clear();
        //mainPane.getChildren().add(gridPane);
    }


}
