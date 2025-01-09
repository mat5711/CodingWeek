package common.sql;
import model.ImageList;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestionnaire des données liées aux images dans la base de données.
 * Cette classe permet de gérer les images et les listes d'images (ImageLists) dans la base de données,
 * y compris l'ajout, la récupération, la suppression et la gestion des relations entre les listes d'images et les images.
 */
public class ImageDataManager extends DataManager {
    private static ImageDataManager instance;

    private ImageDataManager() {
        super();
        initializeImageTables();
    }

    /**
     * Retourne l'instance unique de ImageDataManager (Singleton).
     * Si l'instance n'a pas encore été créée, elle sera instanciée.
     *
     * @return L'instance unique de ImageDataManager.
     */
    public static ImageDataManager shared() {
        if (instance == null) {
            instance = new ImageDataManager();
        }
        return instance;
    }

    /**
     * Initialise les tables nécessaires pour stocker les informations sur les images et les relations avec les listes d'images.
     * Si les tables n'existent pas, elles sont créées.
     */
    private void initializeImageTables() {
        try {
            executeUpdate(
                    "CREATE TABLE IF NOT EXISTS images (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "filename TEXT NOT NULL," +
                            "data BLOB NOT NULL," +
                            "size INTEGER NOT NULL," +
                            "mime_type TEXT NOT NULL," +
                            "upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            executeUpdate(
                    "CREATE TABLE IF NOT EXISTS imagelist_imagepaths (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "parent_id INTEGER," +
                            "image_id INTEGER," +
                            "FOREIGN KEY(parent_id) REFERENCES imagelist(id)," +
                            "FOREIGN KEY(image_id) REFERENCES images(id))"
            );
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create image tables", e);
        }
    }

    /**
     * Sauvegarde une image dans la base de données en prenant en charge le fichier image spécifié.
     *
     * @param imagePath Le chemin du fichier image à sauvegarder.
     * @return L'ID généré de l'image sauvegardée.
     * @throws IOException Si un problème survient lors de la lecture de l'image.
     * @throws SQLException Si un problème survient lors de l'insertion dans la base de données.
     */
    public Long saveImage(Path imagePath) throws IOException, SQLException {
        if (!Files.exists(imagePath)) {
            throw new IOException("Image file not found: " + imagePath);
        }

        String fileName = imagePath.getFileName().toString().toLowerCase();
        if (!fileName.endsWith(".png")) {
            throw new IOException("Only PNG files are supported");
        }

        byte[] imageData = Files.readAllBytes(imagePath);

        executeInTransaction(() -> {
            executeUpdate(
                    "INSERT INTO images (filename, data, size, mime_type) VALUES (?, ?, ?, ?)",
                    fileName, imageData, imageData.length, "image/png"
            );
        });

        ResultSet rs = executeQuery("SELECT last_insert_rowid()");
        if (rs.next()) {
            return rs.getLong(1);
        }
        throw new SQLException("Failed to get generated image ID");
    }

    /**
     * Récupère une image à partir de son ID.
     *
     * @param imageId L'ID de l'image à récupérer.
     * @return Un objet {@link StoredImage} contenant les données de l'image ou {@code null} si l'image n'existe pas.
     * @throws SQLException Si un problème survient lors de la requête.
     */
    public StoredImage getImage(Long imageId) throws SQLException {
        ResultSet rs = executeQuery("SELECT * FROM images WHERE id = ?", imageId);
        if (rs.next()) {
            return new common.sql.StoredImage(
                    rs.getBytes("data"),
                    rs.getString("filename")
            );
        }
        return null;
    }

