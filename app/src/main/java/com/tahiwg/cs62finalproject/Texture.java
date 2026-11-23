package com.tahiwg.cs62finalproject;

import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import org.lwjgl.system.MemoryStack;
import org.lwjgl.stb.STBImage;

import static org.lwjgl.bgfx.BGFX.*;

/**
 * Class to represent a 2D texture
 *
 * @author Tahi Wilton Geary
 * @version 1.0
 */
public class Texture {
    // Buffer of bytes to store texture data
    private ByteBuffer buf;
    private short texture;

    /**
     * Loads a texture from a file
     *
     * @param path File path for texture
     */
    public Texture(String path) {
        // Get shader URL from resources
        URL textureUrl = this.getClass().getClassLoader().getResource(path);

        MemoryStack stack = MemoryStack.create(Integer.BYTES * 3);
        IntBuffer w = stack.mallocInt(1);
        IntBuffer h = stack.mallocInt(1);
        IntBuffer depth = stack.mallocInt(1);
        buf = STBImage.stbi_load(textureUrl.getPath(), w, h, depth, 4);

        if (buf == null) {
            StatusLog.printError(STBImage.stbi_failure_reason(), "When loading texture " + textureUrl.getPath());
            return;
        }

        texture = bgfx_create_texture_2d(
            w.get(0),
            h.get(0),
            false,
            1,
            BGFX_TEXTURE_FORMAT_RGBA8,
            BGFX_TEXTURE_NONE,
            bgfx_make_ref(buf),
            0
        );
    }

    /**
     * Gets asset contents as buffer
     *
     * @return Buffer containing asset's binary data
     */
    public ByteBuffer getBuf() {
        return buf;
    }

    /**
     * Gets asset contents as buffer
     *
     * @return Buffer containing asset's binary data
     */
    public short getTexture() {
        return texture;
    }
}
