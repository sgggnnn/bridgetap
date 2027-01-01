package com.bridger.momentum;

import java.util.*;
import net.minecraft.unmapped.*;

/** Look of the blocks placed by the player. A click on a block applies it at once. */
public final class PlacementAppearanceScreen extends BlockScreen {
    private static final BlockList.Block SANDSTONE=BlockList.find("minecraft:sandstone",0);
    private final C_85740840 parent;
    public PlacementAppearanceScreen(C_85740840 parent){this.parent=parent;}
    private void apply(String key,int meta,boolean enabled){try{PlacementAppearance.apply(key,meta,enabled);problem="";}catch(Exception ex){problem=ex.getMessage()==null?"This block cannot be used.":ex.getMessage();}}
    private void random(){try{AttemptRandomizer.toggleBlocks("");problem="";}catch(Exception ex){problem="Could not save this setting.";}}
    @Override protected void paint(){
        boolean on=PlacementAppearance.enabled();BlockList.Block chosen=BlockList.find(PlacementAppearance.block(),PlacementAppearance.metadata());int end=canvasWidth()-16;
        pageTitle("Placed blocks","Click a block: the blocks you place look like it. Only you see it.",PANEL_X-X);
        option("Change my blocks","",on,end-150,8,150,()->apply(PlacementAppearance.block(),PlacementAppearance.metadata(),!on));
        picker.paint(X,TOP,HIGH,on?chosen:null,"Normal block","Shows the blocks you really place",on,()->apply(PlacementAppearance.block(),PlacementAppearance.metadata(),false),block->apply(block.key,block.meta,true));
        int x=PANEL_X,w=panelWidth(),in=x+12,iw=w-24;panel(x,TOP,w,HIGH);
        String name=on?chosen.name:"Normal blocks";MenuSkin.strong(ui,name,x+Math.max(6,(w-MenuSkin.strongWidth(ui,name))/2),TOP+9,TEXT,1);centered(on?chosen.version():"The blocks you hold",x,TOP+22,w,MUTED);
        List<BlockList.Block> blocks=new ArrayList<>(Collections.nCopies(2,SANDSTONE));blocks.addAll(Collections.nCopies(5,on?chosen:SANDSTONE));example(blocks,x+10,TOP+40,w-20,170,56);centered("Your bridge in the game",x,TOP+215,w,MUTED);
        int y=TOP+236;MenuSkin.divider(ui,x+10,y,w-20);option("Random block","A new block at each run",AttemptRandomizer.blocks(),in,y+8,iw,this::random);
        y+=40;MenuSkin.divider(ui,x+10,y,w-20);y=modernRow(in,y+7,iw);
        MenuSkin.divider(ui,x+10,y+6,w-20);clipped("Looks and sounds only:",in,y+13,iw,MUTED);clipped("the server sees your own.",in,y+25,iw,MUTED);
    }
    /** State of the imported 26.2 blocks with both ways to import them. Returns its end. */
    private int modernRow(int x,int y,int w){
        boolean busy=ModernAppearance.importing(),ready=!ModernAppearance.blocks().isEmpty();text("Blocks from 26.2",x,y,TEXT);right(busy?"Importing...":ready?"Ready":"Not added",x+w,y,busy?MUTED:ready?GREEN:RED);
        clipped(busy||!ready?ModernAppearance.status():"Concrete, cherry, copper...",x,y+12,w,MUTED);int half=(w-8)/2;
        button("Import a JAR",x,y+28,half,21,!busy,false,false,"Choose the Minecraft 26.2 client file on your computer",ModernAppearance::browse);button("Download",x+half+8,y+28,w-half-8,21,!busy,false,false,"Downloads Minecraft 26.2 from Mojang",ModernAppearance::download);return y+50;
    }
    @Override protected void back(){open(parent);}
}
