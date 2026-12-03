package nisekula.gameplay;

/** Java 1.0-style experience progression, orb pickup and enchantment spending. */
public final class Experience {
    private int total;
    private int level;
    private int progress;
    public int total(){return total;} public int level(){return level;} public int progress(){return progress;}
    public int toNextLevel(){return level<16?7+level*2:level<31?37+(level-16)*5:112+(level-31)*9;}
    public void addOrb(int value){if(value<=0)return;total+=value;int remaining=value;while(remaining>0){int need=toNextLevel()-progress;if(remaining<need){progress+=remaining;remaining=0;}else{remaining-=need;level++;progress=0;}}}
    public boolean spend(int levels){if(levels<0||level<levels)return false;level-=levels;recalculateTotalFloor();return true;}
    private void recalculateTotalFloor(){int xp=0;for(int l=0;l<level;l++)xp+=l<16?7+l*2:l<31?37+(l-16)*5:112+(l-31)*9;total=xp+progress;}
    public void restore(int totalXp,int lvl,int bar){total=Math.max(0,totalXp);level=Math.max(0,lvl);progress=Math.max(0,bar);}
}
