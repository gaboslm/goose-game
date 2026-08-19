package com.farmdash.render;

import com.farmdash.engine.Shader;
import com.farmdash.engine.Window;
import com.farmdash.game.*;
import com.farmdash.juice.ParticleSystem;
import com.farmdash.ui.UIManager;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

public class Renderer {
    private Shader shader;
    private final Map<String, Mesh> meshes = new HashMap<>();

    private static final String VERTEX_SHADER_SRC =
        "#version 330 core\n" +
        "layout (location = 0) in vec3 aPos;\n" +
        "layout (location = 1) in vec3 aNormal;\n" +
        "layout (location = 2) in vec3 aColor;\n" +
        "\n" +
        "out vec3 FragPos;\n" +
        "out vec3 Normal;\n" +
        "out vec3 Color;\n" +
        "\n" +
        "uniform mat4 uModel;\n" +
        "uniform mat4 uView;\n" +
        "uniform mat4 uProjection;\n" +
        "\n" +
        "void main() {\n" +
        "    vec4 worldPos = uModel * vec4(aPos, 1.0);\n" +
        "    FragPos = worldPos.xyz;\n" +
        "    Normal = mat3(transpose(inverse(uModel))) * aNormal;\n" +
        "    Color = aColor;\n" +
        "    gl_Position = uProjection * uView * worldPos;\n" +
        "}\n";

    private static final String FRAGMENT_SHADER_SRC =
        "#version 330 core\n" +
        "in vec3 FragPos;\n" +
        "in vec3 Normal;\n" +
        "in vec3 Color;\n" +
        "\n" +
        "out vec4 FragColor;\n" +
        "\n" +
        "uniform vec3 uSunDir;\n" +
        "uniform vec3 uSunColor;\n" +
        "uniform vec3 uAmbientColor;\n" +
        "uniform vec4 uColorOverride;\n" +
        "uniform vec3 uFogColor;\n" +
        "uniform float uFogDensity;\n" +
        "uniform vec3 uViewPos;\n" +
        "\n" +
        "void main() {\n" +
        "    vec3 norm = normalize(Normal);\n" +
        "    vec3 lightDir = normalize(-uSunDir);\n" +
        "\n" +
        "    float diff = max(dot(norm, lightDir), 0.0);\n" +
        "    vec3 diffuse = diff * uSunColor;\n" +
        "\n" +
        "    vec3 viewDir = normalize(uViewPos - FragPos);\n" +
        "    vec3 reflectDir = reflect(-lightDir, norm);\n" +
        "    float spec = pow(max(dot(viewDir, reflectDir), 0.0), 16.0);\n" +
        "    vec3 specular = spec * vec3(0.3);\n" +
        "\n" +
        "    vec3 baseColor = (uColorOverride.a > 0.01) ? mix(Color, uColorOverride.rgb, uColorOverride.a) : Color;\n" +
        "    vec3 result = (uAmbientColor + diffuse + specular) * baseColor;\n" +
        "\n" +
        "    // Distance Fog for smooth segment loading\n" +
        "    float dist = length(uViewPos - FragPos);\n" +
        "    float fogFactor = 1.0 - exp(-pow(dist * uFogDensity, 2.0));\n" +
        "    fogFactor = clamp(fogFactor, 0.0, 1.0);\n" +
        "\n" +
        "    vec3 finalColor = mix(result, uFogColor, fogFactor);\n" +
        "    FragColor = vec4(finalColor, 1.0);\n" +
        "}\n";

