package com.bridger.momentum;

import java.io.IOException;
import java.util.*;
import net.minecraft.unmapped.*;

/** One block for each technique: a click on a technique, then a click on its block. */
public final class SectionBlocksScreen extends BlockScreen {
    private static final int SIDE=236,PICKER=X+SIDE+10,ROW=39;
    private interface Change{void run()throws IOException;}
    private final C_85740840 parent;private SectionBlocks.Section section=SectionBlocks.Section.TAP;
    public SectionBlocksScreen(C_85740840 parent){this.parent=parent;}
    private static BlockList.Block block(SectionBlocks.Section section){SectionBlocks.Style style=SectionBlocks.style(section);return style.on?BlockList.find(style.block,style.variant):null;}
    private void apply(Change change){try{change.run();PlacementAppearance.refreshSections();problem="";}catch(IOException|RuntimeException ex){problem="Could not save: "+ex.getMessage();}}
    private void usual(){SectionBlocks.Style style=SectionBlocks.style(section);apply(()->SectionBlocks.style(section,new SectionBlocks.Style(false,style.block,style.variant)));}
    private void choose(BlockList.Block block){apply(()->SectionBlocks.style(section,new SectionBlocks.Style(true,block.key,block.meta)));}
    @Override protected int canvasWidth(){return fillWidth(MenuTabs.BASE,764,764);}
    @Override protected void paint(){
        boolean on=SectionBlocks.enabled();int end=PICKER+BlockPicker.WIDTH;pageTitle("Section blocks","1. Choose a technique.  2. Click its block.",end-X-210);
        button("Reset all",end-192,11,72,21,true,false,false,"Puts the blocks of every technique back",()->apply(SectionBlocks::resetStyles));option("Enabled","",on,end-96,8,96,()->apply(()->SectionBlocks.enable(!on)));
        SectionBlocks.Section[] all=SectionBlocks.Section.values();
        for(int i=0;i<all.length;i++){
            SectionBlocks.Section one=all[i];BlockList.Block block=block(one);int y=TOP+i*ROW;MenuSkin.row(ui,X,y,SIDE,ROW-3,one==section,over(X,y,SIDE,ROW-3));MenuSkin.slot(ui,X+5,y+3,30,false);
            if(block!=null)icon(block,X+7,y+5,26);else centered("-",X+5,y+12,30,MUTED);clipped(one.title,X+43,y+6,SIDE-49,TEXT);clipped(one.description,X+43,y+18,SIDE-49,MUTED);
            region(X,y,SIDE,ROW-3,()->{focus="";dropdown="";section=one;problem="";});
        }
        int y=TOP+all.length*ROW+2,high=TOP+HIGH-y;MenuSkin.panel(ui,X,y,SIDE,high);List<BlockList.Block> run=new ArrayList<>();
        add(run,SectionBlocks.Section.OPENING,3);add(run,SectionBlocks.Section.FLAT_4B,4);add(run,SectionBlocks.Section.TAP,3);add(run,SectionBlocks.Section.TAP_4B,4);
        example(run,X+4,y+4,SIDE-8,high-22,22);centered(on?"Example of a run":"Turned off: your usual blocks are shown",X,y+high-15,SIDE,MUTED);
        picker.paint(PICKER,TOP,HIGH,block(section),"Usual block","Keeps your usual block for this technique",block(section)!=null,this::usual,this::choose);
    }
    private static void add(List<BlockList.Block> run,SectionBlocks.Section section,int count){
        BlockList.Block block=SectionBlocks.enabled()?block(section):null;if(block==null)block=PlacementAppearance.enabled()?BlockList.find(PlacementAppearance.block(),PlacementAppearance.metadata()):BlockList.find("minecraft:sandstone",0);run.addAll(Collections.nCopies(count,block));
    }
    @Override protected void back(){open(parent);}
}
