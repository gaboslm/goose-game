package com.farmdash.game;

import org.joml.Vector3f;

public class Collectible {
    private final Vector3f position = new Vector3f();
    private final int lane;
    private final CollectibleType type;
    private boolean collected = false;
    private float rotation = 0.0f;

    public Collectible(int lane, float y, float z, CollectibleType type) {
        this.lane = lane;
        this.type = type;
        this.position.set(lane * ChickenPlayer.LANE_WIDTH, y, z);
    }

    public void update(float dt, Vector3f playerPos, boolean magnetActive) {
        rotation += dt * 180.0f; // Spin continuously

        // Egg Magnet pull logic
        if (magnetActive && !collected) {
            float distSq = position.distanceSquared(playerPos);
            if (distSq < 144.0f) { // 12 meter attraction radius
                Vector3f dir = new Vector3f(playerPos).sub(position).normalize();
                position.add(dir.mul(dt * 22.0f));
            }
        }
    }

    public boolean checkCollection(Vector3f playerPos, float playerRadius) {
        if (collected) return false;
        float distSq = position.distanceSquared(playerPos);
        if (distSq < (playerRadius + 0.6f) * (playerRadius + 0.6f)) {
            collected = true;
            return true;
        }
        return false;
    }

    public Vector3f getPosition() {
        return position;
    }

    public int getLane() {
        return lane;
    }

    public CollectibleType getType() {
        return type;
    }

    public boolean isCollected() {
        return collected;
    }

    public void setCollected(boolean collected) {
        this.collected = collected;
    }

    public float getRotation() {
        return rotation;
    }
}
