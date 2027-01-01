package com.bridger.momentum;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.zip.*;

/** Pictures of the skies and sandstones inside resource packs, read on two workers. Skies are large, so a small copy of each stays on the disk. */
final class PackPictures {
    static final BufferedImage NONE=new BufferedImage(1,1,BufferedImage.TYPE_INT_ARGB);
    private static final Map<String,BufferedImage> KNOWN=new LinkedHashMap<String,BufferedImage>(64,.75f,true){@Override protected boolean removeEldestEntry(Map.Entry<String,BufferedImage> old){return size()>80;}};
    private static final Set<String> PENDING=new HashSet<>();
    private static final ThreadPoolExecutor WORKER=new ThreadPoolExecutor(2,2,0,TimeUnit.SECONDS,new LinkedBlockingDeque<>(),task->{Thread thread=new Thread(task,"BridgeTap pack pictures");thread.setDaemon(true);thread.setPriority(Thread.MIN_PRIORITY);return thread;});

    /** Picture of a pack for its card, or null while it is being read. */
    static synchronized BufferedImage card(File pack,boolean sandstone){
        String id=(sandstone?"blocks:":"sky:")+pack.lastModified()+":"+pack;BufferedImage known=KNOWN.get(id);if(known!=null)return known;
        if(PENDING.size()<24&&PENDING.add(id))WORKER.execute(()->{BufferedImage made=NONE;try{made=sandstone?blocks(pack,OverlayRecolor.Settings.original()):kept(pack);}catch(IOException|RuntimeException|OutOfMemoryError unreadable){}synchronized(PackPictures.class){PENDING.remove(id);KNOWN.put(id,made);}});
        return null;
    }
    private static final Path FOLDER=Paths.get("config","bridgetap","sky-pictures");
    private static BufferedImage kept(File pack)throws IOException{
        Path file=FOLDER.resolve(UUID.nameUUIDFromBytes((pack.getAbsolutePath()+"|"+pack.lastModified()+"|"+pack.length()).getBytes(java.nio.charset.StandardCharsets.UTF_8))+".jpg");
        if(Files.isRegularFile(file))try{BufferedImage image=javax.imageio.ImageIO.read(file.toFile());if(image!=null)return image;}catch(IOException damaged){}
        BufferedImage image=sky(read(pack,largest(pack)));double scale=Math.min(1,480.0/image.getWidth());int w=Math.max(1,(int)(image.getWidth()*scale)),h=Math.max(1,(int)(image.getHeight()*scale));
        BufferedImage small=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=small.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(image,0,0,w,h,null);g.dispose();
        try{Files.createDirectories(FOLDER);Path part=FOLDER.resolve(file.getFileName()+"."+Thread.currentThread().getId());javax.imageio.ImageIO.write(small,"jpg",part.toFile());Files.move(part,file,StandardCopyOption.REPLACE_EXISTING);}catch(IOException full){}
        return small;
    }
    static synchronized void clear(){KNOWN.clear();}
    private static String path(String name){return name.replace('\\','/').toLowerCase(Locale.ROOT);}
    /** The day sky of a pack is its heaviest picture: clouds and stars are small files. */
    private static String largest(File pack)throws IOException{
        List<String> names=OverlayRecolor.textures(pack,false,false);String best=null;long most=-1;
        try(ZipFile zip=pack.isDirectory()?null:new ZipFile(pack)){
            for(String name:names){long size=zip==null?Files.size(pack.toPath().resolve(name)):zip.getEntry(name).getSize();if(path(name).contains("/world0/"))size+=1L<<40;if(size>most){most=size;best=name;}}
        }
        if(best==null)throw new IOException("No sky");return best;
    }
    private static BufferedImage read(File pack,String name)throws IOException{
        if(pack.isDirectory()){Path root=pack.toPath().toRealPath(),file=root.resolve(name).toRealPath();if(!file.startsWith(root))throw new IOException("Texture is outside the source pack.");try(InputStream in=Files.newInputStream(file)){return OverlayRecolor.decode(new ByteArrayInputStream(OverlayRecolor.bounded(in,64*1024*1024)),true);}}
        try(ZipFile zip=new ZipFile(pack);InputStream in=zip.getInputStream(zip.getEntry(name))){return OverlayRecolor.decode(new ByteArrayInputStream(OverlayRecolor.bounded(in,64*1024*1024)),true);}
    }
    /** Skies hold six faces, three by two. The four sides are the top right one and the lower row. */
    static BufferedImage sky(BufferedImage image){
        int w=image.getWidth(),h=image.getHeight();if(Math.abs(w*2-h*3)>h/8||h<4)return image;
        BufferedImage half=new BufferedImage(w,h/2,BufferedImage.TYPE_INT_ARGB);Graphics2D g=half.createGraphics();g.drawImage(image,0,-(h-h/2),null);g.dispose();return half;
    }
    /** Part of an image that fills a frame, in its own colors on black, with round corners. */
    static BufferedImage framed(BufferedImage image,int width,int height,int radius){
        double scale=Math.max(width*2.0/image.getWidth(),height*2.0/image.getHeight());int w=width*2,h=height*2;double iw=image.getWidth()*scale,ih=image.getHeight()*scale;
        BufferedImage made=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);Graphics2D g=made.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setColor(Color.BLACK);g.fillRoundRect(0,0,w,h,radius*4,radius*4);g.setComposite(AlphaComposite.SrcAtop);g.drawImage(image,(int)Math.round((w-iw)/2),(int)Math.round((h-ih)/2),(int)Math.ceil(iw),(int)Math.ceil(ih),null);g.dispose();return made;
    }
    /** Normal, smooth and carved sandstone as blocks side by side. Missing faces use the normal one. */
    static BufferedImage blocks(File pack,OverlayRecolor.Settings settings)throws IOException{
        Map<String,String> names=new HashMap<>();boolean red=true;for(int pass=0;pass<2&&names.isEmpty();pass++,red=!red)for(String name:OverlayRecolor.textures(pack,true,true)){
            String mapped=SandstoneOverlayCreator.mapped(path(name),true);if(mapped==null)continue;String file=mapped.substring(mapped.lastIndexOf('/')+1,mapped.length()-4);if(file.startsWith("red_")==red)continue;names.put(file.replace("red_sandstone_","").replace("sandstone_",""),name);
        }
        if(names.isEmpty())throw new IOException("No sandstone");String any=names.containsKey("normal")?names.get("normal"):names.values().iterator().next();Map<String,BufferedImage> read=new HashMap<>();String[] sides={"normal","smooth","carved"};
        BufferedImage made=new BufferedImage(BlockIcons.SIZE*3,BlockIcons.SIZE,BufferedImage.TYPE_INT_ARGB);
        for(int i=0;i<3;i++){
            BufferedImage[] faces=new BufferedImage[2];for(int j=0;j<2;j++){String name=names.getOrDefault(j==0?sides[i]:"top",any);BufferedImage face=read.get(name);if(face==null){face=OverlayRecolor.apply(read(pack,name),settings.forTexture(name));read.put(name,face);}faces[j]=face;}
            BufferedImage cube=BlockIcons.cube(faces[0],faces[1]);made.setRGB(i*BlockIcons.SIZE,0,BlockIcons.SIZE,BlockIcons.SIZE,cube.getRGB(0,0,BlockIcons.SIZE,BlockIcons.SIZE,null,0,BlockIcons.SIZE),0,BlockIcons.SIZE);
        }
        return made;
    }
    private PackPictures(){}
}
