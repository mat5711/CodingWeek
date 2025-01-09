package common.sql;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static java.sql.DriverManager.getConnection;

// Classe pour représenter une image stockée
class StoredImage {
    private Long id;
    private byte[] data;
    private String fileName;
    private long size;
    private String mimeType;

    public StoredImage(byte[] data, String fileName) {
        this.data = data;
        this.fileName = fileName;
        this.size = data.length;
        this.mimeType = "image/png";
    }

    // Getters
    public Long getId() { return id; }
    public byte[] getData() { return data; }
    public String getFileName() { return fileName; }
    public long getSize() { return size; }
    public String getMimeType() { return mimeType; }
}

