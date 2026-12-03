package nisekula.engine;

import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.lwjgl.opengl.GL20.*;

public final class ShaderProgram {
    private final int id;
    public ShaderProgram(String vertexPath, String fragmentPath) throws IOException {
        int vs = compile(GL_VERTEX_SHADER, Files.readString(Path.of(vertexPath)));
        int fs = compile(GL_FRAGMENT_SHADER, Files.readString(Path.of(fragmentPath)));
        id = glCreateProgram(); glAttachShader(id, vs); glAttachShader(id, fs); glLinkProgram(id);
        if (glGetProgrami(id, GL_LINK_STATUS) == GL_FALSE) throw new IllegalStateException("Shader link: " + glGetProgramInfoLog(id));
        glDeleteShader(vs); glDeleteShader(fs);
    }
    private int compile(int type, String source) {
        int s = glCreateShader(type); glShaderSource(s, source); glCompileShader(s);
        if (glGetShaderi(s, GL_COMPILE_STATUS) == GL_FALSE) throw new IllegalStateException("Shader compile: " + glGetShaderInfoLog(s));
        return s;
    }
    public void use() { glUseProgram(id); }
    public void matrix(String name, Matrix4f matrix) {
        try (MemoryStack stack = MemoryStack.stackPush()) { FloatBuffer b = stack.mallocFloat(16); matrix.get(b); glUniformMatrix4fv(glGetUniformLocation(id, name), false, b); }
    }
    public void integer(String name, int value) { glUniform1i(glGetUniformLocation(id, name), value); }
    public void scalar(String name, float value) { glUniform1f(glGetUniformLocation(id, name), value); }
    public void vector3(String name, float x, float y, float z) { glUniform3f(glGetUniformLocation(id, name), x, y, z); }
    public void delete() { glDeleteProgram(id); }
}
