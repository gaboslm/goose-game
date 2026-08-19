package com.farmdash;

import com.farmdash.engine.GameEngine;

public class Main {
    public static void main(String[] args) {
        try {
            GameEngine game = new GameEngine("FARM DASH: CHICKEN RUN", 1280, 720, true);
            game.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
