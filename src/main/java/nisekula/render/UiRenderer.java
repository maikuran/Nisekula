package nisekula.render;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;
import java.nio.FloatBuffer;
import org.lwjgl.system.MemoryUtil;

public final class UiRenderer {
    private final int vao,vbo,program;
    private int width,height;
    public UiRenderer(String vertex,String fragment)throws java.io.IOException{
        String vs=java.nio.file.Files.readString(java.nio.file.Path.of(vertex)),fs=java.nio.file.Files.readString(java.nio.file.Path.of(fragment));
        int a=compile(GL_VERTEX_SHADER,vs),b=compile(GL_FRAGMENT_SHADER,fs);program=glCreateProgram();glAttachShader(program,a);glAttachShader(program,b);glLinkProgram(program);
        if(glGetProgrami(program,GL_LINK_STATUS)==GL_FALSE)throw new IllegalStateException(glGetProgramInfoLog(program));glDeleteShader(a);glDeleteShader(b);
        vao=glGenVertexArrays();vbo=glGenBuffers();glBindVertexArray(vao);glBindBuffer(GL_ARRAY_BUFFER,vbo);
        glBufferData(GL_ARRAY_BUFFER,6*8*Float.BYTES,GL_DYNAMIC_DRAW);
        glVertexAttribPointer(0,2,GL_FLOAT,false,8*Float.BYTES,0L);glEnableVertexAttribArray(0);
        glVertexAttribPointer(1,4,GL_FLOAT,false,8*Float.BYTES,2L*Float.BYTES);glEnableVertexAttribArray(1);glVertexAttribPointer(2,2,GL_FLOAT,false,8*Float.BYTES,6L*Float.BYTES);glEnableVertexAttribArray(2);glBindVertexArray(0);
    }
    private int compile(int type,String src){int s=glCreateShader(type);glShaderSource(s,src);glCompileShader(s);if(glGetShaderi(s,GL_COMPILE_STATUS)==GL_FALSE)throw new IllegalStateException(glGetShaderInfoLog(s));return s;}
    public void begin(int w,int h){width=w;height=h;glDisable(GL_DEPTH_TEST);glEnable(GL_BLEND);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);glUseProgram(program);glUniform1i(glGetUniformLocation(program,"uTexture"),0);glUniform1i(glGetUniformLocation(program,"uUseTexture"),0);glBindVertexArray(vao);}
    public void rect(float x,float y,float w,float h,float r,float g,float b,float a){
        glUniform1i(glGetUniformLocation(program,"uUseTexture"),0);
        float l=x/width*2-1,rr=(x+w)/width*2-1,t=1-y/height*2,bt=1-(y+h)/height*2;
        float[] v={l,bt,r,g,b,a,0,0, rr,bt,r,g,b,a,0,0, rr,t,r,g,b,a,0,0, l,bt,r,g,b,a,0,0, rr,t,r,g,b,a,0,0, l,t,r,g,b,a,0,0};
        FloatBuffer fb=MemoryUtil.memAllocFloat(v.length);fb.put(v).flip();glBindBuffer(GL_ARRAY_BUFFER,vbo);glBufferSubData(GL_ARRAY_BUFFER,0,fb);MemoryUtil.memFree(fb);glDrawArrays(GL_TRIANGLES,0,6);
    }
    public void image(float x,float y,float w,float h,int texture,float u0,float v0,float u1,float v1){
        glUniform1i(glGetUniformLocation(program,"uUseTexture"),1);glActiveTexture(GL_TEXTURE0);glBindTexture(GL_TEXTURE_2D,texture);
        float l=x/width*2-1,rr=(x+w)/width*2-1,t=1-y/height*2,bt=1-(y+h)/height*2;
        float[] v={l,bt,1,1,1,1,u0,v0, rr,bt,1,1,1,1,u1,v0, rr,t,1,1,1,1,u1,v1, l,bt,1,1,1,1,u0,v0, rr,t,1,1,1,1,u1,v1, l,t,1,1,1,1,u0,v1};
        FloatBuffer fb=MemoryUtil.memAllocFloat(v.length);fb.put(v).flip();glBindBuffer(GL_ARRAY_BUFFER,vbo);glBufferSubData(GL_ARRAY_BUFFER,0,fb);MemoryUtil.memFree(fb);glDrawArrays(GL_TRIANGLES,0,6);
    }
    public void text(String value,float x,float y,float scale,float r,float g,float b,float a){
        String upper=value.toUpperCase();glUniform1i(glGetUniformLocation(program,"uUseTexture"),0);float[] data=new float[Math.max(48,upper.length()*35*48)];int n=0;float cursor=x;
        for(char ch:upper.toCharArray()){if(ch==' '){cursor+=6*scale;continue;}String[] rows=glyph(ch);for(int yy=0;yy<7;yy++)for(int xx=0;xx<5;xx++)if(rows[yy].charAt(xx)=='1'){
            float l=(cursor+xx*scale)/width*2-1,rr=(cursor+(xx+1)*scale)/width*2-1,t=1-(y+yy*scale)/height*2,bt=1-(y+(yy+1)*scale)/height*2;
            float[] q={l,bt,r,g,b,a,0,0, rr,bt,r,g,b,a,0,0, rr,t,r,g,b,a,0,0, l,bt,r,g,b,a,0,0, rr,t,r,g,b,a,0,0, l,t,r,g,b,a,0,0};System.arraycopy(q,0,data,n,q.length);n+=q.length;
        }cursor+=6*scale;}
        if(n==0)return;FloatBuffer fb=MemoryUtil.memAllocFloat(n);fb.put(data,0,n).flip();glBindBuffer(GL_ARRAY_BUFFER,vbo);glBufferData(GL_ARRAY_BUFFER,fb,GL_STREAM_DRAW);MemoryUtil.memFree(fb);glDrawArrays(GL_TRIANGLES,0,n/8);
    }
    public void centered(String value,float centerX,float y,float scale,float r,float g,float b,float a){text(value,centerX-value.length()*3*scale,y,scale,r,g,b,a);}
    private String[] glyph(char c){String s=switch(c){case 'A'->"11101,10001,10001,11111,10001,10001,10001";case 'B'->"11110,10001,10001,11110,10001,10001,11110";case 'C'->"11111,10000,10000,10000,10000,10000,11111";case 'D'->"11110,10001,10001,10001,10001,10001,11110";case 'E'->"11111,10000,10000,11110,10000,10000,11111";case 'F'->"11111,10000,10000,11110,10000,10000,10000";case 'G'->"11111,10000,10000,10111,10001,10001,11111";case 'H'->"10001,10001,10001,11111,10001,10001,10001";case 'I'->"11111,00100,00100,00100,00100,00100,11111";case 'J'->"00011,00010,00010,00010,10010,10010,11100";case 'K'->"10001,10010,10100,11000,10100,10010,10001";case 'L'->"10000,10000,10000,10000,10000,10000,11111";case 'M'->"10001,11011,10101,10101,10001,10001,10001";case 'N'->"10001,11001,10101,10011,10001,10001,10001";case 'O'->"01110,10001,10001,10001,10001,10001,01110";case 'P'->"11110,10001,10001,11110,10000,10000,10000";case 'Q'->"01110,10001,10001,10001,10101,10010,01101";case 'R'->"11110,10001,10001,11110,10100,10010,10001";case 'S'->"01111,10000,10000,01110,00001,00001,11110";case 'T'->"11111,00100,00100,00100,00100,00100,00100";case 'U'->"10001,10001,10001,10001,10001,10001,01110";case 'V'->"10001,10001,10001,10001,10001,01010,00100";case 'W'->"10001,10001,10001,10101,10101,10101,01010";case 'X'->"10001,10001,01010,00100,01010,10001,10001";case 'Y'->"10001,10001,01010,00100,00100,00100,00100";case 'Z'->"11111,00001,00010,00100,01000,10000,11111";case '0'->"01110,10001,10011,10101,11001,10001,01110";case '1'->"00100,01100,00100,00100,00100,00100,01110";case '2'->"01110,10001,00001,00010,00100,01000,11111";case '3'->"11110,00001,00001,01110,00001,00001,11110";case '4'->"10001,10001,10001,11111,00001,00001,00001";case '5'->"11111,10000,10000,11110,00001,00001,11110";case '6'->"01111,10000,10000,11110,10001,10001,01110";case '7'->"11111,00001,00010,00100,01000,01000,01000";case '8'->"01110,10001,10001,01110,10001,10001,01110";case '9'->"01110,10001,10001,01111,00001,00001,11110";case '.'->"00000,00000,00000,00000,00000,00110,00110";case ':'->"00000,00110,00110,00000,00110,00110,00000";case '-'->"00000,00000,00000,11111,00000,00000,00000";default->"00000,00000,00000,00000,00000,00000,00000";};return s.split(",");}
    public void end(){glBindVertexArray(0);glEnable(GL_DEPTH_TEST);glDisable(GL_BLEND);}
    public void delete(){glDeleteBuffers(vbo);glDeleteVertexArrays(vao);glDeleteProgram(program);}
}
