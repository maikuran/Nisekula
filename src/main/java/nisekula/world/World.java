package nisekula.world;

import nisekula.render.ChunkMesh;
import java.util.*;


public final class World {
    public static final int CHUNK_SIZE=16, HEIGHT=64, CHUNKS=8, SIZE=CHUNK_SIZE*CHUNKS;
    public static final byte AIR=0, GRASS=1, DIRT=2, STONE=3, BEDROCK=4, SAND=5, GRAVEL=6, LOG=7, LEAVES=8,
            PLANKS=9, COAL_ORE=10, IRON_ORE=11, GOLD_ORE=12, DIAMOND_ORE=13, COBBLE=14, BRICKS=15, GLASS=16, SNOW=17, WATER=18, SANDSTONE=19, LAPIS_ORE=20, LAPIS_BLOCK=21, REDSTONE_ORE=22, OBSIDIAN=23, NETHERRACK=24, SOUL_SAND=25, GLOWSTONE=26, ICE=27, CLAY=28, MOSSY_COBBLE=29, STONE_BRICKS=30, PUMPKIN=31, MELON=32, CACTUS=33, BOOKSHELF=34, TNT=35, SNOW_BLOCK=36, FARMLAND=37, CRAFTING_TABLE=38;
    private final byte[][] chunks = new byte[CHUNKS*CHUNKS][];
    private final ChunkMesh[] meshes = new ChunkMesh[CHUNKS*CHUNKS];
    // Chunks beyond the original spawn region are generated on demand and retained by world-coordinate key.
    private final Map<Long,byte[]> streamedChunks=new HashMap<>();
    private final Map<Long,ChunkMesh> streamedMeshes=new HashMap<>();
    private int streamCenterX=Integer.MIN_VALUE,streamCenterZ=Integer.MIN_VALUE;
    private long seed;

    public World(long seed) { this.seed=seed; generate(); }
    public long seed(){return seed;}
    public void setSeed(long seed){this.seed=seed;}
    private int ci(int cx,int cz){return cz*CHUNKS+cx;}
    private int index(int x,int y,int z){return (y*16+z)*16+x;}
    public byte getBlock(int x,int y,int z){
        if(y<0) return BEDROCK; if(y>=HEIGHT) return AIR;
        int cx=Math.floorDiv(x,16),cz=Math.floorDiv(z,16);byte[] a;
        if(cx>=0&&cz>=0&&cx<CHUNKS&&cz<CHUNKS)a=chunks[ci(cx,cz)];else a=ensureStreamedChunk(cx,cz);
        return a[index(Math.floorMod(x,16),y,Math.floorMod(z,16))];
    }
    public void setBlock(int x,int y,int z,byte id){
        if(y<1||y>=HEIGHT)return;int cx=Math.floorDiv(x,16),cz=Math.floorDiv(z,16);byte[] data;
        if(cx>=0&&cz>=0&&cx<CHUNKS&&cz<CHUNKS)data=chunks[ci(cx,cz)];else data=ensureStreamedChunk(cx,cz);
        data[index(Math.floorMod(x,16),y,Math.floorMod(z,16))]=id;
        if(cx>=0&&cz>=0&&cx<CHUNKS&&cz<CHUNKS)rebuildAround(x,y,z);else{rebuildStreamed(cx,cz);if(Math.floorMod(x,16)==0)rebuildStreamedIfLoaded(cx-1,cz);if(Math.floorMod(x,16)==15)rebuildStreamedIfLoaded(cx+1,cz);if(Math.floorMod(z,16)==0)rebuildStreamedIfLoaded(cx,cz-1);if(Math.floorMod(z,16)==15)rebuildStreamedIfLoaded(cx,cz+1);}
    }
    public byte[] chunkData(int cx,int cz){return chunks[ci(cx,cz)];}
    public void setChunkData(int cx,int cz,byte[] data){if(data.length==16*HEIGHT*16)chunks[ci(cx,cz)]=data;}
    public Map<Long,byte[]> streamedChunkSnapshot(){Map<Long,byte[]> copy=new HashMap<>();for(var e:streamedChunks.entrySet())copy.put(e.getKey(),e.getValue().clone());return copy;}
    public void setStreamedChunkData(int cx,int cz,byte[] data){if(data.length!=16*HEIGHT*16)return;long key=chunkKey(cx,cz);streamedChunks.put(key,data.clone());streamedMeshes.remove(key);}

