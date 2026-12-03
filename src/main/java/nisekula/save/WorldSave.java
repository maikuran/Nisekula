package nisekula.save;

import nisekula.player.Player;
import nisekula.world.World;
import nisekula.gameplay.ItemStack;
import java.io.*;
import java.nio.file.*;
import java.util.zip.*;

/** Versioned, compressed, atomic HachiCraft world saves. */
public final class WorldSave {
    private static final int MAGIC=0x48435231;
    private WorldSave(){}
    public static void save(Path file,World world,Player player)throws IOException{
        Files.createDirectories(file.toAbsolutePath().getParent());Path tmp=file.resolveSibling(file.getFileName()+".tmp");
        try(DataOutputStream out=new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(tmp))))){
            out.writeInt(MAGIC);out.writeInt(5);out.writeLong(world.seed());out.writeInt(World.CHUNKS);out.writeInt(World.HEIGHT);
            out.writeFloat(player.position.x);out.writeFloat(player.position.y);out.writeFloat(player.position.z);out.writeFloat(player.yaw);out.writeFloat(player.pitch);out.writeFloat(player.health);out.writeFloat(player.hunger);out.writeBoolean(player.creative);out.writeInt(player.experienceSystem().total());out.writeInt(player.experienceSystem().level());out.writeInt(player.experienceSystem().progress());
            ItemStack[] inventory=player.inventory.snapshot();out.writeInt(inventory.length);for(ItemStack s:inventory){out.writeUTF(s.item());out.writeInt(s.count());out.writeInt(s.damage());out.writeInt(s.enchantmentLevel());}
            var effects=player.statusEffects().all();out.writeInt(effects.size());for(var effect:effects){out.writeUTF(effect.effect().name());out.writeInt(effect.amplifier());out.writeInt(effect.ticks());out.writeBoolean(effect.ambient());}
            for(int z=0;z<World.CHUNKS;z++)for(int x=0;x<World.CHUNKS;x++)out.write(world.chunkData(x,z));
            var streamed=world.streamedChunkSnapshot();out.writeInt(streamed.size());for(var entry:streamed.entrySet()){out.writeInt((int)(entry.getKey()>>32));out.writeInt((int)(long)entry.getKey());out.write(entry.getValue());}
        }
        try{Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    }
    public static boolean load(Path file,World world,Player player)throws IOException{
        if(!Files.exists(file))return false;
        try(DataInputStream in=new DataInputStream(new BufferedInputStream(new GZIPInputStream(Files.newInputStream(file))))){
            if(in.readInt()!=MAGIC)throw new IOException("Not a HachiCraft world (.hcr)");int version=in.readInt();if(version<1||version>5)throw new IOException("Unsupported HCR version: "+version);
            world.setSeed(in.readLong());if(in.readInt()!=World.CHUNKS||in.readInt()!=World.HEIGHT)throw new IOException("World dimensions do not match this build");
            player.position.set(in.readFloat(),in.readFloat(),in.readFloat());player.yaw=in.readFloat();player.pitch=in.readFloat();player.health=in.readFloat();player.hunger=in.readFloat();
            if(version>=2){player.creative=in.readBoolean();if(version>=3){int xpTotal=in.readInt(),xpLevel=in.readInt(),xpProgress=in.readInt();player.experienceSystem().restore(xpTotal,xpLevel,xpProgress);player.experienceLevel=xpLevel;}int slots=in.readInt();if(slots!=41)throw new IOException("Invalid inventory slot count");for(int i=0;i<slots;i++)player.inventory.set(i,new ItemStack(in.readUTF(),in.readInt(),in.readInt(),in.readInt()));if(version>=4){player.statusEffects().clear();int effects=in.readInt();if(effects<0||effects>nisekula.gameplay.StatusEffects.Effect.values().length)throw new IOException("Invalid status effect count");for(int i=0;i<effects;i++){try{var effect=nisekula.gameplay.StatusEffects.Effect.valueOf(in.readUTF());int amplifier=in.readInt(),ticks=in.readInt();boolean ambient=in.readBoolean();if(ticks>0)player.statusEffects().apply(effect,ticks,amplifier,ambient);}catch(IllegalArgumentException invalid){throw new IOException("Invalid saved status effect",invalid);}}}}
            byte[] data=new byte[16*World.HEIGHT*16];for(int z=0;z<World.CHUNKS;z++)for(int x=0;x<World.CHUNKS;x++){in.readFully(data);world.setChunkData(x,z,data.clone());}
            if(version>=5){int count=in.readInt();if(count<0||count>100000)throw new IOException("Invalid streamed chunk count");for(int i=0;i<count;i++){int cx=in.readInt(),cz=in.readInt();in.readFully(data);world.setStreamedChunkData(cx,cz,data);}}
        }
        world.rebuildAll();return true;
    }
}
