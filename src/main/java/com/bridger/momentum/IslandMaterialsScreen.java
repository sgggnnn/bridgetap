package com.bridger.momentum;

import java.util.*;
import net.minecraft.unmapped.*;

/** Replaces the blocks of an island: a click on one of its blocks, then a click on the new one. */
public final class IslandMaterialsScreen extends BlockScreen {
    private static final int SIDE=236,PICKER=X+SIDE+10,COLUMNS=7,ROWS=4,SLOT=32;
    private static boolean isometric=true;private static int drawings;
    private final IslandScreen parent;private final IslandTemplate source;
    /** The island on screen, and the same island before the change being made. */
    private IslandTemplate island,base;private final Deque<IslandTemplate> undo=new ArrayDeque<>();
    private BlockList.Block from,to;private int replaced,first;private String name;
    private Map<BlockList.Block,Integer> kinds;private String picture;private java.awt.image.BufferedImage drawn;private IslandPreview above;
    public IslandMaterialsScreen(IslandScreen parent,IslandTemplate source){
        this.parent=parent;this.source=source;name=(source.name.length()>54?source.name.substring(0,54):source.name)+" - Custom";show(source);base=source;from=kinds.keySet().iterator().next();
    }
    private void show(IslandTemplate value){island=value;kinds=IslandMaterials.kinds(value);picture="materials:"+ ++drawings;above=null;}
    private void select(BlockList.Block block){base=island;from=block;to=null;problem="";}
    private void choose(BlockList.Block block){
        try{
            if(block.modern)ModernAppearance.prepareIsland(Collections.singleton(block.key));
            else{C_81592558 known=C_81592558.m_58693857(block.key);if(known==null||known.m_43136364()!=3)throw new IllegalArgumentException("Islands cannot use this block.");}
            IslandTemplate next=IslandMaterials.replace(base,from,block);if(to==null)undo.push(base);to=block;replaced=IslandMaterials.kinds(base).entrySet().stream().filter(kind->kind.getKey().id.equals(from.id)).mapToInt(Map.Entry::getValue).sum();show(next);problem="";
        }catch(Exception ex){problem=ex.getMessage()==null?"Islands cannot use this block.":ex.getMessage();}
    }
    private void original(){if(to==null)return;show(undo.pop());to=null;problem="";}
    private void undo(){if(undo.isEmpty())return;show(undo.pop());base=island;to=null;problem="";if(kinds.keySet().stream().noneMatch(kind->kind.id.equals(from.id)))from=kinds.keySet().iterator().next();}
    private void reset(){undo.clear();show(source);base=source;to=null;from=kinds.keySet().iterator().next();problem="";}
    private void world(){try{ModernAppearance.prepareIsland(IslandMaterials.palette(island));IslandOverlay.beginAutoPreview(island);open(new IslandMaterialWorldPreviewScreen(this));}catch(Exception ex){problem=ex.getMessage()==null?"Join a world first.":ex.getMessage();}}
    private void save(){
        try{
            IslandTemplate saved=new IslandTemplate(name.trim(),island.width,island.height,island.depth,island.originX,island.originY,island.originZ,island.blocks,island.anchorX,island.anchorY,island.anchorZ,island.bothIslands);
            parent.copiedFile(IslandLibrary.save(saved,"saved"),"Custom island saved. Click Place island to see it in the world.");open(parent);
        }catch(Exception ex){problem=ex.getMessage()==null?"Could not save this island.":ex.getMessage();}
    }
    @Override protected int canvasWidth(){return fillWidth(MenuTabs.BASE,764,764);}
    @Override protected void paint(){
        int end=PICKER+BlockPicker.WIDTH;pageTitle("Island blocks","1. Click a block of the island.  2. Click its replacement.",end-X-200);
        button("Preview in world",end-188,11,110,21,true,false,false,"Shows this island in your world before you save it",this::world);button("Back",end-72,11,72,21,true,false,this::back);
        panel(X,TOP,SIDE,190);if(isometric){java.awt.image.BufferedImage image=IslandImages.island(picture,()->island);if(image!=null)drawn=image;if(drawn!=null)picture(drawn,X+10,TOP+16,SIDE-20,168);}
        else{if(above==null)above=new IslandPreview(island);above.paint(ui,X+6,TOP+22,SIDE-12,162,"");}
        clipped(source.name,X+8,TOP+5,SIDE-60,TEXT);button(isometric?"3D":"Top",X+SIDE-42,TOP+4,36,17,true,false,false,"Changes the view",()->isometric=!isometric);
        int y=TOP+197;MenuSkin.title(ui,"Blocks of this island",X,y);right(kinds.size()+(kinds.size()==1?" kind":" kinds"),X+SIDE,y,MUTED);y+=15;
        List<BlockList.Block> blocks=new ArrayList<>(kinds.keySet());int rows=(blocks.size()+COLUMNS-1)/COLUMNS;first=Math.max(0,Math.min(first,rows-ROWS));BlockList.Block marked=to==null?from:to;
        for(int i=first*COLUMNS;i<Math.min(blocks.size(),(first+ROWS)*COLUMNS);i++){
            BlockList.Block block=blocks.get(i);int sx=X+(i%COLUMNS)*33,sy=y+(i/COLUMNS-first)*33;boolean hover=over(sx,sy,SLOT,SLOT);MenuSkin.slot(ui,sx,sy,SLOT,hover);icon(block,sx+2,sy+2,28);
            String count=String.valueOf(kinds.get(block));int cx=sx+SLOT-2-ui.width(count);text(count,cx+1,sy+SLOT-10,0xFF202020);text(count,cx,sy+SLOT-11,0xFFFFFFFF);if(block.id.equals(marked.id))MenuSkin.chosen(ui,sx,sy,SLOT);
            if(hover&&dropdown.isEmpty())later(()->BlockPicker.tip(this,block.name,count+(count.equals("1")?" block":" blocks")));region(sx,sy,SLOT,SLOT,()->{focus="";select(block);});
        }
        if(rows>ROWS){int track=ROWS*33-2,size=Math.max(12,track*ROWS/rows);MenuSkin.scrollbar(ui,X+SIDE-3,y,track,(track-size)*first/(rows-ROWS),size);}
        y+=ROWS*33+5;MenuSkin.panel(ui,X,y,SIDE,42);MenuSkin.slot(ui,X+7,y+6,30,false);icon(from,X+9,y+8,26);ui.polygon(new double[]{X+45,X+45,X+51},new double[]{y+16,y+26,y+21},TEXT);MenuSkin.slot(ui,X+59,y+6,30,false);if(to!=null)icon(to,X+61,y+8,26);
        clipped(to==null?from.name:to.name,X+97,y+9,SIDE-103,TEXT);clipped(to==null?"Choose its replacement":replaced+(replaced==1?" block replaced":" blocks replaced"),X+97,y+21,SIDE-103,MUTED);
        y+=47;int half=SIDE/2-3;button("Undo",X,y,half,21,!undo.isEmpty(),false,false,"",this::undo);button("Reset the island",X+SIDE-half,y,half,21,!undo.isEmpty(),false,false,"",this::reset);
        input("name",name,"Name of the new island",X,y+25,SIDE,21,64,value->name=value);button("Save as new island",X,TOP+HIGH-21,SIDE,21,!name.trim().isEmpty(),true,this::save);
        picker.paint(PICKER,TOP,HIGH,to==null?from:to,"Original block","Puts the block of this island back",to!=null,this::original,this::choose);
    }
    @Override protected void scroll(int x,int y,int direction){if(x<PICKER)first+=direction;else super.scroll(x,y,direction);}
    @Override protected void back(){open(parent);}
}
