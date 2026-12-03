package nisekula.gameplay;

/** Mutable stack with strict item identity and vanilla-like stack limits. */
public final class ItemStack {
    public static final ItemStack EMPTY = new ItemStack("air", 0);
    private final String item;
    private int count;
    private int damage;
    private int enchantmentLevel;
    public ItemStack(String item, int count) { this(item, count, 0, 0); }
    public ItemStack(String item, int count, int damage, int enchantmentLevel) {
        if (item == null || item.isBlank() || count < 0) throw new IllegalArgumentException("Invalid stack");
        this.item=item; this.count=count; this.damage=damage; this.enchantmentLevel=enchantmentLevel;
    }
    public String item(){return item;} public int count(){return count;} public int damage(){return damage;}
    public int enchantmentLevel(){return enchantmentLevel;} public boolean empty(){return count==0 || item.equals("air");}
    public int maxStack(){return isDamageable()?1:64;}
    public boolean isDamageable(){return item.endsWith("_sword")||item.endsWith("_pickaxe")||item.endsWith("_axe")||item.endsWith("_shovel")||item.endsWith("_hoe")||item.endsWith("_helmet")||item.endsWith("_chestplate")||item.endsWith("_leggings")||item.endsWith("_boots")||item.equals("bow")||item.equals("shears")||item.equals("fishing_rod");}
    public boolean sameKind(ItemStack s){return s!=null&&item.equals(s.item)&&damage==s.damage&&enchantmentLevel==s.enchantmentLevel;}
    public int add(int amount){int n=Math.min(amount,maxStack()-count);count+=n;return n;}
    public int remove(int amount){int n=Math.min(amount,count);count-=n;return n;}
    public void damage(int amount,int durability){if(!isDamageable())return;damage+=amount;if(damage>=durability)count=0;}
    public ItemStack copy(){return new ItemStack(item,count,damage,enchantmentLevel);}
    public static ItemStack of(String id,int n){return n<=0?EMPTY:new ItemStack(id,n);}
}
