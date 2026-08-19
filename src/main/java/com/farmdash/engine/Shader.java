package com.farmdash.engine;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL20;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;

public class Shader {
    private final int programId;
    private int vertexShaderId;
    private int fragmentShaderId;
    private final Map<String, Integer> uniforms = new HashMap<>();

    public Shader(String vertexCode, String fragmentCode) {
        programId = GL20.glCreateProgram();
        if (programId == 0) {
            throw new RuntimeException("Could not create Shader program");
        }

        vertexShaderId = createShader(vertexCode, GL20.GL_VERTEX_SHADER);
        fragmentShaderId = createShader(fragmentCode, GL20.GL_FRAGMENT_SHADER);

        GL20.glAttachShader(programId, vertexShaderId);
        GL20.glAttachShader(programId, fragmentShaderId);
        GL20.glLinkProgram(programId);

        if (GL20.glGetProgrami(programId, GL20.GL_LINK_STATUS) == 0) {
            throw new RuntimeException("Error linking Shader code: " + GL20.glGetProgramInfoLog(programId, 1024));
        }

        GL20.glDetachShader(programId, vertexShaderId);
        GL20.glDetachShader(programId, fragmentShaderId);

        int dummyVao = org.lwjgl.opengl.GL30.glGenVertexArrays();
        org.lwjgl.opengl.GL30.glBindVertexArray(dummyVao);
        GL20.glValidateProgram(programId);
        if (GL20.glGetProgrami(programId, GL20.GL_VALIDATE_STATUS) == 0) {
            System.err.println("Warning validating Shader code: " + GL20.glGetProgramInfoLog(programId, 1024));
        }
        org.lwjgl.opengl.GL30.glBindVertexArray(0);
        org.lwjgl.opengl.GL30.glDeleteVertexArrays(dummyVao);
    }

    private int createShader(String shaderCode, int shaderType) {
        int shaderId = GL20.glCreateShader(shaderType);
        if (shaderId == 0) {
            throw new RuntimeException("Error creating shader type: " + shaderType);
        }

        GL20.glShaderSource(shaderId, shaderCode);
        GL20.glCompileShader(shaderId);

        if (GL20.glGetShaderi(shaderId, GL20.GL_COMPILE_STATUS) == 0) {
            throw new RuntimeException("Error compiling Shader code (" + shaderType + "): " + GL20.glGetShaderInfoLog(shaderId, 1024));
        }

        return shaderId;
    }

    public void createUniform(String uniformName) {
        int location = GL20.glGetUniformLocation(programId, uniformName);
        if (location < 0) {
            System.err.println("Warning: Uniform '" + uniformName + "' not found or not active.");
        }
        uniforms.put(uniformName, location);
    }

    public void setUniform(String uniformName, Matrix4f value) {
        Integer location = uniforms.get(uniformName);
        if (location != null && location >= 0) {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                FloatBuffer fb = stack.mallocFloat(16);
                value.get(fb);
                GL20.glUniformMatrix4fv(location, false, fb);
            }
        }
    }

    public void setUniform(String uniformName, Vector3f value) {
        Integer location = uniforms.get(uniformName);
        if (location != null && location >= 0) {
            GL20.glUniform3f(location, value.x, value.y, value.z);
        }
    }

    public void setUniform(String uniformName, Vector4f value) {
        Integer location = uniforms.get(uniformName);
        if (location != null && location >= 0) {
            GL20.glUniform4f(location, value.x, value.y, value.z, value.w);
        }
    }

    public void setUniform(String uniformName, float value) {
        Integer location = uniforms.get(uniformName);
        if (location != null && location >= 0) {
            GL20.glUniform1f(location, value);
        }
    }

    public void setUniform(String uniformName, int value) {
        Integer location = uniforms.get(uniformName);
        if (location != null && location >= 0) {
            GL20.glUniform1i(location, value);
        }
    }

    public void bind() {
        GL20.glUseProgram(programId);
    }

    public void unbind() {
        GL20.glUseProgram(0);
    }

    public void cleanup() {
        unbind();
        if (programId != 0) {
            GL20.glDeleteProgram(programId);
        }
    }
}
