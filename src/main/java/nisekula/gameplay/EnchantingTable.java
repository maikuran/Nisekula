package nisekula.gameplay;

import java.util.*;

/** Enchanting offers, bookshelf power, item compatibility and level payment. */
public final class EnchantingTable {
    public record EnchantedItem(String item,Map<String,Integer> enchantments){
        public EnchantedItem{enchantments=Collections.unmodifiableMap(new LinkedHashMap<>(enchantments));}
    }
    public record Offer(int slot,int levelCost,List<String> enchantments){public Offer{enchantments=List.copyOf(enchantments);}}
    private static final Map<String,Integer> WEIGHTS=Map.ofEntries(
        Map.entry("protection",10),Map.entry("fire_protection",5),Map.entry("feather_falling",5),Map.entry("blast_protection",2),Map.entry("projectile_protection",5),Map.entry("respiration",2),Map.entry("aqua_affinity",2),Map.entry("sharpness",10),Map.entry("smite",5),Map.entry("bane_of_arthropods",5),Map.entry("knockback",5),Map.entry("fire_aspect",2),Map.entry("looting",2),Map.entry("efficiency",10),Map.entry("silk_touch",1),Map.entry("unbreaking",5),Map.entry("fortune",2));
    public int bookshelfPower(boolean[] validShelves){int count=0;for(boolean valid:validShelves)if(valid)count++;return Math.min(15,count);}
    public List<Offer> offers(String item,int playerLevel,int shelves,long seed){
        if(playerLevel<1||shelves<0)return List.of();Random random=new Random(seed);int power=bookshelfPower(new boolean[shelves]);List<Offer> out=new ArrayList<>();
        for(int slot=0;slot<3;slot++){int cost=Math.min(playerLevel,Math.max(1,slot+1+random.nextInt(Math.max(1,power+1))));List<String> choices=new ArrayList<>();List<Enchantments.Definition> possible=new ArrayList<>();for(var d:Enchantments.all())if(supports(item,d.type()))possible.add(d);Collections.shuffle(possible,random);int count=1+(slot==2&&power>=8?1:0);for(var d:possible){if(choices.size()>=count)break;boolean compatible=true;for(String chosen:choices)if(!Enchantments.compatible(chosen,d.id()))compatible=false;if(compatible)choices.add(d.id());}out.add(new Offer(slot,cost,choices));}
        return List.copyOf(out);
    }
    public Optional<EnchantedItem> apply(Experience experience,String item,Offer offer){
        if(offer.enchantments().isEmpty()||experience.level()<offer.levelCost())return Optional.empty();LinkedHashMap<String,Integer> applied=new LinkedHashMap<>();for(String id:offer.enchantments()){Enchantments.Definition d=Enchantments.all().stream().filter(x->x.id().equals(id)).findFirst().orElse(null);if(d==null)return Optional.empty();for(String existing:applied.keySet())if(!Enchantments.compatible(existing,id))return Optional.empty();applied.put(id,1);}
        if(!experience.spend(offer.levelCost()))return Optional.empty();return Optional.of(new EnchantedItem(item,applied));
    }
    private boolean supports(String item,Enchantments.Type type){if(type==Enchantments.Type.ANY)return true;if(type==Enchantments.Type.WEAPON)return item.endsWith("_sword");if(type==Enchantments.Type.TOOL)return item.endsWith("_pickaxe")||item.endsWith("_axe")||item.endsWith("_shovel")||item.endsWith("_hoe");if(type==Enchantments.Type.BOW)return item.equals("bow");if(type==Enchantments.Type.HELMET)return item.endsWith("_helmet");if(type==Enchantments.Type.BOOTS)return item.endsWith("_boots");return type==Enchantments.Type.ARMOR&&(item.endsWith("_helmet")||item.endsWith("_chestplate")||item.endsWith("_leggings")||item.endsWith("_boots"));}
}