    public void init() {
        shader = new Shader(VERTEX_SHADER_SRC, FRAGMENT_SHADER_SRC);

        shader.createUniform("uModel");
        shader.createUniform("uView");
        shader.createUniform("uProjection");
        shader.createUniform("uSunDir");
        shader.createUniform("uSunColor");
        shader.createUniform("uAmbientColor");
        shader.createUniform("uColorOverride");
        shader.createUniform("uFogColor");
        shader.createUniform("uFogDensity");
        shader.createUniform("uViewPos");

        // Load custom 3D model if placed in src/main/resources/models/chicken.obj
        Mesh customChicken = OBJLoader.loadOBJ("src/main/resources/models/chicken.obj");
        if (customChicken != null) {
            meshes.put("CHICKEN", customChicken);
        } else {
            meshes.put("CHICKEN", ProceduralModels.createChickenMesh());
        }
        meshes.put("TRACTOR", ProceduralModels.createTractorMesh());
        meshes.put("HAY_BALE", ProceduralModels.createHayBaleMesh());
        meshes.put("FENCE", ProceduralModels.createFenceMesh());
        meshes.put("BARN_GATE", ProceduralModels.createBarnGateMesh());
        meshes.put("WINDMILL", ProceduralModels.createWindmillMesh());
        meshes.put("SILO", ProceduralModels.createSiloMesh());
        meshes.put("TREE", ProceduralModels.createTreeMesh());
        meshes.put("GOLDEN_EGG", ProceduralModels.createGoldenEggMesh());
        meshes.put("CORN_COB", ProceduralModels.createCornCobMesh());
        meshes.put("JETPACK", ProceduralModels.createJetpackMesh());
        meshes.put("MUD_PUDDLE", ProceduralModels.createMudPuddleMesh());
        meshes.put("SCARECROW", ProceduralModels.createScarecrowMesh());
        meshes.put("SHIELD", ProceduralModels.createShieldMesh());
        meshes.put("TRACK_TILE", ProceduralModels.createTrackTileMesh());
    }

    public void render(Window window, Camera camera, ChickenPlayer player, TrackManager track, ParticleSystem particles, UIManager uiManager) {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);

        shader.bind();

        Matrix4f proj = camera.getProjectionMatrix(window.getWidth(), window.getHeight());
        Matrix4f view = camera.getViewMatrix();

        shader.setUniform("uProjection", proj);
        shader.setUniform("uView", view);
        shader.setUniform("uViewPos", camera.getPosition());

        // Sunlight & Fog setup
        shader.setUniform("uSunDir", new Vector3f(-0.4f, -0.8f, -0.5f).normalize());
        shader.setUniform("uSunColor", new Vector3f(1.0f, 0.95f, 0.85f));
        shader.setUniform("uAmbientColor", new Vector3f(0.45f, 0.50f, 0.55f));
        shader.setUniform("uFogColor", new Vector3f(0.55f, 0.78f, 0.95f));
        shader.setUniform("uFogDensity", 0.009f);

        // 1. Render Track Segments & Scenery
        Matrix4f model = new Matrix4f();
        Mesh trackMesh = meshes.get("TRACK_TILE");

        for (TrackSegment seg : track.getSegments()) {
            model.identity().translate(0.0f, 0.0f, seg.getStartZ());
            shader.setUniform("uModel", model);
            trackMesh.render();

            // Side Props
            for (TrackSegment.SideProp prop : seg.getSideProps()) {
                Mesh propMesh = meshes.get(prop.propType);
                if (propMesh != null) {
                    model.identity()
                         .translate(prop.position)
                         .rotate((float) Math.toRadians(prop.rotation), 0, 1, 0)
                         .scale(prop.scale);
                    shader.setUniform("uModel", model);
                    propMesh.render();
                }
            }

            // Hazards / Obstacles
            for (Obstacle o : seg.getObstacles()) {
                if (o.isDestroyed()) continue;
                Mesh obsMesh = null;
                switch (o.getType()) {
                    case LOW_FENCE: obsMesh = meshes.get("FENCE"); break;
                    case HAY_BALE: obsMesh = meshes.get("HAY_BALE"); break;
                    case TRACTOR: obsMesh = meshes.get("TRACTOR"); break;
                    case BARN_GATE: obsMesh = meshes.get("BARN_GATE"); break;
                    case MUD_PUDDLE: obsMesh = meshes.get("MUD_PUDDLE"); break;
                }
                if (obsMesh != null) {
                    model.identity().translate(o.getPosition());
                    shader.setUniform("uModel", model);
                    obsMesh.render();
                }
            }

            // Collectibles
            for (Collectible c : seg.getCollectibles()) {
                if (c.isCollected()) continue;
                Mesh colMesh = null;
                switch (c.getType()) {
                    case GOLDEN_EGG: colMesh = meshes.get("GOLDEN_EGG"); break;
                    case CORN_COB: colMesh = meshes.get("CORN_COB"); break;
                    case POWER_MAGNET: colMesh = meshes.get("GOLDEN_EGG"); break;
                    case POWER_JETPACK: colMesh = meshes.get("JETPACK"); break;
                    case POWER_SHIELD: colMesh = meshes.get("SHIELD"); break;
                    case POWER_MULTIPLIER: colMesh = meshes.get("CORN_COB"); break;
                }
                if (colMesh != null) {
                    model.identity()
                         .translate(c.getPosition())
                         .rotate((float) Math.toRadians(c.getRotation()), 0, 1, 0);
                    shader.setUniform("uModel", model);
                    colMesh.render();
                }
            }
        }

