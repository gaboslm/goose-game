package com.farmdash.render;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class OBJLoader {

    public static Mesh loadOBJ(String resourcePath) {
        List<float[]> vertices = new ArrayList<>();
        List<float[]> texCoords = new ArrayList<>();
        List<float[]> normals = new ArrayList<>();
        List<float[]> colors = new ArrayList<>();

        List<Float> finalPositions = new ArrayList<>();
        List<Float> finalNormals = new ArrayList<>();
        List<Float> finalColors = new ArrayList<>();
        List<Float> finalTexCoords = new ArrayList<>();
        List<Integer> finalIndices = new ArrayList<>();

        try {
            BufferedReader reader = null;
            File file = new File(resourcePath);
            if (file.exists()) {
                reader = new BufferedReader(new FileReader(file));
            } else {
                InputStream is = OBJLoader.class.getResourceAsStream("/" + resourcePath);
                if (is != null) {
                    reader = new BufferedReader(new InputStreamReader(is));
                }
            }

            if (reader == null) {
                return null;
            }

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("#") || line.isEmpty() || line.startsWith("mtllib") || line.startsWith("usemtl") || line.startsWith("o ") || line.startsWith("s ")) continue;

                String[] tokens = line.split("\\s+");
                if (tokens[0].equals("v")) {
                    float x = Float.parseFloat(tokens[1]);
                    float y = Float.parseFloat(tokens[2]);
                    float z = Float.parseFloat(tokens[3]);
                    vertices.add(new float[]{x, y, z});

                    if (tokens.length >= 7) {
                        float r = Float.parseFloat(tokens[4]);
                        float g = Float.parseFloat(tokens[5]);
                        float b = Float.parseFloat(tokens[6]);
                        colors.add(new float[]{r, g, b});
                    } else {
                        colors.add(new float[]{0.98f, 0.98f, 0.96f});
                    }
                } else if (tokens[0].equals("vt")) {
                    float u = Float.parseFloat(tokens[1]);
                    float v = Float.parseFloat(tokens[2]);
                    texCoords.add(new float[]{u, v});
                } else if (tokens[0].equals("vn")) {
                    float nx = Float.parseFloat(tokens[1]);
                    float ny = Float.parseFloat(tokens[2]);
                    float nz = Float.parseFloat(tokens[3]);
                    normals.add(new float[]{nx, ny, nz});
                } else if (tokens[0].equals("f")) {
                    int faceVertCount = tokens.length - 1;
                    int[] vIndices = new int[faceVertCount];
                    int[] tIndices = new int[faceVertCount];
                    int[] nIndices = new int[faceVertCount];

                    for (int i = 0; i < faceVertCount; i++) {
                        String[] parts = tokens[i + 1].split("/");
                        vIndices[i] = Integer.parseInt(parts[0]) - 1;

                        if (parts.length >= 2 && !parts[1].isEmpty()) {
                            tIndices[i] = Integer.parseInt(parts[1]) - 1;
                        } else {
                            tIndices[i] = -1;
                        }

                        if (parts.length >= 3 && !parts[2].isEmpty()) {
                            nIndices[i] = Integer.parseInt(parts[2]) - 1;
                        } else {
                            nIndices[i] = -1;
                        }
                    }

                    for (int i = 1; i < faceVertCount - 1; i++) {
                        addVertexData(vIndices[0], tIndices[0], nIndices[0], vertices, texCoords, normals, colors, finalPositions, finalTexCoords, finalNormals, finalColors, finalIndices);
                        addVertexData(vIndices[i], tIndices[i], nIndices[i], vertices, texCoords, normals, colors, finalPositions, finalTexCoords, finalNormals, finalColors, finalIndices);
                        addVertexData(vIndices[i + 1], tIndices[i + 1], nIndices[i + 1], vertices, texCoords, normals, colors, finalPositions, finalTexCoords, finalNormals, finalColors, finalIndices);
                    }
                }
            }

            reader.close();

            if (finalPositions.isEmpty()) return null;

            float[] pos = new float[finalPositions.size()];
            for (int i = 0; i < pos.length; i++) pos[i] = finalPositions.get(i);

            float[] norm = new float[finalNormals.size()];
            for (int i = 0; i < norm.length; i++) norm[i] = finalNormals.get(i);

            float[] col = new float[finalColors.size()];
            for (int i = 0; i < col.length; i++) col[i] = finalColors.get(i);

            float[] tex = new float[finalTexCoords.size()];
            for (int i = 0; i < tex.length; i++) tex[i] = finalTexCoords.get(i);

            int[] idx = new int[finalIndices.size()];
            for (int i = 0; i < idx.length; i++) idx[i] = finalIndices.get(i);

            return new Mesh(pos, norm, col, tex, idx);

        } catch (Exception e) {
            System.err.println("Note: Custom 3D model OBJ not loaded (" + e.getMessage() + "), using procedural model.");
            return null;
        }
    }

    private static void addVertexData(int vIdx, int tIdx, int nIdx, List<float[]> vertices, List<float[]> texCoords, List<float[]> normals, List<float[]> colors,
                                      List<Float> finalPositions, List<Float> finalTexCoords, List<Float> finalNormals, List<Float> finalColors, List<Integer> finalIndices) {
        int index = finalPositions.size() / 3;

        float[] v = vertices.get(vIdx);
        finalPositions.add(v[0]);
        finalPositions.add(v[1]);
        finalPositions.add(v[2]);

        if (tIdx >= 0 && tIdx < texCoords.size()) {
            float[] t = texCoords.get(tIdx);
            finalTexCoords.add(t[0]);
            finalTexCoords.add(t[1]);
        } else {
            finalTexCoords.add(0.0f);
            finalTexCoords.add(0.0f);
        }

        if (nIdx >= 0 && nIdx < normals.size()) {
            float[] n = normals.get(nIdx);
            finalNormals.add(n[0]);
            finalNormals.add(n[1]);
            finalNormals.add(n[2]);
        } else {
            finalNormals.add(0.0f);
            finalNormals.add(1.0f);
            finalNormals.add(0.0f);
        }

        if (vIdx < colors.size()) {
            float[] c = colors.get(vIdx);
            finalColors.add(c[0]);
            finalColors.add(c[1]);
            finalColors.add(c[2]);
        } else {
            finalColors.add(0.98f);
            finalColors.add(0.98f);
            finalColors.add(0.96f);
        }

        finalIndices.add(index);
    }
}
