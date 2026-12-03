package nisekula.gameplay;

import java.util.Random;

/** Lightweight server-authoritative mob simulation state used by all creature types. */
public final class Mob {
    public enum Kind { COW, PIG, SHEEP, CHICKEN, MOOSHROOM, VILLAGER, ZOMBIE, SKELETON, CREEPER, SPIDER, ENDERMAN, BLAZE, GHAST, MAGMA_CUBE, SNOW_GOLEM, ENDER_DRAGON, SILVERFISH, SQUID }
    public enum State { IDLE, WANDER, CHASE, ATTACK, FLEE, BREED, DEAD }
    public final Kind kind;public double x,y,z,vx,vy,vz;public float health;public State state=State.IDLE;public int ageTicks=0,attackCooldown=0,loveTicks=0,specialCooldown=0,fuseTicks=0;public boolean baby=false, sheared=false;private final Random random;
    public Mob(Kind kind,double x,double y,double z,long seed){this.kind=kind;this.x=x;this.y=y;this.z=z;random=new Random(seed);health=switch(kind){case ENDER_DRAGON->200;case GHAST->10;case ENDERMAN->40;case CREEPER,SPIDER,ZOMBIE,SKELETON,BLAZE,SILVERFISH->20;case MAGMA_CUBE->16;case VILLAGER->20;default->10;};}
    public void feed(){if(isBreedable()&&!baby&&loveTicks==0)loveTicks=600;}
    public boolean isBreedable(){return switch(kind){case COW,PIG,SHEEP,CHICKEN,MOOSHROOM->true;default->false;};}
    public void tick(double targetX,double targetY,double targetZ,boolean targetVisible,double dt){if(state==State.DEAD)return;ageTicks++;if(attackCooldown>0)attackCooldown--;if(specialCooldown>0)specialCooldown--;if(loveTicks>0)loveTicks--;double dx=targetX-x,dz=targetZ-z,dist=Math.sqrt(dx*dx+dz*dz);boolean hostile=switch(kind){case ZOMBIE,SKELETON,CREEPER,SPIDER,ENDERMAN,BLAZE,GHAST,MAGMA_CUBE,ENDER_DRAGON,SILVERFISH->true;default->false;};
        if(hostile&&targetVisible&&dist<18){state=dist<1.8?State.ATTACK:State.CHASE;}else if(!hostile&&targetVisible&&dist<6){state=State.FLEE;}else if(random.nextInt(100)<2)state=State.WANDER;
        double speed=switch(kind){case ENDER_DRAGON->8;case BLAZE,GHAST->3.2;case CREEPER,SPIDER,ENDERMAN->3.0;case ZOMBIE,SKELETON->2.3;case SILVERFISH->2.7;case CHICKEN->1.4;default->1.1;};
        if(state==State.CHASE||state==State.FLEE){double sign=state==State.CHASE?1:-1;if(dist>0){vx=dx/dist*speed*sign;vz=dz/dist*speed*sign;}}else if(state==State.WANDER){if(random.nextInt(20)==0){vx=(random.nextDouble()-.5)*speed;vz=(random.nextDouble()-.5)*speed;}}else{vx*=.75;vz*=.75;}
        if(kind==Kind.BLAZE||kind==Kind.GHAST||kind==Kind.ENDER_DRAGON){vy=Math.sin(ageTicks*.035)*.7;y+=vy*dt;}
    }
    public float attackDamage(){return switch(kind){case CREEPER->49;case ENDER_DRAGON->10;case BLAZE->6;case SPIDER->2;case ZOMBIE->3;case SKELETON->3;case ENDERMAN->7;case MAGMA_CUBE->4;default->0;};}
    public void damage(float amount){health-=amount;if(health<=0){health=0;state=State.DEAD;}}
    public boolean canDropLoot(){return state==State.DEAD;}
}
