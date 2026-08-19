package com.farmdash.game;

public enum ObstacleType {
    LOW_FENCE,     // Require Jump (height ~1.3m)
    HAY_BALE,      // Require Jump or Lane Switch (height ~1.2m)
    TRACTOR,       // Huge obstacle blocking lane (height ~3.0m)
    BARN_GATE,     // Require Duck / Slide (hanging banner, pass under y < 0.8m)
    MUD_PUDDLE     // Slow down hazard (non-fatal, slows speed & splatters mud)
}
