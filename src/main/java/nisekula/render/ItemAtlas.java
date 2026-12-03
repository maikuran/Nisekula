package nisekula.render;

import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import nisekula.engine.AssetIO;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Map;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE;
import static org.lwjgl.opengl.GL13.*;

/** Nearest-neighbour atlas for the original 16x16 inventory icons. */
public final class ItemAtlas {
    private static final int COLUMNS=10,ROWS=12;
    private final int texture;
    private final Map<String,Integer> tiles=new HashMap<>();
    public ItemAtlas(String imagePath,String indexPath)throws Exception{
        for(String line:AssetIO.readText(indexPath).split("\\R")){String[] p=line.trim().split("\\s+");if(p.length==2)tiles.put(p[0],Integer.parseInt(p[1]));}
        texture=glGenTextures();glBindTexture(GL_TEXTURE_2D,texture);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_S,GL_CLAMP_TO_EDGE);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_T,GL_CLAMP_TO_EDGE);STBImage.stbi_set_flip_vertically_on_load(true);
        byte[] encoded=AssetIO.readBytes(imagePath);ByteBuffer source=MemoryUtil.memAlloc(encoded.length);source.put(encoded).flip();
        try(MemoryStack stack=MemoryStack.stackPush()){IntBuffer w=stack.mallocInt(1),h=stack.mallocInt(1),c=stack.mallocInt(1);ByteBuffer pixels=STBImage.stbi_load_from_memory(source,w,h,c,4);if(pixels==null)throw new IllegalStateException("Cannot load item atlas "+imagePath+": "+STBImage.stbi_failure_reason());try{if(w.get(0)!=160||h.get(0)!=192)throw new IllegalStateException("Item atlas must be 160x192, got "+w.get(0)+"x"+h.get(0));glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA8,160,192,0,GL_RGBA,GL_UNSIGNED_BYTE,pixels);}finally{STBImage.stbi_image_free(pixels);}}finally{MemoryUtil.memFree(source);}
    }
    public void draw(UiRenderer ui,String item,float x,float y,float size){Integer tile=tiles.get(item);if(tile==null)return;int col=tile%COLUMNS,row=tile/COLUMNS;float u0=col/(float)COLUMNS+0.5f/160f,u1=(col+1)/(float)COLUMNS-0.5f/160f;float v0=1f-(row+1)/(float)ROWS+0.5f/192f,v1=1f-row/(float)ROWS-0.5f/192f;ui.image(x,y,size,size,texture,u0,v0,u1,v1);}
    public void delete(){glDeleteTextures(texture);}
}
