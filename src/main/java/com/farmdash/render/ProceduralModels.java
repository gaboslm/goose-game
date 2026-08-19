package com.farmdash.render;

import java.util.ArrayList;
import java.util.List;

public class ProceduralModels {

    // Helper class to accumulate mesh data
    private static class MeshBuilder {
        List<Float> positions = new ArrayList<>();
        List<Float> normals = new ArrayList<>();
        List<Float> colors = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();
        int vertexOffset = 0;

        void addCube(float cx, float cy, float cz, float sx, float sy, float sz, float r, float g, float b) {
            float hx = sx * 0.5f, hy = sy * 0.5f, hz = sz * 0.5f;

            // 6 faces * 4 vertices = 24 verts
            float[][] facesNormals = {
                { 0,  0,  1}, // Front
                { 0,  0, -1}, // Back
                {-1,  0,  0}, // Left
                { 1,  0,  0}, // Right
                { 0,  1,  0}, // Top
                { 0, -1,  0}  // Bottom
            };

            float[][][] faceVerts = {
                // Front
                {{cx-hx, cy-hy, cz+hz}, {cx+hx, cy-hy, cz+hz}, {cx+hx, cy+hy, cz+hz}, {cx-hx, cy+hy, cz+hz}},
                // Back
                {{cx+hx, cy-hy, cz-hz}, {cx-hx, cy-hy, cz-hz}, {cx-hx, cy+hy, cz-hz}, {cx+hx, cy+hy, cz-hz}},
                // Left
                {{cx-hx, cy-hy, cz-hz}, {cx-hx, cy-hy, cz+hz}, {cx-hx, cy+hy, cz+hz}, {cx-hx, cy+hy, cz-hz}},
                // Right
                {{cx+hx, cy-hy, cz+hz}, {cx+hx, cy-hy, cz-hz}, {cx+hx, cy+hy, cz-hz}, {cx+hx, cy+hy, cz+hz}},
                // Top
                {{cx-hx, cy+hy, cz+hz}, {cx+hx, cy+hy, cz+hz}, {cx+hx, cy+hy, cz-hz}, {cx-hx, cy+hy, cz-hz}},
                // Bottom
                {{cx-hx, cy-hy, cz-hz}, {cx+hx, cy-hy, cz-hz}, {cx+hx, cy-hy, cz+hz}, {cx-hx, cy-hy, cz+hz}}
            };

            for (int f = 0; f < 6; f++) {
                float nx = facesNormals[f][0];
                float ny = facesNormals[f][1];
                float nz = facesNormals[f][2];

                for (int v = 0; v < 4; v++) {
                    positions.add(faceVerts[f][v][0]);
                    positions.add(faceVerts[f][v][1]);
                    positions.add(faceVerts[f][v][2]);

                    normals.add(nx);
                    normals.add(ny);
                    normals.add(nz);

                    colors.add(r);
                    colors.add(g);
                    colors.add(b);
                }

                indices.add(vertexOffset + 0);
                indices.add(vertexOffset + 1);
                indices.add(vertexOffset + 2);

                indices.add(vertexOffset + 0);
                indices.add(vertexOffset + 2);
                indices.add(vertexOffset + 3);

                vertexOffset += 4;
            }
        }

