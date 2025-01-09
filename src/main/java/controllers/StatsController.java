package controllers;


import gameInterface.MainApp;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import model.Player;
import common.sql.DataManager;

import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.Label;


import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import model.Player;

public class StatsController {

    private MainApp mainApp;

    @FXML
    private Button backButton;

    public StatsController(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    private ComboBox<Player> playerSelector;

    @FXML
    private Label wonAsSpy;

    @FXML
    private Label wonAsPlayer;

    @FXML
    private Label totalGames;

    @FXML
    private Label winRate;

    @FXML
    public void initialize() {
        // Charger la liste des joueurs
        List<Player> players = DataManager.getInstance().fetch(Player.class);
        System.out.println(players);
        playerSelector.getItems().addAll(players);

        // Configurer l'affichage des noms dans la ComboBox
        playerSelector.setCellFactory(param -> new ListCell<Player>() {
            @Override
            protected void updateItem(Player player, boolean empty) {
                super.updateItem(player, empty);
                if (empty || player == null) {
                    setText(null);
                } else {
                    setText(player.getName());
                }
            }
        });

        // Même chose pour le bouton de la ComboBox
        playerSelector.setButtonCell(new ListCell<Player>() {
            @Override
            protected void updateItem(Player player, boolean empty) {
                super.updateItem(player, empty);
                if (empty || player == null) {
                    setText(null);
                } else {
                    setText(player.getName());
                }
            }
        });

        // Mettre à jour les statistiques lorsqu'un joueur est sélectionné
        playerSelector.setOnAction(event -> updateStats());
    }

    private void updateStats() {
        Player selectedPlayer = playerSelector.getValue();

        if (selectedPlayer != null) {
            // Mettre à jour les labels avec les statistiques du joueur
            wonAsSpy.setText(String.valueOf(selectedPlayer.getWonGamesAsSpy()));
            wonAsPlayer.setText(String.valueOf(selectedPlayer.getWonGamesAsPlayer()));
            totalGames.setText(String.valueOf(selectedPlayer.getAmountOfGamesPlayed()));

            // Calculer et afficher le pourcentage de victoires
            int totalWins = selectedPlayer.getWonGamesAsSpy() + selectedPlayer.getWonGamesAsPlayer();
            double winRateValue = selectedPlayer.getAmountOfGamesPlayed() > 0
                    ? (double) totalWins / selectedPlayer.getAmountOfGamesPlayed() * 100
                    : 0;
            winRate.setText(String.format("%.1f%%", winRateValue));
        } else {
            // Réinitialiser les labels si aucun joueur n'est sélectionné
            wonAsSpy.setText("0");
            wonAsPlayer.setText("0");
            totalGames.setText("0");
            winRate.setText("0%");
        }
    }
}
