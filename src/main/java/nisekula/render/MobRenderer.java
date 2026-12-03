package nisekula.render;

import nisekula.gameplay.Mob;
import java.nio.FloatBuffer;
import java.util.List;
import org.lwjgl.system.MemoryUtil;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

/** Lightweight animated voxel creature renderer sharing the block atlas and world shader. */
public final class MobRenderer {
    private final int vao,vbo;
    public MobRenderer(){vao=glGenVertexArrays();vbo=glGenBuffers();glBindVertexArray(vao);glBindBuffer(GL_ARRAY_BUFFER,vbo);glBufferData(GL_ARRAY_BUFFER,6*1024*Float.BYTES,GL_DYNAMIC_DRAW);glVertexAttribPointer(0,3,GL_FLOAT,false,6*Float.BYTES,0L);glEnableVertexAttribArray(0);glVertexAttribPointer(1,2,GL_FLOAT,false,6*Float.BYTES,3L*Float.BYTES);glEnableVertexAttribArray(1);glVertexAttribPointer(2,1,GL_FLOAT,false,6*Float.BYTES,5L*Float.BYTES);glEnableVertexAttribArray(2);glBindVertexArray(0);}
    public void render(List<Mob> mobs){FloatBuilder out=new FloatBuilder(Math.max(4096,mobs.size()*900));for(Mob m:mobs)if(m.state!=Mob.State.DEAD)model(out,m);float[] data=out.array();if(data.length==0)return;FloatBuffer b=MemoryUtil.memAllocFloat(data.length);b.put(data).flip();glBindBuffer(GL_ARRAY_BUFFER,vbo);glBufferData(GL_ARRAY_BUFFER,b,GL_DYNAMIC_DRAW);MemoryUtil.memFree(b);glBindVertexArray(vao);glDrawArrays(GL_TRIANGLES,0,data.length/6);glBindVertexArray(0);}
    private void model(FloatBuilder o,Mob m){double x=m.x,y=m.y,z=m.z;float walk=(float)Math.sin(m.ageTicks*.22)*.13f;int tile=switch(m.kind){case COW,MOOSHROOM->9;case PIG->5;case SHEEP->18;case CHICKEN->16;case VILLAGER->9;case ZOMBIE->25;case SKELETON->4;case CREEPER->23;case SPIDER->3;case ENDERMAN->24;case BLAZE->27;case GHAST->17;case MAGMA_CUBE->25;case SNOW_GOLEM->37;case ENDER_DRAGON->24;case SILVERFISH->15;case SQUID->21;};
        switch(m.kind){
            case COW,MOOSHROOM->{cube(o,x,y+.48,z,.82,.82,.48,tile);cube(o,x,y+1.12,z-.28,.42,.48,.42,9);legs(o,x,y,z,.13,.48,walk,9);}
            case PIG->{cube(o,x,y+.42,z,.78,.55,.48,5);cube(o,x,y+.78,z-.34,.42,.38,.34,5);legs(o,x,y,z,.12,.34,walk,5);}
            case SHEEP->{cube(o,x,y+.55,z,.78,.82,.52,18);cube(o,x,y+1.12,z-.28,.42,.42,.4,9);legs(o,x,y,z,.12,.4,walk,9);}
            case CHICKEN->{cube(o,x,y+.45,z,.42,.5,.38,16);cube(o,x,y+.83,z-.2,.28,.3,.28,16);cube(o,x,y+.82,z-.38,.12,.08,.1,5);}
            case VILLAGER->{cube(o,x,y+.78,z,.55,.9,.42,9);cube(o,x,y+1.48,z-.03,.48,.55,.42,9);cube(o,x,y+1.5,z-.27,.22,.12,.08,5);}
            case ZOMBIE,SKELETON->{cube(o,x,y+.78,z,.48,.9,.3,tile);cube(o,x,y+1.48,z-.02,.42,.42,.38,tile);cube(o,x-.34,y+.82,z,.16,.78,.16,tile);cube(o,x+.34,y+.82,z,.16,.78,.16,tile);legs(o,x,y,z,.14,.42,walk,tile);}
            case CREEPER->{cube(o,x,y+.58,z,.48,1.12,.48,23);cube(o,x,y+1.3,z-.02,.52,.5,.5,23);legs(o,x,y,z,.16,.38,walk,23);}
            case SPIDER->{cube(o,x,y+.28,z,.62,.34,.88,3);cube(o,x,y+.36,z-.55,.42,.3,.4,3);for(int i=0;i<4;i++){double sx=i<2?-1:1,sz=(i%2==0?-.48:.48);cube(o,x+sx*.52,y+.2,z+sz,.72,.12,.12,3);}}
            case ENDERMAN->{cube(o,x,y+1.25,z,.42,1.7,.32,24);cube(o,x,y+2.18,z-.02,.42,.42,.38,24);cube(o,x-.34,y+1.25,z,.12,1.5,.12,24);cube(o,x+.34,y+1.25,z,.12,1.5,.12,24);}
            case BLAZE->{cube(o,x,y+1,z,.48,.65,.48,27);for(int i=0;i<8;i++){double a=i*Math.PI/4;cube(o,x+Math.cos(a)*.55,y+1+Math.sin(m.ageTicks*.08+i)*.18,z+Math.sin(a)*.55,.14,.14,.14,13);}}
            case GHAST->{cube(o,x,y+1,z,1.35,1.35,1.35,17);for(int i=0;i<9;i++)cube(o,x+(i%3-.9)*.65,y-.05-(i%3)*.12,z+(i/3-1)*.55,.1,.65,.1,17);}
            case MAGMA_CUBE->{cube(o,x,y+.35,z,.75,.7,.75,25);cube(o,x,y+.38,z,.5,.18,.5,23);}
            case SNOW_GOLEM->{cube(o,x,y+.55,z,.52,.55,.52,37);cube(o,x,y+1.12,z,.38,.5,.38,37);cube(o,x-.4,y+.7,z,.6,.1,.1,7);cube(o,x+.4,y+.7,z,.6,.1,.1,7);}
            case ENDER_DRAGON->{cube(o,x,y+1.7,z,2.2,1.1,3.2,24);cube(o,x,y+2.1,z-2.1,.65,.65,1.5,24);cube(o,x,y+1.65,z-3.1,.2,.2,1.2,24);cube(o,x-2.2,y+2,z,.2,.12,2.5,24);cube(o,x+2.2,y+2,z,.2,.12,2.5,24);}
            case SILVERFISH->{cube(o,x,y+.2,z,.55,.24,.32,15);for(int i=0;i<3;i++)cube(o,x,y+.2,z+.25+i*.18,.42-i*.08,.16,.16,15);}
            case SQUID->{cube(o,x,y+.55,z,.55,.55,.55,21);for(int i=0;i<8;i++){double a=i*Math.PI/4;cube(o,x+Math.cos(a)*.38,y+.12,z+Math.sin(a)*.38,.12,.55,.12,21);}}
        }
    }
    private void legs(FloatBuilder o,double x,double y,double z,double width,double height,float swing,int tile){for(int i=0;i<4;i++){double sx=(i<2?-.22:.22),sz=(i%2==0?-.18:.18),offset=(i%2==0?swing:-swing);cube(o,x+sx,y+height*.5+offset,z+sz,width,height,width,tile);}}
    private void cube(FloatBuilder o,double x,double y,double z,double w,double h,double d,int tile){double x0=x-w/2,x1=x+w/2,y0=y-h/2,y1=y+h/2,z0=z-d/2,z1=z+d/2;quad(o,x0,y0,z1,x1,y0,z1,x1,y1,z1,x0,y1,z1,tile,.78f);quad(o,x1,y0,z0,x0,y0,z0,x0,y1,z0,x1,y1,z0,tile,.78f);quad(o,x1,y0,z1,x1,y0,z0,x1,y1,z0,x1,y1,z1,tile,.82f);quad(o,x0,y0,z0,x0,y0,z1,x0,y1,z1,x0,y1,z0,tile,.72f);quad(o,x0,y1,z1,x1,y1,z1,x1,y1,z0,x0,y1,z0,tile,1f);quad(o,x0,y0,z0,x1,y0,z0,x1,y0,z1,x0,y0,z1,tile,.52f);}
    private void quad(FloatBuilder o,double...p){int tile=(int)p[12];float shade=(float)p[13];int col=tile%8,row=tile/8;float u0=col/8f+.5f/128f,u1=(col+1)/8f-.5f/128f,v0=1f-(row+1)/6f+.5f/96f,v1=1f-row/6f-.5f/96f;double[][] uv={{u0,v0},{u1,v0},{u1,v1},{u0,v1}};int[] order={0,1,2,0,2,3};for(int k:order){int i=k*3;o.add((float)p[i]);o.add((float)p[i+1]);o.add((float)p[i+2]);o.add((float)uv[k][0]);o.add((float)uv[k][1]);o.add(shade);}}
    public void delete(){glDeleteBuffers(vbo);glDeleteVertexArrays(vao);}
    private static final class FloatBuilder{float[] a;int n;FloatBuilder(int cap){a=new float[cap];}void add(float v){if(n==a.length)a=java.util.Arrays.copyOf(a,a.length*2);a[n++]=v;}float[] array(){return java.util.Arrays.copyOf(a,n);}}
}
