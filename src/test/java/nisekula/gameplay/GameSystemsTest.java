package nisekula.gameplay;

import java.util.*;

/** Dependency-free smoke tests; run with: java -ea ...GameSystemsTest */
public final class GameSystemsTest {
    public static void main(String[] args){
        RecipeBook recipes=new RecipeBook();
        assert recipes.find(Arrays.asList("log",null,null,null),2,2).orElseThrow().output().equals("planks");
        assert recipes.find(Arrays.asList("planks","planks","planks","planks"),2,2).orElseThrow().output().equals("crafting_table");
        assert recipes.find(Arrays.asList("planks","stick",null,"stick"),2,2).isEmpty();
        RecipeBook.Recipe pick=recipes.all().stream().filter(r->r.id().equals("wooden_pickaxe")).findFirst().orElseThrow();
        assert pick.matches(Arrays.asList("planks","planks","planks",null,"stick",null,null,"stick",null),3,3);
        CraftingGrid table=new CraftingGrid(3,3,recipes);table.set(0,new ItemStack("cobblestone",1));table.set(1,new ItemStack("cobblestone",1));table.set(2,new ItemStack("cobblestone",1));table.set(3,new ItemStack("cobblestone",1));table.set(5,new ItemStack("cobblestone",1));table.set(6,new ItemStack("cobblestone",1));table.set(7,new ItemStack("cobblestone",1));table.set(8,new ItemStack("cobblestone",1));assert table.preview().orElseThrow().item().equals("furnace");assert table.takeResult().orElseThrow().item().equals("furnace");
        assert recipes.find(Arrays.asList("iron_ingot","iron_ingot","iron_ingot","iron_ingot",null,"iron_ingot"),3,2).isEmpty()==false;
        CraftingGrid hand=new CraftingGrid(2,2,recipes);hand.set(0,new ItemStack("log",1));assert hand.preview().orElseThrow().count()==4;assert hand.takeResult().orElseThrow().item().equals("planks");assert hand.get(0).empty();
        hand.set(0,new ItemStack("planks",1));hand.set(1,new ItemStack("planks",1));hand.set(2,new ItemStack("planks",1));hand.set(3,new ItemStack("planks",1));assert hand.preview().orElseThrow().item().equals("crafting_table");assert hand.takeResult().orElseThrow().item().equals("crafting_table");
        Inventory inventory=new Inventory();inventory.insert(new ItemStack("apple",70));assert inventory.count("apple")==70;assert inventory.consume("apple",5);assert inventory.count("apple")==65;
        Furnace furnace=new Furnace();furnace.setInput(new ItemStack("iron_ore",1));furnace.setFuel(new ItemStack("coal",1));for(int i=0;i<200;i++)furnace.tick();assert furnace.output().item().equals("iron_ingot");
        BrewingStand stand=new BrewingStand();stand.addFuel();stand.setBottle(0,new ItemStack("water_bottle",1));stand.setIngredient(new ItemStack("nether_wart",1));for(int i=0;i<400;i++)stand.tick();assert stand.bottle(0).item().equals("awkward_potion");
        assert Enchantments.all().size()==17;Experience enchantXp=new Experience();enchantXp.addOrb(100);EnchantingTable enchanting=new EnchantingTable();assert enchanting.bookshelfPower(new boolean[]{true,true,true})==3;var enchanted=enchanting.apply(enchantXp,"iron_sword",new EnchantingTable.Offer(0,1,List.of("sharpness"))).orElseThrow();assert enchanted.enchantments().get("sharpness")==1;assert !enchanting.apply(enchantXp,"iron_sword",new EnchantingTable.Offer(0,1,List.of("sharpness","smite"))).isPresent();assert !Enchantments.compatible("sharpness","smite");
        Mob cow1=new Mob(Mob.Kind.COW,0,0,0,1),cow2=new Mob(Mob.Kind.COW,2,0,0,2);Breeding breeding=new Breeding();breeding.feed(cow1,"wheat");breeding.feed(cow2,"wheat");assert breeding.breed(cow1,cow2,3).orElseThrow().baby;
        Achievements achievements=new Achievements();assert achievements.unlock("open_inventory");assert achievements.unlock("build_workbench");
        assert PortalSystem.canActivateEndPortal(12);assert PortalSystem.convert(new PortalSystem.Position(80,64,80),PortalSystem.Destination.NETHER).x()==10;
        StatusEffects potionEffects=new StatusEffects();assert PotionSystem.apply("splash_swiftness_potion",potionEffects);assert potionEffects.has(StatusEffects.Effect.SPEED);assert PotionSystem.apply("healing_potion",new StatusEffects())==true;
        Experience xp=new Experience();xp.addOrb(7);assert xp.level()==1 && xp.progress()==0;assert xp.spend(1) && xp.level()==0;
        assert Math.abs(Combat.applyArmor(10,5,0)-8f)<0.001f;
        Farming.Plot crop=new Farming.Plot(Farming.Crop.WHEAT);crop.hydrate();Random growth=new Random(4);for(int i=0;i<3000;i++)crop.randomTick(true,true,growth);assert crop.mature();assert crop.harvest()>=1 && crop.age()==0;
        RedstoneCircuit circuit=new RedstoneCircuit(new RedstoneCircuit.Node(RedstoneCircuit.Kind.LEVER,0),new RedstoneCircuit.Node(RedstoneCircuit.Kind.WIRE,0),new RedstoneCircuit.Node(RedstoneCircuit.Kind.LAMP,0));circuit.setLever(0,true);circuit.tick();circuit.tick();assert circuit.lit(2);
        assert recipes.find(Arrays.asList("sand","sand","sand","sand"),2,2).orElseThrow().output().equals("sandstone");
        WorldRules rules=new WorldRules();for(int i=0;i<13000;i++)rules.tick();assert rules.isNight();
        System.out.println("HachiCraft gameplay smoke tests passed");
    }
}
