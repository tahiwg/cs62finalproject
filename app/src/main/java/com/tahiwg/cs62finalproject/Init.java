package com.tahiwg.cs62finalproject;

import java.nio.IntBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.bgfx.BGFXInit;
import org.lwjgl.system.MemoryStack;

import static org.lwjgl.bgfx.BGFX.*;
import static org.lwjgl.sdl.SDLInit.*;
import static org.lwjgl.sdl.SDLError.*;
import static org.lwjgl.sdl.SDLProperties.*;
import static org.lwjgl.sdl.SDLVideo.*;

/**
 * Static initialization code to set up SDL and bgfx
 *
 * @author Tahi Wilton Geary
 * @version 1.0
 */
public class Init {
    // Define constants
    public static final int VIEW_ID = 0;
    private static final int INIT_WINDOW_WIDTH = 1280;
    private static final int INIT_WINDOW_HEIGHT = 720;

    // Initialize stack
    public static final MemoryStack stack = MemoryStack.create();

    /**
     * Initializes an SDL window and attaches a bgfx context
     *
     * @return Pointer to initialized window if successful, or
     *         0 if error occurred
     */
    public static long getWindow() {
        // Initialize SDL
        if (!SDL_Init(SDL_INIT_VIDEO)) {
            StatusLog.printError(SDL_GetError(), "When initializing SDL");
            return 0;
        }

        StatusLog.printSuccess("Initialized SDL");

        // Create SDL window
        long window = SDL_CreateWindow(
            "CS62 Final Project",
            INIT_WINDOW_WIDTH,
            INIT_WINDOW_HEIGHT,
            SDL_WINDOW_HIGH_PIXEL_DENSITY | SDL_WINDOW_HIDDEN
        );
        if (window == 0) {
            StatusLog.printError(SDL_GetError(), "When creating SDL window");
            SDL_Quit();
            return 0;
        }

        StatusLog.printSuccess("Created SDL window");

        // Get SDL window properties
        int windowProps = SDL_GetWindowProperties(window);
        if (windowProps == 0) {
            StatusLog.printError(SDL_GetError(), "When retrieving SDL window properties");
            SDL_DestroyWindow(window);
            SDL_Quit();
            return 0;
        }

        // Get SDL window pointer
        long windowPtr = SDL_GetPointerProperty(
            windowProps,
            SDL_PROP_WINDOW_COCOA_WINDOW_POINTER,
            0
        );
        if (windowPtr == 0) {
            StatusLog.printError("SDL_GetPointerProperty(): Failed to retrieve SDL window pointer.");
            SDL_DestroyWindow(window);
            SDL_Quit();
            return 0;
        }

        /*
         * On high-DPI displays, the physical window size might be larger
         * than the logical size from SDL_GetWindowSize()
         *
         * To make sure we render at native resolution, we always pass the
         * _physical_ size from SDL_GetWindowSizeInPixels() to bgfx
         *
         * This only works in combination with the SDL_WINDOW_HIGH_PIXEL_DENSITY
         * flag passed to SDL_CreateWindow()
         */
        IntBuffer windowWidth = BufferUtils.createIntBuffer(1);
        IntBuffer windowHeight = BufferUtils.createIntBuffer(1);
        if (!SDL_GetWindowSizeInPixels(window, windowWidth, windowHeight)) {
            StatusLog.printError(SDL_GetError(), "When retrieving physical SDL window size");
            SDL_DestroyWindow(window);
            SDL_Quit();
            return 0;
        }

        // Define settings for bgfx
        BGFXInit init = BGFXInit.malloc(stack);
        bgfx_init_ctor(init);
        init.resolution().reset(BGFX_RESET_VSYNC);
        init.resolution().width(windowWidth.get(0));
        init.resolution().height(windowHeight.get(0));
        init.platformData().nwh(windowPtr);

        // Initialize bgfx
        if (!bgfx_init(init)) {
            StatusLog.printError("Failed to initialize bgfx!");
            SDL_DestroyWindow(window);
            SDL_Quit();
            return 0;
        }
        StatusLog.printSuccess("Initialized bgfx");

        // Clear view
        bgfx_set_view_rect(VIEW_ID, 0, 0,
                           windowWidth.get(0), windowHeight.get(0));
        bgfx_set_view_clear(VIEW_ID, BGFX_CLEAR_COLOR | BGFX_CLEAR_DEPTH,
                            0x6495edff, 1.0f, 0);

        // Enable stats
        bgfx_set_debug(BGFX_DEBUG_STATS);

        StatusLog.printSuccess("Completed initialization");

        return window;
    }
}

