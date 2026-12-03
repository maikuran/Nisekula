package nisekula.render;

import java.nio.FloatBuffer;
import org.lwjgl.system.MemoryUtil;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public final class ChunkMesh {
    private final int vao, vbo, vertexCount;
    public ChunkMesh(float[] data) {
        vertexCount = data.length / 6;
        vao = glGenVertexArrays(); vbo = glGenBuffers();
        glBindVertexArray(vao); glBindBuffer(GL_ARRAY_BUFFER, vbo);
        FloatBuffer buffer = MemoryUtil.memAllocFloat(data.length); buffer.put(data).flip();
        glBufferData(GL_ARRAY_BUFFER, buffer, GL_STATIC_DRAW); MemoryUtil.memFree(buffer);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 6 * Float.BYTES, 0L); glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 6 * Float.BYTES, 3L * Float.BYTES); glEnableVertexAttribArray(1);
        glVertexAttribPointer(2, 1, GL_FLOAT, false, 6 * Float.BYTES, 5L * Float.BYTES); glEnableVertexAttribArray(2);
        glBindVertexArray(0);
    }
    public void render() { if (vertexCount == 0) return; glBindVertexArray(vao); glDrawArrays(GL_TRIANGLES, 0, vertexCount); }
    public void delete() { glDeleteBuffers(vbo); glDeleteVertexArrays(vao); }
}
