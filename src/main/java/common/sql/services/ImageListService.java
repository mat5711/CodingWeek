package common.sql.services;

import common.sql.ImageDataManager;
import common.sql.ImageList;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ImageListService {
    private final ImageDataManager imageManager;


    public ImageListService() {
        this.imageManager = ImageDataManager.shared();
    }

    private List<ImageList> getAllImageList() {
        return imageManager.fetch(ImageList.class);

    }

    public ImageList getImageListById(long id) {
        List<ImageList> imageList = getAllImageList();
        for (ImageList imageList1 : imageList) {
            if (imageList1.getId() == id) {
                return imageList1;
            }
        }
        return null;
    }

    public ImageList getImageListByTitle(String title) {
        List<ImageList> imageLists = getAllImageList();
        for (ImageList imageList : imageLists) {
            if (imageList.getTitle().equals(title)) {
                return imageList;
            }
        }
        return null;
    }

    public void save(ImageList imageList) {
        imageManager.save(imageList);
    }

    public boolean alreadyContainsTitle(String title) {
        List<ImageList> imageLists = getAllImageList();
        for (ImageList imageList1 : imageLists) {
            if (imageList1.getTitle().equals(title)) {
                return true;
            }
        }
        return false;
    }

    public List<String> getAllImageTitles() {
        List<ImageList> imageLists = getAllImageList();
        List<String> titles = new ArrayList<>();
        for (ImageList imageList1 : imageLists) {
            titles.add(imageList1.getTitle());
        }
        return titles;
    }

    public void save(List<ImageList> imageLists) {
        imageManager.save(imageLists);
    }

   public void delete(ImageList imageList) {
        Long id = imageList.getId();
       try {
           imageManager.deleteImage(id);
       } catch (SQLException e) {
           throw new RuntimeException(e + "Failed to delete image");
       }
   }





}


