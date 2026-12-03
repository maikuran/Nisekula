package nisekula.gameplay;

import java.util.Random;

/** Crop growth and farmland hydration model. Growth advances only on valid random ticks. */
public final class Farming {
    public enum Crop { WHEAT, MELON_STEM, PUMPKIN_STEM, NETHER_WART }
    public static final class Plot {
        private final Crop crop; private int age; private int moisture;
        public Plot(Crop crop){this.crop=crop;}
        public Crop crop(){return crop;} public int age(){return age;} public int moisture(){return moisture;} public boolean mature(){return age>=maxAge();}
        public void hydrate(){moisture=7;}
        public void randomTick(boolean light,boolean hydrated,Random random){if(hydrated)moisture=7;else if(moisture>0)moisture--;if(!light||mature())return;int chance=moisture>0?4:12;if(random.nextInt(chance)==0)age++;}
        public int maxAge(){return crop==Crop.NETHER_WART?3:7;}
        public int harvest(){if(!mature())return 0;int amount=crop==Crop.WHEAT?1+new Random(age*31L+moisture).nextInt(3):2;age=0;return amount;}
    }
    private Farming(){}
}
