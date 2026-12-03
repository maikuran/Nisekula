package nisekula.gameplay;

import java.util.*;

/** Drinkable and splash potion payloads for the original 1.0-era potion set. */
public final class PotionSystem {
    public record Payload(StatusEffects.Effect effect,int durationTicks,int amplifier){}
    private static final Map<String,Payload> POTIONS=Map.ofEntries(
        Map.entry("regeneration_potion",new Payload(StatusEffects.Effect.REGENERATION,900,0)),
        Map.entry("extended_regeneration_potion",new Payload(StatusEffects.Effect.REGENERATION,1800,0)),
        Map.entry("strong_regeneration_potion",new Payload(StatusEffects.Effect.REGENERATION,450,1)),
        Map.entry("swiftness_potion",new Payload(StatusEffects.Effect.SPEED,3600,0)),
        Map.entry("extended_swiftness_potion",new Payload(StatusEffects.Effect.SPEED,9600,0)),
        Map.entry("strong_swiftness_potion",new Payload(StatusEffects.Effect.SPEED,1800,1)),
        Map.entry("fire_resistance_potion",new Payload(StatusEffects.Effect.FIRE_RESISTANCE,3600,0)),
        Map.entry("extended_fire_resistance_potion",new Payload(StatusEffects.Effect.FIRE_RESISTANCE,9600,0)),
        Map.entry("poison_potion",new Payload(StatusEffects.Effect.POISON,900,0)),
        Map.entry("extended_poison_potion",new Payload(StatusEffects.Effect.POISON,1800,0)),
        Map.entry("strong_poison_potion",new Payload(StatusEffects.Effect.POISON,432,1)),
        Map.entry("healing_potion",new Payload(StatusEffects.Effect.INSTANT_HEALTH,1,0)),
        Map.entry("strong_healing_potion",new Payload(StatusEffects.Effect.INSTANT_HEALTH,1,1)),
        Map.entry("harming_potion",new Payload(StatusEffects.Effect.INSTANT_DAMAGE,1,0)),
        Map.entry("strong_harming_potion",new Payload(StatusEffects.Effect.INSTANT_DAMAGE,1,1)),
        Map.entry("strength_potion",new Payload(StatusEffects.Effect.STRENGTH,3600,0)),
        Map.entry("extended_strength_potion",new Payload(StatusEffects.Effect.STRENGTH,9600,0)),
        Map.entry("strong_strength_potion",new Payload(StatusEffects.Effect.STRENGTH,1800,1)),
        Map.entry("weakness_potion",new Payload(StatusEffects.Effect.WEAKNESS,1800,0)),
        Map.entry("extended_weakness_potion",new Payload(StatusEffects.Effect.WEAKNESS,4800,0)),
        Map.entry("slowness_potion",new Payload(StatusEffects.Effect.SLOWNESS,1800,0)),
        Map.entry("extended_slowness_potion",new Payload(StatusEffects.Effect.SLOWNESS,4800,0)));
    private PotionSystem(){}
    public static Optional<Payload> payload(String item){String id=item.startsWith("splash_")?item.substring(7):item;return Optional.ofNullable(POTIONS.get(id));}
    public static boolean apply(String item,StatusEffects effects){Optional<Payload> p=payload(item);if(p.isEmpty())return false;Payload v=p.get();effects.apply(v.effect(),v.durationTicks(),v.amplifier(),false);return true;}
    public static Collection<String> potionIds(){return POTIONS.keySet();}
}
