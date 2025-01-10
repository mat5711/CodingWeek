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
    }

    public static ImageDataManager getInstance() {
        if (instance == null) {
            instance = new ImageDataManager();
        }
        return instance;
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


    }






}