        void addCylinder(float cx, float cy, float cz, float radius, float height, int segments, float r, float g, float b) {
            float halfH = height * 0.5f;

            // Side quads
            for (int i = 0; i < segments; i++) {
                double angle1 = (i * 2.0 * Math.PI) / segments;
                double angle2 = ((i + 1) * 2.0 * Math.PI) / segments;

                float x1 = (float) Math.cos(angle1) * radius;
                float z1 = (float) Math.sin(angle1) * radius;
                float x2 = (float) Math.cos(angle2) * radius;
                float z2 = (float) Math.sin(angle2) * radius;

                // Vert 0: bottom 1, Vert 1: bottom 2, Vert 2: top 2, Vert 3: top 1
                float[][] v = {
                    {cx + x1, cy - halfH, cz + z1},
                    {cx + x2, cy - halfH, cz + z2},
                    {cx + x2, cy + halfH, cz + z2},
                    {cx + x1, cy + halfH, cz + z1}
                };

                float n1x = x1 / radius, n1z = z1 / radius;
                float n2x = x2 / radius, n2z = z2 / radius;

                float[][] n = {
                    {n1x, 0, n1z}, {n2x, 0, n2z}, {n2x, 0, n2z}, {n1x, 0, n1z}
                };

                for (int k = 0; k < 4; k++) {
                    positions.add(v[k][0]); positions.add(v[k][1]); positions.add(v[k][2]);
                    normals.add(n[k][0]); normals.add(n[k][1]); normals.add(n[k][2]);
                    colors.add(r); colors.add(g); colors.add(b);
                }

                indices.add(vertexOffset + 0); indices.add(vertexOffset + 1); indices.add(vertexOffset + 2);
                indices.add(vertexOffset + 0); indices.add(vertexOffset + 2); indices.add(vertexOffset + 3);
                vertexOffset += 4;
            }

            // Top Cap
            int topCenterIdx = vertexOffset;
            positions.add(cx); positions.add(cy + halfH); positions.add(cz);
            normals.add(0.0f); normals.add(1.0f); normals.add(0.0f);
            colors.add(r); colors.add(g); colors.add(b);
            vertexOffset++;

            for (int i = 0; i <= segments; i++) {
                double angle = (i * 2.0 * Math.PI) / segments;
                float x = (float) Math.cos(angle) * radius;
                float z = (float) Math.sin(angle) * radius;

                positions.add(cx + x); positions.add(cy + halfH); positions.add(cz + z);
                normals.add(0.0f); normals.add(1.0f); normals.add(0.0f);
                colors.add(r); colors.add(g); colors.add(b);

                if (i > 0) {
                    indices.add(topCenterIdx);
                    indices.add(vertexOffset - 1);
                    indices.add(vertexOffset);
                }
                vertexOffset++;
            }

            // Bottom Cap
            int botCenterIdx = vertexOffset;
            positions.add(cx); positions.add(cy - halfH); positions.add(cz);
            normals.add(0.0f); normals.add(-1.0f); normals.add(0.0f);
            colors.add(r); colors.add(g); colors.add(b);
            vertexOffset++;

            for (int i = 0; i <= segments; i++) {
                double angle = (i * 2.0 * Math.PI) / segments;
                float x = (float) Math.cos(angle) * radius;
                float z = (float) Math.sin(angle) * radius;

                positions.add(cx + x); positions.add(cy - halfH); positions.add(cz + z);
                normals.add(0.0f); normals.add(-1.0f); normals.add(0.0f);
                colors.add(r); colors.add(g); colors.add(b);

                if (i > 0) {
                    indices.add(botCenterIdx);
                    indices.add(vertexOffset);
                    indices.add(vertexOffset - 1);
                }
                vertexOffset++;
            }
        }

        void addCone(float cx, float cy, float cz, float radius, float height, int segments, float r, float g, float b) {
            float halfH = height * 0.5f;

            int apexIdx = vertexOffset;
            positions.add(cx); positions.add(cy + halfH); positions.add(cz);
            normals.add(0.0f); normals.add(1.0f); normals.add(0.0f);
            colors.add(r); colors.add(g); colors.add(b);
            vertexOffset++;

            for (int i = 0; i <= segments; i++) {
                double angle = (i * 2.0 * Math.PI) / segments;
                float x = (float) Math.cos(angle) * radius;
                float z = (float) Math.sin(angle) * radius;

                float nx = x / radius;
                float nz = z / radius;

                positions.add(cx + x); positions.add(cy - halfH); positions.add(cz + z);
                normals.add(nx); normals.add(0.5f); normals.add(nz);
                colors.add(r); colors.add(g); colors.add(b);

                if (i > 0) {
                    indices.add(apexIdx);
                    indices.add(vertexOffset);
                    indices.add(vertexOffset - 1);
                }
                vertexOffset++;
            }
        }

        void addSphere(float cx, float cy, float cz, float radius, int rings, int sectors, float r, float g, float b) {
            int startIdx = vertexOffset;
            for (int rIndex = 0; rIndex <= rings; rIndex++) {
                double v = (double) rIndex / rings;
                double phi = v * Math.PI;

                for (int sIndex = 0; sIndex <= sectors; sIndex++) {
                    double u = (double) sIndex / sectors;
                    double theta = u * 2.0 * Math.PI;

                    float x = (float) (Math.cos(theta) * Math.sin(phi));
                    float y = (float) Math.cos(phi);
                    float z = (float) (Math.sin(theta) * Math.sin(phi));

                    positions.add(cx + x * radius);
                    positions.add(cy + y * radius);
                    positions.add(cz + z * radius);

                    normals.add(x); normals.add(y); normals.add(z);
                    colors.add(r); colors.add(g); colors.add(b);

                    vertexOffset++;
                }
            }

            for (int rIndex = 0; rIndex < rings; rIndex++) {
                for (int sIndex = 0; sIndex < sectors; sIndex++) {
                    int first = startIdx + (rIndex * (sectors + 1)) + sIndex;
                    int second = first + sectors + 1;

                    indices.add(first);
                    indices.add(second);
                    indices.add(first + 1);

                    indices.add(second);
                    indices.add(second + 1);
                    indices.add(first + 1);
                }
            }
        }

