package nisekula.gameplay;

import java.util.*;

/** Seeded classic mob drop tables. */
public final class LootTables {
    public List<ItemStack> drops(Mob.Kind kind,Random random,boolean playerKill){List<ItemStack> out=new ArrayList<>();switch(kind){case COW->{out.add(ItemStack.of("leather",random.nextInt(3)));out.add(ItemStack.of("raw_beef",random.nextInt(3)));}case PIG->out.add(ItemStack.of("raw_porkchop",random.nextInt(3)));case SHEEP->out.add(ItemStack.of("wool",1));case CHICKEN->{out.add(ItemStack.of("feather",random.nextInt(3)));out.add(ItemStack.of("raw_chicken",1));}case MOOSHROOM->{out.add(ItemStack.of("leather",random.nextInt(3)));out.add(ItemStack.of("raw_beef",random.nextInt(3)));}case ZOMBIE->out.add(ItemStack.of("rotten_flesh",random.nextInt(2)+1));case SKELETON->{out.add(ItemStack.of("arrow",random.nextInt(3)+1));out.add(ItemStack.of("bone",random.nextInt(3)+1));}case CREEPER->out.add(ItemStack.of("gunpowder",random.nextInt(3)+1));case SPIDER->{out.add(ItemStack.of("string",random.nextInt(3)+1));if(random.nextInt(3)==0)out.add(ItemStack.of("spider_eye",1));}case ENDERMAN->out.add(ItemStack.of("ender_pearl",random.nextInt(2)+1));case BLAZE->out.add(ItemStack.of("blaze_rod",playerKill?random.nextInt(2)+1:0));case GHAST->out.add(ItemStack.of("ghast_tear",random.nextInt(2)+1));case MAGMA_CUBE->out.add(ItemStack.of("magma_cream",random.nextInt(2)+1));case ENDER_DRAGON->out.add(ItemStack.of("experience_orb",12000));default->{}}out.removeIf(ItemStack::empty);return out;}
}
