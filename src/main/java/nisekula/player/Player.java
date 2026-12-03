package nisekula.player;

import nisekula.world.World;
import org.joml.Vector3f;
import nisekula.gameplay.Inventory;

public final class Player {
    public final Vector3f position = new Vector3f(World.SIZE/2f, 42, World.SIZE/2f);
    public final Inventory inventory = new Inventory();
    private final nisekula.gameplay.Experience experienceSystem = new nisekula.gameplay.Experience();
    public nisekula.gameplay.Experience experienceSystem(){return experienceSystem;}
    public float exhaustion=0, experience=0;
    public int experienceLevel=0;
    private float survivalClock=0, regenerationClock=0,statusClock=0;
    private int poisonClock=0, effectClock=0;
    private float fallStartY=Float.NaN;
    private boolean dead=false;
    private final nisekula.gameplay.StatusEffects statusEffects=new nisekula.gameplay.StatusEffects();
    public nisekula.gameplay.StatusEffects statusEffects(){return statusEffects;}
    public float movementMultiplier(){return (statusEffects.has(nisekula.gameplay.StatusEffects.Effect.SPEED)?1.2f+0.2f*statusEffects.amplifier(nisekula.gameplay.StatusEffects.Effect.SPEED):1f)*(statusEffects.has(nisekula.gameplay.StatusEffects.Effect.SLOWNESS)?Math.max(.1f,1f-.15f*(statusEffects.amplifier(nisekula.gameplay.StatusEffects.Effect.SLOWNESS)+1)):1f);}
    public boolean drinkPotion(String id){var payload=nisekula.gameplay.PotionSystem.payload(id);if(payload.isEmpty())return false;var p=payload.get();if(p.effect()==nisekula.gameplay.StatusEffects.Effect.INSTANT_HEALTH){health=Math.min(20,health+4*(p.amplifier()+1));return true;}if(p.effect()==nisekula.gameplay.StatusEffects.Effect.INSTANT_DAMAGE){takeDamage(6*(p.amplifier()+1));return true;}statusEffects.apply(p.effect(),p.durationTicks(),p.amplifier(),false);return true;}
    public float yaw=0, pitch=0, velocityY=0;
    public boolean onGround=false;
    public float health=20, hunger=20;
    public boolean creative=false;
    public boolean dead(){return dead;}
    public int armorPoints(){
        int points=0;
        int[][] values={{1,3,2,1},{2,5,3,1},{2,5,4,1},{2,6,5,2},{3,8,6,3}};
        for(int i=36;i<=39;i++){
            var stack=inventory.get(i);if(stack.empty())continue;String id=stack.item();
            int material=id.startsWith("leather_")?0:id.startsWith("gold_")?1:id.startsWith("chainmail_")?2:id.startsWith("iron_")?3:id.startsWith("diamond_")?4:-1;
            if(material<0)continue;
            int piece=id.endsWith("_helmet")?0:id.endsWith("_chestplate")?1:id.endsWith("_leggings")?2:id.endsWith("_boots")?3:-1;
            if(piece>=0)points+=values[material][piece];
        }
        return points;
    }
    public void respawn(){health=20;hunger=20;exhaustion=0;velocityY=0;position.set(World.SIZE/2f,45,World.SIZE/2f);dead=false;fallStartY=Float.NaN;statusEffects.clear();poisonClock=0;effectClock=0;}
    public Vector3f eye(){return new Vector3f(position.x,position.y+1.62f,position.z);}
    public Vector3f direction(){float cp=(float)Math.cos(pitch);return new Vector3f((float)Math.sin(yaw)*cp,(float)Math.sin(pitch),(float)-Math.cos(yaw)*cp).normalize();}
    public void move(World world,float dx,float dz){if(dead)return;float nx=position.x+dx;if(!collides(world,nx,position.y,position.z))position.x=nx;float nz=position.z+dz;if(!collides(world,position.x,position.y,nz))position.z=nz;}
    public void tick(World world,float dt){
        if(creative||dead){velocityY=0;return;}
        velocityY-=24f*dt;float ny=position.y+velocityY*dt;
        if(collides(world,position.x,ny,position.z)){
            if(velocityY<0){onGround=true;if(!Float.isNaN(fallStartY)){float distance=fallStartY-position.y;if(distance>3f)takeDamage((float)Math.floor(distance-3f));fallStartY=Float.NaN;}}
            velocityY=0;
        }else{if(velocityY<0&&Float.isNaN(fallStartY))fallStartY=position.y;position.y=ny;onGround=false;}
        if(position.y< -5)takeDamage(1000);
    }
    public void survivalTick(float dt){
        if(creative||dead)return;
        statusClock+=dt*20f;
        while(statusClock>=1f){
            statusClock-=1f;statusEffects.tick();
            if(statusEffects.has(nisekula.gameplay.StatusEffects.Effect.POISON)&&++poisonClock>=25){if(health>1)takeDamage(1);poisonClock=0;}else if(!statusEffects.has(nisekula.gameplay.StatusEffects.Effect.POISON))poisonClock=0;
            if(statusEffects.has(nisekula.gameplay.StatusEffects.Effect.REGENERATION)&&++effectClock>=50){health=Math.min(20,health+1);effectClock=0;}else if(!statusEffects.has(nisekula.gameplay.StatusEffects.Effect.REGENERATION))effectClock=0;
        }
        if(hunger>0){exhaustion+=dt*0.012f;if(exhaustion>=4f){exhaustion-=4f;hunger=Math.max(0,hunger-1);}}
        if(hunger>=18&&health<20){regenerationClock+=dt;if(regenerationClock>=4){health=Math.min(20,health+1);regenerationClock=0;hunger=Math.max(0,hunger-1);}}
        else if(hunger<=0){regenerationClock+=dt;if(regenerationClock>=4){takeDamage(1);regenerationClock=0;}}
    }
    public void addExperience(float amount){if(amount<=0)return;experience+=amount;experienceSystem.addOrb(Math.max(1,Math.round(amount)));experienceLevel=experienceSystem.level();}
    public void takeDamage(float amount){
        if(creative||dead||amount<=0)return;
        int protection=0;for(int i=36;i<=39;i++){var stack=inventory.get(i);if(!stack.empty())protection+=stack.enchantmentLevel();}
        float reduced=nisekula.gameplay.Combat.applyArmor(amount,armorPoints(),protection);
        if(statusEffects.has(nisekula.gameplay.StatusEffects.Effect.RESISTANCE))reduced*=Math.max(.2f,1f-.2f*(statusEffects.amplifier(nisekula.gameplay.StatusEffects.Effect.RESISTANCE)+1));
        health=Math.max(0,health-reduced);
        for(int i=36;i<=39;i++){
            var stack=inventory.get(i);if(stack.empty())continue;String id=stack.item();
            int durability=id.startsWith("diamond_")?500:id.startsWith("iron_")||id.startsWith("chainmail_")?200:id.startsWith("gold_")?100:80;
            stack.damage(1,durability);if(stack.empty())inventory.set(i,nisekula.gameplay.ItemStack.EMPTY);
        }
        if(health<=0)dead=true;
    }
    public boolean collides(World w,float x,float y,float z){float r=.29f;int minX=(int)Math.floor(x-r),maxX=(int)Math.floor(x+r),minY=(int)Math.floor(y),maxY=(int)Math.floor(y+1.78f),minZ=(int)Math.floor(z-r),maxZ=(int)Math.floor(z+r);for(int bx=minX;bx<=maxX;bx++)for(int by=minY;by<=maxY;by++)for(int bz=minZ;bz<=maxZ;bz++)if(solid(w.getBlock(bx,by,bz)))return true;return false;}
    private boolean solid(byte b){return b!=World.AIR&&b!=World.WATER&&b!=World.LEAVES&&b!=World.GLASS;}
}
