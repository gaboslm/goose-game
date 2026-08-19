package com.farmdash.game;

import com.farmdash.audio.SoundEngine;
import com.farmdash.juice.ParticleSystem;
import org.joml.Vector3f;

public class ChickenPlayer {
    public static final float LANE_WIDTH = 3.0f;

    public enum State {
        RUNNING,
        JUMPING,
        SLIDING,
        FLYING,
        STUMBLING,
        DEAD
    }

    private final Vector3f position = new Vector3f(0.0f, 0.0f, 0.0f);
    private int currentLane = 0; // -1: Left, 0: Center, 1: Right
    private float targetX = 0.0f;
    private float targetY = 0.0f;

    private State state = State.RUNNING;
    private float yVelocity = 0.0f;
    private float gravity = 36.0f;
    private float slideTimer = 0.0f;

    // Power-ups
    private PowerUpType activePowerUp = PowerUpType.NONE;
    private float powerUpTimer = 0.0f;
    private boolean hasShield = false;

    // Animation values
    private float animTime = 0.0f;
    private float bodyRoll = 0.0f;
    private float squishY = 1.0f;

    public void reset() {
        position.set(0.0f, 0.0f, 0.0f);
        currentLane = 0;
        targetX = 0.0f;
        targetY = 0.0f;
        state = State.RUNNING;
        yVelocity = 0.0f;
        slideTimer = 0.0f;
        activePowerUp = PowerUpType.NONE;
        powerUpTimer = 0.0f;
        hasShield = false;
        animTime = 0.0f;
        bodyRoll = 0.0f;
        squishY = 1.0f;
    }

    public void update(float dt, SoundEngine soundEngine, ParticleSystem particles) {
        animTime += dt * 15.0f;

        // Active Power-up countdown
        if (powerUpTimer > 0) {
            powerUpTimer -= dt;
            if (activePowerUp == PowerUpType.JETPACK) {
                particles.emitJetpackFlame(new Vector3f(position.x, position.y + 0.5f, position.z + 0.4f));
            }
            if (powerUpTimer <= 0) {
                activePowerUp = PowerUpType.NONE;
                if (state == State.FLYING) {
                    state = State.JUMPING;
                    yVelocity = 0.0f;
                }
            }
        }

        // Lateral X movement smoothing
        targetX = currentLane * LANE_WIDTH;
        float diffX = targetX - position.x;
        position.x += diffX * Math.min(1.0f, dt * 16.0f);
        bodyRoll = -diffX * 0.15f; // Bouncy tilt when changing lanes

        // Vertical Y movement logic
        if (activePowerUp == PowerUpType.JETPACK) {
            state = State.FLYING;
            targetY = 7.5f;
            position.y += (targetY - position.y) * Math.min(1.0f, dt * 6.0f);
        } else {
            if (state == State.FLYING) {
                state = State.JUMPING;
            }

            if (state == State.JUMPING || position.y > 0.0f) {
                position.y += yVelocity * dt;
                yVelocity -= gravity * dt;

                if (position.y <= 0.0f) {
                    position.y = 0.0f;
                    yVelocity = 0.0f;
                    if (state != State.SLIDING) {
                        state = State.RUNNING;
                        squishY = 0.75f; // Bouncy landing squish
                        particles.emitFeathers(position, 4);
                    }
                }
            }
        }

        // Slide state countdown
        if (state == State.SLIDING) {
            slideTimer -= dt;
            if (slideTimer <= 0.0f) {
                slideTimer = 0.0f;
                if (position.y <= 0.0f) {
                    state = State.RUNNING;
                }
            }
        }

        // Smooth squish recovery
        squishY += (1.0f - squishY) * Math.min(1.0f, dt * 10.0f);
    }

    public void moveLeft(SoundEngine soundEngine) {
        if (state == State.DEAD) return;
        if (currentLane > -1) {
            currentLane--;
            soundEngine.playCluck();
        }
    }

    public void moveRight(SoundEngine soundEngine) {
        if (state == State.DEAD) return;
        if (currentLane < 1) {
            currentLane++;
            soundEngine.playCluck();
        }
    }

    public void jump(SoundEngine soundEngine, ParticleSystem particles) {
        if (state == State.DEAD || activePowerUp == PowerUpType.JETPACK) return;
        if (position.y <= 0.05f || state == State.SLIDING) {
            state = State.JUMPING;
            yVelocity = 14.5f;
            squishY = 1.3f; // Stretch up on jump
            soundEngine.playJump();
            particles.emitFeathers(position, 6);
        }
    }

    public void slide(SoundEngine soundEngine, ParticleSystem particles) {
        if (state == State.DEAD || activePowerUp == PowerUpType.JETPACK) return;
        state = State.SLIDING;
        slideTimer = 0.85f;
        squishY = 0.55f; // Flatten down on slide
        if (position.y > 0.0f) {
            yVelocity = -22.0f; // Fast dive downward
        }
        soundEngine.playCluck();
        particles.emitFeathers(position, 5);
    }

    public void activatePowerUp(PowerUpType type, float duration, SoundEngine soundEngine, ParticleSystem particles) {
        this.activePowerUp = type;
        this.powerUpTimer = duration;
        soundEngine.playPowerup();
        particles.emitGoldSparks(position, 15);
        if (type == PowerUpType.SHIELD) {
            hasShield = true;
        }
    }

    public boolean consumeShield() {
        if (hasShield) {
            hasShield = false;
            return true;
        }
        return false;
    }

    public Vector3f getPosition() {
        return position;
    }

    public int getCurrentLane() {
        return currentLane;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public PowerUpType getActivePowerUp() {
        return activePowerUp;
    }

    public float getPowerUpTimer() {
        return powerUpTimer;
    }

    public boolean hasShield() {
        return hasShield;
    }

    public float getAnimTime() {
        return animTime;
    }

    public float getBodyRoll() {
        return bodyRoll;
    }

    public float getSquishY() {
        return squishY;
    }

    // Dynamic Bounding Box
    public float getMinY() {
        return position.y;
    }

    public float getMaxY() {
        if (state == State.SLIDING) {
            return position.y + 0.6f;
        }
        return position.y + 1.6f;
    }
}
