package nisekula.gameplay;

import nisekula.player.Player;
import nisekula.world.World;
import java.util.*;

/** World-tick mob controller: natural spawning, line of sight, collision-aware movement,
 * daylight burning, attack timing, despawning and passive flee behavior. */
public final class MobSimulation {
    private final ArrayList<Mob> mobs = new ArrayList<>();
    private final Random random;
    private float spawnClock;
    private long nextSeed;
    private final LootTables lootTables=new LootTables();
    public MobSimulation(long seed){random=new Random(seed);nextSeed=seed;}
    public List<Mob> mobs(){return Collections.unmodifiableList(mobs);}
    public int aliveCount(){int n=0;for(Mob m:mobs)if(m.state!=Mob.State.DEAD)n++;return n;}
    public void add(Mob mob){if(mob!=null&&mobs.size()<96)mobs.add(mob);}

    public void tick(World world,Player player,float dt,float dayTime){
        if(player.dead())return;
        spawnClock+=dt;
        if(spawnClock>=2.5f){spawnClock=0;naturalSpawn(world,player,dayTime);}
        for(Mob mob:mobs){
            if(mob.state==Mob.State.DEAD)continue;
            double dx=player.position.x-mob.x,dz=player.position.z-mob.z;
            double distance=Math.sqrt(dx*dx+dz*dz);
            if(distance>64){mob.state=Mob.State.DEAD;continue;}
            boolean visible=distance<24&&hasLineOfSight(world,mob.x,mob.y+mobHeight(mob),mob.z,player.position.x,player.position.y+1.2,player.position.z);
            boolean night=dayTime<.22f||dayTime>.78f;
            if(isUndead(mob.kind)&&!night&&exposedToSky(world,(int)mob.x,(int)(mob.y+mobHeight(mob)),(int)mob.z)){
                if(mob.ageTicks%20==0)mob.damage(1);
                if(mob.state==Mob.State.DEAD)continue;
            }
            mob.tick(player.position.x,player.position.y,player.position.z,visible,dt);
            moveMob(world,mob,dt);
            specialCombat(world,mob,player,distance,visible);
            if(mob.state==Mob.State.ATTACK&&mob.attackCooldown==0&&distance<attackReach(mob)&&mob.kind!=Mob.Kind.CREEPER){
                player.takeDamage(mob.attackDamage());mob.attackCooldown=attackInterval(mob);
            }
        }
        mobs.removeIf(m->m.state==Mob.State.DEAD);
    }
    /** First-person melee ray test. Returns true when a creature was struck. */
    public boolean hit(double ox,double oy,double oz,double dx,double dy,double dz,double reach,float damage,Player player){
        Mob best=null;double bestAlong=reach+1;
        for(Mob mob:mobs){if(mob.state==Mob.State.DEAD)continue;double mx=mob.x-ox,my=mob.y+mobHeight(mob)*.5-oy,mz=mob.z-oz;double along=mx*dx+my*dy+mz*dz;if(along<0||along>reach||along>=bestAlong)continue;double px=mx-dx*along,py=my-dy*along,pz=mz-dz*along;double radius=mob.kind==Mob.Kind.ENDER_DRAGON?2.8:.72;if(px*px+py*py+pz*pz<=radius*radius){best=mob;bestAlong=along;}}
        if(best==null)return false;best.damage(damage);if(best.state==Mob.State.DEAD){for(ItemStack drop:lootTables.drops(best.kind,random,true))player.inventory.insert(drop);player.experienceSystem().addOrb(best.kind==Mob.Kind.ENDER_DRAGON?12000:5);}return true;
    }
    private void naturalSpawn(World world,Player player,float day){
        if(aliveCount()>=28)return;
        boolean night=day<.22f||day>.78f;
        int attempts=night?2:1;
        for(int i=0;i<attempts&&aliveCount()<28;i++){
            double angle=random.nextDouble()*Math.PI*2,dist=12+random.nextDouble()*18;
            int x=(int)Math.floor(player.position.x+Math.cos(angle)*dist),z=(int)Math.floor(player.position.z+Math.sin(angle)*dist);
            // Spawn coordinates are world coordinates, not limited to the original 8x8 spawn area.
            int y=surfaceY(world,x,z);if(y<1||y>=World.HEIGHT-3)continue;
            if(world.getBlock(x,y,z)==World.WATER&&world.getBlock(x,y+1,z)==World.WATER){if(random.nextInt(3)==0)add(new Mob(Mob.Kind.SQUID,x+.5,y,z+.5,++nextSeed));continue;}
            byte ground=world.getBlock(x,y-1,z);if(ground==World.WATER||ground==World.AIR||world.getBlock(x,y,z)!=World.AIR||world.getBlock(x,y+1,z)!=World.AIR)continue;
            Mob.Kind kind;
            if(night){int roll=random.nextInt(100);if(roll<28)kind=Mob.Kind.ZOMBIE;else if(roll<52)kind=Mob.Kind.SKELETON;else if(roll<72)kind=Mob.Kind.CREEPER;else if(roll<92)kind=Mob.Kind.SPIDER;else kind=Mob.Kind.ENDERMAN;
                if(lightAt(world,x,y,z)>7)continue;
            }else{int r=random.nextInt(100);kind=r<27?Mob.Kind.COW:r<47?Mob.Kind.PIG:r<69?Mob.Kind.SHEEP:r<87?Mob.Kind.CHICKEN:r<94?Mob.Kind.MOOSHROOM:Mob.Kind.VILLAGER;}
            if(distance2(player.position.x,player.position.z,x,z)<100)continue;
            add(new Mob(kind,x+.5,y,z+.5,++nextSeed));
        }
        // Silverfish emerge only in dark underground pockets rather than spawning on the surface.
        if(night&&aliveCount()<28&&random.nextInt(3)==0){int x=(int)player.position.x+random.nextInt(25)-12,z=(int)player.position.z+random.nextInt(25)-12,y=8+random.nextInt(16);if(world.getBlock(x,y,z)==World.AIR&&world.getBlock(x,y-1,z)==World.STONE&&world.getBlock(x,y+1,z)==World.STONE&&lightAt(world,x,y,z)==0)add(new Mob(Mob.Kind.SILVERFISH,x+.5,y,z+.5,++nextSeed));}
    }
    private void specialCombat(World world,Mob mob,Player player,double distance,boolean visible){
        switch(mob.kind){
            case CREEPER -> { if(visible&&distance<3.0){mob.fuseTicks++;if(mob.fuseTicks>=30){if(distance<4.0)player.takeDamage((float)(49.0*Math.max(.15,1.0-distance/4.0)));mob.damage(1000);}}else mob.fuseTicks=Math.max(0,mob.fuseTicks-2); }
            case SKELETON -> { if(visible&&distance>3&&distance<15&&mob.specialCooldown==0){player.takeDamage(3);mob.specialCooldown=40;} }
            case BLAZE -> { if(visible&&distance>3&&distance<18&&mob.specialCooldown==0){player.takeDamage(5);mob.specialCooldown=40;} }
            case GHAST -> { if(visible&&distance>7&&distance<25&&mob.specialCooldown==0){player.takeDamage(8);mob.specialCooldown=80;} }
            case SNOW_GOLEM -> { if(visible&&distance>3&&distance<12&&mob.specialCooldown==0){player.takeDamage(1);mob.specialCooldown=30;} }
            case ENDERMAN -> { if(visible&&distance<9&&mob.specialCooldown==0){double a=random.nextDouble()*Math.PI*2;mob.x=player.position.x+Math.cos(a)*(7+random.nextDouble()*4);mob.z=player.position.z+Math.sin(a)*(7+random.nextDouble()*4);mob.specialCooldown=100;} }
            case SQUID -> { if(distance<8&&world.getBlock((int)mob.x,(int)mob.y,(int)mob.z)==World.WATER){mob.vx+=(mob.x-player.position.x)*.04;mob.vz+=(mob.z-player.position.z)*.04;mob.vy=Math.sin(mob.ageTicks*.08)*.4;} }
            default -> { }
        }
    }
    private int surfaceY(World w,int x,int z){for(int y=World.HEIGHT-2;y>1;y--)if(w.getBlock(x,y,z)!=World.AIR&&w.getBlock(x,y,z)!=World.WATER)return y+1;return -1;}
    private int lightAt(World w,int x,int y,int z){int sky=15;for(int yy=y;yy<World.HEIGHT;yy++)if(w.getBlock(x,yy,z)!=World.AIR&&w.getBlock(x,yy,z)!=World.LEAVES){sky=0;break;}return sky;}
    private boolean exposedToSky(World w,int x,int y,int z){return lightAt(w,x,y,z)>0;}
    private boolean hasLineOfSight(World w,double ax,double ay,double az,double bx,double by,double bz){double dx=bx-ax,dy=by-ay,dz=bz-az;int steps=Math.max(1,(int)(Math.sqrt(dx*dx+dy*dy+dz*dz)*4));for(int i=1;i<steps;i++){double t=i/(double)steps;byte b=w.getBlock((int)Math.floor(ax+dx*t),(int)Math.floor(ay+dy*t),(int)Math.floor(az+dz*t));if(b!=World.AIR&&b!=World.WATER&&b!=World.LEAVES)return false;}return true;}
    private void moveMob(World w,Mob m,float dt){
        double speed=Math.sqrt(m.vx*m.vx+m.vz*m.vz);if(speed<.001)return;
        double nx=m.x+m.vx*dt,nz=m.z+m.vz*dt;int bx=(int)Math.floor(nx),bz=(int)Math.floor(nz),by=(int)Math.floor(m.y);
        boolean blocked=solid(w.getBlock(bx,by,bz))||solid(w.getBlock(bx,by+1,bz));
        int floor=(int)Math.floor(m.y-.1);
        boolean flying=m.kind==Mob.Kind.BLAZE||m.kind==Mob.Kind.GHAST||m.kind==Mob.Kind.ENDER_DRAGON;
        boolean edge=!flying&&(w.getBlock(bx,floor,bz)==World.AIR||w.getBlock(bx,floor,bz)==World.WATER);
        if(blocked||edge){m.vx=-m.vx*.55;m.vz=-m.vz*.55;m.state=Mob.State.WANDER;return;}
        m.x=nx;m.z=nz;
        if(m.kind!=Mob.Kind.BLAZE&&m.kind!=Mob.Kind.GHAST&&m.kind!=Mob.Kind.ENDER_DRAGON){
            byte below=w.getBlock((int)Math.floor(m.x),(int)Math.floor(m.y-.1),(int)Math.floor(m.z));
            if(below==World.AIR||below==World.WATER)m.y=Math.max(1,m.y-8*dt);else m.y=Math.floor(m.y);
        }
    }
    private boolean solid(byte b){return b!=World.AIR&&b!=World.WATER&&b!=World.LEAVES&&b!=World.GLASS;}
    private boolean isUndead(Mob.Kind k){return k==Mob.Kind.ZOMBIE||k==Mob.Kind.SKELETON;}
    private double mobHeight(Mob m){return switch(m.kind){case ENDER_DRAGON->4;case GHAST->2;case COW,MOOSHROOM->1.35;case ENDERMAN->2.7;default->1;};}
    private double attackReach(Mob m){return m.kind==Mob.Kind.ENDER_DRAGON?5:m.kind==Mob.Kind.SPIDER?2.2:1.8;}
    private int attackInterval(Mob m){return m.kind==Mob.Kind.CREEPER?40:m.kind==Mob.Kind.ENDER_DRAGON?12:20;}
    private double distance2(double x,double z,double a,double b){double dx=x-a,dz=z-b;return dx*dx+dz*dz;}
}
