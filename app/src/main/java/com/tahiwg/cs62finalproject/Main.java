package com.tahiwg.cs62finalproject;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;

import org.joml.Matrix4f;
import org.joml.Matrix4x3f;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.bgfx.BGFXInstanceDataBuffer;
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
 * @version 1.4
 */
public class Main {
    private static final int INST_STRIDE = 5 * 16; // Must be a multiple of 16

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
        Asset vertShaderFile = new Asset("shaders/metal/vs.sc.bin");
        Asset fragShaderFile = new Asset("shaders/metal/fs.sc.bin");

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

        // Load textures from files

        Texture textureFile = new Texture("textures/atlas.png");

        if (textureFile.getBuf() == null) {
            bgfx_destroy_program(program);
            bgfx_shutdown();
            SDL_DestroyWindow(window);
            SDL_Quit();
            return;
        }

        // Create uniforms
        short texColorSampler = bgfx_create_uniform("s_texColor", BGFX_UNIFORM_TYPE_SAMPLER, 0);

        StatusLog.printSuccess("Loaded textures");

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
        Vector3f eye = new Vector3f(-118.0f,   34.0f, -2.0f);
        Vector3f at  = new Vector3f(-118.0f,   34.0f,   0.0f);
        Vector3f up  = new Vector3f(   0.0f,    1.0f,   0.0f);

        // Initialize view variables
        Matrix4x3f view = new Matrix4x3f();
        Matrix4f proj = new Matrix4f();
        FloatBuffer viewBuf = MemoryUtil.memAllocFloat(16);
        FloatBuffer projBuf = MemoryUtil.memAllocFloat(16);
        Vector3f translateVec = new Vector3f();

        // Retrieve station coordinates for drawing map
        StationGraph graph = new StationGraph();
        ArrayList<float[]> stationCoords = graph.getCoords();

        // Add cube for background
        float[] backgroundCoords = { 0.0f, 0.0f };
        stationCoords.add(backgroundCoords);

        // Main loop
        while (!quit) {
            // Handle input events
            while (SDL_PollEvent(event)) {
                switch (event.type()) {
                    case SDL_EVENT_QUIT:
                        quit = true;
                }
            }

            // Get instance buffer
            BGFXInstanceDataBuffer idb = BGFXInstanceDataBuffer.calloc();
            bgfx_alloc_instance_data_buffer(idb, stationCoords.size(), INST_STRIDE);
            ByteBuffer data = idb.data();

            // Draw each cube
            for (int i = 0; i < stationCoords.size() - 1; i++) {
                // Create a 2D positional offset (x, y) for each cube
                translateVec.x = stationCoords.get(i)[1];
                translateVec.y = stationCoords.get(i)[0];
                translateVec.z = 0.0f;

                // Scale the cube and apply the offset
                Matrix4x3f mtx = new Matrix4x3f();
                mtx.scale(0.01f).setTranslation(translateVec).get4x4(data);

                // Apply a 2D offset (u,v) to address a texture in the atlas
                data.position(data.position() + Float.BYTES * 16);
                data.putFloat(1.0f);
                data.putFloat(0.0f);

                // Skip unused padding bytes
                data.position(data.position() + Float.BYTES * 2);
            }

            /*
             * Draw background
             */

            // Create a 3D positional offset (x, y, z) for the cube
            translateVec.x = -118.0f;
            translateVec.y = 33.6f;
            translateVec.z = 10.0f;

            // Scale the cube and apply the offset
            Matrix4x3f mtx = new Matrix4x3f();
            mtx.scale(5.0f).setTranslation(translateVec).get4x4(data);

            // Apply a 2D offset (u,v) to address a texture in the atlas
            data.position(data.position() + Float.BYTES * 16);
            data.putFloat(0.0f);
            data.putFloat(0.0f);

            // Skip unused padding bytes
            data.position(data.position() + Float.BYTES * 2);

            /*
             * Set view
             */

            view.setLookAtLH(eye.x, eye.y, eye.z,
                              at.x,  at.y,  at.z,
                              up.x,  up.y,  up.z);

            proj.setPerspectiveLH((float)Math.PI / 3, window_aspect_ratio,
                                  0.1f, 100.0f,
                                  bgfx_get_caps().homogeneousDepth());

            bgfx_set_view_transform(Init.VIEW_ID, view.get4x4(viewBuf),
                                    proj.get(projBuf));

            // Set buffers
            long encoder = bgfx_encoder_begin(false);
            bgfx_encoder_set_vertex_buffer(encoder, 0, vbh, 0, Cube.VERTICES.length);
            bgfx_encoder_set_index_buffer(encoder, ibh, 0, Cube.INDICES.length);
            bgfx_encoder_set_instance_data_buffer(encoder, idb, 0, stationCoords.size());
            bgfx_encoder_set_texture(encoder, 0, texColorSampler, textureFile.getTexture(), BGFX_SAMPLER_NONE);

            // Draw frame
            bgfx_encoder_submit(encoder, Init.VIEW_ID, program, 0, BGFX_DISCARD_NONE);
            bgfx_encoder_end(encoder);
            bgfx_frame(BGFX_FRAME_NONE);

            idb.free();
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
