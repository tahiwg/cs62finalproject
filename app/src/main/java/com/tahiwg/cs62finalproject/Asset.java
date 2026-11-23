package com.tahiwg.cs62finalproject;

import java.io.BufferedInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.nio.ByteBuffer;

import org.lwjgl.system.MemoryUtil;

/**
 * Class to represent a loadable asset (shader, image, 3D model, etc.)
 *
 * @author Tahi Wilton Geary
 * @version 1.0
 */
public class Asset {
    // Buffer of bytes to store shader data
    private ByteBuffer buf;

    /**
     * Loads a shader from a file
     *
     * @param path File path for shader
     */
    public Asset(String path) {
        try {
            // Get shader URL from resources
            URL shaderUrl = this.getClass().getClassLoader().getResource(path);

            if (shaderUrl == null) {
                StatusLog.printError("Could not find shader file", "When accessing " + path);
                return;
            }

            // Allocate memory for data buffer
            buf = MemoryUtil.memAlloc(
                shaderUrl.openConnection().getContentLength()
            );

            // Open shader file
            BufferedInputStream file = new BufferedInputStream(shaderUrl.openStream());
            int fileByte = file.read();

            // Read bytes from file consecutively
            while (fileByte != -1) {
                buf.put((byte)fileByte);
                fileByte = file.read();
            }

            // Close shader file and data buffer
            file.close();
            buf.flip();
        } catch (FileNotFoundException e) {
            StatusLog.printError("Could not find asset", "When accessing " + path);
        } catch (IOException e) {
            StatusLog.printError("Could not read asset", "When accessing " + path);
        }
    }

    /**
     * Gets shader contents as buffer
     *
     * @return Buffer containing shader's binary data
     */
    public ByteBuffer getBuf() {
        return buf;
    }
}
