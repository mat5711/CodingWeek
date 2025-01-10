package common.sql;
import model.ImageList;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ImageDataManager extends DataManager {
    private static ImageDataManager instance;

    private ImageDataManager() {
        super();
        initializeImageTables();
    }

    public static ImageDataManager getInstance() {
        if (instance == null) {
            instance = new ImageDataManager();
        }
        return instance;
    }

    private void initializeImageTables() {
        try {
            // also create
            /*
            CREATE TABLE imagelist (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT);
CREATE TABLE imagelist_imageids (id INTEGER PRIMARY KEY AUTOINCREMENT, parent_id INTEGER, value TEXT, FOREIGN KEY(parent_id) REFERENCES imagelist(id));
             */
            executeUpdate("CREATE TABLE IF NOT EXISTS imagelist (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT NOT NULL)");

            executeUpdate("CREATE TABLE IF NOT EXISTS imagelist_imageids (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "parent_id INTEGER," +
                    "value TEXT," +
                    "FOREIGN KEY(parent_id) REFERENCES imagelist(id))");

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

    public Long saveImage(Path imagePath) throws IOException, SQLException {
        if (!Files.exists(imagePath)) {
            throw new IOException("Image file not found: " + imagePath);
        }

        String fileName = imagePath.getFileName().toString().toLowerCase();
//        if (!fileName.endsWith(".png")) {
//            throw new IOException("Only PNG files are supported");
//        }

        byte[] imageData = Files.readAllBytes(imagePath);

        executeInTransaction(() -> {
            executeUpdate(
                    "INSERT INTO images (filename, data, size, mime_type) VALUES (?, ?, ?, ?)",
                    fileName, imageData, imageData.length, "image/png"
            );
        });
        notifyObservers();
        ResultSet rs = executeQuery("SELECT last_insert_rowid()");
        if (rs.next()) {
            notifyObservers();
            return rs.getLong(1);
        }
        throw new SQLException("Failed to get generated image ID");
    }

    public StoredImage getImage(Long imageId) throws SQLException {
        ResultSet rs = executeQuery("SELECT * FROM images WHERE id = ?", imageId);
        if (rs.next()) {
            return new StoredImage(
                    rs.getBytes("data"),
                    rs.getString("filename")
            );
        }
        return null;
    }

    @Override
    public <T> void save(T object) {
        if (!(object instanceof ImageList)) {
            super.save(object);
            return;
        }

//        if (true) {
//            super.save(object);
//            return;
//        }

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
                System.out.println("Saved " + imageList.getImageIds().size() + " images");
                notifyObservers();
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to save ImageList", e);
        }
    }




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
            });
            notifyObservers();
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete ImageList", e);
        }
    }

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

    public List<Long> getAllImageIds() throws SQLException {
        List<Long> imageIds = new ArrayList<>();
        ResultSet rs = executeQuery("SELECT id FROM images");
        while (rs.next()) {
            imageIds.add(rs.getLong("id"));
        }
        return imageIds;
    }

    public List<Long> getImageIdsFromTitle(String title) throws SQLException {
        List<Long> imageIds = new ArrayList<>();

        String query = """
        SELECT ii.image_id
        FROM imagelist il
        JOIN imagelist_imagepaths ii ON il.id = ii.parent_id
        WHERE il.title = ?
    """;

        ResultSet rs = executeQuery(query, title);
        while (rs.next()) {
            imageIds.add(rs.getLong("image_id"));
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

    @Override
    public <T> List<T> fetch(Class<T> cls) {
        if (!ImageList.class.equals(cls)) {
            return super.fetch(cls);
        }

        try {
            List<T> results = new ArrayList<>();
            String query = "SELECT * FROM " + cls.getSimpleName().toLowerCase();

            try (Statement stmt = DriverManager.getConnection("jdbc:sqlite:data/data.db").createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {

                while (rs.next()) {
                    ImageList imageList = new ImageList();
                    loadMainObject(imageList, rs);

                    // Charger les IDs des images associées
                    List<Long> imageIds = new ArrayList<>();
                    ResultSet imageRs = executeQuery(
                            "SELECT image_id FROM imagelist_imagepaths WHERE parent_id = ? ORDER BY id",
                            imageList.getId()
                    );

                    while (imageRs.next()) {
                        imageIds.add(imageRs.getLong("image_id"));
                    }

                    imageList.setImageIds(imageIds);
                    results.add((T) imageList);
                }
            }

            return results;

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch ImageLists", e);
        }
    }

}