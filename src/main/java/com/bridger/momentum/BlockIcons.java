package com.bridger.momentum;

import com.google.gson.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;
import javax.imageio.ImageIO;

/** Pictures of blocks as the inventory shows them, drawn on workers from the models of the active packs and of the 26.2 archive. */
final class BlockIcons {
    /** Pixels of one icon, and of one slot in a row of icons. */
    static final int SIZE=80,CELL=88;
    private static final int RAW=SIZE*2,KEPT=900;
    private static final int[] NONE=new int[SIZE*SIZE];
    private static final class Lru<K,V> extends LinkedHashMap<K,V>{private final int most;Lru(int most){super(64,.75f,true);this.most=most;}@Override protected boolean removeEldestEntry(Map.Entry<K,V> old){return size()>most;}}
    private static final Map<String,int[]> PIXELS=new Lru<>(KEPT);
    private static final Map<String,BufferedImage> IMAGES=new Lru<>(220);
    private static final Map<String,Texture> TEXTURES=Collections.synchronizedMap(new Lru<String,Texture>(300));
    private static final Set<String> PENDING=new HashSet<>();
    private static final ScheduledThreadPoolExecutor WORKERS=new ScheduledThreadPoolExecutor(2,task->{Thread thread=new Thread(task,"BridgeTap block icons");thread.setDaemon(true);thread.setPriority(Thread.MIN_PRIORITY);return thread;});
    private static String packs="";private static int generation;

    /** Icon of one block, or null while it is being drawn. */
    static BufferedImage icon(BlockList.Block block){return block==null?null:get(block.id,Collections.singletonList(block));}
    /** Icons side by side in one picture, so a page of blocks needs few textures. Empty slots are null. */
    static BufferedImage row(List<BlockList.Block> blocks){if(blocks.size()<2)throw new IllegalArgumentException("A row needs several slots");StringBuilder id=new StringBuilder("row");for(BlockList.Block block:blocks)id.append('/').append(block==null?"":block.id);return get(id.toString(),blocks);}
    private static synchronized BufferedImage get(String id,List<BlockList.Block> wanted){
        BufferedImage image=IMAGES.get(id);if(image!=null)return image;
        if(PENDING.add(id)){int started=generation;List<BlockList.Block> blocks=new ArrayList<>(wanted);WORKERS.execute(()->{
            BufferedImage made=null;try{made=new BufferedImage(width(blocks.size()),SIZE,BufferedImage.TYPE_INT_ARGB);for(int i=0;i<blocks.size();i++)if(blocks.get(i)!=null)made.setRGB(blocks.size()==1?0:i*CELL+(CELL-SIZE)/2,0,SIZE,SIZE,pixels(blocks.get(i),started),0,SIZE);}
            catch(RuntimeException|OutOfMemoryError ex){made=new BufferedImage(width(blocks.size()),SIZE,BufferedImage.TYPE_INT_ARGB);}
            synchronized(BlockIcons.class){PENDING.remove(id);if(started==generation)IMAGES.put(id,made);}
        });}
        return null;
    }
    private static int width(int count){return count==1?SIZE:CELL*count;}
    private static int[] pixels(BlockList.Block block,int started){
        synchronized(BlockIcons.class){int[] known=PIXELS.get(block.id);if(known!=null)return known;}
        int[] made;try{made=draw(block);}catch(IOException|RuntimeException ex){made=null;}
        if(made==null)made=NONE;synchronized(BlockIcons.class){if(started==generation)PIXELS.put(block.id,made);}return made;
    }
    /** Draws the icons again after a change of resource packs or of the imported archive. */
    static void refresh(){
        net.minecraft.client.Minecraft mc=net.minecraft.client.Minecraft.m_20213497();if(mc==null)return;
        String now;try{now=new TreeSet<>(SkyOverlayCreator.getActivePackPaths(mc)).toString()+ModernAppearance.blocks().size();}catch(RuntimeException ex){return;}
        if(!now.equals(packs)){packs=now;clear();}
    }
    static synchronized void clear(){generation++;PIXELS.clear();IMAGES.clear();PENDING.clear();TEXTURES.clear();}

