package nisekula.gameplay;

import java.util.Random;

/** Deterministic combat math for melee, critical hits, armor and enchantments. */
public final class Combat {
    private Combat(){}
    public static float meleeDamage(float base,int sharpness,int strength,boolean critical,Random random){float d=Math.max(0,base)+Math.max(0,sharpness)*1.25f+Math.max(0,strength)*1.3f;if(critical)d*=1.5f;return Math.max(0,d);}
    public static float applyArmor(float damage,int armorPoints,int protectionLevel){float armor=Math.max(0,Math.min(20,armorPoints));float afterArmor=damage*(1f-Math.min(20,armor)/25f);float protection=Math.min(20,Math.max(0,protectionLevel)*4);return Math.max(0,afterArmor*(1f-protection/25f));}
    public static boolean durabilityDamageIgnored(int unbreaking,Random random){int level=Math.max(0,unbreaking);return level>0&&random.nextInt(level+1)!=0;}
    public static float knockbackVelocity(float strength,float direction){return Math.max(0,strength)*.42f*direction;}
}
