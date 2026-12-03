package nisekula.gameplay;

import java.util.*;

/** 36 player slots plus four armor slots and off-hand. */
public final class Inventory {
    private final ItemStack[] slots=new ItemStack[41];
    public Inventory(){Arrays.fill(slots,ItemStack.EMPTY);}
    public ItemStack get(int slot){return slots[slot];}
    public void set(int slot,ItemStack stack){slots[slot]=stack==null?ItemStack.EMPTY:stack;}
    public ItemStack[] snapshot(){return Arrays.stream(slots).map(ItemStack::copy).toArray(ItemStack[]::new);}
    public int count(String id){return Arrays.stream(slots).filter(s->s.item().equals(id)).mapToInt(ItemStack::count).sum();}
    public boolean contains(String id,int amount){return count(id)>=amount;}
    public boolean consume(String id,int amount){if(!contains(id,amount))return false;for(ItemStack s:slots)if(s.item().equals(id)){int n=s.remove(amount);amount-=n;if(amount==0)break;}return true;}
    public int insert(ItemStack incoming){if(incoming==null||incoming.empty())return 0;int left=incoming.count();for(ItemStack s:slots)if(s.sameKind(incoming)&&s.count()<s.maxStack())left-=s.add(left);for(int i=0;i<36&&left>0;i++)if(slots[i].empty()){int n=Math.min(left,incoming.maxStack());slots[i]=new ItemStack(incoming.item(),n,incoming.damage(),incoming.enchantmentLevel());left-=n;}return incoming.count()-left;}
    public boolean hasSpace(String id){for(int i=0;i<36;i++)if(slots[i].empty()||(slots[i].item().equals(id)&&slots[i].count()<64))return true;return false;}
}
