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
import javafx.stage.FileChooser;
import model.Game;
import model.GameGrid;
import model.Hourglass;
import model.Team;
import views.MasterModeGameView;
import javafx.geometry.Insets;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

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
                    askVerification(row, col);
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
        // Deux choix : si qqn a gagné, fin de partie, sinon on continue
        Game.GameOverResult gameOver = game.isGameOver();
        if (gameOver != null) {
            // finito


            PopupUtil.showConfirmationDialog("Fin de partie", gameOver.message(), "Confirmez lorsque vous avez terminé.", confirmed -> {
                if (confirmed) {
                    System.out.println("PlayerModeGameController.onEndTurnClicked and checked");
                    mainApp.setSceneContent(views.MainMenuView.create(mainApp));
                    game.notifyObservers();
                }
            });
            return;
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

    /**
     * A chaque clic sur une case, un joueur a deux choix : soit la valider, et sa vraie couleur est révélée.
     * Soit ils ne sont pas sûrs et rien ne se passent
     */
    public void askVerification(int row, int col) {
        isPrompting = true;
        PopupUtil.showConfirmationDialog("Vérification", "Vérifier la carte", "Confirmez lorsque vous avez vérifié la carte.", confirmed -> {
            if (confirmed) {
                System.out.println("PlayerModeGameController.askVerification and checked");
                Integer verified = game.onPlayerClicked(row, col);
                if (verified == null) {
                    // La carte est mal choisie, on passe le tour
                    PopupUtil.showConfirmationDialog("Mauvais choix", "La carte était à l'autre équipe", "Confirmez pour passer au tour suivant.", confirmed1 -> {
                        if (confirmed1) {
                            onEndTurnClicked();
                            return;
                        }
                    });
                }
            }
        });
        isPrompting = false;
    }

    /**
     * Affiche les règles du jeu
     */
    @FXML
    public void onRulesMenuClicked() {
        PopupUtil.basicInformation("Règles du jeu : \n\nLe but du jeu est de trouver tous les mots de votre équipe avant l'équipe adverse.\n" +
                "Les espions doivent donner un indice et le nombre de mots à deviner, tandis que les joueurs doivent deviner les mots.\n" +
                "Attention, il y a des cartes neutres et une carte assassin. Bonne chance !");
    }

    /**
     * Permet de sauvegarder la partie dans un fichier
     */
    @FXML
    public void saveGameClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Game");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Game Files", "*.game"));
        File file = fileChooser.showSaveDialog(mainApp.getPrimaryStage());
        if (file != null) {
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
                out.writeObject(game);
                PopupUtil.basicInformation("Game saved successfully.");
            } catch (IOException e) {
                e.printStackTrace();
                PopupUtil.basicInformation("Failed to save the game.");
            }
        }
    }

}
