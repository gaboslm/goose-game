package com.farmdash.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Camera {
    private final Vector3f position = new Vector3f(0.0f, 3.2f, 7.5f);
    private final Vector3f target = new Vector3f(0.0f, 1.2f, -5.0f);
    private final Vector3f up = new Vector3f(0.0f, 1.0f, 0.0f);

    private float fov = 60.0f;
    private float targetFov = 60.0f;

    private float trauma = 0.0f;
    private final Vector3f shakeOffset = new Vector3f();

    public Camera() {}

    public void update(float dt, Vector3f playerPos, boolean isJetpack, boolean isSpeedBoost) {
        // FOV adjustment
        if (isJetpack) {
            targetFov = 75.0f;
        } else if (isSpeedBoost) {
            targetFov = 68.0f;
        } else {
            targetFov = 60.0f;
        }
        fov += (targetFov - fov) * Math.min(1.0f, dt * 5.0f);

        // Target smooth camera position behind chicken
        float targetEyeX = playerPos.x * 0.75f;
        float targetEyeY = playerPos.y + (isJetpack ? 4.5f : 3.2f);
        float targetEyeZ = playerPos.z + (isJetpack ? 9.0f : 7.2f);

        position.x += (targetEyeX - position.x) * Math.min(1.0f, dt * 12.0f);
        position.y += (targetEyeY - position.y) * Math.min(1.0f, dt * 8.0f);
        position.z = targetEyeZ;

        float targetLookX = playerPos.x * 0.35f;
        float targetLookY = playerPos.y + 1.2f;
        float targetLookZ = playerPos.z - 6.0f;

        target.x += (targetLookX - target.x) * Math.min(1.0f, dt * 12.0f);
        target.y += (targetLookY - target.y) * Math.min(1.0f, dt * 8.0f);
        target.z = targetLookZ;

        // Screen Shake decay
        if (trauma > 0.0f) {
            trauma = Math.max(0.0f, trauma - dt * 2.5f);
            float shake = trauma * trauma; // Non-linear shake power
            shakeOffset.x = (float) (Math.sin(System.currentTimeMillis() * 0.05) * 0.25f * shake);
            shakeOffset.y = (float) (Math.cos(System.currentTimeMillis() * 0.07) * 0.25f * shake);
            shakeOffset.z = (float) (Math.sin(System.currentTimeMillis() * 0.09) * 0.15f * shake);
        } else {
            shakeOffset.set(0.0f);
        }
    }

    public void addTrauma(float amount) {
        this.trauma = Math.min(1.0f, this.trauma + amount);
    }

    public Matrix4f getViewMatrix() {
        Vector3f finalPos = new Vector3f(position).add(shakeOffset);
        Vector3f finalTarget = new Vector3f(target).add(shakeOffset);
        return new Matrix4f().lookAt(finalPos, finalTarget, up);
    }

    public Matrix4f getProjectionMatrix(int width, int height) {
        float aspectRatio = (float) width / (float) Math.max(1, height);
        return new Matrix4f().perspective((float) Math.toRadians(fov), aspectRatio, 0.1f, 180.0f);
    }

    public Vector3f getPosition() {
        return position;
    }
}
