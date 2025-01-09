package controllers;

import common.sql.DataManager;
import common.sql.ImageDataManager;
import gameInterface.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import model.CollectionList;
import model.ImageList;
import model.WordList;
import views.ImageListEditorView;
import views.WordlistEditorView;

import javax.xml.crypto.Data;
import java.util.List;

/**
 * Associé à la vue WordlistEditor.fxml, ce contrôleur permet de gérer l'édition des listes de mots.
 * - Ajouter un mot (manuel)
 * - Ajouter des mots (importer depuis un fichier texte)
 * - Supprimer un mot
 * - Modifier un mot
 */
public class CollectionPickerController {
    private MainApp mainApp;

    private DataManager dataManager;

    private ImageDataManager imageDataManager;

    public CollectionPickerController(MainApp mainApp) {
        this.mainApp = mainApp;
        dataManager = DataManager.getInstance();
        imageDataManager = ImageDataManager.getInstance();
    }



    @FXML
    private ListView<String> wordNamesListView;

    @FXML
    private ListView<String> imageNamesListView;

    @FXML
    public void initialize() {
        wordNamesListView.getItems().clear();
        imageNamesListView.getItems().clear();
        for(WordList wordList : dataManager.getWordLists()) {
            wordNamesListView.getItems().add("<Mots> "+ wordList.getTitle());
        }
        for(ImageList imageList : imageDataManager.getAllImageLists()){
            imageNamesListView.getItems().add("<Images> "+ imageList.getTitle());
        }
        wordNamesListView.getSelectionModel().selectFirst();
        imageNamesListView.getSelectionModel().clearSelection();
        synchronizeSelections();
    }

    private void synchronizeSelections() {
        wordNamesListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                imageNamesListView.getSelectionModel().clearSelection();
            }
        });

        imageNamesListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                wordNamesListView.getSelectionModel().clearSelection();
            }
        });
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
    public CollectionList getSelectedCollection() {
        ListView<String> currentUsedView;
        if(wordNamesListView.getSelectionModel().getSelectedItem() != null) {
            currentUsedView = wordNamesListView;
        }
        else{
            currentUsedView = imageNamesListView;
        }
        String selectedList = currentUsedView.getSelectionModel().getSelectedItem();
        selectedList = selectedList.substring(selectedList.indexOf(' ') + 1);
        CollectionList selectedCollection = getWordListFromTitle(selectedList);
        if(selectedCollection == null) {
            return getImageListFromTitle(selectedList);
        }
       else{
           return selectedCollection;
        }
    }

    private ImageList getImageListFromTitle(String title) {
        List<ImageList> imageLists = DataManager.getInstance().fetch(ImageList.class);
        for(ImageList imageList : imageLists){
            if(imageList.getTitle().equals(title)){
                return imageList;
            }
        }
        return null;
    }

    private WordList getWordListFromTitle(String title) {
        List<WordList> wordLists = DataManager.getInstance().fetch(WordList.class);
        for(WordList wordList : wordLists){
            if(wordList.getTitle().equals(title)){
                return wordList;
            }
        }
        return null;
    }

    /**
     * Prend un string de la forme <Tag> Nom et enlève le tag pour renvoyer Nom
     * @return Le nom sans le tag d'une collection
     */
    private String removeTag(String taggedTitle){
        return taggedTitle.substring(taggedTitle.indexOf(' ') + 1);
    }

    @FXML
    void onDeleteListClicked(ActionEvent event) {
        if(wordNamesListView.getSelectionModel().getSelectedItem() != null) {
            String taggedWordListTitle = wordNamesListView.getSelectionModel().getSelectedItem();
            String wordListTitle = removeTag(taggedWordListTitle);
            WordList wordList = getWordListFromTitle(wordListTitle);
            DataManager.getInstance().delete(WordList.class, wordList.getId());
        }
        else{
            String taggedImageListTitle = imageNamesListView.getSelectionModel().getSelectedItem();
            System.out.println("imageTitle: " + taggedImageListTitle);
            String imageListTitle = removeTag(taggedImageListTitle);
            ImageList imagelist = getImageListFromTitle(imageListTitle);
            ImageDataManager.getInstance().delete(ImageList.class, imagelist.getId());
        }
    }

    @FXML
    void onEditListClicked(ActionEvent event) {
        if(wordNamesListView.getSelectionModel().getSelectedItem() != null) {
            String taggedWordListTitle = wordNamesListView.getSelectionModel().getSelectedItem();
            String wordListTitle = removeTag(taggedWordListTitle);
            System.out.println("Titre: "+ wordListTitle);
            WordList wordList = getWordListFromTitle(wordListTitle);
            WordlistEditorView wordlistEditorView = new WordlistEditorView(mainApp, wordList);
            mainApp.setSceneContent(wordlistEditorView.create());
        }
        else{
            String taggedImageListTitle = imageNamesListView.getSelectionModel().getSelectedItem();
            String imageListTitle = removeTag(taggedImageListTitle);
            ImageList imagelist = getImageListFromTitle(imageListTitle);
            ImageListEditorView imageListEditorView = new ImageListEditorView(mainApp, imagelist);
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
