package nisekula.gameplay;

import java.util.*;

/** Crafting station transaction: preview never consumes; takeResult commits one craft. */
public final class CraftingGrid {
    private final int width,height;private final ItemStack[] slots;private final RecipeBook recipes;
    public CraftingGrid(int width,int height,RecipeBook recipes){if(width<1||height<1||width*height>9)throw new IllegalArgumentException("Grid must be 1..9 slots");this.width=width;this.height=height;this.recipes=recipes;slots=new ItemStack[width*height];Arrays.fill(slots,ItemStack.EMPTY);}
    public void set(int slot,ItemStack stack){slots[slot]=stack==null?ItemStack.EMPTY:stack;}
    public ItemStack get(int slot){return slots[slot];}
    public Optional<ItemStack> preview(){List<String> ids=new ArrayList<>();for(ItemStack s:slots)ids.add(s.empty()?null:s.item());return recipes.find(ids,width,height).map(r->new ItemStack(r.output(),r.count()));}
    public Optional<ItemStack> takeResult(){Optional<RecipeBook.Recipe> recipe=recipes.find(Arrays.stream(slots).map(s->s.empty()?null:s.item()).toList(),width,height);if(recipe.isEmpty())return Optional.empty();for(ItemStack s:slots)if(!s.empty())s.remove(1);return Optional.of(new ItemStack(recipe.get().output(),recipe.get().count()));}
}
