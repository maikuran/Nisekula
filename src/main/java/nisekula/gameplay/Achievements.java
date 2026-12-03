package nisekula.gameplay;

import java.util.*;

/** Achievement graph and unlock tracking. */
public final class Achievements {
    public record Achievement(String id,String title,String parent){}
    private static final List<Achievement> LIST=List.of(new Achievement("open_inventory","Taking Inventory",null),new Achievement("build_workbench","Benchmarking","open_inventory"),new Achievement("build_pickaxe","Time to Mine!","build_workbench"),new Achievement("build_furnace","Hot Topic","build_pickaxe"),new Achievement("acquire_iron","Acquire Hardware","build_furnace"),new Achievement("acquire_diamond","DIAMONDS!","acquire_iron"),new Achievement("build_enchanting_table","Enchanter","acquire_diamond"),new Achievement("build_bookshelf","Librarian","build_enchanting_table"),new Achievement("build_nether_portal","We Need to Go Deeper","acquire_diamond"),new Achievement("kill_blaze","Into Fire","build_nether_portal"),new Achievement("brew_potion","Local Brewery","kill_blaze"),new Achievement("kill_ghast","Return to Sender","build_nether_portal"),new Achievement("find_stronghold","The End?","kill_blaze"),new Achievement("defeat_dragon","The End.","find_stronghold"),new Achievement("overkill","Overkill","build_enchanting_table"));
    private final Set<String> unlocked=new HashSet<>();
    public boolean unlock(String id){Achievement a=LIST.stream().filter(x->x.id.equals(id)).findFirst().orElse(null);if(a==null)return false;if(a.parent!=null&&!unlocked.contains(a.parent))return false;return unlocked.add(id);}
    public boolean has(String id){return unlocked.contains(id);}public Set<String> snapshot(){return Set.copyOf(unlocked);}public static List<Achievement> all(){return LIST;}
}