    /**
     * Sauvegarde un objet dans la base de données. Si l'objet est une instance de {@link ImageList},
     * la méthode effectue des sauvegardes spécifiques pour les images et leurs relations.
     *
     * @param object L'objet à sauvegarder.
     */
    @Override
    public <T> void save(T object) {
        if (!(object instanceof ImageList)) {
            super.save(object);
            return;
        }

        ImageList imageList = (ImageList) object;
        try {
            executeInTransaction(() -> {
                // Sauvegarder l'objet principal
                Long listId = null;
                try {
                    listId = saveMainObject(imageList);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                imageList.setId(listId);

                // Sauvegarder les relations avec les images
                saveImageRelations(listId, imageList.getImageIds());
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to save ImageList", e);
        }
    }

    /**
     * Sauvegarde les relations entre une liste d'images et les images dans la base de données.
     *
     * @param listId L'ID de la liste d'images.
     * @param imageIds Une liste des ID des images à associer à la liste.
     * @throws SQLException Si un problème survient lors de la sauvegarde des relations.
     */
    private void saveImageRelations(Long listId, List<Long> imageIds) throws SQLException {
        // Supprimer les anciennes relations
        executeUpdate("DELETE FROM imagelist_imagepaths WHERE parent_id = ?", listId);

        // Ajouter les nouvelles relations
        for (Long imageId : imageIds) {
            executeUpdate(
                    "INSERT INTO imagelist_imagepaths (parent_id, image_id) VALUES (?, ?)",
                    listId, imageId
            );
        }
    }

    /**
     * Recherche un objet par son ID dans la base de données.
     * Si l'objet est une {@link ImageList}, les relations avec les images sont également chargées.
     *
     * @param cls La classe de l'objet à rechercher.
     * @param id L'ID de l'objet à rechercher.
     * @param <T> Le type de l'objet à rechercher.
     * @return L'objet trouvé ou {@code null} si aucun objet n'est trouvé.
     */
    @Override
    public <T> T findById(Class<T> cls, Long id) {
        if (!ImageList.class.equals(cls)) {
            return super.findById(cls, id);
        }

        try {
            ImageList imageList = (ImageList) cls.getDeclaredConstructor().newInstance();

            ResultSet rs = executeQuery(
                    "SELECT * FROM imagelist WHERE id = ?",
                    id
            );

            if (rs.next()) {
                loadMainObject(imageList, rs);
                loadImageIds(imageList);
                return (T) imageList;
            }

            return null;
        } catch (Exception e) {
            throw new RuntimeException("Failed to find ImageList by id", e);
        }
    }

    /**
     * Charge les IDs des images associées à une liste d'images.
     *
     * @param imageList L'objet {@link ImageList} dont les images doivent être chargées.
     * @throws SQLException Si un problème survient lors de la requête.
     */
    private void loadImageIds(ImageList imageList) throws SQLException {
        List<Long> imageIds = new ArrayList<>();
        ResultSet rs = executeQuery(
                "SELECT image_id FROM imagelist_imagepaths WHERE parent_id = ? ORDER BY id",
                imageList.getId()
        );

        while (rs.next()) {
            imageIds.add(rs.getLong("image_id"));
        }

        imageList.setImageIds(imageIds);
    }

    /**
     * Supprime un objet par son ID de la base de données.
     * Si l'objet est une {@link ImageList}, les relations avec les images sont également supprimées.
     *
     * @param cls La classe de l'objet à supprimer.
     * @param id L'ID de l'objet à supprimer.
     * @return {@code true} si la suppression est réussie, {@code false} sinon.
     */
    @Override
    public <T> boolean delete(Class<T> cls, Long id) {
        if (!ImageList.class.equals(cls)) {
            return super.delete(cls, id);
        }

        try {
            executeInTransaction(() -> {
                // Supprimer d'abord les relations avec les images
                executeUpdate(
                        "DELETE FROM imagelist_imagepaths WHERE parent_id = ?",
                        id
                );
                // Ensuite supprimer l'ImageList elle-même
                executeUpdate(
                        "DELETE FROM imagelist WHERE id = ?",
                        id
                );
                System.out.println("DKBJQZOEJFOQJZSVNOK");
                notifyObservers();
            });
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete ImageList", e);
        }
    }

    /**
     * Supprime une image de la base de données.
     *
     * @param imageId L'ID de l'image à supprimer.
     * @throws SQLException Si un problème survient lors de la suppression.
     */
    public void deleteImage(Long imageId) throws SQLException {
        executeInTransaction(() -> {
            // Supprimer d'abord les références dans les listes
            executeUpdate(
                    "DELETE FROM imagelist_imagepaths WHERE image_id = ?",
                    imageId
            );

            // Ensuite supprimer l'image elle-même
            executeUpdate(
                    "DELETE FROM images WHERE id = ?",
                    imageId
            );
        });
    }

    /**
     * Récupère tous les IDs des images dans la base de données.
     *
     * @return Une liste contenant tous les IDs des images.
     * @throws SQLException Si un problème survient lors de la requête.
     */
    public List<Long> getAllImageIds() throws SQLException {
        List<Long> imageIds = new ArrayList<>();
        ResultSet rs = executeQuery("SELECT id FROM images");
        while (rs.next()) {
            imageIds.add(rs.getLong("id"));
        }
        return imageIds;
    }

    /**
     * Récupère toutes les imagelists
     * @return Les imageslists
     */
    public List<ImageList> getAllImageLists(){
        try{
            return fetch(ImageList.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch all ImageLists", e);
        }
    }

}