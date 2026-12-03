package nisekula;

import nisekula.engine.ShaderProgram;
import nisekula.player.Player;
import nisekula.render.TextureAtlas;
import nisekula.render.UiRenderer;
import nisekula.save.WorldSave;
import nisekula.world.World;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import java.nio.file.Path;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.system.MemoryUtil.NULL;

public final class Main {
    private long window;
    private int width=1280,height=720;
    private final boolean[] keys=new boolean[GLFW_KEY_LAST+1];
    private boolean leftDown,rightDown,inventory=false,debug=false,cursorCaptured=true,firstMouse=true;
    private boolean menuClick=false;
    private int screen=0; // 0 title, 1 game, 2 options
    private double lastMouseX,lastMouseY;
    private double lastTime;
    private float miningTimer=0,dayTime=0;
    private int selected=0;
    private nisekula.gameplay.ItemStack cursorStack=nisekula.gameplay.ItemStack.EMPTY;
    private final nisekula.gameplay.CraftingGrid handCrafting=new nisekula.gameplay.CraftingGrid(2,2,new nisekula.gameplay.RecipeBook());
    private final nisekula.gameplay.CraftingGrid workbenchCrafting=new nisekula.gameplay.CraftingGrid(3,3,new nisekula.gameplay.RecipeBook());
    private boolean workbenchOpen=false;
    private nisekula.gameplay.CraftingGrid activeCrafting(){return workbenchOpen?workbenchCrafting:handCrafting;}
    private final byte[] hotbar={World.GRASS,World.DIRT,World.STONE,World.PLANKS,World.LOG,World.LEAVES,World.SAND,World.COBBLE,World.GLASS};
    private World world;
    private final Player player=new Player();
    private nisekula.gameplay.MobSimulation mobSimulation=new nisekula.gameplay.MobSimulation(System.nanoTime());
    private ShaderProgram shader;
    private TextureAtlas atlas;
    private nisekula.render.ItemAtlas itemAtlas;
    private nisekula.render.MobRenderer mobRenderer;
    private UiRenderer ui;
    private Path savePath=Path.of("saves","HachiCraftWorld.hcr");

