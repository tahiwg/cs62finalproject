package com.tahiwg.cs62finalproject;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Class to represent a loadable asset (shader, image, 3D model, etc.)
 *
 * @author Tahi Wilton Geary
 * @version 1.0
 */
public class Asset {
    // Buffer of bytes to store asset data
    private ByteBuffer buf;

    /**
     * Loads an asset from a file
     *
     * @param path File path for asset
     */
    public Asset(String path) {
        try {
            FileInputStream file = new FileInputStream(path);
            buf = ByteBuffer.wrap(file.readAllBytes());
            buf.flip();
            file.close();
        } catch (FileNotFoundException e) {
            StatusLog.printError("Could not find asset", "When accessing " + path);
        } catch (IOException e) {
            StatusLog.printError("Could not read asset", "When accessing " + path);
        }
    }

    /**
     * Gets asset contents as buffer
     *
     * @return Buffer containing asset's binary data
     */
    public ByteBuffer getBuf() {
        return buf;
    }
}
