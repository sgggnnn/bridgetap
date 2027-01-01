package com.bridger.momentum;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

/** The blocks of the creative inventory in slots, with its tabs, a search and the last blocks. One click chooses. */
final class BlockPicker {
    static final int WIDTH=488,COLUMNS=16;
    private static final int STEP_Y=30,SLOT=29,RECENT=9;private static final double STEP=29.75;
    private static final String[] VERSIONS={"1.8.9 + 26.2","Only 1.8.9","Only 26.2"};
    /** Kept between the pages, so the player finds the same tab again. */
    private static int category=1,version;
    private final BridgeScreen screen;private String search="";private int first,rows=1,total,left,top;private boolean dragging;
    BlockPicker(BridgeScreen screen){this.screen=screen;}

    private List<BlockList.Block> blocks(){return BlockList.list(category,version,search);}
    private int column(int i){return left+2+(int)Math.round(i*STEP);}
    /** Slot under the mouse, or -1. */
    private int slot(){
        int x=screen.mouseX-left-2,y=screen.mouseY-top-2;if(x<0||y<0||y>=rows*STEP_Y)return -1;int column=(int)(x/STEP);if(column>=COLUMNS)return -1;return (first+y/STEP_Y)*COLUMNS+column;
    }
    void paint(int x,int y,int height,BlockList.Block chosen,String action,String hint,boolean enabled,Runnable original,Consumer<BlockList.Block> choose){
        UiCanvas ui=screen.ui;BlockIcons.refresh();
        screen.input("blocks",search,"Search a block: red wool, stairs, glass...",x,y,WIDTH-130,21,40,value->{search=value;first=0;});
        if(!search.isEmpty()){int cx=x+WIDTH-146;boolean hover=screen.over(cx-4,y,16,21);int ink=hover?MenuSkin.fieldInk(false):MenuSkin.fieldInk(true);for(int side=-1;side<=1;side+=2)ui.polygon(new double[]{cx,cx+1,cx+7,cx+6},new double[]{y+10.5-side*3+.5*side,y+10.5-side*3-.5*side,y+10.5+side*3-.5*side,y+10.5+side*3+.5*side},ink);screen.region(cx-4,y,16,21,()->{search="";first=0;screen.focus="";});}
        screen.dropdown("versions",VERSIONS[version],VERSIONS,version,x+WIDTH-124,y-3,124,value->{version=value;first=0;});
        for(int i=0;i<BlockList.CATEGORIES.length;i++){
            final int index=i;int tx=x+(int)Math.round(i*WIDTH/7.0),tw=(int)Math.round(WIDTH/7.0)-3;boolean on=search.trim().isEmpty()&&i==category,hover=screen.over(tx,y+25,tw,24);MenuSkin.row(ui,tx,y+25,tw,24,on,hover);
            BufferedImage icon=BlockIcons.icon(BlockList.categoryIcon(i));if(icon!=null)ui.image(icon,tx+4,y+28,18,18,0xFFFFFFFF);screen.clipped(BlockList.CATEGORIES[i],tx+24,y+31,tw-22,on?UiTheme.TEXT:hover?UiTheme.TEXT:UiTheme.SECONDARY);
            screen.region(tx,y+25,tw,24,()->{category=index;first=0;search="";screen.focus="";});
        }
        List<BlockList.Block> blocks=blocks();left=x;top=y+54;rows=Math.max(1,(height-54-40)/STEP_Y);total=(blocks.size()+COLUMNS-1)/COLUMNS;first=Math.max(0,Math.min(first,total-rows));
        MenuSkin.well(ui,x,top,WIDTH,rows*STEP_Y+4);boolean free=screen.dropdown.isEmpty();int over=free?slot():-1;BlockList.Block named=over>=0&&over<blocks.size()?blocks.get(over):null;
        for(int row=0;row<rows;row++){
            int at=(first+row)*COLUMNS,sy=top+2+row*STEP_Y;List<BlockList.Block> line=at>=blocks.size()?Collections.<BlockList.Block>emptyList():blocks.subList(at,Math.min(blocks.size(),at+COLUMNS));slots(ui,line,sy);
            if(named!=null&&over/COLUMNS==first+row)MenuSkin.slot(ui,column(over%COLUMNS),sy,SLOT,true);
            if(line.isEmpty())continue;List<BlockList.Block> full=new ArrayList<>(line);while(full.size()<COLUMNS)full.add(null);BufferedImage icons=BlockIcons.row(full);if(icons!=null)ui.image(icons,x+2-.4,sy+1,STEP*COLUMNS,STEP*BlockIcons.SIZE/BlockIcons.CELL,0xFFFFFFFF);
            if(chosen!=null)for(int i=0;i<line.size();i++)if(line.get(i)!=null&&line.get(i).id.equals(chosen.id))MenuSkin.chosen(ui,column(i),sy,SLOT);
        }
        if(blocks.isEmpty()){String none=version==2&&BlockList.imported()==0?"Import Minecraft 26.2 to see its blocks.":"No block matches this search.";screen.text(none,x+(WIDTH-ui.width(none))/2,top+40,UiTheme.SECONDARY);}
        screen.region(x,top,WIDTH-9,rows*STEP_Y+4,()->{screen.focus="";int i=slot();List<BlockList.Block> now=blocks();if(i>=0&&i<now.size()&&now.get(i)!=null)choose(now.get(i),choose);});
        if(total>rows){int track=rows*STEP_Y-2,size=Math.max(14,track*rows/total);MenuSkin.scrollbar(ui,x+WIDTH-7,top+3,track,(track-size)*first/(total-rows),size);screen.region(x+WIDTH-9,top,9,track+6,()->{screen.focus="";dragging=true;drag(screen.mouseY);});}
        int y2=y+height-30,rx=x+ui.width("Recent")+8;screen.text("Recent",x,y2+9,UiTheme.SECONDARY);
        for(BlockList.Block block:recent()){
            boolean hover=free&&screen.over(rx,y2,SLOT,SLOT);MenuSkin.slot(ui,rx,y2,SLOT,hover);BufferedImage icon=BlockIcons.icon(block);if(icon!=null)ui.image(icon,rx+1,y2+1,27,27,0xFFFFFFFF);
            if(chosen!=null&&block.id.equals(chosen.id))MenuSkin.chosen(ui,rx,y2,SLOT);if(hover)named=block;screen.region(rx,y2,SLOT,SLOT,()->choose(block,choose));rx+=30;
        }
        screen.button(action,x+WIDTH-112,y2+4,112,21,enabled,false,false,hint,original);
        String count=blocks.size()-Collections.frequency(blocks,null)+" blocks";if(rx+ui.width(count)+6<x+WIDTH-118)screen.text(count,x+WIDTH-118-ui.width(count),y2+9,UiTheme.SECONDARY);
        if(named!=null){BlockList.Block shown=named;screen.later(()->tip(screen,shown.name,shown.version()));}
    }
    /** Name box next to the mouse, like the one of an item. */
    static void tip(BridgeScreen screen,String name,String detail){
        UiCanvas ui=screen.ui;int w=Math.max(ui.width(name),ui.width(detail))+12,x=Math.min(screen.mouseX+10,screen.canvasWidth()-w-4),y=Math.max(4,Math.min(screen.mouseY+14,screen.canvasHeight()-32));MenuSkin.blockTip(ui,x,y,w,27);ui.text(name,x+6,y+2,0xFFFFFFFF);ui.text(detail,x+6,y+13,0xFFA8A8B8);
    }
    private void choose(BlockList.Block block,Consumer<BlockList.Block> choose){screen.focus="";remember(block);choose.accept(block);}
    void scroll(int direction){first=Math.max(0,Math.min(Math.max(0,total-rows),first+direction*2));}
    boolean over(){return screen.over(left,top,WIDTH,rows*STEP_Y+4);}
    void drag(int y){if(!dragging||total<=rows)return;int track=rows*STEP_Y-2,size=Math.max(14,track*rows/total);first=Math.max(0,Math.min(total-rows,(int)Math.round((y-top-3-size/2.0)*(total-rows)/Math.max(1,track-size))));}
    void release(){dragging=false;}

