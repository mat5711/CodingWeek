package common.sql;


import common.SubjectObserver;
import model.CollectionList;
import model.ImageList;
import model.Observable;
import model.WordList;

import java.io.File;
import java.lang.reflect.Field;
import java.sql.*;
import java.util.Date;
import java.util.*;



/**
 * DataManager est un gestionnaire de base de données qui gère la persistance des objets en utilisant SQLite.
 * Il permet de créer les tables nécessaires, d'effectuer des opérations CRUD (Create, Read, Update, Delete),
 * et de gérer les collections associées aux objets persistants.
 */
public class DataManager extends Observable {
    private static DataManager instance;
    private final Map<Class<?>, List<Object>> cache;
    private Connection connection;


    /**
     * Constructeur privé du DataManager. Initialise la connexion à la base de données SQLite
     * et crée le répertoire de stockage des données si nécessaire.
     */
    public DataManager() {
        super();
        this.cache = new HashMap<>();
        initializeDatabase();
    }


    /**
     * Initialise la base de données en se connectant à un fichier SQLite et en créant un répertoire de stockage.
     * Si le répertoire "data" n'existe pas, il est créé.
     */
    private void initializeDatabase() {
        try {
            // Création du dossier data si nécessaire
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdir();
            }

            // Connexion SQLite
            connection = DriverManager.getConnection("jdbc:sqlite:data/data.db");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    /**
     * Retourne l'instance unique du DataManager (Singleton).
     * @return l'instance de DataManager.
     */
    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    /**
     * Crée la table correspondante à la classe donnée si elle n'existe pas déjà.
     * @param cls La classe représentant le modèle de données.
     * @throws SQLException Si une erreur survient lors de la création de la table.
     */
    private void createTableIfNotExists(Class<?> cls) throws SQLException {
        if (!cls.isAnnotationPresent(common.sql.annotations.PersistentModel.class)) {
            throw new IllegalArgumentException("Class must be marked with @PersistentModel");
        }

        List<String> tableQueries = new ArrayList<>();

        // Table principale
        StringBuilder mainQuery = new StringBuilder("CREATE TABLE IF NOT EXISTS ")
                .append(cls.getSimpleName().toLowerCase())
                .append(" (");

        Field[] fields = cls.getDeclaredFields();
        List<String> columns = new ArrayList<>();

        for (Field field : fields) {
            if (field.isAnnotationPresent(common.sql.annotations.Column.class)) {
                common.sql.annotations.Column column = field.getAnnotation(common.sql.annotations.Column.class);
                String columnName = column.name().isEmpty() ? field.getName() : column.name();
                String columnType = getSqlType(field.getType());

                columns.add(columnName + " " + columnType +
                        (column.primaryKey() ? " PRIMARY KEY AUTOINCREMENT" : ""));
            }
        }

        mainQuery.append(String.join(", ", columns)).append(")");
        tableQueries.add(mainQuery.toString());

        // Tables supplémentaires pour les collections
        for (Field field : fields) {
            if (Collection.class.isAssignableFrom(field.getType())) {
                String tableName = cls.getSimpleName().toLowerCase() + "_" + field.getName().toLowerCase();
                String query = String.format(
                        "CREATE TABLE IF NOT EXISTS %s (" +
                                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                                "parent_id INTEGER, " +
                                "value TEXT, " +
                                "FOREIGN KEY(parent_id) REFERENCES %s(id))",
                        tableName, cls.getSimpleName().toLowerCase()
                );
                tableQueries.add(query);
            }
        }

        // Exécution des requêtes
        try (Statement stmt = connection.createStatement()) {
            for (String query : tableQueries) {
                stmt.execute(query);
            }
        }
    }


    /**
     * Retourne le type SQL correspondant à un type Java.
     * @param type Le type Java.
     * @return Le type SQL sous forme de chaîne de caractères.
     */
    private String getSqlType(Class<?> type) {
        if (type == String.class) return "TEXT";
        if (type == Integer.class || type == int.class) return "INTEGER";
        if (type == Long.class || type == long.class) return "INTEGER";
        if (type == Double.class || type == double.class) return "REAL";
        if (type == Boolean.class || type == boolean.class) return "INTEGER";
        return "TEXT";
    }




    /**
     * Sauvegarde un objet dans la base de données.
     * @param object L'objet à sauvegarder.
     * @param <T> Le type de l'objet.
     * @throws IllegalArgumentException Si l'objet n'est pas annoté avec @PersistentModel.
     */
    public <T> void save(T object) {
        if (!isPersistentModel(object.getClass())) {
            throw new IllegalArgumentException("Object must be marked with @PersistentModel");
        }

        try {
            Class<?> cls = object.getClass();
            createTableIfNotExists(cls);

            connection.setAutoCommit(false);

            // Gestion de l'objet principal
            Long objectId = saveMainObject(object);

            // Gestion des collections
            for (Field field : cls.getDeclaredFields()) {
                if (Collection.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    Collection<?> collection = (Collection<?>) field.get(object);
                    saveCollection(objectId, collection, cls.getSimpleName(), field.getName());
                }
            }

            connection.commit();

            // Mise à jour du cache
            updateCache(object);

        } catch (Exception e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                throw new RuntimeException("Failed to rollback", ex);
            }
            throw new RuntimeException("Failed to save object", e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                throw new RuntimeException("Failed to restore autocommit", e);
            }
        }
    }



