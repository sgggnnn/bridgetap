package com.bridger.momentum;

import net.minecraft.unmapped.C_22168528;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;

/** Isometric pictures of islands and blocks, drawn once on a worker with the textures of the active resource packs. */
public final class IslandImages {
    /** Opens "minecraft:textures/blocks/stone.png", or returns null. Previews outside the game replace it. */
    public interface Textures{InputStream open(String path)throws Exception;}
    public static volatile Textures source=IslandImages::gameTexture;
    private static final int WIDTH=448,HEIGHT=400,CUBE=64,KEPT=32,SMOOTH=2,MAX_TEXTURE=32;
    /** A block is 32 wide and 16 deep on the picture, and a little higher than in true isometric. */
    private static final double HALF=16,TALL=19;
    private static final String[] COLORS={"white","orange","magenta","light_blue","yellow","lime","pink","gray","silver","cyan","purple","blue","brown","green","red","black"};
    private static final String[] WOODS={"oak","spruce","birch","jungle","acacia","big_oak"};
    private static final BufferedImage FAILED=new BufferedImage(1,1,BufferedImage.TYPE_INT_ARGB);
    private static final Map<String,BufferedImage> READY=new LinkedHashMap<String,BufferedImage>(32,.75f,true){@Override protected boolean removeEldestEntry(Map.Entry<String,BufferedImage> old){return size()>KEPT;}};
    private static final Set<String> PENDING=new HashSet<>();
    private static final Map<String,Texture> TEXTURES=new ConcurrentHashMap<>();
    private static final ExecutorService WORKER=Executors.newSingleThreadExecutor(task->{Thread thread=new Thread(task,"BridgeTap island pictures");thread.setDaemon(true);thread.setPriority(Thread.MIN_PRIORITY);return thread;});
    private static String packs="";private static int generation;

    /** The picture, or null while it is being drawn or when the island cannot be read. */
    public static BufferedImage island(String id,Callable<IslandTemplate> island){return get("island:"+id,()->draw(shown(island.call()),WIDTH,HEIGHT));}
    public static BufferedImage cube(String key,int meta){return get("cube:"+key+":"+meta,()->draw(Collections.singletonList(new IslandTemplate.Block(0,0,0,key,meta)),CUBE,CUBE));}
    public static synchronized boolean failed(String id){return READY.get("island:"+id)==FAILED;}
    private static synchronized BufferedImage get(String id,Callable<BufferedImage> draw){
        BufferedImage image=READY.get(id);if(image!=null)return image==FAILED?null:image;
        if(PENDING.add(id)){int started=generation;WORKER.execute(()->{
            BufferedImage result;try{result=draw.call();}catch(Exception|OutOfMemoryError ex){result=FAILED;}
            synchronized(IslandImages.class){if(started==generation){PENDING.remove(id);READY.put(id,result);}}
        });}
        return null;
    }
    /** Draws everything again after the player changed resource packs. */
    public static void refresh(){
        net.minecraft.client.Minecraft mc=net.minecraft.client.Minecraft.m_20213497();if(mc==null)return;
        String now;try{now=new TreeSet<>(SkyOverlayCreator.getActivePackPaths(mc)).toString();}catch(RuntimeException ex){return;}
        synchronized(IslandImages.class){if(now.equals(packs))return;packs=now;generation++;READY.clear();PENDING.clear();TEXTURES.clear();}
    }
    private static InputStream gameTexture(String path)throws Exception{
        net.minecraft.client.Minecraft mc=net.minecraft.client.Minecraft.m_20213497();
        return mc==null?null:mc.m_11332062().m_47960211(new C_22168528(path)).m_96038928();
    }
    /** A paired scenery is two islands far apart: only the finish island is drawn, so it stays large. */
    private static List<IslandTemplate.Block> shown(IslandTemplate island){
        IslandParts parts=new IslandParts(island);if(!parts.paired)return island.blocks;
        List<IslandTemplate.Block> result=new ArrayList<>();for(int i=0;i<parts.finish.length;i++)if(parts.finish[i])result.add(island.blocks.get(i));
        return result.isEmpty()?island.blocks:result;
    }

