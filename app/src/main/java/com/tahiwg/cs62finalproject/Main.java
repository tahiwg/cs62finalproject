package com.tahiwg.cs62finalproject;

import java.nio.ByteBuffer;

import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.system.MemoryUtil;

import static org.lwjgl.bgfx.BGFX.*;
import static org.lwjgl.sdl.SDLInit.*;
import static org.lwjgl.sdl.SDLError.*;
import static org.lwjgl.sdl.SDLEvents.*;
import static org.lwjgl.sdl.SDLVideo.*;

/**
 * Entry point with draw loop and input event handling
 *
 * @author Tahi Wilton Geary
 * @version 1.2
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

        // Now that initialization is complete, show window
        if (!SDL_ShowWindow(window)) {
            StatusLog.printError(SDL_GetError(),
                                 "When attempting to show SDL window");
            bgfx_shutdown();
            SDL_DestroyWindow(window);
            SDL_Quit();
            return;
        }

        // Initialize vertices

        ByteBuffer verticesBuf = MemoryUtil.memAlloc(
            Float.BYTES * Cube.VERTICES[0].length * Cube.VERTICES.length
        );

        for (float vertex[] : Cube.VERTICES) {
            for (float coord : vertex) {
                verticesBuf.putFloat(coord);
            }
        }

        short vbh = bgfx_create_vertex_buffer(bgfx_make_ref(verticesBuf), Cube.initLayout(), BGFX_BUFFER_NONE);

        // Initialize indices

        ByteBuffer indicesBuf = MemoryUtil.memAlloc(
            Short.BYTES * Cube.INDICES.length
        );

        for (short index : Cube.INDICES) {
            indicesBuf.putShort(index);
        }

        short ibh = bgfx_create_index_buffer(bgfx_make_ref(indicesBuf), BGFX_BUFFER_NONE);

        // Initialize main loop variables
        SDL_Event event = SDL_Event.calloc(Init.stack);
        boolean quit = false;

        // Main loop
        while (!quit) {
            // Handle input events
            while (SDL_PollEvent(event)) {
                switch (event.type()) {
                    case SDL_EVENT_QUIT:
                        quit = true;
                }
            }

            // Draw frame
            bgfx_touch(Init.VIEW_ID);
            bgfx_frame(BGFX_FRAME_NONE);
        }

        StatusLog.printSuccess("Exited main loop");

        // Free memory
        bgfx_destroy_vertex_buffer(vbh);
        bgfx_destroy_index_buffer(ibh);
        MemoryUtil.memFree(verticesBuf);
        MemoryUtil.memFree(indicesBuf);
        Cube.destroyLayout();
        bgfx_shutdown();
        SDL_DestroyWindow(window);
        SDL_Quit();

        StatusLog.printSuccess("Freed resources");
    }
}
