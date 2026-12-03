package nisekula.gameplay;

import java.util.*;

/** Enchantment catalogue and compatibility rules from Java 1.0. */
public final class Enchantments {
    public enum Type { ARMOR, WEAPON, TOOL, BOW, HELMET, BOOTS, ANY }
    public record Definition(String id,int maxLevel,Type type,Set<String> conflicts){}
    private static final Map<String,Definition> ALL=new LinkedHashMap<>();
    static{
        put("protection",4,Type.ARMOR,"fire_protection","blast_protection","projectile_protection");put("fire_protection",4,Type.ARMOR,"protection","blast_protection","projectile_protection");put("feather_falling",4,Type.BOOTS);put("blast_protection",4,Type.ARMOR,"protection","fire_protection","projectile_protection");put("projectile_protection",4,Type.ARMOR,"protection","fire_protection","blast_protection");put("respiration",3,Type.HELMET);put("aqua_affinity",1,Type.HELMET);
        put("sharpness",5,Type.WEAPON,"smite","bane_of_arthropods");put("smite",5,Type.WEAPON,"sharpness","bane_of_arthropods");put("bane_of_arthropods",5,Type.WEAPON,"sharpness","smite");put("knockback",2,Type.WEAPON);put("fire_aspect",2,Type.WEAPON);put("looting",3,Type.WEAPON);put("efficiency",5,Type.TOOL);put("silk_touch",1,Type.TOOL,"fortune");put("unbreaking",3,Type.ANY);put("fortune",3,Type.TOOL,"silk_touch");
    }
    private static void put(String id,int max,Type type,String...conflicts){ALL.put(id,new Definition(id,max,type,Set.of(conflicts)));}
    public static Collection<Definition> all(){return Collections.unmodifiableCollection(ALL.values());}
    public static boolean compatible(String first,String second){Definition a=ALL.get(first),b=ALL.get(second);return a!=null&&b!=null&&!a.conflicts.contains(second)&&!b.conflicts.contains(first);}
    public static int enchantingCost(int level,int bookshelves){return Math.max(1,Math.min(50,level+Math.min(30,bookshelves)*2));}
    private Enchantments(){}
}
