package com.farmdash.ui;

import com.farmdash.engine.Shader;
import com.farmdash.render.Mesh;
import com.farmdash.render.ProceduralModels;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class FontRenderer {
    // 8x8 procedural bitmap font renderer for clean, crisp cartoon text in OpenGL!
    private static final String[] FONT = {
        "        ", "   #    ", "  # #   ", "  ###   ", " #   #  ", " #   #  ", "#     # ", "        ", // A
        "#####   ", " #   #  ", " #####  ", " #   #  ", " #   #  ", " #####  ", "        ", "        ", // B
        " ####   ", "#    #  ", "#       ", "#       ", "#    #  ", " ####   ", "        ", "        ", // C
        "#####   ", " #   #  ", " #   #  ", " #   #  ", " #   #  ", "#####   ", "        ", "        ", // D
        "######  ", " #      ", " #####  ", " #      ", " #      ", "######  ", "        ", "        ", // E
        "######  ", " #      ", " #####  ", " #      ", " #      ", " #      ", "        ", "        ", // F
        " ####   ", "#    #  ", "#       ", "#  ###  ", "#    #  ", " ####   ", "        ", "        ", // G
        "#    #  ", "#    #  ", "######  ", "#    #  ", "#    #  ", "#    #  ", "        ", "        ", // H
        "  ###   ", "   #    ", "   #    ", "   #    ", "   #    ", "  ###   ", "        ", "        ", // I
        "  ####  ", "    #   ", "    #   ", "    #   ", "#   #   ", " ###    ", "        ", "        ", // J
        "#   #   ", "#  #    ", "###     ", "#  #    ", "#   #   ", "#    #  ", "        ", "        ", // K
        "#       ", "#       ", "#       ", "#       ", "#       ", "######  ", "        ", "        ", // L
        "#     # ", "##   ## ", "# # # # ", "#  #  # ", "#     # ", "#     # ", "        ", "        ", // M
        "#     # ", "##    # ", "# #   # ", "#  #  # ", "#   # # ", "#     # ", "        ", "        ", // N
        " ####   ", "#    #  ", "#    #  ", "#    #  ", "#    #  ", " ####   ", "        ", "        ", // O
        "#####   ", " #   #  ", " #####  ", " #      ", " #      ", " #      ", "        ", "        ", // P
        " ####   ", "#    #  ", "#    #  ", "#  # #  ", "#   #   ", " ### #  ", "        ", "        ", // Q
        "#####   ", " #   #  ", " #####  ", " #  #   ", " #   #  ", " #    # ", "        ", "        ", // R
        " ####   ", "#       ", " ###    ", "    #   ", "    #   ", " ####   ", "        ", "        ", // S
        "#####   ", "  #     ", "  #     ", "  #     ", "  #     ", "  #     ", "        ", "        ", // T
        "#    #  ", "#    #  ", "#    #  ", "#    #  ", "#    #  ", " ####   ", "        ", "        ", // U
        "#    #  ", "#    #  ", "#    #  ", " #  #   ", " #  #   ", "  ##    ", "        ", "        ", // V
        "#     # ", "#     # ", "#  #  # ", "# # # # ", "##   ## ", "#     # ", "        ", "        ", // W
        "#    #  ", " #  #   ", "  ##    ", "  ##    ", " #  #   ", "#    #  ", "        ", "        ", // X
        "#    #  ", " #  #   ", "  ##    ", "   #    ", "   #    ", "   #    ", "        ", "        ", // Y
        "######  ", "    #   ", "   #    ", "  #     ", " #      ", "######  ", "        ", "        ", // Z
        " #####  ", "#     # ", "#   # # ", "#  #  # ", "# #   # ", " #####  ", "        ", "        ", // 0
        "   #    ", "  ##    ", "   #    ", "   #    ", "   #    ", " #####  ", "        ", "        ", // 1
        " #####  ", "#     # ", "     #  ", "   ##   ", "  #     ", "####### ", "        ", "        ", // 2
        " #####  ", "#     # ", "    ##  ", "     #  ", "#     # ", " #####  ", "        ", "        ", // 3
        "   ##   ", "  # #   ", " #  #   ", "####### ", "    #   ", "    #   ", "        ", "        ", // 4
        "####### ", " #      ", "######  ", "      # ", "#     # ", " #####  ", "        ", "        ", // 5
        " #####  ", "#       ", "######  ", "#     # ", "#     # ", " #####  ", "        ", "        ", // 6
        "####### ", "     #  ", "    #   ", "   #    ", "  #     ", "  #     ", "        ", "        ", // 7
        " #####  ", "#     # ", " #####  ", "#     # ", "#     # ", " #####  ", "        ", "        ", // 8
        " #####  ", "#     # ", " ###### ", "      # ", "     #  ", " #####  ", "        ", "        ", // 9
        "        ", "   #    ", "  ###   ", "  ###   ", "   #    ", "        ", "        ", "        ", // :
        "        ", "        ", "  ###   ", "        ", "  ###   ", "        ", "        ", "        ", // .
        "        ", "        ", "####### ", "        ", "####### ", "        ", "        ", "        ", // =
        "        ", "        ", "        ", "        ", "        ", "        ", "        ", "        "  // SPACE
    };

    private static Mesh charMesh;

    public static void init() {
        // Quad mesh for character rendering
        charMesh = ProceduralModels.createTrackTileMesh(); // reuse base quad mesh structure
    }

    public static void renderText(Shader shader, String text, float x, float y, float scale, Vector4f color, int screenWidth, int screenHeight) {
        if (text == null || charMesh == null) return;
        text = text.toUpperCase();

        Matrix4f ortho = new Matrix4f().ortho(0, screenWidth, screenHeight, 0, -1, 1);
        shader.setUniform("uProjection", ortho);
        shader.setUniform("uView", new Matrix4f());

        Matrix4f model = new Matrix4f();

        float curX = x;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int charIndex = getCharIndex(c);

            // Render 8x8 pixel grid for char
            for (int r = 0; r < 8; r++) {
                String row = FONT[charIndex * 8 + r];
                for (int col = 0; col < 8; col++) {
                    if (row.charAt(col) == '#') {
                        float px = curX + col * scale;
                        float py = y + r * scale;

                        model.identity()
                             .translate(px, py, 0.0f)
                             .scale(scale, scale, 1.0f);

                        shader.setUniform("uModel", model);
                        shader.setUniform("uColorOverride", color);
                        charMesh.render();
                    }
                }
            }

            curX += 9 * scale;
        }

        shader.setUniform("uColorOverride", new Vector4f(0, 0, 0, 0));
    }

    public static void renderPanel(Shader shader, float x, float y, float w, float h, Vector4f color, int screenWidth, int screenHeight) {
        Matrix4f ortho = new Matrix4f().ortho(0, screenWidth, screenHeight, 0, -1, 1);
        shader.setUniform("uProjection", ortho);
        shader.setUniform("uView", new Matrix4f());

        Matrix4f model = new Matrix4f().identity()
                .translate(x + w * 0.5f, y + h * 0.5f, 0.0f)
                .scale(w * 0.5f, h * 0.5f, 1.0f);

        shader.setUniform("uModel", model);
        shader.setUniform("uColorOverride", color);
        charMesh.render();
        shader.setUniform("uColorOverride", new Vector4f(0, 0, 0, 0));
    }

    private static int getCharIndex(char c) {
        if (c >= 'A' && c <= 'Z') return c - 'A';
        if (c >= '0' && c <= '9') return 26 + (c - '0');
        if (c == ':') return 36;
        if (c == '.') return 37;
        if (c == '=') return 38;
        return 39; // Space
    }

    public static void cleanup() {
        if (charMesh != null) {
            charMesh.cleanup();
        }
    }
}
