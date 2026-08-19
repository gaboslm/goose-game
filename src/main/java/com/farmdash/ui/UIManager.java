package com.farmdash.ui;

import com.farmdash.engine.Shader;
import com.farmdash.game.ChickenPlayer;
import com.farmdash.game.PowerUpType;
import com.farmdash.game.TrackManager;
import org.joml.Vector4f;

public class UIManager {
    public enum GameState {
        START_MENU,
        PLAYING,
        PAUSED,
        GAME_OVER
    }

    private GameState gameState = GameState.START_MENU;
    private int highScore = 0;

    public void init() {
        FontRenderer.init();
    }

    public void render(Shader shader, ChickenPlayer player, TrackManager track, int windowWidth, int windowHeight) {
        switch (gameState) {
            case START_MENU:
                renderStartMenu(shader, windowWidth, windowHeight);
                break;

            case PLAYING:
                renderHUD(shader, player, track, windowWidth, windowHeight);
                break;

            case PAUSED:
                renderHUD(shader, player, track, windowWidth, windowHeight);
                renderPauseMenu(shader, windowWidth, windowHeight);
                break;

            case GAME_OVER:
                renderHUD(shader, player, track, windowWidth, windowHeight);
                renderGameOverMenu(shader, player, track, windowWidth, windowHeight);
                break;
        }
    }

    private void renderStartMenu(Shader shader, int w, int h) {
        // Dark backdrop tint
        FontRenderer.renderPanel(shader, 0, 0, w, h, new Vector4f(0.1f, 0.15f, 0.25f, 0.65f), w, h);

        // Title Card Box
        float cardW = Math.min(680, w * 0.85f);
        float cardH = 340;
        float cardX = (w - cardW) * 0.5f;
        float cardY = (h - cardH) * 0.35f;

        FontRenderer.renderPanel(shader, cardX, cardY, cardW, cardH, new Vector4f(0.96f, 0.88f, 0.35f, 0.95f), w, h); // Vibrant yellow card
        FontRenderer.renderPanel(shader, cardX + 8, cardY + 8, cardW - 16, cardH - 16, new Vector4f(0.20f, 0.55f, 0.25f, 0.95f), w, h); // Green border inner

        // Title Banner
        FontRenderer.renderText(shader, "FARM DASH", cardX + 60, cardY + 40, 4.2f, new Vector4f(1.0f, 0.9f, 0.2f, 1.0f), w, h);
        FontRenderer.renderText(shader, "CHICKEN RUN", cardX + 110, cardY + 110, 3.2f, new Vector4f(0.95f, 0.95f, 0.95f, 1.0f), w, h);

        // High score record
        FontRenderer.renderText(shader, "HIGH SCORE: " + highScore, cardX + 160, cardY + 180, 2.0f, new Vector4f(1.0f, 0.85f, 0.3f, 1.0f), w, h);

        // Start prompt (bouncy Y animation + glowing color pulse)
        float bounceY = (float) (Math.sin(System.currentTimeMillis() * 0.008) * 12.0f);
        float pulse = (float) (Math.sin(System.currentTimeMillis() * 0.01) * 0.25 + 0.75);
        FontRenderer.renderText(shader, "PRESS ENTER TO START", cardX + 90, cardY + 240 + bounceY, 2.3f, new Vector4f(1.0f, pulse, pulse * 0.2f, 1.0f), w, h);

        // Controls legend at bottom
        FontRenderer.renderText(shader, "A D OR LEFT RIGHT : LANES  W SPACE : JUMP  S DOWN : SLIDE", 30, h - 50, 1.4f, new Vector4f(1.0f, 1.0f, 1.0f, 0.9f), w, h);
    }