        // 2. Render Chicken Character (Overcooked animation transforms!)
        Vector3f pPos = player.getPosition();
        float animT = player.getAnimTime();
        float bodyRoll = player.getBodyRoll();
        float squishY = player.getSquishY();

        // Dynamic procedurally applied animations: Bouncy walk, pronounced jump pitch & slide dive!
        float walkBounce = (player.getState() == ChickenPlayer.State.RUNNING) ? (float) (Math.abs(Math.sin(animT * 0.8)) * 0.22f) : 0.0f;
        float jumpPitch = (player.getState() == ChickenPlayer.State.JUMPING) ? -0.28f : (player.getState() == ChickenPlayer.State.SLIDING ? 0.40f : 0.0f);

        model.identity()
             .translate(pPos.x, pPos.y + walkBounce, pPos.z)
             .rotate((float) Math.PI, 0, 1, 0) // 180 degree horizontal rotation
             .rotate(bodyRoll, 0, 0, 1) // Roll on lane change
             .rotate(jumpPitch, 1, 0, 0) // Pitch up on jump, dive forward on slide
             .rotate((float) Math.sin(animT * 0.5) * 0.14f, 0, 1, 0) // Waddling Y wobble
             .scale((1.0f / (float) Math.sqrt(squishY)) * 3.0f, squishY * 3.0f, (1.0f / (float) Math.sqrt(squishY)) * 3.0f); // 3x Scale + Squash & Stretch

        shader.setUniform("uModel", model);
        Mesh chickenMesh = meshes.get("CHICKEN");
        chickenMesh.render();

        // Active Jetpack Mesh attached to back
        if (player.getActivePowerUp() == PowerUpType.JETPACK) {
            Matrix4f jpModel = new Matrix4f(model)
                    .translate(0.0f, 0.4f, 0.35f);
            shader.setUniform("uModel", jpModel);
            meshes.get("JETPACK").render();
        }

        // Active Shield Dome surrounding chicken
        if (player.hasShield()) {
            Matrix4f shieldModel = new Matrix4f()
                    .translate(pPos.x, pPos.y + 0.5f, pPos.z)
                    .rotate(animT * 2.0f, 0, 1, 0)
                    .scale(1.2f);
            shader.setUniform("uModel", shieldModel);
            shader.setUniform("uColorOverride", new Vector4f(1.0f, 0.85f, 0.2f, 0.35f)); // translucent gold
            meshes.get("SHIELD").render();
            shader.setUniform("uColorOverride", new Vector4f(0, 0, 0, 0));
        }

        // 3. Render 3D Particles
        particles.render(shader, view);

        shader.unbind();

        // 4. Render 2D Cartoon UI & Menus
        uiManager.render(shader, player, track, window.getWidth(), window.getHeight());
    }

    public void cleanup() {
        if (shader != null) shader.cleanup();
        for (Mesh mesh : meshes.values()) {
            mesh.cleanup();
        }
    }
}