        Mesh build() {
            float[] pos = new float[positions.size()];
            for (int i = 0; i < pos.length; i++) pos[i] = positions.get(i);

            float[] norm = new float[normals.size()];
            for (int i = 0; i < norm.length; i++) norm[i] = normals.get(i);

            float[] col = new float[colors.size()];
            for (int i = 0; i < col.length; i++) col[i] = colors.get(i);

            int[] idx = new int[indices.size()];
            for (int i = 0; i < idx.length; i++) idx[i] = indices.get(i);

            return new Mesh(pos, norm, col, idx);
        }
    }

    // --- PROCEDURAL CREATORS ---

    public static Mesh createChickenMesh() {
        MeshBuilder mb = new MeshBuilder();

        // Color Palette from reference image
        float rWhite = 0.98f, gWhite = 0.98f, bWhite = 0.96f; // Pure porcelain white body
        float rComb = 0.98f, gComb = 0.32f, bComb = 0.15f;   // Vibrant coral red/orange comb & wattle
        float rYellow = 1.00f, gYellow = 0.78f, bYellow = 0.05f; // Bright golden yellow beak & legs
        float rEye = 0.08f, gEye = 0.08f, bEye = 0.08f;       // Glossy black pupil

        // 1. Lower Body Base (Smooth rounded sphere)
        mb.addSphere(0.0f, 0.70f, 0.10f, 0.62f, 12, 14, rWhite, gWhite, bWhite);

        // 2. Graceful Upright Neck (Smooth S-curve connection)
        mb.addSphere(0.0f, 1.15f, -0.12f, 0.48f, 10, 12, rWhite, gWhite, bWhite);
        mb.addSphere(0.0f, 1.45f, -0.28f, 0.42f, 10, 12, rWhite, gWhite, bWhite);

        // 3. Head (Rounded sphere)
        mb.addSphere(0.0f, 1.75f, -0.35f, 0.38f, 12, 12, rWhite, gWhite, bWhite);

        // 4. Smooth 3-Lobe Coral Comb (Rounded crest on head)
        mb.addSphere(0.0f, 2.18f, -0.45f, 0.13f, 8, 8, rComb, gComb, bComb);
        mb.addSphere(0.0f, 2.22f, -0.30f, 0.15f, 8, 8, rComb, gComb, bComb);
        mb.addSphere(0.0f, 2.15f, -0.15f, 0.13f, 8, 8, rComb, gComb, bComb);
        mb.addCube(0.0f, 2.12f, -0.30f, 0.08f, 0.18f, 0.38f, rComb, gComb, bComb); // Comb base connector

        // 5. Curved Yellow Beak
        mb.addCone(0.0f, 1.68f, -0.76f, 0.16f, 0.32f, 8, rYellow, gYellow, bYellow);

        // 6. Soft Teardrop Wattle (Dangling under beak)
        mb.addSphere(0.0f, 1.40f, -0.68f, 0.14f, 8, 8, rComb, gComb, bComb);

        // 7. Glossy Button Eyes with White Sparkle Dot
        mb.addSphere(-0.25f, 1.82f, -0.52f, 0.08f, 8, 8, rEye, gEye, bEye);
        mb.addSphere(0.25f, 1.82f, -0.52f, 0.08f, 8, 8, rEye, gEye, bEye);
        mb.addSphere(-0.27f, 1.84f, -0.58f, 0.03f, 6, 6, 1.0f, 1.0f, 1.0f);
        mb.addSphere(0.27f, 1.84f, -0.58f, 0.03f, 6, 6, 1.0f, 1.0f, 1.0f);

        // 8. Elegant Side Wings (Teardrop pads hugging body)
        mb.addSphere(-0.55f, 0.85f, 0.05f, 0.36f, 10, 10, rWhite * 0.97f, gWhite * 0.97f, bWhite * 0.97f);
        mb.addSphere(0.55f, 0.85f, 0.05f, 0.36f, 10, 10, rWhite * 0.97f, gWhite * 0.97f, bWhite * 0.97f);

        // 9. Upturned Tail Flare
        mb.addSphere(0.0f, 1.15f, 0.60f, 0.35f, 10, 10, rWhite, gWhite, bWhite);

        // 10. Sleek Yellow Legs & Claws
        mb.addCylinder(-0.22f, 0.22f, 0.0f, 0.05f, 0.44f, 8, rYellow, gYellow, bYellow);
        mb.addCylinder(0.22f, 0.22f, 0.0f, 0.05f, 0.44f, 8, rYellow, gYellow, bYellow);

        // Feet (3 Front Claws + 1 Back Claw)
        mb.addCube(-0.22f, 0.03f, -0.10f, 0.16f, 0.04f, 0.28f, rYellow, gYellow, bYellow);
        mb.addCube(0.22f, 0.03f, -0.10f, 0.16f, 0.04f, 0.28f, rYellow, gYellow, bYellow);

        return mb.build();
    }