    private void renderHUD(Shader shader, ChickenPlayer player, TrackManager track, int w, int h) {
        // Top-Left Egg Pill
        FontRenderer.renderPanel(shader, 20, 20, 220, 55, new Vector4f(0.15f, 0.15f, 0.20f, 0.80f), w, h);
        FontRenderer.renderText(shader, "EGGS: " + track.getEggsCollected(), 35, 36, 2.2f, new Vector4f(1.0f, 0.85f, 0.15f, 1.0f), w, h);

        // Top-Right Distance Pill
        int dist = (int) track.getDistanceRun();
        FontRenderer.renderPanel(shader, w - 240, 20, 220, 55, new Vector4f(0.15f, 0.15f, 0.20f, 0.80f), w, h);
        FontRenderer.renderText(shader, "DIST: " + dist + "M", w - 225, 36, 2.2f, new Vector4f(0.35f, 0.95f, 0.45f, 1.0f), w, h);

        // Active Multiplier Badge
        if (track.getCurrentMultiplier() > 1) {
            FontRenderer.renderPanel(shader, (w - 180) * 0.5f, 20, 180, 45, new Vector4f(0.90f, 0.20f, 0.15f, 0.90f), w, h);
            FontRenderer.renderText(shader, "2X MULTI", (w - 140) * 0.5f, 32, 2.0f, new Vector4f(1.0f, 1.0f, 1.0f, 1.0f), w, h);
        }

        // Active Shield Indicator
        if (player.hasShield()) {
            FontRenderer.renderPanel(shader, 20, 85, 160, 40, new Vector4f(0.95f, 0.75f, 0.15f, 0.85f), w, h);
            FontRenderer.renderText(shader, "SHIELD UP", 30, 96, 1.6f, new Vector4f(0.1f, 0.1f, 0.1f, 1.0f), w, h);
        }

        // Active Power-up Progress Bar
        PowerUpType activeP = player.getActivePowerUp();
        if (activeP != PowerUpType.NONE && activeP != PowerUpType.SHIELD) {
            float timer = player.getPowerUpTimer();
            float barW = 260.0f;
            float fillW = Math.max(0, barW * (timer / 8.0f));

            FontRenderer.renderPanel(shader, (w - barW) * 0.5f, 75, barW, 25, new Vector4f(0.2f, 0.2f, 0.2f, 0.7f), w, h);
            FontRenderer.renderPanel(shader, (w - barW) * 0.5f, 75, fillW, 25, new Vector4f(0.2f, 0.75f, 0.95f, 0.9f), w, h);
            FontRenderer.renderText(shader, activeP.name(), (w - 120) * 0.5f, 80, 1.5f, new Vector4f(1.0f, 1.0f, 1.0f, 1.0f), w, h);
        }
    }

    private void renderPauseMenu(Shader shader, int w, int h) {
        FontRenderer.renderPanel(shader, 0, 0, w, h, new Vector4f(0.0f, 0.0f, 0.0f, 0.55f), w, h);

        float cardW = 420;
        float cardH = 220;
        float cardX = (w - cardW) * 0.5f;
        float cardY = (h - cardH) * 0.4f;

        FontRenderer.renderPanel(shader, cardX, cardY, cardW, cardH, new Vector4f(0.2f, 0.3f, 0.45f, 0.95f), w, h);
        FontRenderer.renderText(shader, "GAME PAUSED", cardX + 70, cardY + 50, 3.0f, new Vector4f(1.0f, 0.9f, 0.2f, 1.0f), w, h);
        FontRenderer.renderText(shader, "PRESS P OR ESC TO RESUME", cardX + 35, cardY + 130, 1.8f, new Vector4f(0.9f, 0.9f, 0.9f, 1.0f), w, h);
    }

    private void renderGameOverMenu(Shader shader, ChickenPlayer player, TrackManager track, int w, int h) {
        FontRenderer.renderPanel(shader, 0, 0, w, h, new Vector4f(0.15f, 0.05f, 0.05f, 0.75f), w, h);

        float cardW = Math.min(580, w * 0.85f);
        float cardH = 380;
        float cardX = (w - cardW) * 0.5f;
        float cardY = (h - cardH) * 0.4f;

        FontRenderer.renderPanel(shader, cardX, cardY, cardW, cardH, new Vector4f(0.88f, 0.22f, 0.18f, 0.95f), w, h);
        FontRenderer.renderPanel(shader, cardX + 8, cardY + 8, cardW - 16, cardH - 16, new Vector4f(0.95f, 0.92f, 0.85f, 0.95f), w, h);

        FontRenderer.renderText(shader, "GAME OVER", cardX + 110, cardY + 40, 4.0f, new Vector4f(0.85f, 0.15f, 0.15f, 1.0f), w, h);

        int dist = (int) track.getDistanceRun();
        int eggs = track.getEggsCollected();
        int totalScore = dist + (eggs * 10);

        if (totalScore > highScore) {
            highScore = totalScore;
            FontRenderer.renderText(shader, "NEW HIGH SCORE", cardX + 130, cardY + 110, 2.2f, new Vector4f(0.95f, 0.75f, 0.1f, 1.0f), w, h);
        }

        FontRenderer.renderText(shader, "DISTANCE: " + dist + " M", cardX + 80, cardY + 160, 2.0f, new Vector4f(0.2f, 0.2f, 0.2f, 1.0f), w, h);
        FontRenderer.renderText(shader, "EGGS: " + eggs + " (+" + (eggs * 10) + " PTS)", cardX + 80, cardY + 200, 2.0f, new Vector4f(0.2f, 0.2f, 0.2f, 1.0f), w, h);
        FontRenderer.renderText(shader, "TOTAL SCORE: " + totalScore, cardX + 80, cardY + 240, 2.4f, new Vector4f(0.85f, 0.20f, 0.15f, 1.0f), w, h);

        float pulse = (float) (Math.sin(System.currentTimeMillis() * 0.007) * 0.25 + 0.75);
        FontRenderer.renderText(shader, "PRESS SPACE TO PLAY AGAIN", cardX + 50, cardY + 310, 2.0f, new Vector4f(0.15f, 0.55f * pulse, 0.15f, 1.0f), w, h);
    }

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public void cleanup() {
        FontRenderer.cleanup();
    }
}
