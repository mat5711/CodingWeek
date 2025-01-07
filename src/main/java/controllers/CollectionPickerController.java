package controllers;

import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import model.CollectionList;
import model.ImageList;
import model.WordList;
import utils.CollectionListManager;
import views.ImageListEditorView;
import views.WordlistEditorView;

/**
 * Associé à la vue WordlistEditor.fxml, ce contrôleur permet de gérer l'édition des listes de mots.
 * - Ajouter un mot (manuel)
 * - Ajouter des mots (importer depuis un fichier texte)
 * - Supprimer un mot
 * - Modifier un mot
 */
public class CollectionPickerController {
    private MainApp mainApp;

    public CollectionPickerController(MainApp mainApp) {
        this.mainApp = mainApp;
    }


    @FXML
    private ListView<String> collectionNamesListView;

    @FXML
    public void initialize() {
        collectionNamesListView.getItems().clear();
        for (String title : CollectionListManager.getInstance().getTitles()) {
            if(CollectionListManager.getInstance().getCollection(title) instanceof WordList) {
                collectionNamesListView.getItems().add("<Mots> " + title);
            }
            else{
                collectionNamesListView.getItems().add("<Images> " + title);
            }
        }
        collectionNamesListView.getSelectionModel().selectFirst();
    }

    @FXML
    public void onExit(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    public void onPreviousPage(ActionEvent event) {
        mainApp.setSceneContent(views.MainMenuView.create(mainApp));
    }

    /**
     * Permet de récupèrer la WordList qui est sélectionné
     * @return La WordList sélectionné
     */
    public CollectionList getSelectedWordlist() {
        String selectedList = collectionNamesListView.getSelectionModel().getSelectedItem();
        selectedList = selectedList.substring(selectedList.indexOf(' ') + 1);
        return CollectionListManager.getInstance().getCollection(selectedList);
    }

    @FXML
    void onDeleteListClicked(ActionEvent event) {
        CollectionList collection = getSelectedWordlist();
        CollectionListManager.getInstance().deleteCollection(collection);
    }

    @FXML
    void onEditListClicked(ActionEvent event) {
        CollectionList collection = getSelectedWordlist();
        if(collection instanceof WordList){
            System.out.println("On edite une WordList");
            WordlistEditorView wordlistEditorView = new WordlistEditorView(mainApp, collection);
            mainApp.setSceneContent(wordlistEditorView.create());
        }
        else{
            System.out.println("On edite une ImageList");
            ImageListEditorView imageListEditorView = new ImageListEditorView(mainApp, collection);
            mainApp.setSceneContent(imageListEditorView.create());
        }
    }

    @FXML
    void onNewWordListClicked(ActionEvent event) {
        WordlistEditorView wordlistEditorView = new WordlistEditorView(mainApp);
        mainApp.setSceneContent(wordlistEditorView.create());
    }

    @FXML
    void onNewImageListClicked(ActionEvent event) {
        ImageListEditorView imageListEditorView = new ImageListEditorView(mainApp);
        mainApp.setSceneContent(imageListEditorView.create());
    }
}