    public static Mesh createTractorMesh() {
        MeshBuilder mb = new MeshBuilder();
        // Red main body
        mb.addCube(0.0f, 1.2f, 0.0f, 2.2f, 1.2f, 3.2f, 0.85f, 0.15f, 0.12f);
        // Cabin
        mb.addCube(0.0f, 2.2f, 0.6f, 2.0f, 1.0f, 1.8f, 0.92f, 0.92f, 0.95f);
        mb.addCube(0.0f, 2.75f, 0.6f, 2.2f, 0.15f, 2.0f, 0.85f, 0.15f, 0.12f); // Cabin Roof
        // Front Engine Hood Grill
        mb.addCube(0.0f, 1.15f, -1.62f, 1.8f, 0.9f, 0.1f, 0.95f, 0.78f, 0.1f);

        // Giant Rear Wheels
        mb.addCylinder(-1.3f, 0.9f, 0.9f, 0.9f, 0.5f, 10, 0.15f, 0.15f, 0.18f);
        mb.addCylinder(1.3f, 0.9f, 0.9f, 0.9f, 0.5f, 10, 0.15f, 0.15f, 0.18f);
        mb.addCylinder(-1.3f, 0.9f, 0.9f, 0.45f, 0.52f, 8, 0.85f, 0.85f, 0.85f); // Silver Rim
        mb.addCylinder(1.3f, 0.9f, 0.9f, 0.45f, 0.52f, 8, 0.85f, 0.85f, 0.85f);

        // Smaller Front Wheels
        mb.addCylinder(-1.2f, 0.55f, -1.0f, 0.55f, 0.4f, 10, 0.15f, 0.15f, 0.18f);
        mb.addCylinder(1.2f, 0.55f, -1.0f, 0.55f, 0.4f, 10, 0.15f, 0.15f, 0.18f);

        // Exhaust Pipe
        mb.addCylinder(0.7f, 2.2f, -1.0f, 0.08f, 1.0f, 6, 0.25f, 0.25f, 0.28f);

        // Front Bucket Scoop
        mb.addCube(0.0f, 0.5f, -2.0f, 2.4f, 0.6f, 0.8f, 0.35f, 0.35f, 0.40f);

        return mb.build();
    }

    public static Mesh createHayBaleMesh() {
        MeshBuilder mb = new MeshBuilder();
        // Golden yellow hay cylinder
        mb.addCylinder(0.0f, 0.6f, 0.0f, 0.75f, 1.2f, 10, 0.92f, 0.78f, 0.22f);
        // Binding straps
        mb.addCylinder(0.0f, 0.85f, 0.0f, 0.77f, 0.1f, 10, 0.35f, 0.22f, 0.10f);
        mb.addCylinder(0.0f, 0.35f, 0.0f, 0.77f, 0.1f, 10, 0.35f, 0.22f, 0.10f);
        return mb.build();
    }

