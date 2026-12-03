package nisekula.render;

import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import nisekula.engine.AssetIO;
import java.nio.ByteBuffer;

import java.nio.IntBuffer;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.*;
import static org.lwjgl.opengl.GL30.*;

public final class TextureAtlas {
    private final int texture;
    public TextureAtlas(String path) throws java.io.IOException {
        texture = glGenTextures(); glBindTexture(GL_TEXTURE_2D, texture);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        STBImage.stbi_set_flip_vertically_on_load(true);
        byte[] encoded = AssetIO.readBytes(path);
        ByteBuffer source = MemoryUtil.memAlloc(encoded.length);
        source.put(encoded).flip();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), c = stack.mallocInt(1);
            ByteBuffer image = STBImage.stbi_load_from_memory(source, w, h, c, 4);
            if (image == null) throw new IllegalStateException("Cannot load texture atlas " + path + ": " + STBImage.stbi_failure_reason());
            try { glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, w.get(0), h.get(0), 0, GL_RGBA, GL_UNSIGNED_BYTE, image); }
            finally { STBImage.stbi_image_free(image); }
        } finally { MemoryUtil.memFree(source); }
    }
    public void bind() { glBindTexture(GL_TEXTURE_2D, texture); }
    public void delete() { glDeleteTextures(texture); }
}