    private static BufferedImage slotRow;private static int slotColor;
    /** Rounded slots come from one picture, because every rounded shape costs a shader call. */
    private void slots(UiCanvas ui,List<BlockList.Block> line,int y){
        boolean full=line.size()==COLUMNS&&!line.contains(null);
        if(full&&UiTheme.radius()>0){
            int color=UiTheme.light()?0x1823262B:0x17FFFFFF;if(slotRow==null||slotColor!=color){slotColor=color;BufferedImage made=new BufferedImage(COLUMNS*64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=made.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setColor(new Color(color&0xFFFFFF|0xFF000000));for(int i=0;i<COLUMNS;i++)g.fillRoundRect(i*64,1,62,62,18,18);g.dispose();
                for(int i=0;i<64;i++)for(int j=0;j<COLUMNS*64;j++)made.setRGB(j,i,(made.getRGB(j,i)>>>24)*(color>>>24)/255<<24|color&0xFFFFFF);slotRow=made;}
            ui.image(slotRow,left+2,y,STEP*COLUMNS,STEP,0xFFFFFFFF);return;
        }
        boolean all=UiTheme.style()==ThemeManager.Appearance.INVENTORY;for(int i=0;i<COLUMNS;i++)if(all||i<line.size()&&line.get(i)!=null)MenuSkin.slot(ui,column(i),y,SLOT,false);
    }

    // ---- Last blocks ----
    private static final Path FILE=Paths.get("config","bridgetap","recent-blocks.txt");
    private static final String[] START={"minecraft:wool:14","minecraft:sandstone:0","minecraft:wool:3","modern:white_concrete:0","minecraft:packed_ice:0","minecraft:quartz_block:0","modern:cherry_planks:0","minecraft:glowstone:0","minecraft:wool:15"};
    private static List<String> recent;
    private static List<BlockList.Block> recent(){
        if(recent==null){recent=new ArrayList<>();try{for(String line:Files.readAllLines(FILE,StandardCharsets.UTF_8))if(line.matches("[a-z0-9_]+:[a-z0-9_]+:\\d{1,2}")&&recent.size()<RECENT)recent.add(line);}catch(IOException|RuntimeException missing){}for(String id:START)if(recent.size()<RECENT&&!recent.contains(id))recent.add(id);}
        List<BlockList.Block> result=new ArrayList<>();for(String id:recent){int cut=id.lastIndexOf(':');if(id.startsWith("modern:")&&BlockList.imported()==0)continue;result.add(BlockList.find(id.substring(0,cut),Integer.parseInt(id.substring(cut+1))));}return result;
    }
    static void remember(BlockList.Block block){
        recent();if(recent.contains(block.id))return;recent.add(0,block.id);while(recent.size()>RECENT)recent.remove(recent.size()-1);
        try{Files.createDirectories(FILE.getParent());Files.write(FILE,recent,StandardCharsets.UTF_8);}catch(IOException ignored){}
    }
}
