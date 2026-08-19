package com.farmdash.game;

import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TrackSegment {
    private final float startZ;
    private final float length = 30.0f;
    private final List<Obstacle> obstacles = new ArrayList<>();
    private final List<Collectible> collectibles = new ArrayList<>();
    private final List<SideProp> sideProps = new ArrayList<>();

    public static class SideProp {
        public Vector3f position = new Vector3f();
        public String propType; // "TREE", "BARN", "WINDMILL", "SILO", "SCARECROW"
        public float scale = 1.0f;
        public float rotation = 0.0f;

        public SideProp(float x, float y, float z, String propType, float scale, float rotation) {
            this.position.set(x, y, z);
            this.propType = propType;
            this.scale = scale;
            this.rotation = rotation;
        }
    }

    public TrackSegment(float startZ, Random random, boolean isFirstSegment) {
        this.startZ = startZ;
        generateContent(random, isFirstSegment);
    }

    private void generateContent(Random random, boolean isFirstSegment) {
        // Generate Side Scenery Props
        float stepZ = 10.0f;
        for (float z = startZ; z > startZ - length; z -= stepZ) {
            // Left side props
            if (random.nextFloat() < 0.7f) {
                float x = -8.5f - random.nextFloat() * 4.0f;
                String type = getRandomPropType(random);
                sideProps.add(new SideProp(x, 0.0f, z, type, 0.8f + random.nextFloat() * 0.4f, random.nextFloat() * 360.0f));
            }
            // Right side props
            if (random.nextFloat() < 0.7f) {
                float x = 8.5f + random.nextFloat() * 4.0f;
                String type = getRandomPropType(random);
                sideProps.add(new SideProp(x, 0.0f, z, type, 0.8f + random.nextFloat() * 0.4f, random.nextFloat() * 360.0f));
            }
        }

        if (isFirstSegment) return; // Keep starting area clear of hazards

        // Generate Hazards in 3 Lanes (-1, 0, 1)
        int patternType = random.nextInt(5);
        float midZ = startZ - 15.0f;

        switch (patternType) {
            case 0: // Low Fence jump challenge
                int fenceLane = random.nextInt(3) - 1;
                obstacles.add(new Obstacle(fenceLane, midZ, ObstacleType.LOW_FENCE));
                // Floating eggs arc over fence
                for (int i = -2; i <= 2; i++) {
                    float ey = (i == 0) ? 2.2f : (Math.abs(i) == 1 ? 1.6f : 0.6f);
                    collectibles.add(new Collectible(fenceLane, ey, midZ + i * 1.5f, CollectibleType.GOLDEN_EGG));
                }
                break;

            case 1: // Hay bales in 2 lanes + open 3rd lane
                int openLane = random.nextInt(3) - 1;
                for (int l = -1; l <= 1; l++) {
                    if (l != openLane) {
                        obstacles.add(new Obstacle(l, midZ, ObstacleType.HAY_BALE));
                    } else {
                        // Golden Egg trail in open lane
                        for (int i = -3; i <= 3; i++) {
                            collectibles.add(new Collectible(l, 0.6f, midZ + i * 1.5f, CollectibleType.GOLDEN_EGG));
                        }
                    }
                }
                break;

            case 2: // Tractor blocking 1 lane + Barn Gate Duck in another
                int tractorLane = random.nextInt(3) - 1;
                obstacles.add(new Obstacle(tractorLane, midZ, ObstacleType.TRACTOR));
                int gateLane = (tractorLane + 1) > 1 ? -1 : tractorLane + 1;
                obstacles.add(new Obstacle(gateLane, midZ - 5.0f, ObstacleType.BARN_GATE));
                // Low sliding eggs under barn gate
                for (int i = -2; i <= 2; i++) {
                    collectibles.add(new Collectible(gateLane, 0.4f, midZ - 5.0f + i * 1.2f, CollectibleType.GOLDEN_EGG));
                }
                break;

            case 3: // Mud puddle + Corn Cob bonus
                int mudLane = random.nextInt(3) - 1;
                obstacles.add(new Obstacle(mudLane, midZ, ObstacleType.MUD_PUDDLE));
                collectibles.add(new Collectible(mudLane, 0.6f, midZ, CollectibleType.CORN_COB));
                break;

            case 4: // Power-up segment!
                int pLane = random.nextInt(3) - 1;
                CollectibleType pType = getRandomPowerUpType(random);
                collectibles.add(new Collectible(pLane, 1.0f, midZ, pType));
                break;
        }

        // Always spawn high sky eggs for Jetpack mode!
        int skyLane = random.nextInt(3) - 1;
        for (float z = startZ - 5.0f; z > startZ - 25.0f; z -= 3.0f) {
            collectibles.add(new Collectible(skyLane, 7.5f, z, CollectibleType.GOLDEN_EGG));
        }
    }

    private String getRandomPropType(Random random) {
        float r = random.nextFloat();
        if (r < 0.45f) return "TREE";
        if (r < 0.65f) return "BARN";
        if (r < 0.80f) return "WINDMILL";
        if (r < 0.92f) return "SILO";
        return "SCARECROW";
    }

    private CollectibleType getRandomPowerUpType(Random random) {
        float r = random.nextFloat();
        if (r < 0.30f) return CollectibleType.POWER_MAGNET;
        if (r < 0.60f) return CollectibleType.POWER_JETPACK;
        if (r < 0.85f) return CollectibleType.POWER_SHIELD;
        return CollectibleType.POWER_MULTIPLIER;
    }

    public float getStartZ() {
        return startZ;
    }

    public float getEndZ() {
        return startZ - length;
    }

    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    public List<Collectible> getCollectibles() {
        return collectibles;
    }

    public List<SideProp> getSideProps() {
        return sideProps;
    }
}
