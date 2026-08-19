package com.farmdash.game;

import org.joml.Vector3f;

public class Obstacle {
    private final Vector3f position = new Vector3f();
    private final int lane;
    private final ObstacleType type;
    private boolean destroyed = false;

    public Obstacle(int lane, float z, ObstacleType type) {
        this.lane = lane;
        this.type = type;
        this.position.set(lane * ChickenPlayer.LANE_WIDTH, 0.0f, z);
    }

    public boolean checkCollision(ChickenPlayer player) {
        if (destroyed) return false;

        // Check Z proximity
        float pz = player.getPosition().z;
        float dz = Math.abs(pz - position.z);

        float hitZRange = 1.0f;
        if (type == ObstacleType.TRACTOR) hitZRange = 2.2f;
        if (type == ObstacleType.BARN_GATE) hitZRange = 0.8f;

        if (dz > hitZRange) return false;

        // Check Lane X match
        float px = player.getPosition().x;
        float dx = Math.abs(px - position.x);
        if (dx > 1.2f) return false; // In a different lane!

        // Check Y Height Bounds
        float pMinY = player.getMinY();
        float pMaxY = player.getMaxY();

        switch (type) {
            case LOW_FENCE:
            case HAY_BALE:
                // Height ~1.3m, if chicken jumps higher than 1.2m, clears it!
                return pMinY < 1.25f;

            case BARN_GATE:
                // Hanging banner (height 1.8m to 3.5m), if chicken slides (pMaxY <= 0.8m), clears it!
                return pMaxY > 0.85f;

            case TRACTOR:
                // Blocks entire vertical space up to 3.2m
                return pMinY < 3.2f;

            case MUD_PUDDLE:
                // Non-fatal, triggers when chicken is on the ground
                return pMinY < 0.2f;
        }

        return false;
    }

    public Vector3f getPosition() {
        return position;
    }

    public int getLane() {
        return lane;
    }

    public ObstacleType getType() {
        return type;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public void setDestroyed(boolean destroyed) {
        this.destroyed = destroyed;
    }
}
