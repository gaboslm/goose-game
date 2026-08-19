package com.farmdash.juice;

import com.farmdash.engine.Shader;
import com.farmdash.render.Mesh;
import com.farmdash.render.ProceduralModels;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class ParticleSystem {
    public static class Particle {
        public Vector3f position = new Vector3f();
        public Vector3f velocity = new Vector3f();
        public Vector3f color = new Vector3f();
        public float scale = 0.1f;
        public float maxLife = 1.0f;
        public float life = 1.0f;
        public float gravity = 9.8f;
        public float rotation = 0.0f;
        public float rotSpeed = 0.0f;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private Mesh particleMesh;

    public void init() {
        // Simple tiny cube for 3D particles
        particleMesh = ProceduralModels.createGoldenEggMesh(); // reuse smooth sphere mesh for particles
    }

    public void emitFeathers(Vector3f pos, int count) {
        for (int i = 0; i < count; i++) {
            Particle p = new Particle();
            p.position.set(pos).add((random.nextFloat() - 0.5f) * 0.4f, random.nextFloat() * 0.5f, (random.nextFloat() - 0.5f) * 0.4f);
            p.velocity.set(
                (random.nextFloat() - 0.5f) * 3.5f,
                random.nextFloat() * 4.0f + 1.5f,
                (random.nextFloat() - 0.5f) * 3.5f
            );
            if (random.nextBoolean()) {
                p.color.set(0.98f, 0.98f, 0.95f); // White feather
            } else {
                p.color.set(0.92f, 0.20f, 0.15f); // Red comb feather
            }
            p.scale = random.nextFloat() * 0.12f + 0.08f;
            p.maxLife = random.nextFloat() * 0.6f + 0.5f;
            p.life = p.maxLife;
            p.gravity = 4.0f; // Feathers float down gently
            p.rotSpeed = (random.nextFloat() - 0.5f) * 10.0f;
            particles.add(p);
        }
    }

    public void emitGoldSparks(Vector3f pos, int count) {
        for (int i = 0; i < count; i++) {
            Particle p = new Particle();
            p.position.set(pos);
            p.velocity.set(
                (random.nextFloat() - 0.5f) * 5.0f,
                random.nextFloat() * 4.5f + 2.0f,
                (random.nextFloat() - 0.5f) * 5.0f
            );
            p.color.set(1.0f, 0.88f, 0.2f); // Gold sparkle
            p.scale = random.nextFloat() * 0.15f + 0.10f;
            p.maxLife = random.nextFloat() * 0.4f + 0.3f;
            p.life = p.maxLife;
            p.gravity = 12.0f;
            p.rotSpeed = (random.nextFloat() - 0.5f) * 15.0f;
            particles.add(p);
        }
    }

    public void emitJetpackFlame(Vector3f pos) {
        for (int i = 0; i < 3; i++) {
            Particle p = new Particle();
            p.position.set(pos).add((random.nextFloat() - 0.5f) * 0.3f, -0.2f, (random.nextFloat() - 0.5f) * 0.2f);
            p.velocity.set(
                (random.nextFloat() - 0.5f) * 1.0f,
                -random.nextFloat() * 5.0f - 3.0f,
                random.nextFloat() * 2.0f + 5.0f // move backward with track
            );
            if (random.nextBoolean()) {
                p.color.set(1.0f, 0.5f + random.nextFloat() * 0.4f, 0.1f); // Flame orange/yellow
            } else {
                p.color.set(0.6f, 0.6f, 0.65f); // Smoke grey
            }
            p.scale = random.nextFloat() * 0.18f + 0.12f;
            p.maxLife = random.nextFloat() * 0.3f + 0.2f;
            p.life = p.maxLife;
            p.gravity = 0.0f;
            particles.add(p);
        }
    }

    public void emitMudSplashes(Vector3f pos, int count) {
        for (int i = 0; i < count; i++) {
            Particle p = new Particle();
            p.position.set(pos);
            p.velocity.set(
                (random.nextFloat() - 0.5f) * 4.0f,
                random.nextFloat() * 3.0f + 1.0f,
                (random.nextFloat() - 0.5f) * 4.0f
            );
            p.color.set(0.35f, 0.22f, 0.12f); // Mud brown
            p.scale = random.nextFloat() * 0.14f + 0.08f;
            p.maxLife = random.nextFloat() * 0.4f + 0.3f;
            p.life = p.maxLife;
            p.gravity = 15.0f;
            particles.add(p);
        }
    }

    public void update(float dt) {
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.life -= dt;
            if (p.life <= 0) {
                it.remove();
                continue;
            }

            p.velocity.y -= p.gravity * dt;
            p.position.x += p.velocity.x * dt;
            p.position.y += p.velocity.y * dt;
            p.position.z += p.velocity.z * dt;
            p.rotation += p.rotSpeed * dt;
        }
    }

    public void render(Shader shader, Matrix4f viewMatrix) {
        if (particles.isEmpty() || particleMesh == null) return;

        Matrix4f modelMatrix = new Matrix4f();
        Vector4f colorOverride = new Vector4f();

        for (Particle p : particles) {
            float alpha = p.life / p.maxLife;
            modelMatrix.identity()
                .translate(p.position)
                .rotate(p.rotation, 0, 1, 0)
                .scale(p.scale * alpha);

            colorOverride.set(p.color.x, p.color.y, p.color.z, alpha);

            shader.setUniform("uModel", modelMatrix);
            shader.setUniform("uColorOverride", colorOverride);

            particleMesh.render();
        }

        colorOverride.set(0.0f, 0.0f, 0.0f, 0.0f);
        shader.setUniform("uColorOverride", colorOverride);
    }

    public void cleanup() {
        if (particleMesh != null) {
            particleMesh.cleanup();
        }
    }
}
