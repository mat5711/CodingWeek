package model;


import common.sql.annotations.Column;
import common.sql.annotations.PersistentModel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@PersistentModel
public class ImageList implements CollectionList{
    @Column(name = "id", primaryKey = true)
    private Long id;

    @Column(name = "title")
    private String title;

    // La liste contiendra les identifiants des images dans la table images
    private List<Long> imageIds;



    public ImageList() {
        this.imageIds = new ArrayList<>();
    }

    // Getters et setters classiques
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<Long> getImageIds() { return imageIds; }
    public void setImageIds(List<Long> imageIds) { this.imageIds = new ArrayList<>(imageIds); }

    // Méthode utilitaire pour ajouter une image
    public void addImage(Path imagePath) throws IOException {
        if (!Files.exists(imagePath)) {
            throw new IOException("Image file not found: " + imagePath);
        }

        if (!imagePath.toString().toLowerCase().endsWith(".png")) {
            throw new IOException("Only PNG files are supported");
        }

        // L'ajout effectif se fera via le DataManager
    }

    // Méthode utilitaire pour récupérer une image
    public byte[] getImageData(Long imageId) {
        // La récupération effective se fera via le DataManager
        return null;
    }

    public List<String> getIds() {
        List<String> ids = new ArrayList<>();
        for (Long imageId : imageIds) {
            ids.add(imageId.toString());
        }
        return ids;
    }
}



