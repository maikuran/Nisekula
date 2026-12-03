package nisekula.gameplay;

import java.util.*;

/** Dimension descriptors and deterministic structure placement for 1.0 progression. */
public final class Dimension {
    public enum Type { OVERWORLD, NETHER, END }
    public record Structure(String type,int x,int z,int y){}
    public final Type type;public final long seed;public final List<Structure> structures=new ArrayList<>();
    public Dimension(Type type,long seed){this.type=type;this.seed=seed;generateStructures();}
    public int minY(){return type==Type.NETHER?0:0;}public int maxY(){return type==Type.END?128:128;}
    public float gravity(){return type==Type.END?.08f:.08f;}public boolean hasSky(){return type==Type.OVERWORLD;}public boolean hasWeather(){return type==Type.OVERWORLD;}
    public String ambient(){return switch(type){case OVERWORLD->"overworld";case NETHER->"nether_ambient";case END->"end_ambient";};}
    private void generateStructures(){Random r=new Random(seed^(type.ordinal()*0x9E3779B97F4A7C15L));if(type==Type.OVERWORLD){for(int i=0;i<8;i++)structures.add(new Structure("village",r.nextInt(8192)-4096,r.nextInt(8192)-4096,64));for(int i=0;i<3;i++)structures.add(new Structure("stronghold",r.nextInt(12000)-6000,r.nextInt(12000)-6000,24));for(int i=0;i<12;i++)structures.add(new Structure("abandoned_mineshaft",r.nextInt(4096)-2048,r.nextInt(4096)-2048,20));}else if(type==Type.NETHER){for(int i=0;i<32;i++)structures.add(new Structure("nether_fortress",r.nextInt(4096)-2048,r.nextInt(4096)-2048,48));}else{structures.add(new Structure("obsidian_platform",100,100,48));for(int i=0;i<10;i++)structures.add(new Structure("obsidian_pillar",100+(int)(Math.cos(i*Math.PI/5)*40),100+(int)(Math.sin(i*Math.PI/5)*40),70));}}
    public boolean dragonDefeated;public int dragonHealth=200;
}