    public static void main(String[] args){new Main().run();}
    private void run(){
        initWindow();
        try{
            GL.createCapabilities();glEnable(GL_DEPTH_TEST);glDisable(GL_CULL_FACE);glClearDepth(1.0);
            shader=new ShaderProgram("src/main/resources/assets/hachicraft/shaders/world.vert","src/main/resources/assets/hachicraft/shaders/world.frag");
            atlas=new TextureAtlas("src/main/resources/assets/hachicraft/textures/blocks/atlas.png");
            itemAtlas=new nisekula.render.ItemAtlas("src/main/resources/assets/hachicraft/textures/items/atlas.png","src/main/resources/assets/hachicraft/textures/items/atlas-index.txt");
            mobRenderer=new nisekula.render.MobRenderer();
            ui=new UiRenderer("src/main/resources/assets/hachicraft/shaders/ui.vert","src/main/resources/assets/hachicraft/shaders/ui.frag");
            world=new World(System.nanoTime());
            mobSimulation=new nisekula.gameplay.MobSimulation(world.seed());
            player.inventory.set(27,new nisekula.gameplay.ItemStack("dirt",32));player.inventory.set(28,new nisekula.gameplay.ItemStack("wooden_pickaxe",1));player.inventory.set(29,new nisekula.gameplay.ItemStack("apple",3));
            try{if(WorldSave.load(savePath,world,player))System.out.println("Loaded world: "+savePath);}catch(Exception e){System.err.println("World load failed; creating a fresh world: "+e.getMessage());}
            loop();
        }catch(Exception e){e.printStackTrace();}
        finally{if(world!=null)world.delete();if(atlas!=null)atlas.delete();if(itemAtlas!=null)itemAtlas.delete();if(mobRenderer!=null)mobRenderer.delete();if(shader!=null)shader.delete();if(ui!=null)ui.delete();glfwDestroyWindow(window);glfwTerminate();glfwSetErrorCallback(null).free();}
    }
    private void initWindow(){
        GLFWErrorCallback.createPrint(System.err).set();if(!glfwInit())throw new IllegalStateException("GLFW initialization failed");
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR,3);glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR,3);glfwWindowHint(GLFW_OPENGL_PROFILE,GLFW_OPENGL_CORE_PROFILE);glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT,GLFW_TRUE);glfwWindowHint(GLFW_RESIZABLE,GLFW_TRUE);
        window=glfwCreateWindow(width,height,"HachiCraft Java Edition",NULL,NULL);if(window==NULL)throw new IllegalStateException("Could not create OpenGL 3.3 window");
        glfwMakeContextCurrent(window);glfwSwapInterval(1);glfwSetInputMode(window,GLFW_CURSOR,GLFW_CURSOR_NORMAL);cursorCaptured=false;
        glfwSetFramebufferSizeCallback(window,(w,ww,hh)->{width=Math.max(1,ww);height=Math.max(1,hh);glViewport(0,0,width,height);});
        glfwSetKeyCallback(window,(w,key,scancode,action,mods)->{if(key>=0&&key<keys.length){if(action==GLFW_PRESS)keys[key]=true;else if(action==GLFW_RELEASE)keys[key]=false;}if(action==GLFW_PRESS){if(key==GLFW_KEY_ESCAPE){if(screen==1){screen=0;cursorCaptured=false;glfwSetInputMode(window,GLFW_CURSOR,GLFW_CURSOR_NORMAL);save();}else if(screen==2)screen=0;else glfwSetWindowShouldClose(window,true);}if(screen==1){if(key==GLFW_KEY_E){inventory=!inventory;if(!inventory)workbenchOpen=false;glfwSetInputMode(window,GLFW_CURSOR,inventory?GLFW_CURSOR_NORMAL:GLFW_CURSOR_DISABLED);cursorCaptured=!inventory;firstMouse=true;}if(key==GLFW_KEY_F3)debug=!debug;if(key==GLFW_KEY_C)player.creative=!player.creative;if(key==GLFW_KEY_F2)save();if(key>=GLFW_KEY_1&&key<=GLFW_KEY_9)selected=key-GLFW_KEY_1;}}});
        glfwSetMouseButtonCallback(window,(w,button,action,mods)->{if(button==GLFW_MOUSE_BUTTON_LEFT){leftDown=action!=GLFW_RELEASE;if(action==GLFW_PRESS&&!cursorCaptured)menuClick=true;}if(button==GLFW_MOUSE_BUTTON_RIGHT&&action==GLFW_PRESS)rightDown=true;});
        glfwSetScrollCallback(window,(w,xoff,yoff)->{selected=(selected+(yoff>0?8:1))%9;});
        glfwSetCursorPosCallback(window,(w,x,y)->{if(!cursorCaptured)return;if(firstMouse){lastMouseX=x;lastMouseY=y;firstMouse=false;}float dx=(float)(x-lastMouseX),dy=(float)(lastMouseY-y);lastMouseX=x;lastMouseY=y;player.yaw+=dx*0.0025f;player.pitch=Math.max(-1.54f,Math.min(1.54f,player.pitch+dy*0.0025f));});
    }
    private void loop(){lastTime=glfwGetTime();while(!glfwWindowShouldClose(window)){
        double now=glfwGetTime();float dt=(float)Math.min(0.05,now-lastTime);lastTime=now;update(dt);render();glfwSwapBuffers(window);glfwPollEvents();
    }save();}
    private void update(float dt){
        dayTime=(dayTime+dt*0.012f)%1f;
        if(screen==1&&player.dead()){if(keys[GLFW_KEY_R]){player.respawn();keys[GLFW_KEY_R]=false;}}else if(screen==1&&!player.creative)player.survivalTick(dt);
        if(screen!=1){if(screen==0){if(menuClick){double[] mx={0},my={0};glfwGetCursorPos(window,mx,my);float x=(float)mx[0],y=(float)my[1];int cx=width/2;if(buttonHit(x,y,cx-145,height/2-12,290,42)){screen=1;cursorCaptured=true;glfwSetInputMode(window,GLFW_CURSOR,GLFW_CURSOR_DISABLED);firstMouse=true;}else if(buttonHit(x,y,cx-145,height/2+40,290,42)){if(world!=null)world.delete();world=new World(System.nanoTime());mobSimulation=new nisekula.gameplay.MobSimulation(world.seed());player.position.set(World.SIZE/2f,44,World.SIZE/2f);player.health=20;player.hunger=20;for(int i=0;i<41;i++)player.inventory.set(i,nisekula.gameplay.ItemStack.EMPTY);player.inventory.set(27,new nisekula.gameplay.ItemStack("dirt",32));player.inventory.set(28,new nisekula.gameplay.ItemStack("wooden_pickaxe",1));player.inventory.set(29,new nisekula.gameplay.ItemStack("apple",3));savePath=Path.of("saves","HachiCraftWorld.hcr");screen=1;cursorCaptured=true;glfwSetInputMode(window,GLFW_CURSOR,GLFW_CURSOR_DISABLED);firstMouse=true;}else if(buttonHit(x,y,cx-145,height/2+92,290,42))screen=2;else if(buttonHit(x,y,cx-145,height/2+144,290,42))glfwSetWindowShouldClose(window,true);} }else if(menuClick){screen=0;}menuClick=false;return;}
        if(player.dead()){menuClick=false;return;}
        mobSimulation.tick(world,player,dt,dayTime);
        if(inventory&&menuClick){double[] mx={0},my={0};glfwGetCursorPos(window,mx,my);handleInventoryClick((float)mx[0],(float)my[1]);menuClick=false;}

        float speed=(keys[GLFW_KEY_LEFT_CONTROL]?8.0f:5.0f)*player.movementMultiplier()*dt;
        Vector3f forward=new Vector3f((float)Math.sin(player.yaw),0,(float)-Math.cos(player.yaw));Vector3f right=new Vector3f((float)Math.cos(player.yaw),0,(float)Math.sin(player.yaw));
        float dx=0,dz=0;if(keys[GLFW_KEY_W]){dx+=forward.x;dz+=forward.z;}if(keys[GLFW_KEY_S]){dx-=forward.x;dz-=forward.z;}if(keys[GLFW_KEY_D]){dx+=right.x;dz+=right.z;}if(keys[GLFW_KEY_A]){dx-=right.x;dz-=right.z;}
        float len=(float)Math.sqrt(dx*dx+dz*dz);if(len>0)player.move(world,dx/len*speed,dz/len*speed);
        if(player.creative){if(keys[GLFW_KEY_SPACE])player.position.y+=speed;if(keys[GLFW_KEY_LEFT_SHIFT])player.position.y-=speed;}
        else{if(keys[GLFW_KEY_SPACE]&&player.onGround){player.velocityY=8.5f;player.onGround=false;}player.tick(world,dt);}
        if(rightDown){rightDown=false;if(cursorCaptured&&!inventory){nisekula.gameplay.ItemStack held=player.inventory.get(27+selected);if(held.item().endsWith("_potion")&&player.drinkPotion(held.item())){if(!player.creative)held.remove(1);}else{BlockHit hit=raycast(5.5f);if(hit!=null&&world.getBlock(hit.x,hit.y,hit.z)==World.CRAFTING_TABLE){workbenchOpen=true;inventory=true;cursorCaptured=false;glfwSetInputMode(window,GLFW_CURSOR,GLFW_CURSOR_NORMAL);}else if(hit!=null){int x=hit.x+hit.nx,y=hit.y+hit.ny,z=hit.z+hit.nz;byte b=itemToBlock(held.item());if(b!=World.AIR&&held.count()>0&&world.getBlock(x,y,z)==World.AIR&&!player.collides(world,x+.5f,y,z+.5f)){world.setBlock(x,y,z,b);if(!player.creative)held.remove(1);}}}}}
        miningTimer-=dt;if(cursorCaptured&&!inventory&&leftDown&&miningTimer<=0){Vector3f eye=player.eye(),look=player.direction();float attack=4f;nisekula.gameplay.ItemStack weapon=player.inventory.get(27+selected);if(weapon.item().endsWith("_sword"))attack=weapon.item().startsWith("diamond")?7f:weapon.item().startsWith("iron")?6f:weapon.item().startsWith("stone")?5f:4f;if(!mobSimulation.hit(eye.x,eye.y,eye.z,look.x,look.y,look.z,5.5,attack,player)){BlockHit hit=raycast(5.5f);if(hit!=null){byte mined=world.getBlock(hit.x,hit.y,hit.z);world.setBlock(hit.x,hit.y,hit.z,World.AIR);if(!player.creative){String drop=blockDrop(mined);if(!drop.equals("air"))player.inventory.insert(new nisekula.gameplay.ItemStack(drop,1));}}}miningTimer=.16f;}
    }
    private record BlockHit(int x,int y,int z,int nx,int ny,int nz){}
    private BlockHit raycast(float range){Vector3f o=player.eye(),d=player.direction();int px=(int)Math.floor(o.x),py=(int)Math.floor(o.y),pz=(int)Math.floor(o.z),lastX=0,lastY=0,lastZ=0;
        for(float t=0;t<range;t+=.035f){int x=(int)Math.floor(o.x+d.x*t),y=(int)Math.floor(o.y+d.y*t),z=(int)Math.floor(o.z+d.z*t);if(x!=px||y!=py||z!=pz){lastX=px-x;lastY=py-y;lastZ=pz-z;px=x;py=y;pz=z;}byte b=world.getBlock(x,y,z);if(b!=World.AIR&&b!=World.WATER)return new BlockHit(x,y,z,lastX,lastY,lastZ);}return null;}
    private void render(){
        float sun=(float)(.5+.5*Math.sin(dayTime*Math.PI*2-Math.PI/2));float sky=.10f+.38f*sun;
        glClearColor(.18f*sun+.025f,.30f*sun+.035f,.48f*sun+.055f,1);glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT);
        Vector3f eye,dir,camera;
        if(screen==1){eye=player.eye();dir=player.direction();camera=new Vector3f(eye);}else{float t=(float)glfwGetTime()*.055f;camera=new Vector3f(World.SIZE*.50f+(float)Math.sin(t)*48f,43f+(float)Math.sin(t*.7f)*3f,World.SIZE*.50f+(float)Math.cos(t)*48f);Vector3f target=new Vector3f(World.SIZE*.50f,23,World.SIZE*.50f);dir=target.sub(camera,new Vector3f()).normalize();eye=new Vector3f(camera);}

        Matrix4f projection=new Matrix4f().perspective((float)Math.toRadians(70),(float)width/height,.05f,220f);
        Matrix4f view=new Matrix4f().lookAt(camera,new Vector3f(camera).add(dir),new Vector3f(0,1,0));
        shader.use();shader.matrix("projection",projection);shader.matrix("view",view);shader.scalar("dayLight",.42f+.58f*sun);shader.integer("atlas",0);glActiveTexture(GL_TEXTURE0);atlas.bind();world.render(player.position.x,player.position.z);mobRenderer.render(mobSimulation.mobs());
        renderUi();
    }
    private void renderUi(){ui.begin(width,height);
        if(screen!=1){ui.rect(0,0,width,height,.025f,.045f,.065f,.38f);ui.rect(0,height*.68f,width,height*.32f,.025f,.035f,.045f,.42f);ui.centered("HACHICRAFT",width/2f,height*.20f,8,1f,.91f,.66f,1);ui.centered("JAVA EDITION",width/2f,height*.20f+70,2.2f,.88f,.94f,1,1);if(screen==0){menuButton(width/2-145,height/2-12,290,42,"SINGLEPLAYER",0);menuButton(width/2-145,height/2+40,290,42,"NEW WORLD",1);menuButton(width/2-145,height/2+92,290,42,"OPTIONS",2);menuButton(width/2-145,height/2+144,290,42,"QUIT GAME",3);ui.centered("A NEW WORLD AWAITS",width/2f,height-42,1.5f,.85f,.9f,.95f,.9f);}else{ui.centered("OPTIONS",width/2f,height/2f-40,4,1,1,1,1);menuButton(width/2-145,height/2+20,290,42,"BACK",0);}ui.end();return;}
        int cx=width/2,cy=height/2;
        ui.rect(cx-9,cy-1,18,2,1,1,1,.85f);ui.rect(cx-1,cy-9,2,18,1,1,1,.85f);
        int baseX=width/2-9*22,baseY=height-58;
        ui.rect(baseX-5,baseY-5,9*44+10,48,.035f,.035f,.045f,.78f);
        for(int i=0;i<9;i++){float c=i==selected?.85f:.27f;ui.rect(baseX+i*44,baseY,40,38,c,c,c,i==selected?1:.9f);ui.rect(baseX+i*44+2,baseY+2,36,34,.10f,.11f,.12f,1);nisekula.gameplay.ItemStack stack=player.inventory.get(27+i);if(!stack.empty()){itemAtlas.draw(ui,stack.item(),baseX+i*44+6,baseY+5,26);ui.text(Integer.toString(stack.count()),baseX+i*44+27,baseY+26,1,.95f,.95f,.95f,1);}}
        if(!inventory&&!player.dead())renderFirstPersonEquipment();
        // Compact hearts and hunger pips; each half-heart is represented by a narrow segment.
        for(int i=0;i<10;i++){float fill=Math.max(0,Math.min(1,(player.health-i*2)/2));ui.rect(18+i*18,height-36,14,9,.24f,.08f,.09f,1);if(fill>0)ui.rect(18+i*18,height-36,14*fill,9,.88f,.17f,.22f,1);float food=Math.max(0,Math.min(1,(player.hunger-i*2)/2));ui.rect(width-198+i*18,height-36,14,9,.20f,.15f,.08f,1);if(food>0)ui.rect(width-198+i*18,height-36,14*food,9,.88f,.65f,.20f,1);}
        if(inventory){ui.rect(width/2-310,height/2-175,620,350,.035f,.045f,.055f,.96f);ui.rect(width/2-302,height/2-167,604,334,.20f,.23f,.25f,.96f);ui.text("INVENTORY",width/2-285,height/2-150,2,1,1,1,1);for(int r=0;r<3;r++)for(int c=0;c<9;c++){int slot=r*9+c;int sx=width/2-290+c*39,sy=height/2-118+r*39;ui.rect(sx,sy,34,34,.10f,.12f,.13f,1);nisekula.gameplay.ItemStack stack=player.inventory.get(slot);if(!stack.empty()){itemAtlas.draw(ui,stack.item(),sx+4,sy+4,26);ui.text(Integer.toString(stack.count()),sx+23,sy+24,1,.95f,.95f,.95f,1);}}ui.text("HOTBAR",width/2-285,height/2+18,1.4f,.9f,.9f,.9f,1);for(int c=0;c<9;c++){int slot=27+c,sx=width/2-290+c*39,sy=height/2+42;ui.rect(sx,sy,34,34,.10f,.12f,.13f,1);nisekula.gameplay.ItemStack stack=player.inventory.get(slot);if(!stack.empty()){itemAtlas.draw(ui,stack.item(),sx+4,sy+4,26);ui.text(Integer.toString(stack.count()),sx+23,sy+24,1,.95f,.95f,.95f,1);}}ui.text(workbenchOpen?"CRAFTING TABLE 3x3":"CRAFTING 2x2",width/2+92,height/2-116,1.25f,.9f,.92f,.95f,1);for(int r=0;r<(workbenchOpen?3:2);r++)for(int c=0;c<(workbenchOpen?3:2);c++){int gw=workbenchOpen?3:2,sx=width/2+92+c*39,sy=height/2-(workbenchOpen?105:82)+r*39;ui.rect(sx,sy,34,34,.10f,.12f,.13f,1);var part=activeCrafting().get(r*gw+c);if(!part.empty()){itemAtlas.draw(ui,part.item(),sx+4,sy+4,26);ui.text(Integer.toString(part.count()),sx+23,sy+24,1,.95f,.95f,.95f,1);}}ui.text("=>",width/2+(workbenchOpen?214:174),height/2-38,1.6f,.9f,.9f,.9f,1);ui.rect(width/2+(workbenchOpen?230:190),height/2-43,38,38,.16f,.19f,.21f,1);var preview=activeCrafting().preview();if(preview.isPresent()){var out=preview.get();itemAtlas.draw(ui,out.item(),width/2+(workbenchOpen?236:196),height/2-39,26);ui.text(Integer.toString(out.count()),width/2+(workbenchOpen?257:217),height/2-19,1,.95f,.95f,.95f,1);}ui.text("ARMOR",width/2-285,height/2+91,1.1f,.9f,.9f,.9f,1);for(int a=0;a<4;a++){int sx=width/2-205+a*39,sy=height/2+88;ui.rect(sx,sy,34,34,.10f,.12f,.13f,1);var armor=player.inventory.get(36+a);if(!armor.empty()){itemAtlas.draw(ui,armor.item(),sx+4,sy+4,26);}}ui.text("E - CLOSE",width/2-285,height/2+145,1.2f,.8f,.85f,.9f,1);}
        if(player.dead()){ui.rect(0,0,width,height,0.12f,0.015f,0.02f,.72f);ui.centered("YOU DIED",width/2f,height/2f-28,5,1f,.22f,.18f,1);ui.centered("PRESS R TO RESPAWN",width/2f,height/2f+24,1.8f,1f,1f,1f,1);}
        if(debug){ui.rect(12,12,250,54,.01f,.02f,.025f,.78f);ui.rect(20,22,80,3,.2f,.85f,.45f,1);ui.rect(20,34,120,3,.8f,.8f,.8f,1);ui.rect(20,46,Math.min(210,player.position.x),3,.3f,.6f,.9f,1);}
        ui.end();
    }
    private void renderFirstPersonEquipment(){
        nisekula.gameplay.ItemStack held=player.inventory.get(27+selected);
        float bob=(float)Math.sin(glfwGetTime()*7.5)*2.2f;
        float swing=leftDown?12f:0f;
        float ax=width-218, ay=height-190+bob+swing;
        // First-person sleeve and hand: layered pixel rectangles, with the sleeve colour
        // changing to match the equipped chest armour.
        float sr=.48f,sg=.31f,sb=.20f;
        var chest=player.inventory.get(37);
        if(!chest.empty()){String id=chest.item();if(id.startsWith("iron_")){sr=.58f;sg=.62f;sb=.66f;}else if(id.startsWith("diamond_")){sr=.20f;sg=.78f;sb=.78f;}else if(id.startsWith("gold_")){sr=.88f;sg=.67f;sb=.18f;}else if(id.startsWith("chainmail_")){sr=.43f;sg=.48f;sb=.52f;}else if(id.startsWith("leather_")){sr=.48f;sg=.25f;sb=.12f;}}
        ui.rect(ax+34,ay+62,68,92,sr*.72f,sg*.72f,sb*.72f,1);
        ui.rect(ax+42,ay+54,60,84,sr,sg,sb,1);
        ui.rect(ax+48,ay+58,48,70,sr*1.12f,sg*1.12f,sb*1.12f,1);
        ui.rect(ax+58,ay+16,42,54,.68f,.43f,.29f,1);
        ui.rect(ax+64,ay+12,34,42,.78f,.55f,.39f,1);
        ui.rect(ax+72,ay+20,8,8,.91f,.69f,.50f,1);
        if(!held.empty()){
            // The held sprite is sampled from the same nearest-neighbour UV item atlas
            // used by the inventory, so tools and blocks keep their authored pixel art.
            ui.rect(ax-7,ay-5,82,82,.035f,.035f,.04f,.28f);
            itemAtlas.draw(ui,held.item(),ax+1,ay+3,68);
            if(held.isDamageable()){float durability=Math.max(0,1-held.damage()/500f);ui.rect(ax+4,ay+74,62,4,.12f,.08f,.07f,1);ui.rect(ax+4,ay+74,62*durability,4,.24f+.55f*durability,.78f*durability,.18f,1);}
        }
        // Equipped armour is visible as a compact worn-gear readout as well as working
        // in Player.armorPoints()/damage reduction.
        int gearX=18;
        for(int i=0;i<4;i++){var armor=player.inventory.get(36+i);if(armor.empty())continue;ui.rect(gearX-3,18,34,34,.025f,.035f,.045f,.78f);itemAtlas.draw(ui,armor.item(),gearX,21,28);gearX+=38;}
        if(player.armorPoints()>0)ui.text("ARMOR "+player.armorPoints(),18,58,1.15f,.83f,.88f,.92f,.95f);
    }
    private boolean buttonHit(float x,float y,float bx,float by,float bw,float bh){return x>=bx&&x<=bx+bw&&y>=by&&y<=by+bh;}
    private void menuButton(float x,float y,float w,float h,String label,int index){double[] mx={0},my={0};glfwGetCursorPos(window,mx,my);boolean hover=buttonHit((float)mx[0],(float)my[1],x,y,w,h);ui.rect(x,y,w,h,hover?.36f:.12f,hover?.43f:.15f,hover?.48f:.19f,.94f);ui.rect(x+2,y+2,w-4,h-4,hover?.22f:.12f,.25f,.29f,.96f);ui.centered(label,x+w/2,y+h/2-5,1.8f,hover?1f:.86f,hover?1f:.91f,hover?1f:.96f,1);}
    private void handleInventoryClick(float mx,float my){int slot=-1;for(int r=0;r<3;r++)for(int c=0;c<9;c++){float x=width/2f-290+c*39,y=height/2f-118+r*39;if(buttonHit(mx,my,x,y,34,34))slot=r*9+c;}for(int c=0;c<9;c++){float x=width/2f-290+c*39,y=height/2f+42;if(buttonHit(mx,my,x,y,34,34))slot=27+c;}for(int a=0;a<4;a++){float x=width/2f-205+a*39,y=height/2f+88;if(buttonHit(mx,my,x,y,34,34))slot=36+a;}if(slot>=0){nisekula.gameplay.ItemStack target=player.inventory.get(slot);player.inventory.set(slot,cursorStack);cursorStack=target;return;}
        for(int r=0;r<(workbenchOpen?3:2);r++)for(int c=0;c<(workbenchOpen?3:2);c++){int gw=workbenchOpen?3:2;float x=width/2f+92+c*39,y=height/2f-(workbenchOpen?105:82)+r*39;if(buttonHit(mx,my,x,y,34,34)){nisekula.gameplay.ItemStack target=activeCrafting().get(r*gw+c);activeCrafting().set(r*gw+c,cursorStack);cursorStack=target;return;}}
        if(buttonHit(mx,my,width/2f+(workbenchOpen?230:190),height/2f-43,38,38)){var preview=activeCrafting().preview();if(preview.isPresent()){var p=preview.get();boolean canTake=cursorStack.empty()||(cursorStack.sameKind(p)&&cursorStack.count()+p.count()<=cursorStack.maxStack())||player.inventory.hasSpace(p.item());if(canTake){var result=activeCrafting().takeResult();if(result.isPresent()){var crafted=result.get();if(cursorStack.empty())cursorStack=crafted;else if(cursorStack.sameKind(crafted))cursorStack.add(crafted.count());else player.inventory.insert(crafted);}}}}
    }
    private byte itemToBlock(String item){return switch(item){case "grass"->World.GRASS;case "dirt"->World.DIRT;case "stone"->World.STONE;case "planks"->World.PLANKS;case "log"->World.LOG;case "leaves"->World.LEAVES;case "sand"->World.SAND;case "cobblestone"->World.COBBLE;case "glass"->World.GLASS;case "bricks"->World.BRICKS;case "sandstone"->World.SANDSTONE;case "lapis_block"->World.LAPIS_BLOCK;case "obsidian"->World.OBSIDIAN;case "netherrack"->World.NETHERRACK;case "soul_sand"->World.SOUL_SAND;case "glowstone"->World.GLOWSTONE;case "ice"->World.ICE;case "clay"->World.CLAY;case "mossy_cobblestone"->World.MOSSY_COBBLE;case "stone_bricks"->World.STONE_BRICKS;case "pumpkin"->World.PUMPKIN;case "melon"->World.MELON;case "cactus"->World.CACTUS;case "bookshelf"->World.BOOKSHELF;case "tnt"->World.TNT;case "snow_block"->World.SNOW_BLOCK;case "farmland"->World.FARMLAND;case "crafting_table"->World.CRAFTING_TABLE;default->World.AIR;};}
    private String blockDrop(byte block){return switch(block){case World.GRASS->"dirt";case World.DIRT->"dirt";case World.STONE->"cobblestone";case World.PLANKS->"planks";case World.LOG->"log";case World.LEAVES->"sapling";case World.SAND->"sand";case World.COBBLE->"cobblestone";case World.BRICKS->"bricks";case World.GLASS->"air";case World.COAL_ORE->"coal";case World.IRON_ORE->"iron_ore";case World.GOLD_ORE->"gold_ore";case World.DIAMOND_ORE->"diamond";case World.SANDSTONE->"sandstone";case World.LAPIS_ORE->"lapis_lazuli";case World.LAPIS_BLOCK->"lapis_block";case World.REDSTONE_ORE->"redstone";case World.OBSIDIAN->"obsidian";case World.NETHERRACK->"netherrack";case World.SOUL_SAND->"soul_sand";case World.GLOWSTONE->"glowstone_dust";case World.ICE->"ice";case World.CLAY->"clay_ball";case World.MOSSY_COBBLE->"mossy_cobblestone";case World.STONE_BRICKS->"stone_bricks";case World.PUMPKIN->"pumpkin";case World.MELON->"melon";case World.CACTUS->"cactus";case World.BOOKSHELF->"bookshelf";case World.TNT->"tnt";case World.SNOW_BLOCK->"snow_block";case World.FARMLAND->"dirt";case World.CRAFTING_TABLE->"crafting_table";default->"air";};}
    private String itemLabel(String id){String s=id.replace("_"," ").toUpperCase();return s.length()>5?s.substring(0,5):s;}
    private float[] blockColor(byte b){return switch(b){case World.GRASS->new float[]{.36f,.62f,.22f};case World.DIRT->new float[]{.48f,.31f,.20f};case World.STONE->new float[]{.52f,.53f,.52f};case World.PLANKS->new float[]{.62f,.42f,.25f};case World.LOG->new float[]{.48f,.31f,.17f};case World.LEAVES->new float[]{.20f,.43f,.16f};case World.SAND->new float[]{.78f,.68f,.43f};case World.COBBLE->new float[]{.42f,.44f,.42f};default->new float[]{.55f,.62f,.67f};};}
    private void save(){if(world==null)return;try{WorldSave.save(savePath,world,player);System.out.println("Saved HachiCraft world: "+savePath.toAbsolutePath());}catch(Exception e){System.err.println("Save failed: "+e.getMessage());}}
}
