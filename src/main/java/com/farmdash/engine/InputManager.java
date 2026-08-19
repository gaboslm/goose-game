package com.farmdash.engine;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWKeyCallback;

public class InputManager {
    private static final boolean[] keys = new boolean[65536];
    private static final boolean[] keysPressed = new boolean[65536];
    private static final boolean[] keysReleased = new boolean[65536];

    public static void init(long windowHandle) {
        GLFW.glfwSetKeyCallback(windowHandle, new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (key < 0 || key >= keys.length) return;
                if (action == GLFW.GLFW_PRESS) {
                    keys[key] = true;
                    keysPressed[key] = true;
                } else if (action == GLFW.GLFW_RELEASE) {
                    keys[key] = false;
                    keysReleased[key] = true;
                }
            }
        });
    }

    public static void endFrame() {
        for (int i = 0; i < keysReleased.length; i++) {
            keysReleased[i] = false;
        }
    }

    public static boolean isKeyDown(int key) {
        if (key < 0 || key >= keys.length) return false;
        return keys[key];
    }

    public static boolean isKeyPressed(int key) {
        if (key < 0 || key >= keysPressed.length) return false;
        boolean pressed = keysPressed[key];
        keysPressed[key] = false;
        return pressed;
    }

    public static boolean isKeyReleased(int key) {
        if (key < 0 || key >= keysReleased.length) return false;
        return keysReleased[key];
    }
}