    /**
     * Récupère un objet de la base de données par son identifiant.
     * @param cls La classe du modèle de données.
     * @param id L'identifiant de l'objet.
     * @param <T> Le type de l'objet.
     * @return L'objet trouvé ou null si non trouvé.
     */
    public <T> T findById(Class<T> cls, Long id) {
        validatePersistentModel(cls);

        try {
            String query = "SELECT * FROM " + cls.getSimpleName().toLowerCase() + " WHERE id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(query)) {
                pstmt.setLong(1, id);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    T object = cls.getDeclaredConstructor().newInstance();
                    loadMainObject(object, rs);
                    loadCollections(object);
                    return object;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to find object by id: " + e.getMessage(), e);
        }

        return null;
    }

    /**
     * Supprime un objet de la base de données par son identifiant.
     * @param cls La classe du modèle de données.
     * @param id L'identifiant de l'objet.
     * @return true si l'objet a été supprimé, false sinon.
     */
    public <T> boolean delete(Class<T> cls, Long id) {
        validatePersistentModel(cls);

        try {
            connection.setAutoCommit(false);

            // Delete collections first
            Field[] fields = cls.getDeclaredFields();
            for (Field field : fields) {
                if (Collection.class.isAssignableFrom(field.getType())) {
                    String tableName = cls.getSimpleName().toLowerCase() + "_" + field.getName().toLowerCase();
                    String deleteQuery = "DELETE FROM " + tableName + " WHERE parent_id = ?";
                    try (PreparedStatement pstmt = connection.prepareStatement(deleteQuery)) {
                        pstmt.setLong(1, id);
                        pstmt.executeUpdate();
                    }
                }
            }

            // Delete main object
            String deleteQuery = "DELETE FROM " + cls.getSimpleName().toLowerCase() + " WHERE id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(deleteQuery)) {
                pstmt.setLong(1, id);
                int affectedRows = pstmt.executeUpdate();

                connection.commit();
                notifyObservers();
                return affectedRows > 0;
            }

        } catch (Exception e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                throw new RuntimeException("Failed to rollback transaction", ex);
            }
            throw new RuntimeException("Failed to delete object: " + e.getMessage(), e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                throw new RuntimeException("Failed to restore autocommit", e);
            }
        }
    }



    /**
     * Valide qu'une classe est annotée avec @PersistentModel.
     * @param objectOrClass L'objet ou la classe à valider.
     */
    private void validatePersistentModel(Object objectOrClass) {
        Class<?> cls = objectOrClass instanceof Class ? (Class<?>) objectOrClass : objectOrClass.getClass();
        if (!cls.isAnnotationPresent(common.sql.annotations.PersistentModel.class)) {
            throw new IllegalArgumentException("Class must be marked with @PersistentModel. This class: " + cls.getSimpleName());
        }
    }

    /**
     * Sauvegarde l'objet principal dans la base de données.
     * @param object L'objet principal à sauvegarder.
     * @param <T> Le type de l'objet.
     * @return L'identifiant de l'objet après l'insertion.
     * @throws SQLException Si une erreur survient lors de l'insertion.
     */
    protected <T> Long saveMainObject(T object) throws Exception {
        Class<?> cls = object.getClass();
        Field idField = null;
        List<Field> regularFields = new ArrayList<>();

        for (Field field : cls.getDeclaredFields()) {
            if (field.isAnnotationPresent(common.sql.annotations.Column.class)) {
                field.setAccessible(true);
                if (field.getAnnotation(common.sql.annotations.Column.class).primaryKey()) {
                    idField = field;
                } else if (!Collection.class.isAssignableFrom(field.getType())) {
                    regularFields.add(field);
                }
            }
        }

        // Préparation de la requête
        StringBuilder query = new StringBuilder();
        Long currentId = idField != null ? (Long) idField.get(object) : null;

        if (currentId == null) {
            // INSERT
            query.append("INSERT INTO ").append(cls.getSimpleName().toLowerCase())
                    .append(" (").append(regularFields.stream()
                            .map(f -> f.getAnnotation(common.sql.annotations.Column.class).name().isEmpty() ?
                                    f.getName() : f.getAnnotation(common.sql.annotations.Column.class).name())
                            .collect(java.util.stream.Collectors.joining(", ")))
                    .append(") VALUES (").append("?, ".repeat(regularFields.size() - 1)).append("?)");
        } else {
            // UPDATE
            query.append("UPDATE ").append(cls.getSimpleName().toLowerCase()).append(" SET ");
            query.append(regularFields.stream()
                    .map(f -> (f.getAnnotation(common.sql.annotations.Column.class).name().isEmpty() ?
                            f.getName() : f.getAnnotation(common.sql.annotations.Column.class).name()) + " = ?")
                    .collect(java.util.stream.Collectors.joining(", ")));
            query.append(" WHERE id = ?");
        }

        try (PreparedStatement pstmt = connection.prepareStatement(query.toString(),
                Statement.RETURN_GENERATED_KEYS)) {

            // Paramètres
            int paramIndex = 1;
            for (Field field : regularFields) {
                pstmt.setObject(paramIndex++, field.get(object));
            }
            if (currentId != null) {
                pstmt.setLong(paramIndex, currentId);
            }

            pstmt.executeUpdate();

            if (currentId == null) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    currentId = rs.getLong(1);
                    if (idField != null) {
                        idField.set(object, currentId);
                    }
                }
            }
        }

        return currentId;
    }

    /**
     * Sauvegarde une collection associée à un objet dans la base de données.
     * @param parentId L'identifiant de l'objet principal auquel la collection est associée.
     * @param collection La collection d'éléments à sauvegarder.
     * @param parentType Le type de la table parente.
     * @param fieldName Le nom de la collection.
     * @throws SQLException Si une erreur survient lors de la sauvegarde de la collection.
     */
    private void saveCollection(Long parentId, Collection<?> collection, String parentType,
                                String fieldName) throws SQLException {
        String tableName = parentType.toLowerCase() + "_" + fieldName.toLowerCase();

        // Suppression des anciennes valeurs
        try (PreparedStatement pstmt = connection.prepareStatement(
                "DELETE FROM " + tableName + " WHERE parent_id = ?")) {
            pstmt.setLong(1, parentId);
            pstmt.executeUpdate();
        }

        // Insertion des nouvelles valeurs
        String insertQuery = "INSERT INTO " + tableName + " (parent_id, value) VALUES (?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(insertQuery)) {
            for (Object item : collection) {
                pstmt.setLong(1, parentId);
                pstmt.setString(2, item.toString());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        }
    }



    // Récupération des objets
    public <T> List<T> fetch(Class<T> cls) {
        System.out.println("Fetching objects of class: " + cls.getName());
        System.out.println(Arrays.toString(cls.getAnnotations()));
        if (!isPersistentModel(cls)) {
            throw new IllegalArgumentException("In fetch method, Class must be marked with @PersistentModel.\n This class: " + cls.getSimpleName());
        }

        try {
            createTableIfNotExists(cls);

            List<T> results = new ArrayList<>();
            String query = "SELECT * FROM " + cls.getSimpleName().toLowerCase();

            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {

                while (rs.next()) {
                    T object = cls.getDeclaredConstructor().newInstance();
                    loadMainObject(object, rs);
                    loadCollections(object);
                    results.add(object);
                }
            }

            // Mise à jour du cache
            cache.put(cls, new ArrayList<>(results));

            return results;

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch objects", e);
        }
    }

    /**
     * Charge les données principales d'un objet à partir des résultats d'une requête SQL.
     * @param object L'objet à charger.
     * @param rs Le résultat de la requête SQL.
     * @throws SQLException Si une erreur survient lors du chargement des données.
     * @throws IllegalAccessException Si une erreur survient lors de l'accès aux champs de l'objet.
     */
    protected <T> void loadMainObject(T object, ResultSet rs) throws Exception {
        for (Field field : object.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(common.sql.annotations.Column.class) &&
                    !Collection.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                common.sql.annotations.Column column = field.getAnnotation(common.sql.annotations.Column.class);
                String columnName = column.name().isEmpty() ? field.getName() : column.name();

                Object value = rs.getObject(columnName);
                if (value != null) {
                    if (field.getType() == Boolean.class || field.getType() == boolean.class) {
                        field.set(object, rs.getInt(columnName) == 1);
                    } else if (field.getType() == Date.class) {
                        field.set(object, new Date(rs.getLong(columnName)));
                    } else if (field.getType() == Long.class || field.getType() == long.class) {
                        // Conversion explicite en Long
                        if (value instanceof Integer) {
                            field.set(object, ((Integer) value).longValue());
                        } else {
                            field.set(object, value);
                        }
                    } else {
                        field.set(object, value);
                    }
                }
            }
        }
    }

    /**
     * Charge les collections associées d'un objet à partir des résultats d'une requête SQL.
     * @param object L'objet à compléter avec ses collections.
     * @throws SQLException Si une erreur survient lors du chargement des collections.
     * @throws IllegalAccessException Si une erreur survient lors de l'accès aux champs de l'objet.
     */
    private <T> void loadCollections(T object) throws Exception {
        Class<?> cls = object.getClass();
        Field idField = null;

        for (Field field : cls.getDeclaredFields()) {
            if (field.isAnnotationPresent(common.sql.annotations.Column.class) &&
                    field.getAnnotation(common.sql.annotations.Column.class).primaryKey()) {
                field.setAccessible(true);
                idField = field;
                break;
            }
        }

        if (idField == null) return;

        Long id = (Long) idField.get(object);

        for (Field field : cls.getDeclaredFields()) {
            if (Collection.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                String tableName = cls.getSimpleName().toLowerCase() + "_" +
                        field.getName().toLowerCase();
                List<String> values = new ArrayList<>();

                try (PreparedStatement pstmt = connection.prepareStatement(
                        "SELECT value FROM " + tableName + " WHERE parent_id = ?")) {
                    pstmt.setLong(1, id);
                    ResultSet rs = pstmt.executeQuery();

                    while (rs.next()) {
                        values.add(rs.getString("value"));
                    }
                }

                if (field.get(object) instanceof List) {
                    ((List<String>) field.get(object)).clear();
                    ((List<String>) field.get(object)).addAll(values);
                }
            }
        }
    }

    /**
     * Vérifie si une classe est annotée avec @PersistentModel.
     * @param cls La classe à vérifier.
     * @param <T> Le type de la classe.
     * @return true si la classe est annotée avec @PersistentModel, sinon false.
     */
    private <T> boolean isPersistentModel(Class<T> cls) {
        return cls.isAnnotationPresent(common.sql.annotations.PersistentModel.class);
    }

    /**
     * Met à jour le cache avec un nouvel objet.
     * @param object L'objet à ajouter au cache.
     */
    private void updateCache(Object object) {
        Class<?> cls = object.getClass();
        List<Object> objects = cache.computeIfAbsent(cls, k -> new ArrayList<>());
        objects.add(object);
    }



    // Dans DataManager.java

    protected ResultSet executeQuery(String sql, Object... params) throws SQLException {
        PreparedStatement pstmt = connection.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            pstmt.setObject(i + 1, params[i]);
        }
        return pstmt.executeQuery();
    }

    protected int executeUpdate(String sql, Object... params) throws SQLException {
        PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        for (int i = 0; i < params.length; i++) {
            pstmt.setObject(i + 1, params[i]);
        }
        return pstmt.executeUpdate();
    }

    protected void executeInTransaction(SQLFunction function) throws SQLException {
        boolean previousAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            function.apply();
            connection.commit();
        } catch (Exception e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    // Interface fonctionnelle pour les transactions
    @FunctionalInterface
    protected interface SQLFunction {
        void apply() throws SQLException;
    }

    /**
     * Récupềre toutes les wordlists
     * @return la liste des wordlists
     */
    public List<WordList> getWordLists() {
        try{
            return fetch(WordList.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch all ImageLists", e);
        }
    }
}
