package model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.io.File;
/**
 * Classe représentant une liste d'images dans laquelle sont stockés les chemins des fichiers d'images.
 * Cette classe étend la classe {@link CollectionList} et permet de gérer une collection de chemins de fichiers d'images.
 */
public class ImageList extends CollectionList {

    /**
     * Constructeur pour créer une ImageList avec un titre.
     *
     * @param title Le titre de la ImageList.
     */
    public ImageList(String title) {
        super(title);
    }

    /**
     * Constructeur qui permet d'initialiser l'objet avec des images directement dans sa collection
     * @param title Le titre
     * @param filePaths Une liste de chemins vers les images de la collection
     */
    public ImageList(String title, ArrayList<String> filePaths) {
        super(title,filePaths);
    }

    /**
     * Constructeur par copie d'une imaagelist existante
     * @param imageList L'imagelist que l'on veut copier
     */
    public ImageList(ImageList imageList) {
        super(imageList);
    }

    /**
     * Permet de vérifier si le filepath passé en paramètre
     * est bien un String qui a la forme d'un filepath et
     * qu'il existe bien une image à l'adresse du filepath donné
     * @param filePath Le filePath que l'on veut vérfier
     * @return Vrai si le filePath est correct, faux sinon
     */
    public static boolean checkFilePath(String filePath) {
        List<String> validExtensions = Arrays.asList("jpg", "jpeg", "png", "bmp", "gif", "tiff", "webp");
        if (filePath == null || filePath.trim().isEmpty()) {
            return false;
        }
        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            return false;
        }
        String fileName = file.getName();
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            return false;
        }
        String fileExtension = fileName.substring(dotIndex + 1).toLowerCase();
        return validExtensions.contains(fileExtension);
    }

    /**
     * Sauvegarde la ImageList dans un fichier JSON.
     *
     * @param filepath Le chemin du fichier où la ImageList sera sauvegardée.
     */
    @Override
    public void saveCollection(String filepath) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Map<String, Object> imageListData = new HashMap<>();
        imageListData.put("title", getTitle());
        imageListData.put("items", items);

        try (FileWriter writer = new FileWriter(filepath)) {
            gson.toJson(imageListData, writer);
            System.out.println("Image list sauvegardée avec succès.");
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de la image list : " + e.getMessage());
        }
    }

    /**
     * Sauvegarde la collection dans un fichier JSON.
     * La collection sera automatiquement sauvegardée dans le dossier approprié :
     * - WordList dans le dossier "wordlists"
     * - ImageList dans le dossier "imagelists"
     */
    public void saveCollection(){
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Map<String, Object> collectionData = new HashMap<>();
        collectionData.put("title", title);
        collectionData.put("items", items);
        String directory = "src/main/resources/imagelists/";
        String filepath = directory + title + ".json";
        try (FileWriter writer = new FileWriter(filepath)) {
            gson.toJson(collectionData, writer);
            System.out.println("Collection sauvegardée avec succès dans '" + filepath + "'.");
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de la collection : " + e.getMessage());
        }
    }

    /**
     * Charge une ImageList depuis un fichier JSON.
     *
     * @param filepath Le chemin du fichier à charger.
     * @return L'ImageList chargée depuis le fichier.
     */
    public static ImageList loadImageList(String filepath) {
        Gson gson = new GsonBuilder().create();
        try (FileReader reader = new FileReader(filepath)) {
            return gson.fromJson(reader, ImageList.class);
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de la wordlist : " + e.getMessage());
            return null;
        }
    }
}