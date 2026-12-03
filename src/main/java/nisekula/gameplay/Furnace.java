package nisekula.gameplay;

import java.util.Map;

/** Tick-driven furnace with fuel burn, smelting progress and persistent slots. */
public final class Furnace {
    private static final Map<String,String> RESULTS=Map.ofEntries(Map.entry("iron_ore","iron_ingot"),Map.entry("gold_ore","gold_ingot"),Map.entry("sand","glass"),Map.entry("cobblestone","stone"),Map.entry("clay_ball","brick"),Map.entry("raw_porkchop","cooked_porkchop"),Map.entry("raw_beef","steak"),Map.entry("raw_chicken","cooked_chicken"),Map.entry("raw_fish","cooked_fish"),Map.entry("potato","baked_potato"),Map.entry("log","charcoal"),Map.entry("netherrack","nether_brick_item"),Map.entry("lapis_ore","lapis_lazuli"),Map.entry("redstone_ore","redstone"),Map.entry("coal_ore","coal"));
    private ItemStack input=ItemStack.EMPTY,fuel=ItemStack.EMPTY,output=ItemStack.EMPTY;
    private int burnTicks,progress;
    public ItemStack input(){return input;}public ItemStack fuel(){return fuel;}public ItemStack output(){return output;}public int progress(){return progress;}public int burnTicks(){return burnTicks;}
    public void setInput(ItemStack s){input=s;}public void setFuel(ItemStack s){fuel=s;}
    public void tick(){if(input.empty()||!RESULTS.containsKey(input.item())){progress=0;return;}String result=RESULTS.get(input.item());if(!output.empty()&&!output.item().equals(result)||output.count()>=64){progress=0;return;}if(burnTicks<=0){int burn=fuelValue(fuel.item());if(burn==0){progress=Math.max(0,progress-2);return;}burnTicks=burn;fuel.remove(1);}burnTicks--;if(++progress>=200){progress=0;input.remove(1);if(output.empty())output=new ItemStack(result,1);else output.add(1);}}
    private int fuelValue(String id){return switch(id){case "lava_bucket"->20000;case "coal_block"->16000;case "blaze_rod"->2400;case "coal","charcoal"->1600;case "planks","log","stick","wooden_tool"->300;case "sapling","bowl"->100;default->0;};}
    public ItemStack takeOutput(){ItemStack r=output.copy();output=ItemStack.EMPTY;return r;}
}
