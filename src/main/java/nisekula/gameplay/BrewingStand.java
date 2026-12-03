package nisekula.gameplay;

import java.util.*;

/** 1.0-era brewing: nether-wart awkward base, modifiers and splash conversion. */
public final class BrewingStand {
    private final ItemStack[] bottles={ItemStack.EMPTY,ItemStack.EMPTY,ItemStack.EMPTY};
    private ItemStack ingredient=ItemStack.EMPTY;private int fuel=0,progress=0;
    private static final Map<String,String> BASE=Map.of("glistering_melon","healing","ghast_tear","regeneration","magma_cream","fire_resistance","sugar","swiftness","rabbit_foot","swiftness","spider_eye","poison","blaze_powder","strength","fermented_spider_eye","weakness");
    public void addFuel(){fuel=Math.min(20,fuel+20);}public void setBottle(int i,ItemStack s){bottles[i]=s;}public void setIngredient(ItemStack s){ingredient=s;}
    public ItemStack bottle(int i){return bottles[i];}public int fuel(){return fuel;}public int progress(){return progress;}
    public void tick(){if(fuel<=0||ingredient.empty())return;boolean any=false;for(ItemStack b:bottles)if(!b.empty()&&isPotionBase(b.item()))any=true;if(!any){progress=0;return;}if(++progress<400)return;progress=0;String reagent=ingredient.item();ItemStack[] results=new ItemStack[3];boolean changed=false;for(int i=0;i<3;i++){if(!bottles[i].empty()){String result=brew(bottles[i].item(),reagent);if(result!=null){results[i]=new ItemStack(result,1);changed=true;}}}if(changed){fuel--;ingredient.remove(1);for(int i=0;i<3;i++)if(results[i]!=null)bottles[i]=results[i];}}
    private boolean isPotionBase(String s){return s.equals("water_bottle")||s.endsWith("_potion");}
    private String brew(String base,String reagent){if(base.equals("water_bottle")&&reagent.equals("nether_wart"))return "awkward_potion";if(base.equals("water_bottle")&&reagent.equals("redstone"))return "mundane_potion";if(base.equals("water_bottle")&&reagent.equals("glowstone_dust"))return "thick_potion";if(base.equals("awkward_potion")&&BASE.containsKey(reagent))return BASE.get(reagent)+"_potion";if(base.endsWith("_potion")&&reagent.equals("gunpowder"))return "splash_"+base;if(base.startsWith("splash_")&&reagent.equals("redstone"))return base; if(base.endsWith("_potion")&&reagent.equals("redstone"))return base.replace("_potion","_extended_potion");if(base.endsWith("_potion")&&reagent.equals("glowstone_dust"))return base.replace("_potion","_strong_potion");if((base.equals("healing_potion")||base.equals("poison_potion"))&&reagent.equals("fermented_spider_eye"))return base.equals("healing_potion")?"harming_potion":"harming_potion";return null;}
}
