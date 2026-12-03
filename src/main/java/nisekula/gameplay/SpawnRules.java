package nisekula.gameplay;

import java.util.*;

/** Biome, light and dimension spawn predicates for the classic creature roster. */
public final class SpawnRules {
    public enum Biome { PLAINS, FOREST, DESERT, TAIGA, SWAMP, EXTREME_HILLS, OCEAN, RIVER, MUSHROOM_ISLAND, FROZEN, NETHER, END }
    public record Context(Dimension.Type dimension,Biome biome,int light,int y,boolean solidGround,boolean peaceful,int nearbySameType){}
    public boolean canSpawn(Mob.Kind mob,Context c){if(!c.solidGround||c.nearbySameType>=4)return false;boolean hostile=switch(mob){case ZOMBIE,SKELETON,CREEPER,SPIDER,ENDERMAN,SILVERFISH,BLAZE,GHAST,MAGMA_CUBE->true;default->false;};if(hostile&&(c.peaceful||c.light>7))return false;return switch(mob){case BLAZE,GHAST,MAGMA_CUBE->c.dimension==Dimension.Type.NETHER;case ENDER_DRAGON->c.dimension==Dimension.Type.END;case MOOSHROOM->c.dimension==Dimension.Type.OVERWORLD&&c.biome==Biome.MUSHROOM_ISLAND;case SQUID->c.dimension==Dimension.Type.OVERWORLD&&(c.biome==Biome.OCEAN||c.biome==Biome.RIVER)&&c.y>=45&&c.y<=62;case SNOW_GOLEM->false;case ENDERMAN->c.dimension==Dimension.Type.END||c.dimension==Dimension.Type.OVERWORLD;default->c.dimension==Dimension.Type.OVERWORLD;};}
    public List<Mob.Kind> passive(){return List.of(Mob.Kind.COW,Mob.Kind.PIG,Mob.Kind.SHEEP,Mob.Kind.CHICKEN,Mob.Kind.MOOSHROOM,Mob.Kind.VILLAGER);}
    public List<Mob.Kind> hostile(){return List.of(Mob.Kind.ZOMBIE,Mob.Kind.SKELETON,Mob.Kind.CREEPER,Mob.Kind.SPIDER,Mob.Kind.ENDERMAN,Mob.Kind.SILVERFISH,Mob.Kind.BLAZE,Mob.Kind.GHAST,Mob.Kind.MAGMA_CUBE);}
}