    // ---- Textures ----
    /** A square texture with its smaller averaged copies, so distant blocks do not flicker. */
    private static final class Texture{
        final int[][] levels;
        Texture(int[] pixels,int size){
            List<int[]> made=new ArrayList<>();made.add(pixels);
            while(size>1){int half=size/2;int[] old=made.get(made.size()-1),next=new int[half*half];for(int y=0;y<half;y++)for(int x=0;x<half;x++)next[y*half+x]=average(old[2*y*size+2*x],old[2*y*size+2*x+1],old[(2*y+1)*size+2*x],old[(2*y+1)*size+2*x+1]);made.add(next);size=half;}
            levels=made.toArray(new int[0][]);
        }
        int at(double u,double v,int level){int size=Integer.numberOfTrailingZeros(levels[0].length)/2-level;size=1<<Math.max(0,size);int x=Math.max(0,Math.min(size-1,(int)(u*size))),y=Math.max(0,Math.min(size-1,(int)(v*size)));return levels[Math.min(level,levels.length-1)][y*size+x];}
        int level(double pixels){int size=1<<Integer.numberOfTrailingZeros(levels[0].length)/2,level=0;while(level<levels.length-1&&size>pixels*1.5){size/=2;level++;}return level;}
    }
    private static int average(int... colors){int a=0,r=0,g=0,b=0;for(int c:colors){int alpha=c>>>24;a+=alpha;r+=((c>>16)&255)*alpha;g+=((c>>8)&255)*alpha;b+=(c&255)*alpha;}return a==0?0:(a/colors.length)<<24|(r/a)<<16|(g/a)<<8|b/a;}
    private static Texture texture(String name,int fallback){
        Texture known=TEXTURES.get(name);if(known!=null)return known;
        BufferedImage image=null;for(String path:name.split("\\|")){try(InputStream in=source.open(path)){if(in!=null)image=ImageIO.read(in);}catch(Exception missing){image=null;}if(image!=null)break;}
        Texture made;
        if(image==null)made=new Texture(new int[]{0xFF000000|fallback},1);
        else{
            // Animated textures stack their frames: the first one is a square as wide as the image.
            int from=Math.min(image.getWidth(),image.getHeight()),size=Math.max(1,Integer.highestOneBit(from)),step=1;int[] pixels=new int[size*size];
            for(int y=0;y<size;y++)for(int x=0;x<size;x++)pixels[y*size+x]=image.getRGB(x*from/size,y*from/size);
            made=new Texture(pixels,size);while(size/step>MAX_TEXTURE)step*=2;
            if(step>1){int skip=Integer.numberOfTrailingZeros(step);made=new Texture(made.levels[skip],size/step);}
        }
        TEXTURES.put(name,made);return made;
    }
    private static String path(String name){return "minecraft:textures/blocks/"+name+".png";}
    private static String pick(String[] names,int meta){return names[Math.floorMod(meta,names.length)];}
    /** Top texture, side texture. */
    private static String[] faces(String key,int meta){
        if(key.startsWith("modern:"))return modern(key.substring(7));
        String k=key.startsWith("minecraft:")?key.substring(10):key,both;
        switch(k){
            case "grass":return new String[]{"grass_top","grass_side"};
            case "mycelium":return new String[]{"mycelium_top","mycelium_side"};
            case "stone":both=pick(new String[]{"stone","stone_granite","stone_granite_smooth","stone_diorite","stone_diorite_smooth","stone_andesite","stone_andesite_smooth"},meta);break;
            case "sandstone":return new String[]{"sandstone_top",pick(new String[]{"sandstone_normal","sandstone_carved","sandstone_smooth"},meta)};
            case "red_sandstone":return new String[]{"red_sandstone_top",pick(new String[]{"red_sandstone_normal","red_sandstone_carved","red_sandstone_smooth"},meta)};
            case "stone_slab2":case "double_stone_slab2":case "red_sandstone_stairs":return new String[]{"red_sandstone_top","red_sandstone_normal"};
            case "sandstone_stairs":return new String[]{"sandstone_top","sandstone_normal"};
            case "prismarine":both=pick(new String[]{"prismarine_rough","prismarine_bricks","prismarine_dark"},meta);break;
            case "stonebrick":both=pick(new String[]{"stonebrick","stonebrick_mossy","stonebrick_cracked","stonebrick_carved"},meta);break;
            case "sand":both=meta==1?"red_sand":"sand";break;
            case "dirt":if(meta==2)return new String[]{"dirt_podzol_top","dirt_podzol_side"};both=meta==1?"coarse_dirt":"dirt";break;
            case "stone_slab":case "double_stone_slab":
                if((meta&7)==0)return new String[]{"stone_slab_top","stone_slab_side"};if((meta&7)==1)return new String[]{"sandstone_top","sandstone_normal"};
                both=new String[]{"","","planks_oak","cobblestone","brick","stonebrick","nether_brick","quartz_block_side"}[meta&7];break;
            case "wool":case "carpet":both="wool_colored_"+COLORS[meta&15];break;
            case "stained_hardened_clay":both="hardened_clay_stained_"+COLORS[meta&15];break;
            case "stained_glass":case "stained_glass_pane":both="glass_"+COLORS[meta&15];break;
            case "glass_pane":both="glass";break;
            case "planks":case "wooden_slab":case "double_wooden_slab":both="planks_"+WOODS[Math.min(5,meta&7)];break;
            case "log":case "log2":both="log_"+WOODS[(meta&3)%(k.equals("log2")?2:4)+(k.equals("log2")?4:0)];if(meta<4)return new String[]{both+"_top",both};break;
            case "leaves":case "leaves2":both="leaves_"+WOODS[(meta&3)%(k.equals("leaves2")?2:4)+(k.equals("leaves2")?4:0)];break;
            case "snow_layer":both="snow";break;
            case "packed_ice":both="ice_packed";break;
            case "quartz_block":case "quartz_stairs":return new String[]{"quartz_block_top","quartz_block_side"};
            case "pumpkin":return new String[]{"pumpkin_top","pumpkin_side"};
            case "lit_pumpkin":return new String[]{"pumpkin_top","pumpkin_face_on"};
            case "melon_block":return new String[]{"melon_top","melon_side"};
            case "hay_block":return new String[]{"hay_block_top","hay_block_side"};
            case "farmland":return new String[]{"farmland_wet","dirt"};
            case "crafting_table":return new String[]{"crafting_table_top","crafting_table_side"};
            case "furnace":case "lit_furnace":return new String[]{"furnace_top","furnace_side"};
            case "bookshelf":return new String[]{"planks_oak","bookshelf"};
            case "tnt":return new String[]{"tnt_top","tnt_side"};
            case "cactus":return new String[]{"cactus_top","cactus_side"};
            case "mossy_cobblestone":both="cobblestone_mossy";break;
            case "cobblestone_wall":both=meta==1?"cobblestone_mossy":"cobblestone";break;
            case "stone_stairs":both="cobblestone";break;
            case "stone_brick_stairs":both="stonebrick";break;
            case "brick_block":case "brick_stairs":both="brick";break;
            case "nether_brick_stairs":case "nether_brick_fence":both="nether_brick";break;
            case "stone_pressure_plate":both="stone";break;
            case "light_weighted_pressure_plate":both="gold_block";break;
            case "heavy_weighted_pressure_plate":both="iron_block";break;
            case "lit_redstone_lamp":both="redstone_lamp_on";break;
            case "redstone_lamp":both="redstone_lamp_off";break;
            case "slime":both="slime";break;
            default:both=k;String[][] woods={{"spruce","planks_spruce"},{"birch","planks_birch"},{"jungle","planks_jungle"},{"acacia","planks_acacia"},{"dark_oak","planks_big_oak"},{"oak","planks_oak"},{"wooden","planks_oak"}};
                for(String[] wood:woods)if(k.startsWith(wood[0])){both=wood[1];break;}if(k.equals("fence")||k.equals("fence_gate"))both="planks_oak";
        }
        return new String[]{both,both};
    }
    /** Imported 26.2 blocks: full cubes only, with the closest texture of their family. */
    private static String[] modern(String name){
        String base=name.replaceFirst("_(stairs|slab|wall|fence|fence_gate|pressure_plate|button|carpet)$","");String[] result=new String[2];
        for(int side=0;side<2;side++){StringBuilder all=new StringBuilder();for(String option:new String[]{name+(side==0?"_top":"_side"),name,base+(side==0?"_top":"_side"),base,base+"s",base+"_planks",base+"_wool"})all.append(all.length()==0?"":"|").append("bridgetap:textures/modern/minecraft/block/").append(option).append(".png");result[side]=all.toString();}
        return result;
    }
    private static String plant(String k,int meta){
        switch(k){
            case "tallgrass":return meta==2?"fern":"tallgrass";case "deadbush":return "deadbush";case "red_flower":return pick(new String[]{"flower_rose","flower_blue_orchid","flower_allium","flower_houstonia","flower_tulip_red","flower_tulip_orange","flower_tulip_white","flower_tulip_pink","flower_oxeye_daisy"},meta);
            case "yellow_flower":return "flower_dandelion";case "brown_mushroom":return "mushroom_brown";case "red_mushroom":return "mushroom_red";case "sapling":return "sapling_"+pick(new String[]{"oak","spruce","birch","jungle","acacia","roofed_oak"},meta);
            case "double_plant":return meta>=8?"":pick(new String[]{"double_plant_sunflower_bottom","double_plant_syringa_top","double_plant_grass_top","double_plant_fern_top","double_plant_rose_top","double_plant_paeonia_top"},meta);
            case "pumpkin_stem":case "melon_stem":return "pumpkin_stem_disconnected";case "web":return "web";case "torch":return "torch_on";case "redstone_torch":return "redstone_torch_on";case "reeds":return "reeds";case "vine":return "vine";case "wheat":return "wheat_stage_7";case "ladder":return "ladder";
            default:return null;
        }
    }
    private static final int GRASS=0x76B24C,LEAVES=0x54963E;
    private static final double[][] FULL={{0,0,0,1,1,1}};
    /** Simplified shapes: x0, y0, z0, x1, y1, z1, drawn in this order. */
    private static double[][] boxes(String key,int meta){
        String k=key.substring(key.indexOf(':')+1);
        if(k.endsWith("button")||k.equals("lever")||k.equals("air")||k.equals("barrier"))return new double[0][];
        if(k.contains("slab")&&!k.startsWith("double"))return (meta&8)!=0?new double[][]{{0,.5,0,1,1,1}}:new double[][]{{0,0,0,1,.5,1}};
        if(k.contains("stairs")){
            boolean up=(meta&4)!=0;double low=up?0:.5,high=up?.5:1;double[] slab=up?new double[]{0,.5,0,1,1,1}:new double[]{0,0,0,1,.5,1};
            double[][] steps={{.5,low,0,1,high,1},{0,low,0,.5,high,1},{0,low,.5,1,high,1},{0,low,0,1,high,.5}};return up?new double[][]{steps[meta&3],slab}:new double[][]{slab,steps[meta&3]};
        }
        if(k.endsWith("carpet")||k.contains("pressure_plate"))return new double[][]{{0,0,0,1,.0625,1}};
        if(k.equals("snow_layer"))return new double[][]{{0,0,0,1,((meta&7)+1)/8.0,1}};
        if(k.endsWith("pane")||k.equals("iron_bars"))return new double[][]{{0,0,.42,1,1,.58}};
        if(k.contains("fence"))return new double[][]{{.37,0,.37,.63,1,.63}};
        if(k.endsWith("wall"))return new double[][]{{.25,0,.25,.75,1,.75}};
        if(k.equals("farmland"))return new double[][]{{0,0,0,1,.9375,1}};
        return FULL;
    }