    // ---- Files ----
    private static ZipFile archive;private static long used;private static boolean closing;
    /** The archive stays open for a moment only, because an import replaces the file. */
    private static synchronized ZipFile archive()throws IOException{
        if(ModernAppearance.importing()){close();throw new IOException("Import in progress");}
        used=System.nanoTime();if(archive==null)archive=new ZipFile(ModernBlockCatalog.FILE.toFile());if(!closing){closing=true;WORKERS.schedule(BlockIcons::idle,2,TimeUnit.SECONDS);}return archive;
    }
    private static synchronized void idle(){if(System.nanoTime()-used<1500000000L){WORKERS.schedule(BlockIcons::idle,1,TimeUnit.SECONDS);return;}closing=false;close();}
    private static void close(){if(archive!=null)try{archive.close();}catch(IOException ignored){}archive=null;}
    /** Names with an item, so technical blocks such as wall signs stay out of the lists. */
    static Set<String> items(){
        Set<String> result=new HashSet<>();String folder="assets/minecraft/items/";if(!Files.isRegularFile(ModernBlockCatalog.FILE))return result;
        try(ZipFile zip=new ZipFile(ModernBlockCatalog.FILE.toFile())){for(Enumeration<? extends ZipEntry> all=zip.entries();all.hasMoreElements();){String name=all.nextElement().getName();if(name.startsWith(folder)&&name.endsWith(".json"))result.add(name.substring(folder.length(),name.length()-5));}}catch(IOException ignored){}return result;
    }
    private static InputStream open(boolean modern,String path)throws IOException{
        if(!modern)try{return IslandImages.source.open("minecraft:"+path);}catch(Exception missing){return null;}
        ZipFile zip=archive();ZipEntry entry=zip.getEntry("assets/minecraft/"+path);return entry==null||entry.getSize()>4*1024*1024?null:zip.getInputStream(entry);
    }
    private static JsonObject json(boolean modern,String path)throws IOException{
        try(InputStream in=open(modern,path)){return in==null?null:new JsonParser().parse(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();}catch(IllegalStateException|JsonParseException ex){return null;}
    }
    private static String plain(String id){return id.substring(id.indexOf(':')+1);}

    // ---- Models ----
    private static final class Texture{final int width,height;final int[] pixels;Texture(int width,int height,int[] pixels){this.width=width;this.height=height;this.pixels=pixels;}}
    private static Texture texture(boolean modern,String name)throws IOException{
        String key=(modern?"26:":"18:")+name;Texture known=TEXTURES.get(key);if(known!=null)return known.width==0?null:known;
        BufferedImage image=null;try(InputStream in=open(modern,"textures/"+name+".png")){if(in!=null)image=picture(in);}
        Texture made=new Texture(0,0,null);
        if(image!=null)made=reduced(image,name.startsWith("entity/")?256:64);
        TEXTURES.put(key,made);return made.width==0?null:made;
    }
    private static Texture reduced(BufferedImage image,int most){
        // Animations stack square frames: the first one is enough. Detailed packs are averaged down.
        int w=image.getWidth(),h=Math.min(image.getHeight(),w),step=1;while(w/step>most&&w%(step*2)==0&&h%(step*2)==0)step*=2;int nw=w/step,nh=h/step;int[] source=image.getRGB(0,0,w,h,null,0,w),pixels=step==1?source:new int[nw*nh];
        if(step>1)for(int y=0;y<nh;y++)for(int x=0;x<nw;x++){int a=0,r=0,g=0,b=0;for(int i=0;i<step;i++)for(int j=0;j<step;j++){int c=source[(y*step+i)*w+x*step+j],alpha=c>>>24;a+=alpha;r+=((c>>16)&255)*alpha;g+=((c>>8)&255)*alpha;b+=(c&255)*alpha;}pixels[y*nw+x]=a==0?0:a/(step*step)<<24|r/a<<16|g/a<<8|b/a;}
        return new Texture(nw,nh,pixels);
    }
    /** Java 8 ignores the transparent color of grey pictures, such as the iron door. */
    private static BufferedImage picture(InputStream in)throws IOException{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] part=new byte[8192];for(int n;(n=in.read(part))>0;)bytes.write(part,0,n);byte[] png=bytes.toByteArray();BufferedImage image=ImageIO.read(new ByteArrayInputStream(png));
        if(image==null||png.length<50||png[25]!=0&&png[25]!=2||image.getColorModel().hasAlpha())return image;
        for(int at=8;at+12<png.length;){int size=(png[at]&255)<<24|(png[at+1]&255)<<16|(png[at+2]&255)<<8|png[at+3]&255;String type=new String(png,at+4,4,StandardCharsets.US_ASCII);if(type.equals("IDAT")||size<0)return image;
            if(type.equals("tRNS")){
                BufferedImage result=new BufferedImage(image.getWidth(),image.getHeight(),BufferedImage.TYPE_INT_ARGB);int[] raw=new int[4];
                for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++){image.getRaster().getPixel(x,y,raw);boolean gone=png[25]==0?raw[0]==(png[at+9]&255):raw[0]==(png[at+9]&255)&&raw[1]==(png[at+11]&255)&&raw[2]==(png[at+13]&255);result.setRGB(x,y,gone?0:image.getRGB(x,y));}return result;
            }
            at+=size+12;
        }
        return image;
    }
    private static final class Model{final Map<String,String> textures=new HashMap<>();JsonArray elements;
        String texture(String name){for(int i=0;i<10&&name!=null;i++){boolean link=name.startsWith("#");if(!link&&!textures.containsKey(name))return plain(name);name=textures.get(link?name.substring(1):name);}return null;}
    }
    private static Model model(boolean modern,String name)throws IOException{
        Model result=new Model();name=plain(name);
        for(int i=0;i<12&&name!=null;i++){
            JsonObject json=json(modern,"models/"+name+".json");if(json==null)break;
            if(json.has("textures"))for(Map.Entry<String,JsonElement> t:json.getAsJsonObject("textures").entrySet()){JsonElement value=t.getValue();String texture=value.isJsonObject()?value.getAsJsonObject().get("sprite").getAsString():value.getAsString();if(!result.textures.containsKey(t.getKey()))result.textures.put(t.getKey(),texture);}
            if(result.elements==null&&json.has("elements"))result.elements=json.getAsJsonArray("elements");name=json.has("parent")?plain(json.get("parent").getAsString()):null;
        }
        return result;
    }
    /** Model of an item definition of 26.2, with its place when several are combined. */
    private static final class Part{final String model;final double x,y,z;final int tint;Part(String model,double x,double y,double z,int tint){this.model=model;this.x=x;this.y=y;this.z=z;this.tint=tint;}}
    private static void parts(JsonElement element,List<Part> into){
        if(element==null||!element.isJsonObject())return;JsonObject json=element.getAsJsonObject();String type=json.has("type")?plain(json.get("type").getAsString()):"";
        if(type.equals("model")){
            double[] at={0,0,0};if(json.has("transformation")&&json.get("transformation").isJsonObject()){JsonObject move=json.getAsJsonObject("transformation");if(move.has("translation")&&move.get("translation").isJsonArray())for(int i=0;i<3;i++)at[i]=move.getAsJsonArray("translation").get(i).getAsDouble();}
            int tint=GREEN;if(json.has("tints"))for(JsonElement t:json.getAsJsonArray("tints"))if(t.getAsJsonObject().has("value")&&t.getAsJsonObject().get("value").isJsonPrimitive()){tint=t.getAsJsonObject().get("value").getAsInt();break;}
            into.add(new Part(json.get("model").getAsString(),at[0],at[1],at[2],tint));
        }else if(type.equals("composite"))for(JsonElement part:json.getAsJsonArray("models"))parts(part,into);
        else if(!type.equals("special"))for(String other:new String[]{"fallback","on_false"})if(json.has(other)){parts(json.get(other),into);return;}
    }
    private static final int GREEN=0xFF7CBD50;

    // ---- Shapes ----
    private static final class Face{final double[] p,q,r;final double u0,v0,u1,v1,light,depth;final int turn,tint;final Texture texture;
        Face(double[] p,double[] q,double[] r,double u0,double v0,double u1,double v1,int turn,Texture texture,double light,int tint){this.p=p;this.q=q;this.r=r;this.u0=u0;this.v0=v0;this.u1=u1;this.v1=v1;this.turn=turn;this.texture=texture;this.light=light;this.tint=tint;depth=p[2]+q[2]+r[2];}}
    private static final String[] SIDES={"up","down","north","south","west","east"};
    private static final double[] LIGHT={1,.5,.62,.62,.82,.82};
    /** Three corners of each side: first corner, along u, along v. 0 is the lower bound of an axis and 1 the upper one. */
    private static final int[][] CORNERS={{0,1,0,1,1,0,0,1,1},{0,0,1,1,0,1,0,0,0},{1,1,0,0,1,0,1,0,0},{0,1,1,1,1,1,0,0,1},{0,1,0,0,1,1,0,0,0},{1,1,1,1,1,0,1,0,1}};
    /** The view of blocks in the inventory. */
    private static double[] view(double x,double y,double z){
        x=x/16-.5;y=y/16-.5;z=z/16-.5;double c=-Math.sqrt(.5),s=c,nx=x*c+z*s,nz=-x*s+z*c,up=Math.sqrt(.75),ny=y*up-nz*.5;nz=y*.5+nz*up;return new double[]{RAW*(.5+nx*.625),RAW*(.5-ny*.625),nz};
    }
    private static double[] corner(double[] from,double[] to,int side,int index,double[] turn){
        double[] at=new double[3];for(int i=0;i<3;i++)at[i]=CORNERS[side][index*3+i]==1?to[i]:from[i];
        if(turn!=null){int axis=(int)turn[3],j=(axis+1)%3,k=(axis+2)%3;double c=Math.cos(turn[4]),s=Math.sin(turn[4]),a=at[j]-turn[j],b=at[k]-turn[k],grow=turn[5]!=0?1/Math.max(.01,Math.abs(c)):1;at[j]=(a*c-b*s)*grow+turn[j];at[k]=(a*s+b*c)*grow+turn[k];}
        return at;
    }
    private static double[] numbers(JsonArray array){double[] result=new double[array.size()];for(int i=0;i<result.length;i++)result[i]=array.get(i).getAsDouble();return result;}
    private static void model(List<Face> faces,boolean modern,Model model,Part part,double scale)throws IOException{
        for(JsonElement item:model.elements){
            JsonObject element=item.getAsJsonObject();double[] a=numbers(element.getAsJsonArray("from")),b=numbers(element.getAsJsonArray("to")),turn=null;
            if(element.has("rotation")&&element.getAsJsonObject("rotation").has("axis")){JsonObject r=element.getAsJsonObject("rotation");double[] o=r.has("origin")?numbers(r.getAsJsonArray("origin")):new double[]{8,8,8};turn=new double[]{o[0],o[1],o[2],"xyz".indexOf(r.get("axis").getAsString()),Math.toRadians(r.get("angle").getAsDouble()),r.has("rescale")&&r.get("rescale").getAsBoolean()?1:0};}
            boolean shade=!element.has("shade")||element.get("shade").getAsBoolean();JsonObject sides=element.getAsJsonObject("faces");if(sides==null)continue;
            for(int i=0;i<6;i++){
                JsonObject face=sides.getAsJsonObject(SIDES[i]);if(face==null)continue;String name=model.texture(face.get("texture").getAsString());Texture texture=name==null?null:texture(modern,name);if(texture==null)continue;
                double[] uv=face.has("uv")?numbers(face.getAsJsonArray("uv")):i==0?new double[]{a[0],a[2],b[0],b[2]}:i==1?new double[]{a[0],16-b[2],b[0],16-a[2]}:i==2?new double[]{16-b[0],16-b[1],16-a[0],16-a[1]}:i==3?new double[]{a[0],16-b[1],b[0],16-a[1]}:i==4?new double[]{a[2],16-b[1],b[2],16-a[1]}:new double[]{16-b[2],16-b[1],16-a[2],16-a[1]};
                double[][] p=new double[3][];for(int c=0;c<3;c++){double[] at=corner(a,b,i,c,turn);if(part!=null&&scale!=1){at[0]=8+(at[0]+part.x*16-8)*scale;at[1]=8+(at[1]+part.y*16-8)*scale;at[2]=8+(at[2]+part.z*16-8)*scale;}p[c]=view(at[0],at[1],at[2]);}
                boolean tinted=face.has("tintindex")&&face.get("tintindex").getAsInt()>=0;
                faces.add(new Face(p[0],p[1],p[2],uv[0],uv[1],uv[2],uv[3],face.has("rotation")?face.get("rotation").getAsInt()/90:0,texture,shade?LIGHT[i]:1,tinted?part==null?GREEN:part.tint:0xFFFFFFFF));
            }
        }
    }
    /** Box of an entity texture, unfolded like in the game. Upright boxes start from the top of the picture. */
    private static void box(List<Face> faces,Texture t,double x,double y,double z,double w,double h,double d,int u,int v,int tw,int th,int td,boolean upright,int tint){
        double kx=16.0/t.width,ky=16.0/t.height;double unit=t.width>=64?t.width/(t.width>=256?256.0:64.0):1;kx*=unit;ky*=unit;
        double[][] uv={{u+td,v,u+td+tw,v+td},{u+td+tw,v,u+td+2*tw,v+td},{u+td,v+td,u+td+tw,v+td+th},{u+2*td+tw,v+td,u+2*td+2*tw,v+td+th},{u+td+tw,v+td,u+2*td+tw,v+td+th},{u,v+td,u+td,v+td+th}};
        if(!upright){double[] swap=uv[0];uv[0]=uv[1];uv[1]=swap;swap=uv[2];uv[2]=uv[3];uv[3]=swap;for(int i=2;i<6;i++){double top=uv[i][1];uv[i][1]=uv[i][3];uv[i][3]=top;}}
        double[] from={x,y,z},to={x+w,y+h,z+d};
        for(int i=0;i<6;i++){double[][] p=new double[3][];for(int c=0;c<3;c++){double[] at=corner(from,to,i,c,null);p[c]=view(at[0],at[1],at[2]);}faces.add(new Face(p[0],p[1],p[2],uv[i][0]*kx,uv[i][1]*ky,uv[i][2]*kx,uv[i][3]*ky,0,t,LIGHT[i],tint));}
    }
    private static final String[] COPPER={"oxidized","weathered","exposed"};
    private static final int[] DYES={0xF9FFFE,0xF9801D,0xC74EBD,0x3AB3DA,0xFED83D,0x80C71F,0xF38BAA,0x474F52,0x9D9D97,0x169C9C,0x8932B8,0x3C44AA,0x835432,0x5E7C16,0xB02E26,0x1D1D21};
    private static final String[] DYE_NAMES={"white","orange","magenta","light_blue","yellow","lime","pink","gray","light_gray","cyan","purple","blue","brown","green","red","black"};
    /** Blocks the game draws with code instead of a model. */
    private static boolean special(List<Face> faces,String name)throws IOException{
        if(name.endsWith("chest")){
            String skin=name.startsWith("ender")?"ender":name.startsWith("trapped")?"trapped":"normal";if(name.contains("copper")){skin="copper";for(String age:COPPER)if(name.contains(age))skin="copper_"+age;}
            Texture t=texture(true,"entity/chest/"+skin);if(t==null)return false;box(faces,t,1,0,1,14,10,14,0,19,14,10,14,false,-1);box(faces,t,1,9,1,14,5,14,0,0,14,5,14,false,-1);box(faces,t,7,7,0,2,4,1,0,0,2,4,1,false,-1);return true;
        }
        if(name.endsWith("shulker_box")){
            Texture t=texture(true,"entity/shulker/shulker"+(name.equals("shulker_box")?"":"_"+name.substring(0,name.length()-12)));if(t==null)return false;box(faces,t,0,4,0,16,12,16,0,0,16,12,16,true,-1);box(faces,t,0,0,0,16,4,16,0,32,16,4,16,true,-1);return true;
        }
        if(name.endsWith("banner")){
            Texture t=texture(true,"entity/banner/banner_base");if(t==null)return false;int color=-1;for(int i=0;i<16;i++)if(name.equals(DYE_NAMES[i]+"_banner"))color=0xFF000000|DYES[i];
            double k=.5;box(faces,t,8-k,-1,8-k,2*k,42*k,2*k,44,0,2,42,2,true,-1);box(faces,t,8-10*k,41*k-1,8-k,20*k,2*k,2*k,0,42,20,2,2,true,-1);box(faces,t,8-10*k,3*k-1,8-2*k,20*k,40*k,k,0,0,20,40,1,true,color);return true;
        }
        if(name.endsWith("_head")||name.endsWith("_skull")){
            if(name.startsWith("dragon")){Texture t=texture(true,"entity/enderdragon/dragon");if(t==null)return false;double k=.5;box(faces,t,8-8*k,3,7,16*k,16*k,16*k,112,30,16,16,16,true,-1);box(faces,t,8-6*k,5,7-16*k,12*k,5*k,16*k,176,44,12,5,16,true,-1);box(faces,t,8-6*k,3,7-16*k,12*k,4*k,16*k,176,65,12,4,16,true,-1);return true;}
            String skin=name.startsWith("wither")?"skeleton/wither_skeleton":name.startsWith("skeleton")?"skeleton/skeleton":name.startsWith("zombie")?"zombie/zombie":name.startsWith("creeper")?"creeper/creeper":name.startsWith("piglin")?"piglin/piglin":"player/wide/steve";
            Texture t=texture(true,"entity/"+skin);if(t==null)return false;double k=1.5;boolean pig=name.startsWith("piglin");int w=pig?10:8;box(faces,t,8-w*k/2,2,8-4*k,w*k,8*k,8*k,0,0,w,8,8,true,-1);
            if(pig){box(faces,t,8-2*k,2,8-5*k,4*k,4*k,k,31,1,4,4,1,true,-1);box(faces,t,8+w*k/2,4,8-2*k,k,5*k,4*k,51,6,1,5,4,true,-1);box(faces,t,8-w*k/2-k,4,8-2*k,k,5*k,4*k,39,6,1,5,4,true,-1);}
            else if(name.startsWith("player"))box(faces,t,8-4.25*k,2-.25*k,8-4.25*k,8.5*k,8.5*k,8.5*k,32,0,8,8,8,true,-1);return true;
        }
        if(name.equals("conduit")){Texture t=texture(true,"entity/conduit/base");if(t==null)return false;box(faces,t,3,3,3,10,10,10,0,0,6,6,6,true,-1);return true;}
        if(name.equals("decorated_pot")){
            Texture base=texture(true,"entity/decorated_pot/decorated_pot_base"),side=texture(true,"entity/decorated_pot/decorated_pot_side");if(base==null||side==null)return false;double k=.85;
            for(int i=2;i<6;i++){double[][] p=new double[3][];for(int c=0;c<3;c++){double[] at=corner(new double[]{8-7*k,-.5,8-7*k},new double[]{8+7*k,16*k-.5,8+7*k},i,c,null);p[c]=view(at[0],at[1],at[2]);}faces.add(new Face(p[0],p[1],p[2],1,0,15,16,0,side,LIGHT[i],-1));}
            box(faces,base,8-7*k,16*k-.6,8-7*k,14*k,.1,14*k,-14,13,14,0,14,true,-1);box(faces,base,8-3*k,16*k-.5,8-3*k,6*k,k,6*k,0,5,6,1,6,true,-1);box(faces,base,8-4*k,17*k-.5,8-4*k,8*k,3*k,8*k,0,0,8,3,8,true,-1);return true;
        }
        if(name.endsWith("copper_golem_statue")){
            String skin="copper_golem";for(String age:COPPER)if(name.contains(age))skin+="_"+age;Texture t=texture(true,"entity/copper_golem/"+skin);if(t==null)return false;double k=.78,f=-1.5;
            box(faces,t,8-4*k,f,8-2*k,4*k,5*k,4*k,0,27,4,5,4,true,-1);box(faces,t,8,f,8-2*k,4*k,5*k,4*k,16,27,4,5,4,true,-1);box(faces,t,8-4*k,f+5*k,8-3*k,8*k,6*k,6*k,0,15,8,6,6,true,-1);
            box(faces,t,8-7*k,f+2*k,8-2*k,3*k,10*k,4*k,36,16,3,10,4,true,-1);box(faces,t,8+4*k,f+2*k,8-2*k,3*k,10*k,4*k,50,16,3,10,4,true,-1);
            box(faces,t,8-4*k,f+11*k,8-5*k,8*k,5*k,10*k,0,0,8,5,10,true,-1);box(faces,t,8-k,f+10*k,8-6*k,2*k,3*k,2*k,56,0,2,3,2,true,-1);box(faces,t,8-k,f+16*k,8-k,2*k,4*k,2*k,37,8,2,4,2,true,-1);box(faces,t,8-2*k,f+20*k,8-2*k,4*k,4*k,4*k,37,0,4,4,4,true,-1);return true;
        }
        return false;
    }

    // ---- Drawing ----
    private static int[] draw(BlockList.Block block)throws IOException{
        List<Face> faces=new ArrayList<>();
        if(!block.modern){
            Model model=model(false,block.model.startsWith("block/")?block.model:"item/"+block.model);if(model.elements!=null)model(faces,false,model,null,1);else if(model.texture("#layer0")!=null)return flat(texture(false,model.texture("#layer0")),block.model,GREEN);
        }else{
            JsonObject item=json(true,"items/"+block.model+".json");List<Part> parts=new ArrayList<>();if(item!=null)parts(item.get("model"),parts);boolean wide=false;for(Part part:parts)wide|=part.x!=0||part.y!=0||part.z!=0;
            for(Part part:parts){
                Model model=model(true,part.model);if(model.elements!=null){model(faces,true,model,part,wide?.68:1);continue;}
                if(faces.isEmpty()&&model.texture("#layer0")!=null){int[] flat=flat(texture(true,model.texture("#layer0")),block.model,part.tint);if(flat!=null)return flat;}
            }
            if(faces.isEmpty()&&!special(faces,block.model))for(ModernBlockCatalog.Model source:new ModernBlockCatalog(ModernBlockCatalog.FILE).models(block.key)){
                Model model=new Model();for(Map.Entry<String,JsonElement> t:source.json.getAsJsonObject("textures").entrySet())model.textures.put(t.getKey(),t.getValue().getAsString().replace("bridgetap:modern/minecraft/",""));model.elements=source.json.getAsJsonArray("elements");model(faces,true,model,null,1);
            }
        }
        if(faces.isEmpty())return null;
        if(faces.get(0).texture.width>0&&outside(faces))faces=fitted(faces);
        faces.sort(Comparator.comparingDouble(face->face.depth));float[] red=new float[RAW*RAW],green=new float[RAW*RAW],blue=new float[RAW*RAW],alpha=new float[RAW*RAW];double[] depth=new double[RAW*RAW];Arrays.fill(depth,-9);
        for(Face face:faces)paint(face,red,green,blue,alpha,depth);return smooth(red,green,blue,alpha);
    }
    /** A full block with these pictures on its sides and on its top, or null when one cannot be read. */
    static BufferedImage cube(BufferedImage side,BufferedImage top){
        Texture around=reduced(side,64),above=reduced(top,64);List<Face> faces=new ArrayList<>();double[] from={0,0,0},to={16,16,16};
        for(int i=0;i<6;i++)faces.add(new Face(view(corner(from,to,i,0,null)),view(corner(from,to,i,1,null)),view(corner(from,to,i,2,null)),0,0,16,16,0,i<2?above:around,LIGHT[i],-1));
        faces.sort(Comparator.comparingDouble(face->face.depth));float[] red=new float[RAW*RAW],green=new float[RAW*RAW],blue=new float[RAW*RAW],alpha=new float[RAW*RAW];double[] depth=new double[RAW*RAW];Arrays.fill(depth,-9);
        for(Face face:faces)paint(face,red,green,blue,alpha,depth);BufferedImage made=new BufferedImage(SIZE,SIZE,BufferedImage.TYPE_INT_ARGB);int[] pixels=smooth(red,green,blue,alpha);if(pixels!=null)made.setRGB(0,0,SIZE,SIZE,pixels,0,SIZE);return made;
    }
    private static double[] view(double[] at){return view(at[0],at[1],at[2]);}
    private static double[] bounds(List<Face> faces){
        double[] box={1e9,1e9,-1e9,-1e9};for(Face f:faces)for(int i=0;i<4;i++){double x=f.p[0]+(i%2==1?f.q[0]-f.p[0]:0)+(i>1?f.r[0]-f.p[0]:0),y=f.p[1]+(i%2==1?f.q[1]-f.p[1]:0)+(i>1?f.r[1]-f.p[1]:0);box[0]=Math.min(box[0],x);box[1]=Math.min(box[1],y);box[2]=Math.max(box[2],x);box[3]=Math.max(box[3],y);}return box;
    }
    private static boolean outside(List<Face> faces){double[] b=bounds(faces);return b[0]<0||b[1]<0||b[2]>RAW||b[3]>RAW;}
    /** Shapes larger than a block, such as beds, are made smaller to stay in their slot. */
    private static List<Face> fitted(List<Face> faces){
        double[] b=bounds(faces);double k=Math.min(1,(RAW-4)/Math.max(b[2]-b[0],b[3]-b[1])),dx=RAW/2.0-(b[0]+b[2])/2*k,dy=RAW/2.0-(b[1]+b[3])/2*k;List<Face> result=new ArrayList<>();
        for(Face f:faces){double[][] p={f.p,f.q,f.r};for(int i=0;i<3;i++)p[i]=new double[]{p[i][0]*k+dx,p[i][1]*k+dy,p[i][2]};result.add(new Face(p[0],p[1],p[2],f.u0,f.v0,f.u1,f.v1,f.turn,f.texture,f.light,f.tint));}return result;
    }
    private static void paint(Face f,float[] red,float[] green,float[] blue,float[] alpha,double[] depth){
        double ux=f.q[0]-f.p[0],uy=f.q[1]-f.p[1],vx=f.r[0]-f.p[0],vy=f.r[1]-f.p[1],det=ux*vy-uy*vx;if(det<=1e-6)return;
        int x0=(int)Math.max(0,Math.floor(Math.min(Math.min(f.p[0],f.q[0]),Math.min(f.r[0],f.r[0]+ux)))),x1=(int)Math.min(RAW-1,Math.ceil(Math.max(Math.max(f.p[0],f.q[0]),Math.max(f.r[0],f.r[0]+ux)))),y0=(int)Math.max(0,Math.floor(Math.min(Math.min(f.p[1],f.q[1]),Math.min(f.r[1],f.r[1]+uy)))),y1=(int)Math.min(RAW-1,Math.ceil(Math.max(Math.max(f.p[1],f.q[1]),Math.max(f.r[1],f.r[1]+uy))));
        int tw=f.texture.width,th=f.texture.height;double lr=((f.tint>>16)&255)/255.0*f.light,lg=((f.tint>>8)&255)/255.0*f.light,lb=(f.tint&255)/255.0*f.light;
        for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++){
            double px=x+.5-f.p[0],py=y+.5-f.p[1],s=(px*vy-py*vx)/det,t=(ux*py-uy*px)/det;if(s<-1e-4||s>1.0001||t<-1e-4||t>1.0001)continue;
            int at=y*RAW+x;double z=f.p[2]+s*(f.q[2]-f.p[2])+t*(f.r[2]-f.p[2]);if(z<depth[at]-1e-3)continue;
            for(int i=0;i<f.turn;i++){double old=s;s=t;t=1-old;}
            int tx=Math.max(0,Math.min(tw-1,(int)((f.u0+(f.u1-f.u0)*Math.max(1e-4,Math.min(.9999,s)))*tw/16))),ty=Math.max(0,Math.min(th-1,(int)((f.v0+(f.v1-f.v0)*Math.max(1e-4,Math.min(.9999,t)))*th/16))),c=f.texture.pixels[ty*tw+tx];float cover=(c>>>24)/255f;if(cover<.02f)continue;float rest=1-cover;
            red[at]=red[at]*rest+(float)(((c>>16)&255)*lr)*cover;green[at]=green[at]*rest+(float)(((c>>8)&255)*lg)*cover;blue[at]=blue[at]*rest+(float)((c&255)*lb)*cover;alpha[at]=alpha[at]*rest+cover;if(cover>.6f)depth[at]=z;
        }
    }
    private static int[] smooth(float[] red,float[] green,float[] blue,float[] alpha){
        int[] result=new int[SIZE*SIZE];boolean any=false;
        for(int y=0;y<SIZE;y++)for(int x=0;x<SIZE;x++){float r=0,g=0,b=0,a=0;for(int i=0;i<4;i++){int at=(2*y+i/2)*RAW+2*x+i%2;r+=red[at];g+=green[at];b+=blue[at];a+=alpha[at];}if(a>0){any=true;result[y*SIZE+x]=Math.min(255,Math.round(a*255/4))<<24|Math.min(255,Math.round(r/a))<<16|Math.min(255,Math.round(g/a))<<8|Math.min(255,Math.round(b/a));}}
        return any?bleed(result):null;
    }
    /** Transparent neighbours take the color of the edge, or linear filtering would draw a dark outline. */
    private static int[] bleed(int[] image){
        int[] before=image.clone();for(int y=0;y<SIZE;y++)for(int x=0;x<SIZE;x++)if(before[y*SIZE+x]>>>24==0)for(int i=0;i<4;i++){int nx=x+(i==0?1:i==1?-1:0),ny=y+(i==2?1:i==3?-1:0);if(nx>=0&&ny>=0&&nx<SIZE&&ny<SIZE&&before[ny*SIZE+nx]>>>24!=0){image[y*SIZE+x]=before[ny*SIZE+nx]&0xFFFFFF;break;}}return image;
    }
    /** Plants, rails, panes and other flat items. Grey leaves and grass take the green of a plain. */
    private static int[] flat(Texture t,String name,int tint){
        if(t==null)return null;int from=6,size=SIZE-2*from;int[] result=new int[SIZE*SIZE];long spread=0,count=0;
        for(int c:t.pixels)if(c>>>24>20){int r=(c>>16)&255,g=(c>>8)&255,b=c&255;spread+=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));count++;}if(count==0)return null;
        boolean green=spread<count*4&&!name.contains("flower")&&name.matches(".*(grass|fern|vine|lily|leaf|bush).*");
        for(int y=0;y<size;y++)for(int x=0;x<size;x++){int c=t.pixels[y*t.height/size*t.width+x*t.width/size];if(green)c=c&0xFF000000|((c>>16)&255)*((tint>>16)&255)/255<<16|((c>>8)&255)*((tint>>8)&255)/255<<8|(c&255)*(tint&255)/255;result[(y+from)*SIZE+x+from]=c;}
        return bleed(result);
    }
    private BlockIcons(){}
}
