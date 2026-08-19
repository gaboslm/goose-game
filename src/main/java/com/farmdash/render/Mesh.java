package com.farmdash.render;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;

public class Mesh {
    private final int vaoId;
    private final List<Integer> vboIds = new ArrayList<>();
    private final int vertexCount;
    private final boolean hasTexCoords;

    public Mesh(float[] positions, float[] normals, float[] colors, int[] indices) {
        this(positions, normals, colors, null, indices);
    }

    public Mesh(float[] positions, float[] normals, float[] colors, float[] texCoords, int[] indices) {
        vertexCount = indices.length;
        hasTexCoords = (texCoords != null && texCoords.length > 0);

        vaoId = GL30.glGenVertexArrays();
        GL30.glBindVertexArray(vaoId);

        // Positions VBO (Attribute 0)
        int posVboId = GL15.glGenBuffers();
        vboIds.add(posVboId);
        FloatBuffer posBuffer = MemoryUtil.memAllocFloat(positions.length);
        posBuffer.put(positions).flip();
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, posVboId);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, posBuffer, GL15.GL_STATIC_DRAW);
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 0, 0);
        MemoryUtil.memFree(posBuffer);

        // Normals VBO (Attribute 1)
        int normVboId = GL15.glGenBuffers();
        vboIds.add(normVboId);
        FloatBuffer normBuffer = MemoryUtil.memAllocFloat(normals.length);
        normBuffer.put(normals).flip();
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, normVboId);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, normBuffer, GL15.GL_STATIC_DRAW);
        GL20.glVertexAttribPointer(1, 3, GL11.GL_FLOAT, false, 0, 0);
        MemoryUtil.memFree(normBuffer);

        // Colors VBO (Attribute 2)
        int colVboId = GL15.glGenBuffers();
        vboIds.add(colVboId);
        FloatBuffer colBuffer = MemoryUtil.memAllocFloat(colors.length);
        colBuffer.put(colors).flip();
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, colVboId);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, colBuffer, GL15.GL_STATIC_DRAW);
        GL20.glVertexAttribPointer(2, 3, GL11.GL_FLOAT, false, 0, 0);
        MemoryUtil.memFree(colBuffer);

        // UV Texture Coordinates VBO (Attribute 3)
        if (hasTexCoords) {
            int texVboId = GL15.glGenBuffers();
            vboIds.add(texVboId);
            FloatBuffer texBuffer = MemoryUtil.memAllocFloat(texCoords.length);
            texBuffer.put(texCoords).flip();
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, texVboId);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, texBuffer, GL15.GL_STATIC_DRAW);
            GL20.glVertexAttribPointer(3, 2, GL11.GL_FLOAT, false, 0, 0);
            MemoryUtil.memFree(texBuffer);
        }

        // Index Buffer Object (IBO)
        int idxVboId = GL15.glGenBuffers();
        vboIds.add(idxVboId);
        IntBuffer idxBuffer = MemoryUtil.memAllocInt(indices.length);
        idxBuffer.put(indices).flip();
        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, idxVboId);
        GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, idxBuffer, GL15.GL_STATIC_DRAW);
        MemoryUtil.memFree(idxBuffer);

        GL30.glBindVertexArray(0);
    }

    public void render() {
        GL30.glBindVertexArray(vaoId);
        GL20.glEnableVertexAttribArray(0);
        GL20.glEnableVertexAttribArray(1);
        GL20.glEnableVertexAttribArray(2);
        if (hasTexCoords) {
            GL20.glEnableVertexAttribArray(3);
        }

        GL11.glDrawElements(GL11.GL_TRIANGLES, vertexCount, GL11.GL_UNSIGNED_INT, 0);

        GL20.glDisableVertexAttribArray(0);
        GL20.glDisableVertexAttribArray(1);
        GL20.glDisableVertexAttribArray(2);
        if (hasTexCoords) {
            GL20.glDisableVertexAttribArray(3);
        }
        GL30.glBindVertexArray(0);
    }

    public void cleanup() {
        GL20.glDisableVertexAttribArray(0);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);

        for (int vboId : vboIds) {
            GL15.glDeleteBuffers(vboId);
        }

        GL30.glBindVertexArray(0);
        GL30.glDeleteVertexArrays(vaoId);
    }
}