    // ---- Drawing ----
    private static final class Picture{
        final int width,height;final float[] red,green,blue,alpha;double scale=1,left,top;
        Picture(int width,int height){this.width=width;this.height=height;int n=width*height;red=new float[n];green=new float[n];blue=new float[n];alpha=new float[n];}
        double x(double x,double z){return ((x-z)*HALF-left)*scale;}
        double y(double x,double y,double z){return ((x+z)*HALF/2-y*TALL-top)*scale;}
        /** Parallelogram from its first corner and the ends of its two sides, with the matching part of the texture. */
        void face(double ox,double oy,double ux,double uy,double vx,double vy,Texture texture,double u0,double v0,double u1,double v1,double light,int tint){
            double det=ux*vy-uy*vx;if(Math.abs(det)<1e-6)return;
            int x0=(int)Math.max(0,Math.floor(Math.min(Math.min(ox,ox+ux),Math.min(ox+vx,ox+ux+vx)))),x1=(int)Math.min(width-1,Math.ceil(Math.max(Math.max(ox,ox+ux),Math.max(ox+vx,ox+ux+vx))));
            int y0=(int)Math.max(0,Math.floor(Math.min(Math.min(oy,oy+uy),Math.min(oy+vy,oy+uy+vy)))),y1=(int)Math.min(height-1,Math.ceil(Math.max(Math.max(oy,oy+uy),Math.max(oy+vy,oy+uy+vy))));
            int level=texture.level(Math.sqrt(Math.abs(det)/Math.max(1e-6,(u1-u0)*(v1-v0))));
            for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++){
                double px=x+.5-ox,py=y+.5-oy,a=(px*vy-py*vx)/det,b=(py*ux-px*uy)/det;if(a<-1e-4||a>=1||b<-1e-4||b>=1)continue;
                int c=texture.at(u0+(u1-u0)*a,v0+(v1-v0)*b,level);float cover=(c>>>24)/255f;if(cover<.02f)continue;int i=y*width+x;float rest=1-cover;
                red[i]=red[i]*rest+(float)(((c>>16)&255)*((tint>>16)&255)/255.0*light)*cover;green[i]=green[i]*rest+(float)(((c>>8)&255)*((tint>>8)&255)/255.0*light)*cover;blue[i]=blue[i]*rest+(float)((c&255)*(tint&255)/255.0*light)*cover;alpha[i]=alpha[i]*rest+cover;
            }
        }
        BufferedImage image(){
            int w=width/SMOOTH,h=height/SMOOTH;BufferedImage result=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
            for(int y=0;y<h;y++)for(int x=0;x<w;x++){
                float r=0,g=0,b=0,a=0;for(int sy=0;sy<SMOOTH;sy++)for(int sx=0;sx<SMOOTH;sx++){int i=(y*SMOOTH+sy)*width+x*SMOOTH+sx;r+=red[i];g+=green[i];b+=blue[i];a+=alpha[i];}
                if(a>0)result.setRGB(x,y,Math.min(255,Math.round(a*255/SMOOTH/SMOOTH))<<24|Math.min(255,Math.round(r/a))<<16|Math.min(255,Math.round(g/a))<<8|Math.min(255,Math.round(b/a)));
            }
            // Transparent neighbours take the color of the edge, or linear filtering would draw a dark outline.
            int[] before=result.getRGB(0,0,w,h,null,0,w);for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(before[y*w+x]>>>24==0)for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){int nx=x+d[0],ny=y+d[1];if(nx>=0&&ny>=0&&nx<w&&ny<h&&before[ny*w+nx]>>>24!=0){result.setRGB(x,y,before[ny*w+nx]&0xFFFFFF);break;}}
            return result;
        }
    }
    private static long cell(int x,int y,int z){return ((long)x&0x1FFFFF)<<42|((long)y&0x1FFFFF)<<21|(long)z&0x1FFFFF;}
    private static boolean clear(String key){return key.contains("leaves")||key.contains("glass")||key.contains("ice")&&!key.contains("packed")||key.contains("slime");}
    private static BufferedImage draw(List<IslandTemplate.Block> blocks,int width,int height){
        Set<Long> solid=new HashSet<>();for(IslandTemplate.Block b:blocks)if(boxes(b.key,b.meta)==FULL&&plant(b.key.substring(b.key.indexOf(':')+1),b.meta)==null&&!clear(b.key))solid.add(cell(b.x,b.y,b.z));
        List<IslandTemplate.Block> visible=new ArrayList<>();double left=1e9,top=1e9,right=-1e9,bottom=-1e9;
        for(IslandTemplate.Block b:blocks){
            if(solid.contains(cell(b.x,b.y+1,b.z))&&solid.contains(cell(b.x+1,b.y,b.z))&&solid.contains(cell(b.x,b.y,b.z+1)))continue;visible.add(b);
            left=Math.min(left,(b.x-b.z-1)*HALF);right=Math.max(right,(b.x+1-b.z)*HALF);top=Math.min(top,(b.x+b.z)*HALF/2-(b.y+1)*TALL);bottom=Math.max(bottom,(b.x+b.z+2)*HALF/2-b.y*TALL);
        }
        visible.sort(Comparator.comparingInt((IslandTemplate.Block b)->b.x+b.y+b.z).thenComparingInt(b->b.y));
        // The picture is cut to the island, so menus can fit it in any frame.
        double scale=Math.min((width-4)/(right-left),(height-4)/(bottom-top));width=Math.max(1,Math.min(width,(int)Math.ceil((right-left)*scale)+4));height=Math.max(1,Math.min(height,(int)Math.ceil((bottom-top)*scale)+4));
        Picture p=new Picture(width*SMOOTH,height*SMOOTH);p.scale=scale*SMOOTH;p.left=left-2/scale;p.top=top-2/scale;
        for(IslandTemplate.Block b:visible)block(p,b,solid);return p.image();
    }
    private static void block(Picture p,IslandTemplate.Block b,Set<Long> solid){
        int color=IslandPreview.material(b.key,b.meta);String k=b.key.substring(b.key.indexOf(':')+1),plant=plant(k,b.meta);
        if(plant!=null){
            if(plant.isEmpty())return;double size=HALF*1.25*p.scale,x=p.x(b.x+.5,b.z+.5)-size/2,y=p.y(b.x+.5,b.y,b.z+.5)-size;
            boolean green=k.equals("tallgrass")||k.equals("double_plant")||k.endsWith("stem")||k.equals("vine");p.face(x,y,size,0,0,size,texture(path(plant),color),0,0,1,1,1,green?0x6EAA50:0xFFFFFF);return;
        }
        String[] names=faces(b.key,b.meta);boolean modern=b.key.startsWith("modern:"),leaves=k.contains("leaves");
        Texture top=texture(modern?names[0]:path(names[0]),color),side=texture(modern?names[1]:path(names[1]),color);int tint=leaves?LEAVES:0xFFFFFF,topTint=k.equals("grass")?GRASS:tint;
        double[][] boxes=boxes(b.key,b.meta);boolean full=boxes==FULL;
        for(double[] q:boxes){
            double x0=b.x+q[0],y0=b.y+q[1],z0=b.z+q[2],x1=b.x+q[3],y1=b.y+q[4],z1=b.z+q[5];
            if(!full||!solid.contains(cell(b.x,b.y+1,b.z)))quad(p,x0,y1,z0,x1,y1,z0,x0,y1,z1,top,q[0],q[2],q[3],q[5],1,topTint);
            if(!full||!solid.contains(cell(b.x,b.y,b.z+1)))quad(p,x0,y1,z1,x1,y1,z1,x0,y0,z1,side,q[0],1-q[4],q[3],1-q[1],.78,tint);
            if(!full||!solid.contains(cell(b.x+1,b.y,b.z)))quad(p,x1,y1,z1,x1,y1,z0,x1,y0,z1,side,1-q[5],1-q[4],1-q[2],1-q[1],.58,tint);
        }
    }
    private static void quad(Picture p,double ax,double ay,double az,double bx,double by,double bz,double cx,double cy,double cz,Texture t,double u0,double v0,double u1,double v1,double light,int tint){
        double x=p.x(ax,az),y=p.y(ax,ay,az);p.face(x,y,p.x(bx,bz)-x,p.y(bx,by,bz)-y,p.x(cx,cz)-x,p.y(cx,cy,cz)-y,t,u0,v0,u1,v1,light,tint);
    }
    private IslandImages(){}
}
