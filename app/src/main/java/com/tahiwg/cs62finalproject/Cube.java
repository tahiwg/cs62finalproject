package com.tahiwg.cs62finalproject;

import org.lwjgl.bgfx.BGFXVertexLayout;

import static org.lwjgl.bgfx.BGFX.*;

/**
 * Definition of 3D cube, including vertices, indices, and vertex layout
 *
 * @author Tahi Wilton Geary
 * @version 1.0
 */
public class Cube {
    /*
     * A vertex layout defines the structure and meaning of the vertices'
     * coordinates in a format bgfx can parse
     */
    private static BGFXVertexLayout layout;

    /**
     * Initialize a new vertex layout
     *
     * @return Vertex layout for cube
     */
    public static BGFXVertexLayout initLayout() {
        layout = BGFXVertexLayout.calloc();

        bgfx_vertex_layout_begin(layout, bgfx_get_renderer_type());
        bgfx_vertex_layout_add(layout, BGFX_ATTRIB_POSITION, 3,
                               BGFX_ATTRIB_TYPE_FLOAT, false, false);
        bgfx_vertex_layout_add(layout, BGFX_ATTRIB_NORMAL, 3,
                               BGFX_ATTRIB_TYPE_FLOAT, false, false);
        bgfx_vertex_layout_add(layout, BGFX_ATTRIB_TEXCOORD0, 2,
                               BGFX_ATTRIB_TYPE_FLOAT, false, false);
        bgfx_vertex_layout_end(layout);

        return layout;
    }

    /**
     * Free the memory used to store the vertex layout
     */
    public static void destroyLayout() {
        layout.free();
    }

    /*
     * Vertex locations by index:
     *
     *    4─────5     10────11     19────23
     *   ╱│    ╱│     ╱│    ╱│     ╱│    ╱│
     *  0─┼───1 │    8─┼───9 │   17─┼──21 │   +Y
     *  │ 6───┼─7    │14───┼15    │18───┼22    │-Z
     *  │╱    │╱     │╱    │╱     │╱    │╱     │╱
     *  2─────3     12────13     16────20      0────+X
     *
     * Camera faces -Z and uses +Y as "up"
     * 4 vertices per face for proper UV mapping
     */
    public static final float[][] VERTICES = {
        // Front face
        { -1.0f,  1.0f,  1.0f,  0.0f,  0.0f,  1.0f,     0, 1.0f },
        {  1.0f,  1.0f,  1.0f,  0.0f,  0.0f,  1.0f,  1.0f, 1.0f },
        { -1.0f, -1.0f,  1.0f,  0.0f,  0.0f,  1.0f,     0,    0 },
        {  1.0f, -1.0f,  1.0f,  0.0f,  0.0f,  1.0f,  1.0f,    0 },

        // Back face
        { -1.0f,  1.0f, -1.0f,  0.0f,  0.0f, -1.0f,     0,    0 },
        {  1.0f,  1.0f, -1.0f,  0.0f,  0.0f, -1.0f,  1.0f,    0 },
        { -1.0f, -1.0f, -1.0f,  0.0f,  0.0f, -1.0f,     0, 1.0f },
        {  1.0f, -1.0f, -1.0f,  0.0f,  0.0f, -1.0f,  1.0f, 1.0f },

        // Top face
        { -1.0f,  1.0f,  1.0f,  0.0f,  1.0f,  0.0f,     0,    0 },
        {  1.0f,  1.0f,  1.0f,  0.0f,  1.0f,  0.0f,  1.0f,    0 },
        { -1.0f,  1.0f, -1.0f,  0.0f,  1.0f,  0.0f,     0, 1.0f },
        {  1.0f,  1.0f, -1.0f,  0.0f,  1.0f,  0.0f,  1.0f, 1.0f },

        // Bottom face
        { -1.0f, -1.0f,  1.0f,  0.0f, -1.0f,  0.0f,     0, 1.0f },
        {  1.0f, -1.0f,  1.0f,  0.0f, -1.0f,  0.0f,  1.0f, 1.0f },
        { -1.0f, -1.0f, -1.0f,  0.0f, -1.0f,  0.0f,     0,    0 },
        {  1.0f, -1.0f, -1.0f,  0.0f, -1.0f,  0.0f,  1.0f,    0 },

        // Left face
        { -1.0f, -1.0f,  1.0f, -1.0f,  0.0f,  0.0f,     0, 1.0f },
        { -1.0f,  1.0f,  1.0f, -1.0f,  0.0f,  0.0f,     0,    0 },
        { -1.0f, -1.0f, -1.0f, -1.0f,  0.0f,  0.0f,  1.0f, 1.0f },
        { -1.0f,  1.0f, -1.0f, -1.0f,  0.0f,  0.0f,  1.0f,    0 },

        // Right face
        {  1.0f, -1.0f,  1.0f,  1.0f,  0.0f,  0.0f,  1.0f, 1.0f },
        {  1.0f,  1.0f,  1.0f,  1.0f,  0.0f,  0.0f,  1.0f,    0 },
        {  1.0f, -1.0f, -1.0f,  1.0f,  0.0f,  0.0f,     0, 1.0f },
        {  1.0f,  1.0f, -1.0f,  1.0f,  0.0f,  0.0f,     0,    0 }
    };

    // Use clockwise winding
    public static final short[] INDICES = {
         0,  1,  2, // Front face
         1,  3,  2,
         4,  6,  5, // Back face
         5,  6,  7,
         8, 10,  9, // Top face
         9, 10, 11,
        12, 13, 14, // Bottom face
        13, 15, 14,
        16, 17, 18, // Left face
        17, 19, 18,
        20, 22, 21, // Right face
        21, 22, 23
    };
}
