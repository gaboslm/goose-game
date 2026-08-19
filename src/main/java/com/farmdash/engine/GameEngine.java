package com.farmdash.engine;

import com.farmdash.audio.SoundEngine;
import com.farmdash.game.ChickenPlayer;
import com.farmdash.game.PowerUpType;
import com.farmdash.game.TrackManager;
import com.farmdash.juice.ParticleSystem;
import com.farmdash.render.Camera;
import com.farmdash.render.Renderer;
import com.farmdash.ui.UIManager;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

public class GameEngine {
    private final Window window;
    private final Renderer renderer;
    private final Camera camera;
    private final ChickenPlayer player;
    private final TrackManager track;
    private final ParticleSystem particles;
    private final SoundEngine soundEngine;
    private final UIManager uiManager;

    private boolean running = false;

    public GameEngine(String windowTitle, int width, int height, boolean vsync) {
        window = new Window(windowTitle, width, height, vsync);
        renderer = new Renderer();
        camera = new Camera();
        player = new ChickenPlayer();
        track = new TrackManager();
        particles = new ParticleSystem();
        soundEngine = new SoundEngine();
        uiManager = new UIManager();
    }

    public void run() {
        init();
        loop();
        cleanup();
    }

    private void init() {
        window.init();
        InputManager.init(window.getHandle());

        renderer.init();
        particles.init();
        uiManager.init();

        track.reset();
        player.reset();

        running = true;
    }

    private void loop() {
        long lastTime = System.nanoTime();
        double nsPerUpdate = 1000000000.0 / 60.0; // 60 FPS target
        float delta = 0.0f;

        while (running && !window.shouldClose()) {
            long now = System.nanoTime();
            delta += (float) ((now - lastTime) / nsPerUpdate);
            lastTime = now;

            float dt = 1.0f / 60.0f;

            if (window.isResized()) {
                GL11.glViewport(0, 0, window.getWidth(), window.getHeight());
                window.setResized(false);
            }

            while (delta >= 1.0f) {
                handleInput();
                update(dt);
                delta--;
            }

            render();
            window.update();
            InputManager.endFrame();
        }
    }

    private void handleInput() {
        UIManager.GameState state = uiManager.getGameState();

        if (state == UIManager.GameState.START_MENU) {
            if (InputManager.isKeyPressed(GLFW.GLFW_KEY_SPACE) || InputManager.isKeyPressed(GLFW.GLFW_KEY_ENTER)
                    || InputManager.isKeyDown(GLFW.GLFW_KEY_SPACE) || InputManager.isKeyDown(GLFW.GLFW_KEY_ENTER)) {
                track.reset();
                player.reset();
                uiManager.setGameState(UIManager.GameState.PLAYING);
            }
        } else if (state == UIManager.GameState.PLAYING) {
            if (InputManager.isKeyPressed(GLFW.GLFW_KEY_A) || InputManager.isKeyPressed(GLFW.GLFW_KEY_LEFT)) {
                player.moveLeft(soundEngine);
            }
            if (InputManager.isKeyPressed(GLFW.GLFW_KEY_D) || InputManager.isKeyPressed(GLFW.GLFW_KEY_RIGHT)) {
                player.moveRight(soundEngine);
            }
            if (InputManager.isKeyPressed(GLFW.GLFW_KEY_W) || InputManager.isKeyPressed(GLFW.GLFW_KEY_SPACE) || InputManager.isKeyPressed(GLFW.GLFW_KEY_UP)) {
                player.jump(soundEngine, particles);
            }
            if (InputManager.isKeyPressed(GLFW.GLFW_KEY_S) || InputManager.isKeyPressed(GLFW.GLFW_KEY_DOWN)) {
                player.slide(soundEngine, particles);
            }
            if (InputManager.isKeyPressed(GLFW.GLFW_KEY_P) || InputManager.isKeyPressed(GLFW.GLFW_KEY_ESCAPE)) {
                uiManager.setGameState(UIManager.GameState.PAUSED);
            }
        } else if (state == UIManager.GameState.PAUSED) {
            if (InputManager.isKeyPressed(GLFW.GLFW_KEY_P) || InputManager.isKeyPressed(GLFW.GLFW_KEY_ESCAPE)) {
                uiManager.setGameState(UIManager.GameState.PLAYING);
            }
        } else if (state == UIManager.GameState.GAME_OVER) {
            if (InputManager.isKeyPressed(GLFW.GLFW_KEY_SPACE) || InputManager.isKeyPressed(GLFW.GLFW_KEY_ENTER)
                    || InputManager.isKeyDown(GLFW.GLFW_KEY_SPACE) || InputManager.isKeyDown(GLFW.GLFW_KEY_ENTER)) {
                track.reset();
                player.reset();
                uiManager.setGameState(UIManager.GameState.PLAYING);
            }
        }
    }

    private void update(float dt) {
        UIManager.GameState state = uiManager.getGameState();

        if (state == UIManager.GameState.PLAYING) {
            player.update(dt, soundEngine, particles);
            track.update(dt, player, soundEngine, particles);
            particles.update(dt);

            if (player.getState() == ChickenPlayer.State.DEAD) {
                camera.addTrauma(0.85f); // Dynamic screen shake on death
                uiManager.setGameState(UIManager.GameState.GAME_OVER);
            }

            boolean isJetpack = (player.getActivePowerUp() == PowerUpType.JETPACK);
            boolean isSpeedBoost = (track.getCurrentSpeed() > 22.0f);
            camera.update(dt, player.getPosition(), isJetpack, isSpeedBoost);
        } else if (state == UIManager.GameState.START_MENU || state == UIManager.GameState.GAME_OVER) {
            // Idle camera spin around chicken on menu
            player.getPosition().set(0.0f, 0.0f, 0.0f);
            camera.update(dt, player.getPosition(), false, false);
        }
    }

    private void render() {
        renderer.render(window, camera, player, track, particles, uiManager);
    }

    private void cleanup() {
        renderer.cleanup();
        particles.cleanup();
        uiManager.cleanup();
        soundEngine.cleanup();
        window.cleanup();
    }
}
