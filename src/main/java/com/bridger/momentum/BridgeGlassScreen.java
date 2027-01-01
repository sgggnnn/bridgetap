package com.bridger.momentum;

/** Shared shell of the settings pages and replay tools: title, column of pages, groups and last line. */
public abstract class BridgeGlassScreen extends BridgeScreen {
    @Override protected int canvasWidth(){return 1120;}
    @Override protected int canvasHeight(){return 640;}

    protected final void windowHeader(String title){titleBar(title,"",32,78);}
    protected final void windowStatus(String message){statusBar(message,32);}
    /** Left column without the frame on its right, for pages that frame their own groups. */
    protected final void sideColumn(){
        if(UiTheme.waypoints()||UiTheme.explorer()){rect(-spaceX(),79,232+spaceX(),533,UiTheme.waypoints()?0x22000000:0x33000000);rect(232,79,1,533,UiTheme.LINE);}else MenuSkin.split(ui,232,88,516);
    }
    /** Framed group of settings with a title strip 26 units high. */
    protected final void group(String title,int x,int y,int width,int height){
        MenuSkin.section(ui,x,y,width,height,26);MenuSkin.title(ui,title,x+14,y+7);
    }
    protected final void sidebar(String title){
        if(UiTheme.waypoints()){rect(-spaceX(),79,232+spaceX(),533,0x22000000);WaypointsMenu.section(ui,248,92,856,512,34);}
        else if(UiTheme.explorer()){rect(-spaceX(),80,232+spaceX(),532,0x33000000);rect(232,80,2,532,UiTheme.LINE);}else MenuSkin.split(ui,232,88,516);
        text(title,32,104,MUTED);
    }
    /** Category with a short explanation under its name. */
    protected final void sidebarItem(String title,String detail,int y,boolean selected,Runnable action){
        boolean hover=over(24,y,200,42);
        if(UiTheme.explorer()){if(selected||hover)rect(4-spaceX(),y,224+spaceX(),42,selected?UiTheme.ACTIVE:0x22FFFFFF);}else MenuSkin.row(ui,24,y,200,42,selected,hover);
        if(selected&&!UiTheme.pixel())heading(title,40,y+7,TEXT,1);else clipped(title,40,y+7,174,TEXT);clipped(detail,40,y+23,174,MUTED);region(24,y,200,42,action);
    }
    protected final void sidebarItem(String title,int y,boolean selected,Runnable action){
        boolean hover=over(24,y,200,32);
        if(UiTheme.explorer()){if(selected||hover)rect(4-spaceX(),y+4,224+spaceX(),24,selected?UiTheme.ACTIVE:0x22FFFFFF);}else MenuSkin.row(ui,24,y+3,200,26,selected,hover);
        clipped(title,40,y+10,174,TEXT);region(24,y,200,32,action);
    }
    protected final void choice(String title,int x,int y,int width,boolean selected,Runnable action){
        if(UiTheme.waypoints())button(title,x,y,width,32,true,selected,action);else tab(title,x,y+1,width,selected,action);
    }
}
