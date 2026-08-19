package com.farmdash.game;

import com.farmdash.audio.SoundEngine;
import com.farmdash.juice.ParticleSystem;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class TrackManager {
    private final List<TrackSegment> segments = new ArrayList<>();
    private final Random random = new Random();

    private float distanceRun = 0.0f;
    private int eggsCollected = 0;
    private int currentMultiplier = 1;
    private float currentSpeed = 14.0f; // Base running speed m/s
    private float nextSegmentZ = 0.0f;

    private int comboStreak = 0;

    public void reset() {
        segments.clear();
        distanceRun = 0.0f;
        eggsCollected = 0;
        currentMultiplier = 1;
        currentSpeed = 14.0f;
        nextSegmentZ = 0.0f;
        comboStreak = 0;

        // Pre-generate 8 segments ahead
        for (int i = 0; i < 8; i++) {
            TrackSegment segment = new TrackSegment(nextSegmentZ, random, i < 2);
            segments.add(segment);
            nextSegmentZ -= 30.0f;
        }
    }

    public void update(float dt, ChickenPlayer player, SoundEngine soundEngine, ParticleSystem particles) {
        if (player.getState() == ChickenPlayer.State.DEAD) return;

        // Speed ramp up over distance!
        float baseSpeed = 14.0f + (distanceRun * 0.003f); // gradually accelerates up to 35m/s
        if (player.getActivePowerUp() == PowerUpType.JETPACK) {
            currentSpeed = baseSpeed * 1.5f; // Super Jetpack boost!
        } else {
            currentSpeed = baseSpeed;
        }

        // Distance accumulator
        float stepZ = currentSpeed * dt;
        distanceRun += stepZ;
        player.getPosition().z -= stepZ; // Player moves forward into -Z

        // Recycle past segments behind player
        float playerZ = player.getPosition().z;
        Iterator<TrackSegment> it = segments.iterator();
        while (it.hasNext()) {
            TrackSegment seg = it.next();
            if (seg.getEndZ() > playerZ + 15.0f) {
                it.remove();
            }
        }

        // Spawn new segments ahead
        while (nextSegmentZ > playerZ - 210.0f) {
            TrackSegment segment = new TrackSegment(nextSegmentZ, random, false);
            segments.add(segment);
            nextSegmentZ -= 30.0f;
        }

        // Active Power-up Multiplier
        if (player.getActivePowerUp() == PowerUpType.MULTIPLIER) {
            currentMultiplier = 2;
        } else {
            currentMultiplier = 1;
        }

        boolean magnetActive = (player.getActivePowerUp() == PowerUpType.MAGNET);

        // Update collectibles & collision checks
        for (TrackSegment seg : segments) {
            for (Collectible c : seg.getCollectibles()) {
                if (!c.isCollected()) {
                    c.update(dt, player.getPosition(), magnetActive);

                    if (c.checkCollection(player.getPosition(), 0.8f)) {
                        switch (c.getType()) {
                            case GOLDEN_EGG:
                                eggsCollected += 1 * currentMultiplier;
                                comboStreak++;
                                soundEngine.playEggCollect(comboStreak);
                                particles.emitGoldSparks(c.getPosition(), 8);
                                break;
                            case CORN_COB:
                                eggsCollected += 5 * currentMultiplier;
                                comboStreak += 2;
                                soundEngine.playEggCollect(comboStreak);
                                particles.emitGoldSparks(c.getPosition(), 12);
                                break;
                            case POWER_MAGNET:
                                player.activatePowerUp(PowerUpType.MAGNET, 8.0f, soundEngine, particles);
                                break;
                            case POWER_JETPACK:
                                player.activatePowerUp(PowerUpType.JETPACK, 6.0f, soundEngine, particles);
                                break;
                            case POWER_SHIELD:
                                player.activatePowerUp(PowerUpType.SHIELD, 999.0f, soundEngine, particles);
                                break;
                            case POWER_MULTIPLIER:
                                player.activatePowerUp(PowerUpType.MULTIPLIER, 10.0f, soundEngine, particles);
                                break;
                        }
                    }
                }
            }

            // Obstacle collision check
            for (Obstacle o : seg.getObstacles()) {
                if (!o.isDestroyed() && o.checkCollision(player)) {
                    if (o.getType() == ObstacleType.MUD_PUDDLE) {
                        particles.emitMudSplashes(player.getPosition(), 15);
                        soundEngine.playCluck();
                        o.setDestroyed(true);
                    } else {
                        // Crash hazard!
                        if (player.consumeShield()) {
                            // Shield saved player!
                            o.setDestroyed(true);
                            particles.emitGoldSparks(player.getPosition(), 20);
                            soundEngine.playPowerup();
                        } else {
                            // Player crashed!
                            player.setState(ChickenPlayer.State.DEAD);
                            soundEngine.playCrash();
                            particles.emitFeathers(player.getPosition(), 25);
                            return;
                        }
                    }
                }
            }
        }
    }

    public List<TrackSegment> getSegments() {
        return segments;
    }

    public float getDistanceRun() {
        return distanceRun;
    }

    public int getEggsCollected() {
        return eggsCollected;
    }

    public int getCurrentMultiplier() {
        return currentMultiplier;
    }

    public float getCurrentSpeed() {
        return currentSpeed;
    }
}
