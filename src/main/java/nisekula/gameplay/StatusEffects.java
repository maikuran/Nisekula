package nisekula.gameplay;

import java.util.*;

/** Timed potion effects; durations are stored in ticks (20 ticks = one second). */
public final class StatusEffects {
    public enum Effect { SPEED, SLOWNESS, HASTE, MINING_FATIGUE, STRENGTH, INSTANT_HEALTH, INSTANT_DAMAGE, JUMP_BOOST, NAUSEA, REGENERATION, RESISTANCE, FIRE_RESISTANCE, WATER_BREATHING, INVISIBILITY, BLINDNESS, NIGHT_VISION, HUNGER, WEAKNESS, POISON, WITHER }
    public record Active(Effect effect,int amplifier,int ticks,boolean ambient){}
    private final EnumMap<Effect,Active> active=new EnumMap<>(Effect.class);
    public void apply(Effect e,int ticks,int amplifier,boolean ambient){Active old=active.get(e);if(old==null||old.amplifier<=amplifier||old.ticks<ticks)active.put(e,new Active(e,Math.max(0,amplifier),Math.max(1,ticks),ambient));}
    public void tick(){for(Effect e:new ArrayList<>(active.keySet())){Active a=active.get(e);if(a.ticks<=1)active.remove(e);else active.put(e,new Active(e,a.amplifier,a.ticks-1,a.ambient));}}
    public boolean has(Effect e){return active.containsKey(e);}public int amplifier(Effect e){Active a=active.get(e);return a==null?0:a.amplifier;}public Collection<Active> all(){return List.copyOf(active.values());}public void clear(){active.clear();}
}