    public static Mesh createFenceMesh() {
        MeshBuilder mb = new MeshBuilder();
        // Posts (Left and Right)
        mb.addCube(-1.2f, 0.65f, 0.0f, 0.22f, 1.3f, 0.22f, 0.48f, 0.28f, 0.14f);
        mb.addCube(1.2f, 0.65f, 0.0f, 0.22f, 1.3f, 0.22f, 0.48f, 0.28f, 0.14f);
        // Post tops (pointed caps)
        mb.addCone(-1.2f, 1.38f, 0.0f, 0.16f, 0.2f, 4, 0.48f, 0.28f, 0.14f);
        mb.addCone(1.2f, 1.38f, 0.0f, 0.16f, 0.2f, 4, 0.48f, 0.28f, 0.14f);
        // Horizontal Crossbars
        mb.addCube(0.0f, 0.45f, 0.0f, 2.5f, 0.18f, 0.12f, 0.55f, 0.35f, 0.18f);
        mb.addCube(0.0f, 0.95f, 0.0f, 2.5f, 0.18f, 0.12f, 0.55f, 0.35f, 0.18f);
        return mb.build();
    }

    public static Mesh createBarnGateMesh() {
        MeshBuilder mb = new MeshBuilder();
        // Tall Side Posts
        mb.addCube(-1.3f, 1.8f, 0.0f, 0.3f, 3.6f, 0.3f, 0.65f, 0.20f, 0.15f);
        mb.addCube(1.3f, 1.8f, 0.0f, 0.3f, 3.6f, 0.3f, 0.65f, 0.20f, 0.15f);
        // Top Beam
        mb.addCube(0.0f, 3.45f, 0.0f, 2.9f, 0.4f, 0.35f, 0.85f, 0.22f, 0.15f);
        // Dangling Chevron Banner (Requires player to slide underneath!)
        mb.addCube(0.0f, 2.85f, 0.0f, 2.4f, 0.8f, 0.08f, 0.95f, 0.95f, 0.95f);
        mb.addCube(0.0f, 2.85f, 0.02f, 2.0f, 0.5f, 0.08f, 0.90f, 0.15f, 0.15f);
        return mb.build();
    }

    public static Mesh createGoldenEggMesh() {
        MeshBuilder mb = new MeshBuilder();
        mb.addSphere(0.0f, 0.45f, 0.0f, 0.38f, 8, 10, 1.0f, 0.85f, 0.15f);
        return mb.build();
    }

    public static Mesh createCornCobMesh() {
        MeshBuilder mb = new MeshBuilder();
        // Yellow kernels
        mb.addCylinder(0.0f, 0.45f, 0.0f, 0.22f, 0.70f, 8, 0.98f, 0.85f, 0.10f);
        // Green leaves at base
        mb.addCone(0.0f, 0.15f, 0.0f, 0.32f, 0.35f, 6, 0.25f, 0.75f, 0.20f);
        return mb.build();
    }

    public static Mesh createJetpackMesh() {
        MeshBuilder mb = new MeshBuilder();
        // Twin thruster cylinders
        mb.addCylinder(-0.25f, 0.4f, 0.0f, 0.16f, 0.65f, 8, 0.75f, 0.75f, 0.82f);
        mb.addCylinder(0.25f, 0.4f, 0.0f, 0.16f, 0.65f, 8, 0.75f, 0.75f, 0.82f);
        // Red nozzles
        mb.addCone(-0.25f, 0.02f, 0.0f, 0.18f, 0.2f, 6, 0.9f, 0.2f, 0.1f);
        mb.addCone(0.25f, 0.02f, 0.0f, 0.18f, 0.2f, 6, 0.9f, 0.2f, 0.1f);
        // Center mount harness
        mb.addCube(0.0f, 0.4f, 0.05f, 0.65f, 0.35f, 0.15f, 0.2f, 0.2f, 0.25f);
        return mb.build();
    }

    public static Mesh createMudPuddleMesh() {
        MeshBuilder mb = new MeshBuilder();
        mb.addCylinder(0.0f, 0.02f, 0.0f, 1.1f, 0.04f, 10, 0.32f, 0.20f, 0.12f);
        return mb.build();
    }

    public static Mesh createTreeMesh() {
        MeshBuilder mb = new MeshBuilder();
        // Trunk
        mb.addCylinder(0.0f, 1.2f, 0.0f, 0.35f, 2.4f, 6, 0.38f, 0.22f, 0.12f);
        // Layered foliage cones (Overcooked cartoon trees)
        mb.addCone(0.0f, 2.6f, 0.0f, 1.6f, 1.6f, 8, 0.22f, 0.68f, 0.28f);
        mb.addCone(0.0f, 3.6f, 0.0f, 1.3f, 1.5f, 8, 0.28f, 0.75f, 0.32f);
        mb.addCone(0.0f, 4.5f, 0.0f, 0.9f, 1.3f, 8, 0.35f, 0.82f, 0.38f);
        return mb.build();
    }

