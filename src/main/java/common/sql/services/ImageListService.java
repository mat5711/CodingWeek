package common.sql.services;

import common.sql.DataManager;
import common.sql.ImageDataManager;
import model.ImageList;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service pour gérer les opérations liées aux listes d'images (ImageList) dans la base de données.
 * Ce service permet de récupérer, sauvegarder, supprimer et vérifier l'existence de ImageLists.
 *
 * Utilise le gestionnaire de données {@link ImageDataManager} pour interagir avec la base de données.
 */
public class ImageListService {
    private static DataManager imageManager = DataManager.getInstance();


    public ImageListService() {
        imageManager = DataManager.getInstance();
    }

    /**
     * Récupère toutes les listes d'images (ImageLists) de la base de données.
     *
     * @return Une liste contenant toutes les ImageLists de la base de données.
     */
    private static List<ImageList> getAllImageList() {
        return imageManager.fetch(ImageList.class);

    }

    /**
     * Récupère une liste d'images (ImageList) par son identifiant.
     *
     * @param id L'identifiant unique de la liste d'images à rechercher.
     * @return L'objet ImageList correspondant à l'identifiant, ou {@code null} si aucun n'est trouvé.
     */
    public static ImageList getImageListById(long id) {
        List<ImageList> imageList = getAllImageList();
        for (ImageList imageList1 : imageList) {
            if (imageList1.getId() == id) {
                return imageList1;
            }
        }
        return null;
    }

    /**
     * Récupère une liste d'images (ImageList) par son titre.
     *
     * @param title Le titre de la liste d'images à rechercher.
     * @return L'objet ImageList correspondant au titre, ou {@code null} si aucun n'est trouvé.
     */
    public static ImageList getImageListByTitle(String title) {
        List<ImageList> imageLists = getAllImageList();
        for (ImageList imageList : imageLists) {
            if (imageList.getTitle().equals(title)) {
                return imageList;
            }
        }
        return null;
    }

    /**
     * Sauvegarde une liste d'images (ImageList) dans la base de données.
     *
     * @param imageList L'objet ImageList à sauvegarder.
     */
    public static void saveImageList(ImageList imageList) {
        imageManager.save(imageList);
    }

    public static boolean alreadyContainsTitle(String title) {
        List<ImageList> imageLists = getAllImageList();
        for (ImageList imageList1 : imageLists) {
            if (imageList1.getTitle().equals(title)) {
                return true;
            }
        }
        return false;
    }

    public static  List<String> getAllImageTitles() {
        List<ImageList> imageLists = getAllImageList();
        List<String> titles = new ArrayList<>();
        for (ImageList imageList1 : imageLists) {
            titles.add(imageList1.getTitle());
        }
        return titles;
    }



   public static void delete(ImageList imageList) {
       if (imageList == null || imageList.getId() == null) {
           throw new IllegalArgumentException("ImageList ou ID invalide pour suppression.");
       }
        Long id = imageList.getId();
       try {
           imageManager.deleteImage(id);
       } catch (SQLException e) {
           throw new RuntimeException(e + "Failed to delete image");
       }
   }





}


