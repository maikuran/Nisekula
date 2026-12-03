package nisekula.gameplay;

import java.util.*;

/** Animal breeding rules: feeding compatible adults creates a timed love state. */
public final class Breeding {
    private static final Map<Mob.Kind,String> FOOD=Map.of(Mob.Kind.COW,"wheat",Mob.Kind.MOOSHROOM,"wheat",Mob.Kind.SHEEP,"wheat",Mob.Kind.PIG,"carrot",Mob.Kind.CHICKEN,"seeds");
    public boolean feed(Mob mob,String item){if(mob==null||mob.baby||!mob.isBreedable()||mob.loveTicks>0)return false;if(!Objects.equals(FOOD.get(mob.kind),item))return false;mob.feed();return true;}
    public Optional<Mob> breed(Mob a,Mob b,long seed){if(a==null||b==null||a==b||a.kind!=b.kind||a.baby||b.baby||a.loveTicks<=0||b.loveTicks<=0||!a.isBreedable())return Optional.empty();a.loveTicks=0;b.loveTicks=0;Mob child=new Mob(a.kind,(a.x+b.x)/2,(a.y+b.y)/2,(a.z+b.z)/2,seed);child.baby=true;child.health=Math.max(1,child.health);return Optional.of(child);}
    public String foodFor(Mob.Kind kind){return FOOD.get(kind);}
}