    public static Mesh createWindmillMesh() {
        MeshBuilder mb = new MeshBuilder();
        // Octagonal Base Tower
        mb.addCylinder(0.0f, 3.5f, 0.0f, 1.8f, 7.0f, 8, 0.88f, 0.85f, 0.78f);
        // Roof Cone
        mb.addCone(0.0f, 7.75f, 0.0f, 2.1f, 1.5f, 8, 0.85f, 0.20f, 0.15f);
        // Center hub
        mb.addCylinder(0.0f, 6.2f, -1.85f, 0.35f, 0.4f, 8, 0.25f, 0.25f, 0.28f);
        // 4 Rotor Blades
        mb.addCube(0.0f, 7.7f, -1.9f, 0.3f, 2.8f, 0.05f, 0.95f, 0.95f, 0.90f);
        mb.addCube(0.0f, 4.7f, -1.9f, 0.3f, 2.8f, 0.05f, 0.95f, 0.95f, 0.90f);
        mb.addCube(1.5f, 6.2f, -1.9f, 2.8f, 0.3f, 0.05f, 0.95f, 0.95f, 0.90f);
        mb.addCube(-1.5f, 6.2f, -1.9f, 2.8f, 0.3f, 0.05f, 0.95f, 0.95f, 0.90f);
        return mb.build();
    }

    public static Mesh createSiloMesh() {
        MeshBuilder mb = new MeshBuilder();
        // Metallic Silver Cylinder
        mb.addCylinder(0.0f, 3.5f, 0.0f, 1.4f, 7.0f, 12, 0.75f, 0.78f, 0.82f);
        // Dome Roof
        mb.addSphere(0.0f, 7.0f, 0.0f, 1.4f, 8, 12, 0.82f, 0.85f, 0.90f);
        return mb.build();
    }

    public static Mesh createTrackTileMesh() {
        MeshBuilder mb = new MeshBuilder();
        // Length 30.0f (-Z direction)
        // Center Dirt Running Track (width 11.0f)
        mb.addCube(0.0f, -0.05f, -15.0f, 11.0f, 0.1f, 30.0f, 0.55f, 0.42f, 0.28f);

        // Grass Shoulders (Left and Right width 14.0f each)
        mb.addCube(-12.5f, -0.04f, -15.0f, 14.0f, 0.1f, 30.0f, 0.32f, 0.72f, 0.28f);
        mb.addCube(12.5f, -0.04f, -15.0f, 14.0f, 0.1f, 30.0f, 0.32f, 0.72f, 0.28f);

        // Lane Separator Lines (Dotted yellow lines)
        for (float z = -2.0f; z > -28.0f; z -= 5.0f) {
            mb.addCube(-1.5f, 0.01f, z, 0.12f, 0.02f, 2.5f, 0.95f, 0.85f, 0.20f);
            mb.addCube(1.5f, 0.01f, z, 0.12f, 0.02f, 2.5f, 0.95f, 0.85f, 0.20f);
        }

        // Side Fences along edge
        for (float z = 0.0f; z > -30.0f; z -= 6.0f) {
            mb.addCube(-5.6f, 0.5f, z, 0.15f, 1.0f, 0.15f, 0.45f, 0.28f, 0.14f);
            mb.addCube(5.6f, 0.5f, z, 0.15f, 1.0f, 0.15f, 0.45f, 0.28f, 0.14f);
        }

        return mb.build();
    }

    public static Mesh createScarecrowMesh() {
        MeshBuilder mb = new MeshBuilder();
        mb.addCylinder(0.0f, 1.0f, 0.0f, 0.08f, 2.0f, 6, 0.45f, 0.28f, 0.14f);
        mb.addCube(0.0f, 1.4f, 0.0f, 1.6f, 0.08f, 0.08f, 0.45f, 0.28f, 0.14f);
        mb.addCube(0.0f, 1.3f, 0.0f, 0.6f, 0.6f, 0.3f, 0.20f, 0.45f, 0.85f); // Blue shirt
        mb.addCone(0.0f, 1.8f, 0.0f, 0.35f, 0.3f, 6, 0.70f, 0.55f, 0.25f); // Hat
        return mb.build();
    }

    public static Mesh createShieldMesh() {
        MeshBuilder mb = new MeshBuilder();
        mb.addSphere(0.0f, 0.75f, 0.0f, 1.15f, 12, 16, 1.0f, 0.85f, 0.20f);
        return mb.build();
    }
}
