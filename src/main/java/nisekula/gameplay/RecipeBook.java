package nisekula.gameplay;

import java.util.*;

/** Shaped crafting recipes with offsets and horizontal/vertical mirroring. */
public final class RecipeBook {
    public record Recipe(String id,int width,int height,List<String> ingredients,String output,int count) {
        public Recipe { if(width<1||height<1||ingredients.size()!=width*height) throw new IllegalArgumentException("Invalid recipe shape: "+id); ingredients=Collections.unmodifiableList(new ArrayList<>(ingredients)); }
        public boolean matches(List<String> grid,int gw,int gh){
            if(grid.size()!=gw*gh)return false;
            for(int oy=0;oy<=gh-height;oy++)for(int ox=0;ox<=gw-width;ox++)for(int mirror=0;mirror<4;mirror++){
                boolean ok=true;for(int y=0;y<gh;y++)for(int x=0;x<gw;x++){int rx=x-ox,ry=y-oy;String expected=null;if(rx>=0&&ry>=0&&rx<width&&ry<height){int sx=(mirror&1)==0?rx:width-1-rx;int sy=(mirror&2)==0?ry:height-1-ry;expected=ingredients.get(sy*width+sx);}String actual=grid.get(y*gw+x);if(!Objects.equals(blank(expected),blank(actual)))ok=false;}if(ok)return true;
            }return false;
        }
        private static String blank(String s){return s==null||s.equals("air")?null:s;}
    }
    private final List<Recipe> recipes=new ArrayList<>();
    public RecipeBook(){
        add("planks",1,1,new String[]{"log"},"planks",4);
        add("sticks",1,2,new String[]{"planks","planks"},"stick",4);
        add("crafting_table",2,2,new String[]{"planks","planks","planks","planks"},"crafting_table",1);
        add("torch",1,2,new String[]{"coal","stick"},"torch",4);
        add("chest",3,3,new String[]{"planks","planks","planks","planks",null,"planks","planks","planks","planks"},"chest",1);
        add("furnace",3,3,new String[]{"cobblestone","cobblestone","cobblestone","cobblestone",null,"cobblestone","cobblestone","cobblestone","cobblestone"},"furnace",1);
        add("wooden_pickaxe",3,3,new String[]{"planks","planks","planks",null,"stick",null,null,"stick",null},"wooden_pickaxe",1);
        add("stone_pickaxe",3,3,new String[]{"cobblestone","cobblestone","cobblestone",null,"stick",null,null,"stick",null},"stone_pickaxe",1);
        add("iron_pickaxe",3,3,new String[]{"iron_ingot","iron_ingot","iron_ingot",null,"stick",null,null,"stick",null},"iron_pickaxe",1);
        add("diamond_pickaxe",3,3,new String[]{"diamond","diamond","diamond",null,"stick",null,null,"stick",null},"diamond_pickaxe",1);
        add("gold_pickaxe",3,3,new String[]{"gold_ingot","gold_ingot","gold_ingot",null,"stick",null,null,"stick",null},"gold_pickaxe",1);
        add("bow",3,3,new String[]{null,"stick","string","stick",null,"string",null,"stick","string"},"bow",1);
        add("bread",3,1,new String[]{"wheat","wheat","wheat"},"bread",1);
        add("enchanting_table",3,3,new String[]{null,"book",null,"diamond","obsidian","diamond","obsidian","obsidian","obsidian"},"enchanting_table",1);
        add("brewing_stand",3,3,new String[]{null,"blaze_rod",null,"cobblestone","cobblestone","cobblestone",null,null,null},"brewing_stand",1);
        add("wooden_sword",1,2,new String[]{"planks","stick"},"wooden_sword",1);
        add("stone_sword",1,2,new String[]{"cobblestone","stick"},"stone_sword",1);
        add("iron_sword",1,2,new String[]{"iron_ingot","stick"},"iron_sword",1);
        add("diamond_sword",1,2,new String[]{"diamond","stick"},"diamond_sword",1);
        add("gold_sword",1,2,new String[]{"gold_ingot","stick"},"gold_sword",1);
        add("wooden_shovel",1,3,new String[]{"planks","stick","stick"},"wooden_shovel",1);
        add("stone_shovel",1,3,new String[]{"cobblestone","stick","stick"},"stone_shovel",1);
        add("iron_shovel",1,3,new String[]{"iron_ingot","stick","stick"},"iron_shovel",1);
        add("diamond_shovel",1,3,new String[]{"diamond","stick","stick"},"diamond_shovel",1);
        add("gold_shovel",1,3,new String[]{"gold_ingot","stick","stick"},"gold_shovel",1);
        add("wooden_axe",3,3,new String[]{"planks","planks",null,"planks","stick",null,null,"stick",null},"wooden_axe",1);
        add("stone_axe",3,3,new String[]{"cobblestone","cobblestone",null,"cobblestone","stick",null,null,"stick",null},"stone_axe",1);
        add("iron_axe",3,3,new String[]{"iron_ingot","iron_ingot",null,"iron_ingot","stick",null,null,"stick",null},"iron_axe",1);
        add("diamond_axe",3,3,new String[]{"diamond","diamond",null,"diamond","stick",null,null,"stick",null},"diamond_axe",1);
        add("gold_axe",3,3,new String[]{"gold_ingot","gold_ingot",null,"gold_ingot","stick",null,null,"stick",null},"gold_axe",1);
        add("wooden_hoe",2,2,new String[]{"planks","planks",null,"stick"},"wooden_hoe",1);
        add("stone_hoe",2,2,new String[]{"cobblestone","cobblestone",null,"stick"},"stone_hoe",1);
        add("iron_hoe",2,2,new String[]{"iron_ingot","iron_ingot",null,"stick"},"iron_hoe",1);
        add("diamond_hoe",2,2,new String[]{"diamond","diamond",null,"stick"},"diamond_hoe",1);
        add("gold_hoe",2,2,new String[]{"gold_ingot","gold_ingot",null,"stick"},"gold_hoe",1);
        add("boat",3,2,new String[]{"planks",null,"planks","planks","planks","planks"},"boat",1);
        add("ladder",3,3,new String[]{"stick",null,"stick","stick","stick","stick","stick",null,"stick"},"ladder",3);
        add("rail",3,3,new String[]{"iron_ingot",null,"iron_ingot","iron_ingot","stick","iron_ingot","iron_ingot",null,"iron_ingot"},"rail",16);
        add("powered_rail",3,3,new String[]{"gold_ingot",null,"gold_ingot","gold_ingot","stick","gold_ingot","gold_ingot",null,"gold_ingot"},"powered_rail",6);
        add("minecart",3,3,new String[]{"iron_ingot",null,"iron_ingot","iron_ingot",null,"iron_ingot",null,"iron_ingot",null},"minecart",1);
        add("bucket",3,2,new String[]{"iron_ingot",null,"iron_ingot",null,"iron_ingot",null},"bucket",1);
        add("compass",3,3,new String[]{null,"iron_ingot",null,"iron_ingot","redstone","iron_ingot",null,"iron_ingot",null},"compass",1);
        add("clock",3,3,new String[]{null,"gold_ingot",null,"gold_ingot","redstone","gold_ingot",null,"gold_ingot",null},"clock",1);
        add("shears",2,2,new String[]{null,"iron_ingot","iron_ingot",null},"shears",1);
        add("bed",3,2,new String[]{"wool","wool","wool","planks","planks","planks"},"bed",1);
        add("trapdoor",3,2,new String[]{"planks","planks","planks","planks","planks","planks"},"trapdoor",2);
        add("fence",3,2,new String[]{"stick","planks","stick","stick","planks","stick"},"fence",2);
        add("fence_gate",3,2,new String[]{"stick","stick","stick","planks","planks","planks"},"fence_gate",1);
        add("pressure_plate",2,1,new String[]{"planks","planks"},"pressure_plate",1);
        add("lever",1,2,new String[]{"cobblestone","stick"},"lever",1);
        add("chest_minecart",3,1,new String[]{"chest","minecart","air"},"chest_minecart",1);
        add("fishing_rod",3,3,new String[]{null,null,"stick",null,"stick","string","stick",null,"string"},"fishing_rod",1);
        add("paper",3,1,new String[]{"sugar_cane","sugar_cane","sugar_cane"},"paper",3);
        add("book",2,2,new String[]{"paper","paper","paper","leather"},"book",1);
        add("bookshelf",3,3,new String[]{"planks","planks","planks","book","book","book","planks","planks","planks"},"bookshelf",1);
        add("cake",3,3,new String[]{"milk_bucket","milk_bucket","milk_bucket","sugar","egg","sugar","wheat","wheat","wheat"},"cake",1);
        add("cookie",3,1,new String[]{"wheat","cocoa_beans","wheat"},"cookie",8);
        for(String material : List.of("leather","iron_ingot","gold_ingot","diamond")) addArmorSet(material);
        add("flint_and_steel",2,2,new String[]{"iron_ingot",null,null,"flint"},"flint_and_steel",1);
        add("map",3,3,new String[]{"paper","paper","paper","paper","compass","paper","paper","paper","paper"},"map",1);
        add("redstone_torch",1,2,new String[]{"redstone","stick"},"redstone_torch",1);
        add("repeater",3,2,new String[]{"redstone_torch","redstone","redstone_torch","stone","stone","stone"},"repeater",1);
        add("piston",3,3,new String[]{"planks","planks","planks","cobblestone","iron_ingot","cobblestone","cobblestone","redstone","cobblestone"},"piston",1);
        add("dispenser",3,3,new String[]{"cobblestone","cobblestone","cobblestone","cobblestone","bow","cobblestone","cobblestone","redstone","cobblestone"},"dispenser",1);
        add("note_block",3,3,new String[]{"planks","planks","planks","planks","redstone","planks","planks","planks","planks"},"note_block",1);
        add("jukebox",3,3,new String[]{"planks","planks","planks","planks","diamond","planks","planks","planks","planks"},"jukebox",1);
        add("sticky_piston",2,1,new String[]{"piston","slimeball"},"sticky_piston",1);
        add("stone_button",1,1,new String[]{"stone"},"stone_button",1);
        add("wooden_button",1,1,new String[]{"planks"},"wooden_button",1);
        add("eye_of_ender",2,1,new String[]{"ender_pearl","blaze_powder"},"eye_of_ender",1);
        add("sandstone",2,2,new String[]{"sand","sand","sand","sand"},"sandstone",1);
        add("lapis_block",3,3,new String[]{"lapis_lazuli","lapis_lazuli","lapis_lazuli","lapis_lazuli","lapis_lazuli","lapis_lazuli","lapis_lazuli","lapis_lazuli","lapis_lazuli"},"lapis_block",1);
        add("stone_bricks",2,2,new String[]{"stone","stone","stone","stone"},"stone_bricks",4);
        add("mossy_cobblestone",2,2,new String[]{"cobblestone","vine","vine","cobblestone"},"mossy_cobblestone",1);
        add("glowstone",2,2,new String[]{"glowstone_dust","glowstone_dust","glowstone_dust","glowstone_dust"},"glowstone",1);
        add("tnt",3,2,new String[]{"gunpowder","sand","gunpowder","sand","gunpowder","sand"},"tnt",1);
    }
    private void addArmorSet(String m){String p=m.equals("iron_ingot")?"iron":m.equals("gold_ingot")?"gold":m;add(p+"_helmet",3,2,new String[]{m,m,m,m,null,m},p+"_helmet",1);add(p+"_chestplate",3,3,new String[]{m,null,m,m,m,m,m,m,m},p+"_chestplate",1);add(p+"_leggings",3,3,new String[]{m,m,m,m,null,m,m,null,m},p+"_leggings",1);add(p+"_boots",2,2,new String[]{m,null,m,null},p+"_boots",1);}
    private void add(String id,int w,int h,String[] in,String out,int count){recipes.add(new Recipe(id,w,h,Arrays.asList(in),out,count));}
    public Optional<Recipe> find(List<String> grid,int width,int height){return recipes.stream().filter(r->r.matches(grid,width,height)).findFirst();}
    public List<Recipe> all(){return Collections.unmodifiableList(recipes);}
}
