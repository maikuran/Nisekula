package nisekula.gameplay;

/** Classic repair crafting: two damaged matching tools combine into one repaired tool. */
public final class Repair {
    public static ItemStack combine(ItemStack a,ItemStack b,int durability){if(a==null||b==null||a.empty()||b.empty()||!a.item().equals(b.item())||!a.isDamageable()||a.enchantmentLevel()!=0||b.enchantmentLevel()!=0)return ItemStack.EMPTY;int remaining=Math.max(0,Math.max(0,durability-a.damage())+Math.max(0,durability-b.damage())+durability*5/100);int damage=Math.max(0,durability-remaining);return new ItemStack(a.item(),1,damage,0);}
    private Repair(){}
}
