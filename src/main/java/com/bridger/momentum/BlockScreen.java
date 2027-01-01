package com.bridger.momentum;

import java.awt.image.BufferedImage;
import java.util.List;

/** Shared layout of the pages that change blocks and packs: title, work area and a panel on the right. */
abstract class BlockScreen extends BridgeScreen {
    static final int X=14,TOP=40,HIGH=466;
    /** Column beside the picker. */
    static final int PANEL_X=X+BlockPicker.WIDTH+14;
    protected final BlockPicker picker=new BlockPicker(this);
    /** Reason the last click did nothing, shown in place of the hint. */
    protected String problem="";
    @Override protected int canvasHeight(){return MenuTabs.BASE;}
    @Override protected int canvasWidth(){return fillWidth(MenuTabs.BASE,764,860);}
    @Override protected UiCanvas content(UiCanvas canvas){return UiTheme.pixel()?canvas:new CompactTextCanvas(canvas,.78f,-1);}
    @Override protected boolean keyboardNavigation(){return true;}
    protected final int panelWidth(){return canvasWidth()-PANEL_X-16;}
    protected final void pageTitle(String title,String hint,int room){MenuSkin.strong(ui,title,X,8,UiTheme.LIGHT,UiTheme.pixel()?1:1.15f);clipped(problem.isEmpty()?hint:problem,X,21,room,problem.isEmpty()?MUTED:RED);}
    protected final void centered(String value,int x,int y,int w,int color){int width=Math.min(w-8,ui.width(value));clipped(value,x+(w-width)/2,y,w-8,color);}
    protected final void right(String value,int end,int y,int color){text(value,end-ui.width(value),y,color);}
    protected final void sky(int x,int y,int w,int h){ui.image(BlockScenes.sky(w,h,Math.min(5,UiTheme.radius())),x,y,w,h,0xFFFFFFFF);}
    protected final void icon(BlockList.Block block,int x,int y,int size){BufferedImage image=BlockIcons.icon(block);if(image!=null)ui.image(image,x,y,size,size,0xFFFFFFFF);}
    /** Switch with its name, and a second line that explains it. */
    protected final void option(String title,String detail,boolean on,int x,int y,int w,Runnable action){
        boolean hover=over(x,y,w,24);clipped(title,x,y+(detail.isEmpty()?5:0),w-40,TEXT);if(!detail.isEmpty())clipped(detail,x,y+12,w-40,MUTED);
        if(hover&&UiTheme.radius()>0)ui.roundedRect(x-4,y-3,w+8,29,5,UiTheme.alpha(TEXT,.05));MenuSkin.toggle(ui,x+w-MenuSkin.SWITCH,y+4,on);region(x,y,w,24,()->{focus="";dropdown="";action.run();});
    }
    protected final void example(List<BlockList.Block> blocks,int x,int y,int w,int h,int size){
        sky(x,y,w,h);double high=size+(blocks.size()-1)*size*.221;BlockScenes.bridge(ui,blocks,x,y+(int)Math.round((h-high)/2),w,size);
    }
    @Override protected void scroll(int x,int y,int direction){picker.scroll(direction);}
    @Override public void dragPreview(int x,int y){super.dragPreview(x,y);picker.drag(y);}
    @Override public void releasePreview(){super.releasePreview();picker.release();}
}
