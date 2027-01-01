package com.bridger.momentum;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

/** Small scenes behind block previews: a daylight sky, and a bridge seen like the block icons. */
final class BlockScenes {
    private static final Map<String,BufferedImage> SKIES=new LinkedHashMap<String,BufferedImage>(8,.75f,true){@Override protected boolean removeEldestEntry(Map.Entry<String,BufferedImage> old){return size()>6;}};
    /** Daylight sky with flat Minecraft clouds, for a frame of this size in canvas units. */
    static synchronized BufferedImage sky(int width,int height,int radius){
        String id=width+"/"+height+"/"+radius;BufferedImage known=SKIES.get(id);if(known!=null)return known;
        int w=width*2,h=height*2,cell=12;BufferedImage image=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);boolean[][] cloud=new boolean[w/cell+2][h/cell+2];Random random=new Random(11);
        for(int i=0;i<w*h/9000+2;i++){int x=random.nextInt(cloud.length),y=1+random.nextInt(Math.max(1,cloud[0].length*3/4)),wide=3+random.nextInt(6),high=1+random.nextInt(2);for(int a=0;a<wide;a++)for(int b=0;b<high;b++)if(x+a<cloud.length&&y+b<cloud[0].length)cloud[x+a][y+b]=true;}
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){int color=UiTheme.blend(0xFF5F9FE0,0xFFCFE6F7,Math.min(1,y/(h*.9)));if(cloud[x/cell][y/cell])color=UiTheme.blend(color,0xFFFFFFFF,!cloud[x/cell][y/cell+1]&&y%cell>=cell-3?.5:.8);image.setRGB(x,y,color);}
        if(radius>0){BufferedImage round=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);Graphics2D g=round.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.fill(new RoundRectangle2D.Double(0,0,w,h,radius*4,radius*4));g.setComposite(AlphaComposite.SrcIn);g.drawImage(image,0,0,null);g.dispose();image=round;}
        SKIES.put(id,image);return image;
    }
    /** Blocks one behind the other, from the nearest island to the last block. Null icons are still being drawn. */
    static void bridge(UiCanvas ui,List<BlockList.Block> blocks,int x,int y,int w,int size){
        double dx=size*.442,dy=size*.221,left=x+(w-dx*(blocks.size()-1)-size)/2;
        for(int i=0;i<blocks.size();i++){BufferedImage icon=BlockIcons.icon(blocks.get(i));if(icon!=null)ui.image(icon,left+i*dx,y+i*dy,size,size,0xFFFFFFFF);}
    }
    private BlockScenes(){}
}
