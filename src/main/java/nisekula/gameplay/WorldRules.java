package nisekula.gameplay;

/** Time, weather, difficulty and hardcore rules. */
public final class WorldRules {
    public enum Difficulty { PEACEFUL, EASY, NORMAL, HARD }
    public enum Weather { CLEAR, RAIN, THUNDER }
    public long timeOfDay=0,totalTime=0;public Weather weather=Weather.CLEAR;public Difficulty difficulty=Difficulty.NORMAL;public boolean hardcore=false, raining=false, thundering=false;
    public void tick(){totalTime++;timeOfDay=(timeOfDay+1)%24000;if(totalTime%12000==0&&weather==Weather.CLEAR)weather=Weather.values()[1+(int)((totalTime/12000)%2)];if(totalTime%6000==0&&weather!=Weather.CLEAR)weather=Weather.CLEAR;raining=weather!=Weather.CLEAR;thundering=weather==Weather.THUNDER;}
    public boolean isNight(){return timeOfDay>=13000&&timeOfDay<23000;}
    public boolean maySleep(boolean hostileNearby){return isNight()&&!hostileNearby;}
    public void onPlayerDeath(java.nio.file.Path worldFile)throws java.io.IOException{if(hardcore)java.nio.file.Files.deleteIfExists(worldFile);}
}