    private int heightAt(int x,int z){
        double broad=Math.sin((x+seed%97)*0.025)*5.2+Math.cos((z-seed%71)*0.029)*4.4;
        double detail=Math.sin((x+z)*0.105)*1.35+Math.cos((x-z)*0.083)*1.15;
        double ridge=Math.pow(Math.max(0,Math.sin(x*0.014+z*0.019)),1.7)*8.0;
        double hills=Math.sin(x*.009+Math.cos(z*.012))*3.0;
        return Math.max(13,Math.min(49,(int)(27+broad+detail+ridge+hills)));
    }
    private long chunkKey(int cx,int cz){return ((long)cx<<32)^(cz&0xffffffffL);}
    private byte[] ensureStreamedChunk(int cx,int cz){long key=chunkKey(cx,cz);byte[] found=streamedChunks.get(key);if(found!=null)return found;
        byte[] data=new byte[16*HEIGHT*16];streamedChunks.put(key,data);
        for(int z=0;z<16;z++)for(int x=0;x<16;x++){int wx=cx*16+x,wz=cz*16+z,h=heightAt(wx,wz);boolean desert=desertAt(wx,wz),cold=coldAt(wx,wz);
            for(int y=0;y<=h;y++){byte b;if(y==0)b=BEDROCK;else if(y==h)b=(desert||h<=25?SAND:(cold||h>39?SNOW:GRASS));else if(y>=h-3)b=(desert||h<=25?(y<h-1?SANDSTONE:SAND):DIRT);else b=STONE;
                if(b==STONE&&y>4){if(caveAt(wx,y,wz))b=AIR;else{int v=hash(wx,y,wz);if(y<14&&v%997==0)b=DIAMOND_ORE;else if(y<18&&v%211==0)b=REDSTONE_ORE;else if(y<24&&v%173==0)b=LAPIS_ORE;else if(v%181==0)b=GOLD_ORE;else if(v%67==0)b=IRON_ORE;else if(v%23==0)b=COAL_ORE;}}
                data[index(x,y,z)]=b;}
            for(int y=h+1;y<=24&&y<HEIGHT;y++)data[index(x,y,z)]=WATER;
            int tree=hash(wx,0,wz);if(x>=2&&x<=13&&z>=2&&z<=13&&!desert&&!cold&&h>25&&h<37&&tree%211==0){int trunk=4+Math.floorMod(hash(wx,2,wz),3);for(int ty=1;ty<=trunk&&h+ty<HEIGHT;ty++)data[index(x,h+ty,z)]=LOG;for(int ly=trunk-2;ly<=trunk+1;ly++)for(int dz=-2;dz<=2;dz++)for(int dx=-2;dx<=2;dx++)if(Math.abs(dx)+Math.abs(dz)+(ly==trunk+1?1:0)<=4&&h+ly<HEIGHT){int tx=x+dx,tz=z+dz;if(tx>=0&&tx<16&&tz>=0&&tz<16&&data[index(tx,h+ly,tz)]==AIR)data[index(tx,h+ly,tz)]=LEAVES;}}
        }
        return data;
    }
    private void rebuildStreamed(int cx,int cz){long key=chunkKey(cx,cz);ChunkMesh old=streamedMeshes.remove(key);if(old!=null)old.delete();FloatBuilder out=new FloatBuilder(120000);
        for(int y=0;y<HEIGHT;y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){byte b=getBlock(cx*16+x,y,cz*16+z);if(b==AIR)continue;int wx=cx*16+x,wz=cz*16+z;
            for(int side=0;side<6;side++){int nx=wx+(side==0?1:side==1?-1:0),ny=y+(side==2?1:side==3?-1:0),nz=wz+(side==4?1:side==5?-1:0);byte n=getBlock(nx,ny,nz);if((transparent(b)&&!transparent(n))||(!transparent(b)&&(n==AIR||n==WATER)))face(out,wx,y,wz,side,tex(b,side),side==2?1f:side==3?.52f:side==0?.82f:side==1?.72f:.78f);}}
        streamedMeshes.put(key,new ChunkMesh(out.toArray()));
    }
    /** Loads a moving square of chunks around the player; old distant GPU meshes are released. */
    public void streamAround(float worldX,float worldZ){int cx=Math.floorDiv((int)Math.floor(worldX),16),cz=Math.floorDiv((int)Math.floor(worldZ),16);if(cx==streamCenterX&&cz==streamCenterZ)return;streamCenterX=cx;streamCenterZ=cz;
        for(int z=cz-4;z<=cz+4;z++)for(int x=cx-4;x<=cx+4;x++){if(x>=0&&z>=0&&x<CHUNKS&&z<CHUNKS)continue;long key=chunkKey(x,z);ensureStreamedChunk(x,z);if(!streamedMeshes.containsKey(key))rebuildStreamed(x,z);}
        Iterator<Map.Entry<Long,ChunkMesh>> it=streamedMeshes.entrySet().iterator();while(it.hasNext()){var e=it.next();int x=(int)(e.getKey()>>32),z=(int)(long)e.getKey();if(Math.abs(x-cx)>5||Math.abs(z-cz)>5){e.getValue().delete();it.remove();}}
    }
    private boolean desertAt(int x,int z){return Math.sin((x+seed%211)*0.013)+Math.cos((z-seed%173)*0.017)>1.05;}
    private boolean coldAt(int x,int z){return Math.sin((x-seed%151)*.017)-Math.cos((z+seed%83)*.014)>.95;}
    private boolean caveAt(int x,int y,int z){
        if(y<5||y>24)return false;
        double a=Math.sin(x*.105+Math.sin(z*.071)*1.7+y*.13);
        double b=Math.cos(z*.097-Math.cos(x*.063)*1.5-y*.105);
        double c=Math.sin((x+z)*.047+y*.19);
        return Math.abs(a)+Math.abs(b)+Math.abs(c)<.48;
    }
    private void generate(){
        for(int cz=0;cz<CHUNKS;cz++) for(int cx=0;cx<CHUNKS;cx++){
            byte[] data=new byte[16*HEIGHT*16]; chunks[ci(cx,cz)]=data;
            for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                int wx=cx*16+x,wz=cz*16+z,h=heightAt(wx,wz); boolean desert=desertAt(wx,wz),cold=coldAt(wx,wz);
                for(int y=0;y<=h;y++){
                    byte b;
                    if(y==0)b=BEDROCK;
                    else if(y==h)b=(desert||h<=25?SAND:(cold||h>39?SNOW:GRASS));
                    else if(y>=h-3)b=(desert||h<=25?(y<h-1?SANDSTONE:SAND):DIRT);
                    else b=STONE;
                    if(b==STONE && y>4){if(caveAt(wx,y,wz)){b=AIR;}else{int v=hash(wx,y,wz); if(y<14&&v%997==0)b=DIAMOND_ORE; else if(y<18&&v%211==0)b=REDSTONE_ORE; else if(y<24&&v%173==0)b=LAPIS_ORE; else if(v%181==0)b=GOLD_ORE; else if(v%67==0)b=IRON_ORE; else if(v%23==0)b=COAL_ORE;}}
                    data[index(x,y,z)]=b;
                }
                for(int y=h+1;y<=24;y++)if(y<HEIGHT)data[index(x,y,z)]=WATER;
            }
        }
        // Place trees in a second global pass: canopies may cross chunk borders safely.
        for(int wz=3;wz<SIZE-3;wz++)for(int wx=3;wx<SIZE-3;wx++){
            int h=heightAt(wx,wz);if(desertAt(wx,wz)||coldAt(wx,wz)||h<=25||h>=37||hash(wx,0,wz)%211!=0)continue;
            int trunk=4+Math.floorMod(hash(wx,2,wz),3);
            for(int ty=1;ty<=trunk;ty++)putGenerated(wx,h+ty,wz,LOG);
            for(int ly=trunk-2;ly<=trunk+1;ly++)for(int dz=-2;dz<=2;dz++)for(int dx=-2;dx<=2;dx++){
                if(Math.abs(dx)+Math.abs(dz)+(ly==trunk+1?1:0)<=4)putGenerated(wx+dx,h+ly,wz+dz,LEAVES);
            }
        }
        for(int z=2;z<SIZE-2;z++)for(int x=2;x<SIZE-2;x++){int h=heightAt(x,z),v=hash(x,3,z);if(coldAt(x,z)&&h<24)setGenerated(x,24,z,ICE);if(desertAt(x,z)&&h>25&&v%97==0){int tall=2+v%3;for(int y=1;y<=tall;y++)putGenerated(x,h+y,z,CACTUS);}if(!desertAt(x,z)&&!coldAt(x,z)&&v%401==0)putGenerated(x,h+1,z,(v%2==0?PUMPKIN:MELON));}
        generateStructures();
        // Rebuild only after all neighboring chunk data exists, so border faces are correct.
        for(int cz=0;cz<CHUNKS;cz++)for(int cx=0;cx<CHUNKS;cx++)rebuildChunk(cx,cz);
    }
    private void generateStructures(){
        java.util.Random random=new java.util.Random(seed^0x51A7C7L);
        for(int village=0;village<2;village++){
            int cx=22+random.nextInt(84),cz=22+random.nextInt(84);
            for(int h=0;h<3;h++){
                int ox=cx+(h-1)*9,oz=cz+(h%2==0?0:9),ground=heightAt(ox,oz);
                for(int z=0;z<7;z++)for(int x=0;x<7;x++){
                    int wx=ox+x-3,wz=oz+z-3,floor=heightAt(wx,wz);
                    putGenerated(wx,floor+1,wz,PLANKS);
                    if(x==0||x==6||z==0||z==6)for(int y=2;y<=4;y++)putGenerated(wx,ground+y,wz,((x==0||x==6)&&(z==0||z==6))?LOG:PLANKS);
                }
                for(int y=2;y<=3;y++){putGenerated(ox,ground+y,oz-3,LOG);putGenerated(ox,ground+y,oz+3,LOG);putGenerated(ox-3,ground+y,oz,LOG);putGenerated(ox+3,ground+y,oz,LOG);}
                for(int z=-4;z<=4;z++)for(int x=-4;x<=4;x++)if(Math.abs(x)+Math.abs(z)<=6)putGenerated(ox+x,ground+5-Math.max(Math.abs(x),Math.abs(z))/2,oz+z,PLANKS);
                putGenerated(ox,ground+1,oz,BOOKSHELF);
            }
            for(int p=-9;p<=9;p++)for(int w=-1;w<=1;w++){int x=cx+p,z=cz+w;putGenerated(x,heightAt(x,z)+1,z,GRAVEL);}
            putGenerated(cx,heightAt(cx,cz)+1,cz,COBBLE);
        }
        int mx=12+random.nextInt(90),mz=12+random.nextInt(90),my=17;
        for(int i=0;i<34;i++){int x=mx+i,z=mz+(int)(Math.sin(i*.22)*3);for(int y=my;y<my+3;y++)setGenerated(x,y,z,AIR);if(i%5==0){putGenerated(x,my,z-1,LOG);putGenerated(x,my+1,z-1,LOG);putGenerated(x,my,z+1,LOG);putGenerated(x,my+1,z+1,LOG);putGenerated(x,my+3,z,LOG);}}
    }
    public enum Biome { PLAINS, DESERT, SNOWY_PLAINS, FOREST }
    public Biome biomeAt(int x,int z){if(desertAt(x,z))return Biome.DESERT;if(coldAt(x,z))return Biome.SNOWY_PLAINS;if(hash(x,0,z)%5==0)return Biome.FOREST;return Biome.PLAINS;}
    private void setGenerated(int x,int y,int z,byte block){if(x<0||z<0||x>=SIZE||z>=SIZE||y<1||y>=HEIGHT)return;chunks[ci(x>>4,z>>4)][index(x&15,y,z&15)]=block;}
    private void putGenerated(int x,int y,int z,byte block){if(x<0||z<0||x>=SIZE||z>=SIZE||y<1||y>=HEIGHT)return;byte[] data=chunks[ci(x>>4,z>>4)];int i=index(x&15,y,z&15);if(data[i]==AIR)data[i]=block;}
    private int hash(int x,int y,int z){long n=seed ^ (x*341873128712L) ^ (y*132897987541L) ^ (z*42317861L);n=(n^(n>>>33))*0xff51afd7ed558ccdL;n=(n^(n>>>33))*0xc4ceb9fe1a85ec53L;n^=n>>>33;return (int)n&0x7fffffff;}

    private void rebuildAround(int x,int y,int z){int cx=x>>4,cz=z>>4;rebuildChunk(cx,cz);if((x&15)==0&&cx>0)rebuildChunk(cx-1,cz);if((x&15)==15&&cx<CHUNKS-1)rebuildChunk(cx+1,cz);if((z&15)==0&&cz>0)rebuildChunk(cx,cz-1);if((z&15)==15&&cz<CHUNKS-1)rebuildChunk(cx,cz+1);
        if((x&15)==0)rebuildStreamedIfLoaded(cx-1,cz);if((x&15)==15)rebuildStreamedIfLoaded(cx+1,cz);if((z&15)==0)rebuildStreamedIfLoaded(cx,cz-1);if((z&15)==15)rebuildStreamedIfLoaded(cx,cz+1);}
    private void rebuildStreamedIfLoaded(int cx,int cz){if(streamedChunks.containsKey(chunkKey(cx,cz)))rebuildStreamed(cx,cz);}
    private void rebuildChunk(int cx,int cz){
        int id=ci(cx,cz); if(meshes[id]!=null)meshes[id].delete(); FloatBuilder out=new FloatBuilder(160000);
        for(int y=0;y<HEIGHT;y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
            byte b=getBlock(cx*16+x,y,cz*16+z);if(b==AIR)continue;
            int wx=cx*16+x,wz=cz*16+z;
            if(transparent(b)){
                if(!transparent(getBlock(wx+1,y,wz)))face(out,wx,y,wz,0,tex(b,0),0.82f);
                if(!transparent(getBlock(wx-1,y,wz)))face(out,wx,y,wz,1,tex(b,1),0.72f);
                if(!transparent(getBlock(wx,y+1,wz)))face(out,wx,y,wz,2,tex(b,2),1f);
                if(!transparent(getBlock(wx,y-1,wz)))face(out,wx,y,wz,3,tex(b,3),0.52f);
                if(!transparent(getBlock(wx,y,wz+1)))face(out,wx,y,wz,4,tex(b,4),0.78f);
                if(!transparent(getBlock(wx,y,wz-1)))face(out,wx,y,wz,5,tex(b,5),0.78f);
            } else {
                if(getBlock(wx+1,y,wz)==AIR||getBlock(wx+1,y,wz)==WATER)face(out,wx,y,wz,0,tex(b,0),0.82f);
                if(getBlock(wx-1,y,wz)==AIR||getBlock(wx-1,y,wz)==WATER)face(out,wx,y,wz,1,tex(b,1),0.72f);
                if(getBlock(wx,y+1,wz)==AIR||getBlock(wx,y+1,wz)==WATER)face(out,wx,y,wz,2,tex(b,2),1f);
                if(getBlock(wx,y-1,wz)==AIR||getBlock(wx,y-1,wz)==WATER)face(out,wx,y,wz,3,tex(b,3),0.52f);
                if(getBlock(wx,y,wz+1)==AIR||getBlock(wx,y,wz+1)==WATER)face(out,wx,y,wz,4,tex(b,4),0.78f);
                if(getBlock(wx,y,wz-1)==AIR||getBlock(wx,y,wz-1)==WATER)face(out,wx,y,wz,5,tex(b,5),0.78f);
            }
        }
        float[] verts=out.toArray();meshes[id]=new ChunkMesh(verts);
    }
    private boolean transparent(byte b){return b==WATER||b==GLASS||b==LEAVES;}
    private int tex(byte b,int face){
        return switch(b){case GRASS->face==2?0:(face==3?2:1);case DIRT->2;case STONE->3;case BEDROCK->4;case SAND->5;case GRAVEL->6;case LOG->(face==2||face==3?8:7);case LEAVES->10;case PLANKS->9;case COAL_ORE->11;case IRON_ORE->12;case GOLD_ORE->13;case DIAMOND_ORE->14;case COBBLE->15;case BRICKS->16;case GLASS->17;case SNOW->18;case WATER->19;case SANDSTONE->20;case LAPIS_ORE->21;case LAPIS_BLOCK->22;case REDSTONE_ORE->23;case OBSIDIAN->24;case NETHERRACK->25;case SOUL_SAND->26;case GLOWSTONE->27;case ICE->28;case CLAY->29;case MOSSY_COBBLE->30;case STONE_BRICKS->31;case PUMPKIN->32;case MELON->33;case CACTUS->34;case BOOKSHELF->35;case TNT->36;case SNOW_BLOCK->37;case FARMLAND->38;case CRAFTING_TABLE->face==2?40:(face==3?9:39);default->3;};
    }
    // atlas: 8 columns x 6 rows, each cell 16x16 in a 128x96 image
    private void face(FloatBuilder out,int x,int y,int z,int side,int tile,float shade){
        float[][] p=switch(side){
            case 0->new float[][]{{x+1,y,z},{x+1,y,z+1},{x+1,y+1,z+1},{x+1,y+1,z}};
            case 1->new float[][]{{x,y,z+1},{x,y,z},{x,y+1,z},{x,y+1,z+1}};
            case 2->new float[][]{{x,y+1,z},{x+1,y+1,z},{x+1,y+1,z+1},{x,y+1,z+1}};
            case 3->new float[][]{{x,y,z+1},{x+1,y,z+1},{x+1,y,z},{x,y,z}};
            case 4->new float[][]{{x+1,y,z+1},{x,y,z+1},{x,y+1,z+1},{x+1,y+1,z+1}};
            default->new float[][]{{x,y,z},{x+1,y,z},{x+1,y+1,z},{x,y+1,z}};
        };
        int col=tile%8,row=tile/8;float u0=col/8f+0.5f/128f,u1=(col+1)/8f-0.5f/128f;
        float vTop=1f-row/6f-0.5f/96f,vBottom=1f-(row+1)/6f+0.5f/96f;
        float[][] uv={{u0,vBottom},{u1,vBottom},{u1,vTop},{u0,vTop}};
        int[] order={0,1,2,0,2,3};for(int k:order){out.add(p[k][0]);out.add(p[k][1]);out.add(p[k][2]);out.add(uv[k][0]);out.add(uv[k][1]);out.add(shade);}
    }
    private static final class FloatBuilder {
        private float[] data; private int size;
        FloatBuilder(int capacity){data=new float[capacity];}
        void add(float value){if(size==data.length)data=java.util.Arrays.copyOf(data,data.length*2);data[size++]=value;}
        float[] toArray(){return java.util.Arrays.copyOf(data,size);}
    }
    public void rebuildAll(){for(int cz=0;cz<CHUNKS;cz++)for(int cx=0;cx<CHUNKS;cx++)rebuildChunk(cx,cz);}
    public void render(){for(ChunkMesh m:meshes)if(m!=null)m.render();for(ChunkMesh m:streamedMeshes.values())m.render();}
    public void render(float x,float z){streamAround(x,z);int cx=Math.floorDiv((int)Math.floor(x),16),cz=Math.floorDiv((int)Math.floor(z),16);for(int bz=0;bz<CHUNKS;bz++)for(int bx=0;bx<CHUNKS;bx++)if(Math.abs(bx-cx)<=4&&Math.abs(bz-cz)<=4&&meshes[ci(bx,bz)]!=null)meshes[ci(bx,bz)].render();for(ChunkMesh m:streamedMeshes.values())m.render();}
    public void delete(){for(ChunkMesh m:meshes)if(m!=null)m.delete();for(ChunkMesh m:streamedMeshes.values())m.delete();streamedMeshes.clear();streamedChunks.clear();}
}
