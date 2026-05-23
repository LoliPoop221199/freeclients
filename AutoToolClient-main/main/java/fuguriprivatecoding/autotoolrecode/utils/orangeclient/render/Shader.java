package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public class Shader {
    private final int programId;

    public Shader(String vertexSource, String fragmentSource) {
        int vert = GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
        GL20.glShaderSource(vert, vertexSource);
        GL20.glCompileShader(vert);
        checkCompile(vert, "vertex");

        int frag = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER);
        GL20.glShaderSource(frag, fragmentSource);
        GL20.glCompileShader(frag);
        checkCompile(frag, "fragment");

        programId = GL20.glCreateProgram();
        GL20.glAttachShader(programId, vert);
        GL20.glAttachShader(programId, frag);
        GL20.glLinkProgram(programId);

        GL20.glDeleteShader(vert);
        GL20.glDeleteShader(frag);
    }

    private void checkCompile(int shader, String type) {
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            System.err.println("Shader compile error (" + type + "): " + GL20.glGetShaderInfoLog(shader, 1024));
        }
    }

    public void start() {
        GL20.glUseProgram(programId);
    }

    public void stop() {
        GL20.glUseProgram(0);
    }

    public void uniform(String name, int value) {
        GL20.glUniform1i(GL20.glGetUniformLocation(programId, name), value);
    }

    public void uniform(String name, float x, float y, float z) {
        GL20.glUniform3f(GL20.glGetUniformLocation(programId, name), x, y, z);
    }
}
