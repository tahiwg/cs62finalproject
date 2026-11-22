package com.tahiwg.cs62finalproject;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import org.joml.Matrix4f;
import org.joml.Matrix4x3f;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.system.MemoryUtil;

import static org.lwjgl.bgfx.BGFX.*;
import static org.lwjgl.sdl.SDLInit.*;
import static org.lwjgl.sdl.SDLError.*;
import static org.lwjgl.sdl.SDLEvents.*;
import static org.lwjgl.sdl.SDLVideo.*;

/**
 * Entry point and main thread of the renderer
 * Contains setup calls and a draw loop with input event handling
 *
 * @author Tahi Wilton Geary
 * @version 1.3
 */
public class Main {
    /**
     * Get an SDL window with bgfx attached, and start a loop for rendering
     * and handling input events
     *
	 * @param args Command-line arguments passed to program (unused)
     */
    public static void main(String[] args) {
        // Get a new SDL window with an attached bgfx context
        long window = Init.getWindow();
        if (window == 0) {
            return;
        }

        IntBuffer windowWidth = BufferUtils.createIntBuffer(1);
        IntBuffer windowHeight = BufferUtils.createIntBuffer(1);

        // Calculate window aspect ratio
        if (!SDL_GetWindowSizeInPixels(window, windowWidth, windowHeight)) {
            StatusLog.printError(SDL_GetError(), "When retrieving SDL window size");
            bgfx_shutdown();
            SDL_DestroyWindow(window);
            SDL_Quit();
            return;
        }

        float window_aspect_ratio = (float)windowWidth.get(0) / windowHeight.get(0);

        // Load shaders from files
        Asset vertShaderFile = new Asset("./assets/vs.sc.bin");
        Asset fragShaderFile = new Asset("./assets/fs.sc.bin");

        if (vertShaderFile.getBuf() == null || fragShaderFile.getBuf() == null) {
            bgfx_shutdown();
            SDL_DestroyWindow(window);
            SDL_Quit();
            return;
        }

        // Create shader handles and program
        short vsh = bgfx_create_shader(bgfx_make_ref(vertShaderFile.getBuf()));
        short fsh = bgfx_create_shader(bgfx_make_ref(fragShaderFile.getBuf()));
        short program = bgfx_create_program(vsh, fsh, true);

        StatusLog.printSuccess("Loaded shaders");

        // Initialize vertices

        ByteBuffer verticesBuf = MemoryUtil.memAlloc(
            Float.BYTES * Cube.VERTICES[0].length * Cube.VERTICES.length
        );

        for (float vertex[] : Cube.VERTICES) {
            for (float coord : vertex) {
                verticesBuf.putFloat(coord);
            }
        }

        verticesBuf.flip();
        short vbh = bgfx_create_vertex_buffer(bgfx_make_ref(verticesBuf), Cube.initLayout(), BGFX_BUFFER_NONE);

        // Initialize indices

        ByteBuffer indicesBuf = MemoryUtil.memAlloc(
            Short.BYTES * Cube.INDICES.length
        );

        for (short index : Cube.INDICES) {
            indicesBuf.putShort(index);
        }

        indicesBuf.flip();
        short ibh = bgfx_create_index_buffer(bgfx_make_ref(indicesBuf), BGFX_BUFFER_NONE);

        StatusLog.printSuccess("Created vertex and index buffers");
        StatusLog.printSuccess("Completed initialization");

        // Now that initialization is complete, show window
        if (!SDL_ShowWindow(window)) {
            StatusLog.printError(SDL_GetError(),
                                 "When attempting to show SDL window");
            Cube.destroyLayout();
            bgfx_destroy_vertex_buffer(vbh);
            bgfx_destroy_index_buffer(ibh);
            MemoryUtil.memFree(verticesBuf);
            MemoryUtil.memFree(indicesBuf);
            bgfx_destroy_program(program);
            bgfx_shutdown();
            SDL_DestroyWindow(window);
            SDL_Quit();
            return;
        }

        // Initialize main loop variables
        SDL_Event event = SDL_Event.calloc(Init.stack);
        boolean quit = false;

        // Initialize camera position and direction
        Vector3f eye = new Vector3f(  0.0f,   0.0f, -20.0f);
        Vector3f at  = new Vector3f(  0.0f,   0.0f,   0.0f);
        Vector3f up  = new Vector3f(  0.0f,   1.0f,   0.0f);

        // Initialize view variables
        Matrix4x3f view = new Matrix4x3f();
        Matrix4f proj = new Matrix4f();
        FloatBuffer viewBuf = MemoryUtil.memAllocFloat(16);
        FloatBuffer projBuf = MemoryUtil.memAllocFloat(16);

        // Main loop
        while (!quit) {
            // Handle input events
            while (SDL_PollEvent(event)) {
                switch (event.type()) {
                    case SDL_EVENT_QUIT:
                        quit = true;
                }
            }

            // Set view

            view.setLookAtLH(eye.x, eye.y, eye.z,
                              at.x,  at.y,  at.z,
                              up.x,  up.y,  up.z);

            proj.setPerspectiveLH((float)Math.PI / 3, window_aspect_ratio,
                                  0.1f, 100.0f,
                                  bgfx_get_caps().homogeneousDepth());

            bgfx_set_view_transform(Init.VIEW_ID, view.get4x4(viewBuf),
                                    proj.get(projBuf));

            // Set buffers
            bgfx_set_vertex_buffer(0, vbh, 0, Cube.VERTICES.length);
            bgfx_set_index_buffer(ibh, 0, Cube.INDICES.length);

            // Draw frame
            bgfx_submit(Init.VIEW_ID, program, 0, 0);
            bgfx_frame(BGFX_FRAME_NONE);
        }

        StatusLog.printSuccess("Exited main loop");

        // Free memory
        Cube.destroyLayout();
        bgfx_destroy_vertex_buffer(vbh);
        bgfx_destroy_index_buffer(ibh);
        MemoryUtil.memFree(verticesBuf);
        MemoryUtil.memFree(indicesBuf);
        bgfx_destroy_program(program);
        bgfx_shutdown();
        SDL_DestroyWindow(window);
        SDL_Quit();

        StatusLog.printSuccess("Freed resources");
    }
}
