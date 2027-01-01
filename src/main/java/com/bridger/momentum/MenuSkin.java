package com.bridger.momentum;

/** Draws the surfaces and controls of every menu style. Screens give positions; only this class knows how a style looks. */
final class MenuSkin {
    private static final int BLACK=0xFF000000,WHITE=0xFFFFFFFF;
    /** False when the graphics card cannot blur, so see-through styles get a stronger tint. */
    static boolean blurred=true;
    private static ThemeManager.Appearance style(){return UiTheme.style();}
    /** Color of the light or of the dark mode of a style. */
    private static int mode(int light,int dark){return UiTheme.light()?light:dark;}
    private static double radius(int w,int h){return Math.min(UiTheme.radius(),Math.min(w,h)/2.0);}
    static void box(UiCanvas ui,double x,double y,double w,double h,double r,int fill,int border){ui.glassRect(x,y,w,h,r,fill,border,0);}
    /** Thinnest line the screen can show. */
    private static void hair(UiCanvas ui,double x,double y,double w,double h,int color){ui.roundedRect(x,y,w,h,0,color);}

    // ---- Shapes of single styles ----
    /** Violet gradient of Midnight, or shades of the chosen accent. */
    static void gradient(UiCanvas ui,double x,double y,double w,double h,double r){
        boolean own=ThemeManager.local().current().accent==0;int accent=UiTheme.accent(),from=own?0xFF6D5BFF:UiTheme.blend(accent,BLACK,.14),to=own?0xFFB55CF5:UiTheme.blend(accent,WHITE,.14);
        r=Math.min(r,Math.min(w,h)/2);if(w<4){ui.roundedRect(x,y,w,h,r,from);return;}
        double cap=Math.max(1,Math.ceil(r));ui.roundedRect(x,y,cap*2,h,r,from);ui.roundedRect(x+w-cap*2,y,cap*2,h,r,to);
        int parts=(int)Math.max(1,Math.min(32,(w-2*cap)/3));double left=x+cap,width=w-2*cap;if(width<=0)return;
        for(int i=0;i<parts;i++){double a=Math.round(left+width*i/parts),b=i==parts-1?left+width:Math.round(left+width*(i+1)/parts);if(i==0)a=left;if(b>a)ui.roundedRect(a,y,b-a,h,0,UiTheme.blend(from,to,(i+.5)/parts));}
    }
    /** Raised surface of a chest window. */
    static void raised(UiCanvas ui,int x,int y,int w,int h,int fill){ui.rect(x,y,w,h,BLACK);ui.rect(x+1,y+1,w-2,h-2,mode(WHITE,0xFF666666));ui.rect(x+3,y+3,w-4,h-4,mode(0xFF555555,0xFF161616));ui.rect(x+3,y+3,w-6,h-6,fill);}
    /** Sunken surface of an inventory slot. */
    static void inset(UiCanvas ui,int x,int y,int w,int h,int fill){ui.rect(x,y,w,h,mode(0xFF373737,0xFF0C0C0C));ui.rect(x+1,y+1,w-1,h-1,mode(WHITE,0xFF5C5C5C));ui.rect(x+1,y+1,w-2,h-2,fill);}
    private static void bevel(UiCanvas ui,int x,int y,int w,int h,int fill,int light,int dark,int outline){
        ui.rect(x,y,w,h,outline);ui.rect(x+1,y+1,w-2,h-2,light);ui.rect(x+2,y+2,w-3,h-3,dark);ui.rect(x+2,y+2,w-4,h-4,fill);
    }
    /** Minecraft button texture of the active resource pack. Rows: 0 disabled, 1 normal, 2 hovered. */
    static void widget(UiCanvas ui,int x,int y,int w,int h,int row,int tint){
        double top=(46+row*20)/256.0,unit=1/256.0;int upper=Math.min(10,(h+1)/2),lower=Math.min(10,h-upper),rest=h-upper-lower;
        for(int part=0;part<3;part++){
            int dy=part==0?0:part==1?upper:upper+rest,high=part==0?upper:part==1?rest:lower;if(high<=0)continue;double v0=top+(part==0?0:part==1?8:20-lower)*unit,v1=v0+(part==1?4:high)*unit;
            int left=Math.min(100,w/2),right=Math.min(100,w-left),middle=w-left-right;
            slice(ui,x,y+dy,left,high,0,v0,left*unit,v1,tint);for(int at=0;at<middle;at+=100){int width=Math.min(100,middle-at);slice(ui,x+left+at,y+dy,width,high,50*unit,v0,(50+width)*unit,v1,tint);}
            slice(ui,x+w-right,y+dy,right,high,(200-right)*unit,v0,200*unit,v1,tint);
        }
    }
    private static void slice(UiCanvas ui,int x,int y,int w,int h,double u0,double v0,double u1,double v1,int tint){if(w>0&&h>0)ui.sprite("minecraft:textures/gui/widgets.png",u0,v0,u1,v1,x,y,w,h,tint);}
    private static void shade(UiCanvas ui,int x,int y,int w,int h,double r){ui.roundedRect(x-1,y+.5,w+2,h+1.5,r+1,0x0A000000);ui.roundedRect(x-.5,y+1,w+1,h,r+.5,0x10000000);}

    // ---- Window ----
    /** Whole window behind a menu. The bar takes the first units above zero. */
    static void background(UiCanvas ui,int x,int y,int w,int h,int bar){
        switch(style()){
            case FROST:ui.rect(x,y,w,h,blurred?UiTheme.BACKGROUND:UiTheme.alpha(mode(0xE9F1F8,0x0E2033),.93));return;
            case CLASSIC:ui.rect(x,y,w,h,blurred?UiTheme.BACKGROUND:0xD0101010);return;
            case INVENTORY:ui.rect(x,y,w,h,0x73101010);int top=bar>0?2:y+3;raised(ui,x+3,top,w-6,y+h-3-top,UiTheme.PANEL);return;
            default:ui.rect(x,y,w,h,UiTheme.BACKGROUND);
        }
    }
    static void bar(UiCanvas ui,int x,int y,int w,int h){
        switch(style()){
            case FROST:ui.rect(x,y,w,h,mode(0x55FFFFFF,0x12FFFFFF));hair(ui,x,y+h-.5,w,.5,mode(0x4016324A,0x40FFFFFF));return;
            case MIDNIGHT:ui.rect(x,y,w,h,mode(0xFFE4E0F6,0xFF0B0B17));return;
            case PAPER:ui.rect(x,y,w,h,mode(WHITE,0xFF121110));hair(ui,x,y+h-.5,w,.5,UiTheme.LINE);return;
            case INVENTORY:return;
            case CLASSIC:ui.rect(x,y,w,h,0x80000000);ui.rect(x,y+h-1,w,1,0x59FFFFFF);ui.rect(x,y+h,w,1,0xB0000000);return;
            case NOIR:hair(ui,x,y+h-.5,w,.5,UiTheme.LINE);return;
            case WAYPOINTS:ui.rect(x,y,w,h,0x0CFFFFFF);ui.rect(x,y+h-1,w,1,UiTheme.LINE);return;
            default:ui.rect(x,y,w,h,0x66000000);ui.rect(x,y+h-1,w,1,UiTheme.LINE);
        }
    }
    /** Inventory and Classic start with their tabs, like the creative inventory. */
    static boolean brand(){return style()!=ThemeManager.Appearance.INVENTORY&&style()!=ThemeManager.Appearance.CLASSIC;}
    /** Returns where the name starts. */
    static int brandMark(UiCanvas ui,int x,int center,float k){if(style()!=ThemeManager.Appearance.MIDNIGHT)return x;gradient(ui,x,center-6*k,12*k,12*k,4*k);return x+Math.round(17*k);}
    /** Tab of the top bar. The bar ends at zero. */
    static void barTab(UiCanvas ui,int x,int y,int w,int h,float k,boolean on,boolean hover){
        switch(style()){
            case FROST:if(on||hover)ui.roundedRect(x,y,w,h,h/2.0,on?mode(0xE0FFFFFF,0x38FFFFFF):mode(0x60FFFFFF,0x18FFFFFF));return;
            case MIDNIGHT:if(on)gradient(ui,x+5*k,-2.6*k,w-10*k,2.6*k,1.3*k);else if(hover)ui.roundedRect(x,y,w,h,6*k,UiTheme.HOVER);return;
            case PAPER:if(on)ui.rect(x+Math.round(5*k),-Math.max(1,Math.round(2*k)),w-Math.round(10*k),Math.max(1,Math.round(2*k)),UiTheme.TEXT);else if(hover)ui.roundedRect(x,y,w,h,5*k,UiTheme.HOVER);return;
            case INVENTORY:folder(ui,x,y-Math.round((on?3:1)*k),w,on?5:2,on?UiTheme.PANEL:hover?mode(0xFFB0B0B0,0xFF2A2A2A):mode(0xFF9A9A9A,0xFF1F1F1F),on);return;
            case CLASSIC:if(on||hover){ui.rect(x,y,w,-1-y,on?0x26FFFFFF:0x14FFFFFF);}if(on){ui.rect(x,y,w,1,0x90FFFFFF);ui.rect(x,y,1,-1-y,0x50FFFFFF);ui.rect(x+w-1,y,1,-1-y,0x50FFFFFF);ui.rect(x+Math.round(8*k),-4,w-Math.round(16*k),1,WHITE);}return;
            case NOIR:if(on)ui.rect(x+Math.round(5*k),-Math.max(1,Math.round(1.5f*k)),w-Math.round(10*k),Math.max(1,Math.round(1.5f*k)),UiTheme.accent());return;
            default:if(on)item(ui,x,y,w,h);else if(hover)ui.roundedRect(x,y,w,h,0,UiTheme.alpha(UiTheme.TEXT,.1));
        }
    }
    /** Folder tab that opens into the window below it. */
    private static void folder(UiCanvas ui,int x,int top,int w,int bottom,int fill,boolean on){
        ui.rect(x+1,top,w-2,1,BLACK);ui.rect(x,top+1,1,(on?4:bottom)-top-1,BLACK);ui.rect(x+w-1,top+1,1,(on?4:bottom)-top-1,BLACK);
        ui.rect(x+1,top+1,w-2,bottom-top-1,fill);int edge=on?mode(WHITE,0xFF666666):mode(0xFFC4C4C4,0xFF444444);ui.rect(x+1,top+1,w-3,2,edge);ui.rect(x+1,top+1,2,bottom-top-1,edge);ui.rect(x+w-3,top+3,2,bottom-top-3,mode(0xFF555555,0xFF121212));
    }
    static int barInk(boolean on,boolean hover){return style()==ThemeManager.Appearance.INVENTORY&&!on?mode(0xFF3A3A3A,0xFFA0A0A0):on||hover?UiTheme.TEXT:UiTheme.SECONDARY;}
    private static void item(UiCanvas ui,int x,int y,int w,int h){if(UiTheme.waypoints())WaypointsMenu.box(ui,x,y,w,h,UiTheme.SELECTED,0xFF3E5A86);else{ui.rect(x,y,w,h,UiTheme.SELECTED);ui.rect(x,y+h-1,w,1,UiTheme.LIGHT);}}
    /** Strips behind the title and the last line of a page. */
    static void strip(UiCanvas ui,int x,int y,int w,int h,boolean bottom){
        switch(style()){
            case WAYPOINTS:ui.rect(x,y,w,h,0x0CFFFFFF);ui.rect(x,bottom?y:y+h,w,1,UiTheme.LINE);return;
            case EXPLORER:ui.rect(x,y,w,h,0x66000000);if(bottom)ui.rect(x,y,w,1,0xFF2B313A);else ui.rect(x,y+h,w,2,UiTheme.LINE);return;
            case INVENTORY:divider(ui,x+10,bottom?y:y+h,w-20);return;
            default:divider(ui,x,bottom?y:y+h,w);
        }
    }
    static void divider(UiCanvas ui,int x,int y,int w){
        switch(style()){
            case INVENTORY:ui.rect(x,y,w,1,mode(0xFF8B8B8B,0xFF191919));ui.rect(x,y+1,w,1,mode(WHITE,0xFF4C4C4C));return;
            case CLASSIC:case EXPLORER:case WAYPOINTS:ui.rect(x,y,w,1,UiTheme.LINE);return;
            default:hair(ui,x,y,w,.5,UiTheme.LINE);
        }
    }
    static void split(UiCanvas ui,int x,int y,int h){
        switch(style()){
            case INVENTORY:ui.rect(x,y+4,1,h-10,mode(0xFF8B8B8B,0xFF191919));ui.rect(x+1,y+4,1,h-10,mode(WHITE,0xFF4C4C4C));return;
            case CLASSIC:case EXPLORER:case WAYPOINTS:ui.rect(x,y,1,h,UiTheme.LINE);return;
            default:hair(ui,x,y,.5,h,UiTheme.LINE);
        }
    }

    // ---- Surfaces ----
    static void panel(UiCanvas ui,int x,int y,int w,int h){
        double r=radius(w,h);
        switch(style()){
            case FROST:box(ui,x,y,w,h,r,mode(0x70FFFFFF,0x15FFFFFF),UiTheme.BORDER);return;
            case MIDNIGHT:if(UiTheme.light())box(ui,x,y,w,h,r,UiTheme.PANEL,UiTheme.LINE);else ui.roundedRect(x,y,w,h,r,UiTheme.PANEL);return;
            case PAPER:shade(ui,x,y,w,h,r);box(ui,x,y,w,h,r,UiTheme.PANEL,UiTheme.LINE);return;
            case INVENTORY:inset(ui,x,y,w,h,mode(0xFFB4B4B4,0xFF262626));return;
            case CLASSIC:box(ui,x,y,w,h,0,0x80000000,0x33FFFFFF);return;
            case NOIR:hair(ui,x,y,w,.5,UiTheme.BORDER);return;
            case WAYPOINTS:box(ui,x,y,w,h,0,UiTheme.PANEL,UiTheme.LINE);return;
            default:box(ui,x,y,w,h,0,0xFA0A0D11,0xFF2B313A);
        }
    }
    /** Panel with room for a title at its top. */
    static void section(UiCanvas ui,int x,int y,int w,int h,int strip){
        if(UiTheme.waypoints())WaypointsMenu.section(ui,x,y,w,h,strip);else if(UiTheme.explorer()){box(ui,x,y,w,h,0,0x66000000,0xFF2B313A);ui.rect(x+1,y+1,w-2,strip-1,0x14FFFFFF);}else panel(ui,x,y,w,h);
    }
    /** Title of a section, in the 12 unit line that starts at y. */
    static void title(UiCanvas ui,String value,int x,int y){
        if(style()==ThemeManager.Appearance.NOIR)ui.strongText(value.toUpperCase(java.util.Locale.ROOT),x,y+1,UiTheme.SECONDARY,.85f);
        else if(UiTheme.explorer())ui.strongText(value,x,y,UiTheme.TEXT,1.05f);else strong(ui,value,x,y,UiTheme.TEXT,1);
    }
    static void strong(UiCanvas ui,String value,int x,int y,int color,float size){if(UiTheme.pixel())ui.textScaled("\u00a7l"+value,x,y,color,size);else ui.strongText(value,x,y,color,size);}
    static int strongWidth(UiCanvas ui,String value){return UiTheme.pixel()?ui.width("\u00a7l"+value):ui.width(value)+(value.length()+2)/3;}
    /** Sunken area for tables and lists. */
    static void well(UiCanvas ui,int x,int y,int w,int h){
        switch(style()){
            case FROST:ui.roundedRect(x,y,w,h,Math.min(5,h/2.0),mode(0x66FFFFFF,0x4804101C));return;
            case MIDNIGHT:ui.roundedRect(x,y,w,h,Math.min(6,h/2.0),mode(0xFFF6F4FD,0xFF121224));return;
            case PAPER:ui.roundedRect(x,y,w,h,Math.min(5,h/2.0),mode(0xFFF8F7F3,0xFF1E1D1A));return;
            case INVENTORY:inset(ui,x,y,w,h,mode(0xFFA4A4A4,0xFF1F1F1F));return;
            case CLASSIC:ui.rect(x,y,w,h,0x73000000);return;
            case NOIR:return;
            case WAYPOINTS:box(ui,x,y,w,h,0,0xFF060809,UiTheme.LINE);return;
            default:box(ui,x,y,w,h,0,0x66000000,0xFF2B313A);
        }
    }
    /** Entry of a list or of a column of pages. */
    static void row(UiCanvas ui,int x,int y,int w,int h,boolean on,boolean hover){
        if(!on&&!hover)return;double r=Math.min(6,Math.min(UiTheme.radius(),h/2.0));
        switch(style()){
            case FROST:if(on)box(ui,x,y,w,h,r,UiTheme.SELECTED,mode(0x5016324A,0x58FFFFFF));else ui.roundedRect(x,y,w,h,r,mode(0x55FFFFFF,0x14FFFFFF));return;
            case MIDNIGHT:ui.roundedRect(x,y,w,h,r,on?UiTheme.SELECTED:UiTheme.HOVER);if(on)gradient(ui,x,y+h*.18,2.5,h*.64,1.2);return;
            case PAPER:if(on)box(ui,x,y,w,h,r,UiTheme.SELECTED,UiTheme.blend(UiTheme.PANEL,UiTheme.accent(),UiTheme.light()?.35:.5));else ui.roundedRect(x,y,w,h,r,UiTheme.HOVER);return;
            case INVENTORY:if(on){ui.rect(x,y,w,h,mode(UiTheme.TEXT,0xFF9A9A9A));ui.rect(x+1,y+1,w-2,h-2,UiTheme.SELECTED);}else ui.rect(x,y,w,h,UiTheme.HOVER);return;
            case CLASSIC:if(on)box(ui,x,y,w,h,0,0xC0000000,WHITE);else ui.rect(x,y,w,h,0x1CFFFFFF);return;
            case NOIR:ui.rect(x,y,w,h,on?UiTheme.SELECTED:UiTheme.HOVER);if(on)ui.rect(x,y,2,h,UiTheme.accent());return;
            case WAYPOINTS:if(on)WaypointsMenu.box(ui,x,y,w,h,UiTheme.SELECTED,0xFF3E5A86);else ui.rect(x,y,w,h,UiTheme.HOVER);return;
            default:ui.rect(x,y,w,h,on?UiTheme.ACTIVE:0x22FFFFFF);
        }
    }
    /** Frame around a picture the player can choose. */
    static void card(UiCanvas ui,int x,int y,int w,int h,boolean on,boolean hover){
        double r=UiTheme.radius()+(UiTheme.radius()>0?1:0);
        switch(style()){
            case FROST:
                if(UiTheme.light())box(ui,x,y,w,h,r,on?0xD8FFFFFF:hover?0x8CFFFFFF:0x60FFFFFF,on?UiTheme.accent():hover?0x6016324A:UiTheme.BORDER);else box(ui,x,y,w,h,r,on?0x33FFFFFF:hover?0x1EFFFFFF:0x11FFFFFF,on?0xC8FFFFFF:hover?0x58FFFFFF:0x28FFFFFF);return;
            case MIDNIGHT:if(on){gradient(ui,x-1.5,y-1.5,w+3,h+3,r+1.5);ui.roundedRect(x,y,w,h,r,mode(0xFFF0EBFF,0xFF2A2456));}else if(UiTheme.light())box(ui,x,y,w,h,r,hover?0xFFFAF8FF:UiTheme.PANEL,hover?UiTheme.BORDER:UiTheme.LINE);else ui.roundedRect(x,y,w,h,r,hover?0xFF222240:UiTheme.PANEL);return;
            case PAPER:shade(ui,x,y,w,h,r);if(on){ui.roundedRect(x-.5,y-.5,w+1,h+1,r+.5,UiTheme.TEXT);ui.roundedRect(x+1,y+1,w-2,h-2,r-1,UiTheme.PANEL);}else box(ui,x,y,w,h,r,UiTheme.PANEL,hover?mode(0xFFA9A497,0xFF7B766C):UiTheme.LINE);return;
            case INVENTORY:if(on){ui.rect(x-1,y-1,w+2,h+2,BLACK);ui.rect(x,y,w,h,mode(WHITE,0xFFD8D8D8));ui.rect(x+2,y+2,w-4,h-4,mode(0xFFDCDCDC,0xFF505050));}else inset(ui,x,y,w,h,hover?mode(0xFFA2A2A2,0xFF454545):mode(0xFF8B8B8B,0xFF383838));return;
            case CLASSIC:box(ui,x,y,w,h,0,on?0xC0000000:hover?0x90202020:0x6B000000,on?WHITE:hover?0x80FFFFFF:0x33FFFFFF);return;
            case NOIR:ui.rect(x,y,w,h,on?0xFF161616:hover?0xFF121212:0xFF090909);if(on)ui.rect(x,y+h-2,w,2,UiTheme.accent());return;
            case WAYPOINTS:box(ui,x,y,w,h,0,on?UiTheme.SELECTED:hover?0xFF1A1E21:0x8C131618,on?0xFF3E5A86:hover?0xFF8E99A6:UiTheme.LINE);return;
            default:box(ui,x,y,w,h,0,on?UiTheme.SELECTED:hover?0xFF191E25:0x8C14181E,on?UiTheme.LIGHT:hover?0xFF5A6472:0xFF2B313A);
        }
    }
    /** Text on a selected card or row: the Inventory cards are dark until they are chosen. */
    static int cardInk(boolean on){return style()==ThemeManager.Appearance.INVENTORY&&!on&&UiTheme.light()?0xFF262626:UiTheme.TEXT;}
    /** Menu, message or dialog above the page. */
    static void popup(UiCanvas ui,int x,int y,int w,int h){
        double r=radius(w,h);
        switch(style()){
            case FROST:ui.roundedRect(x-1,y+1,w+2,h+2,r+1,mode(0x24000000,0x40000000));box(ui,x,y,w,h,r,mode(0xFCF5F9FC,0xF81F3347),mode(0x5016324A,0x60FFFFFF));return;
            case MIDNIGHT:ui.roundedRect(x-1,y+1,w+2,h+2,r+1,mode(0x24201A50,0x60000000));box(ui,x,y,w,h,r,mode(WHITE,0xFF20203C),mode(0xFFC8C1EA,0xFF46467A));return;
            case PAPER:ui.roundedRect(x-2,y,w+4,h+4,r+2,0x14000000);ui.roundedRect(x-1,y+1,w+2,h+2,r+1,0x1C000000);box(ui,x,y,w,h,r,mode(WHITE,0xFF2B2A26),UiTheme.BORDER);return;
            case INVENTORY:raised(ui,x-2,y-2,w+4,h+4,UiTheme.PANEL);return;
            case CLASSIC:box(ui,x,y,w,h,0,0xF4101010,0xB0FFFFFF);return;
            case NOIR:box(ui,x,y,w,h,0,0xFF0D0D0D,0xFF4A4A4A);return;
            case WAYPOINTS:box(ui,x,y,w,h,0,0xFF0C0F11,UiTheme.BORDER);return;
            default:box(ui,x,y,w,h,0,0xFF12161C,0xFF4A525E);
        }
    }
    /** Entry under the mouse, or the current one, inside a popup. */
    static void popupRow(UiCanvas ui,int x,int y,int w,int h,boolean on){
        switch(style()){
            case FROST:case MIDNIGHT:case PAPER:ui.roundedRect(x,y,w,h,Math.min(5,h/2.0),style()==ThemeManager.Appearance.FROST?mode(0x1E16324A,0x26FFFFFF):style()==ThemeManager.Appearance.MIDNIGHT?mode(0xFFE6E0FB,0xFF353563):mode(0x1223262B,0x1CFFFFFF));return;
            case INVENTORY:ui.rect(x,y,w,h,mode(0x80FFFFFF,0x28FFFFFF));return;
            case CLASSIC:ui.rect(x,y,w,h,0x30FFFFFF);return;
            case NOIR:ui.rect(x,y,w,h,0xFF1E1E1E);return;
            default:ui.rect(x,y,w,h,UiTheme.ACTIVE);
        }
    }
    static void dim(UiCanvas ui,int x,int y,int w,int h){ui.rect(x,y,w,h,UiTheme.light()?0x80101010:0xA0000000);}

    // ---- Controls ----
    static void button(UiCanvas ui,int x,int y,int w,int h,boolean enabled,boolean primary,boolean danger,boolean lit,boolean pressed){
        double r=radius(w,h);lit&=enabled;pressed&=enabled;
        switch(style()){
            case FROST:
                if(UiTheme.light()){
                    if(primary&&enabled)ui.roundedRect(x,y,w,h,r,pressed?UiTheme.blend(UiTheme.accent(),BLACK,.25):lit?UiTheme.blend(UiTheme.accent(),WHITE,.14):UiTheme.accent());
                    else box(ui,x,y,w,h,r,!enabled?UiTheme.DISABLED:danger?lit?0x48B01F38:UiTheme.DANGER:pressed?0x60FFFFFF:lit?0xE0FFFFFF:0x99FFFFFF,!enabled?0x1816324A:danger?0x50B01F38:lit?0x7016324A:UiTheme.BORDER);return;
                }
                if(primary&&enabled)ui.roundedRect(x,y,w,h,r,pressed?0xFFC9D8E6:lit?WHITE:0xFFEAF2FA);else box(ui,x,y,w,h,r,!enabled?0x0CFFFFFF:danger?lit?0x60FF7C8E:0x40FF7C8E:pressed?0x40FFFFFF:lit?0x34FFFFFF:0x21FFFFFF,!enabled?0x18FFFFFF:lit?0x60FFFFFF:0x2EFFFFFF);return;
            case MIDNIGHT:
                if(primary&&enabled){gradient(ui,x,y,w,h,r);if(lit||pressed)ui.roundedRect(x,y,w,h,r,pressed?0x30000000:0x20FFFFFF);}else ui.roundedRect(x,y,w,h,r,!enabled?UiTheme.DISABLED:danger?lit?mode(0xFFF6C3D2,0xFF532545):UiTheme.DANGER:pressed?mode(0xFFCBC3EE,0xFF1D1D38):lit?mode(0xFFD3CBF4,0xFF343460):UiTheme.RAISED);return;
            case PAPER:
                if(primary&&enabled)ui.roundedRect(x,y,w,h,r-1,pressed?mode(BLACK,0xFFC9C5BC):lit?mode(0xFF3A3E45,WHITE):UiTheme.TEXT);else box(ui,x,y,w,h,r-1,!enabled?UiTheme.DISABLED:pressed?mode(0xFFE9E6DD,0xFF1E1D1A):lit?mode(0xFFF8F7F3,0xFF383632):mode(WHITE,UiTheme.RAISED),!enabled?UiTheme.LINE:danger?lit?UiTheme.FAILURE:mode(0xFFE3B3BA,0xFF7A454B):lit?0xFF8E8A7E:UiTheme.BORDER);return;
            case INVENTORY:{
                int fill=!enabled?UiTheme.DISABLED:danger?UiTheme.DANGER:primary?mode(0xFF5E9E43,0xFF447A2F):UiTheme.RAISED;if(lit)fill=UiTheme.blend(fill,WHITE,.16);if(pressed)fill=UiTheme.blend(fill,BLACK,.16);
                int light=UiTheme.blend(fill,WHITE,!enabled&&!UiTheme.light()?.1:UiTheme.light()?.45:.3),dark=UiTheme.blend(fill,BLACK,.34);bevel(ui,x,y,w,h,fill,pressed?dark:light,pressed?light:dark,!enabled?mode(0xFF8B8B8B,0xFF202020):lit?WHITE:BLACK);return;}
            case CLASSIC:widget(ui,x,y,w,h,!enabled?0:lit||pressed?2:1,primary&&enabled&&!lit?0xFFC9D2FF:WHITE);return;
            case NOIR:
                if(primary&&enabled)ui.rect(x,y,w,h,pressed?UiTheme.blend(UiTheme.accent(),BLACK,.25):lit?UiTheme.blend(UiTheme.accent(),WHITE,.3):UiTheme.accent());else box(ui,x,y,w,h,0,!enabled?0:pressed?0xFF242424:lit?0xFF191919:0,!enabled?0xFF1E1E1E:danger?lit?UiTheme.FAILURE:0xFF5A2626:lit?0xFF8A8A8A:0xFF3A3A3A);return;
            case WAYPOINTS:WaypointsMenu.button(ui,x,y,w,h,enabled,primary,danger,lit,pressed);return;
            default:{
                int base=danger?UiTheme.DANGER:primary?UiTheme.ACTIVE:UiTheme.RAISED,fill=!enabled?UiTheme.DISABLED:lit?UiTheme.blend(base,primary?WHITE:UiTheme.TEXT,primary?.12:.07):base;
                if(pressed)fill=danger?UiTheme.alpha(UiTheme.FAILURE,.3):primary?UiTheme.blend(UiTheme.ACTIVE,BLACK,.2):UiTheme.alpha(UiTheme.TEXT,.12);
                box(ui,x,y,w,h,0,fill,!enabled?0xFF22262C:danger?0xFF6A3038:primary?0xFF4A7AB5:UiTheme.BORDER);}
        }
    }
    static int buttonInk(boolean enabled,boolean primary,boolean danger,boolean lit){
        if(!enabled)return style()==ThemeManager.Appearance.CLASSIC?0xFFA0A0A0:UiTheme.DISABLED_TEXT;
        switch(style()){
            case FROST:return primary?mode(WHITE,0xFF0D1A26):danger?mode(UiTheme.FAILURE,0xFFFFD3D9):UiTheme.TEXT;
            case MIDNIGHT:return primary?WHITE:danger?mode(UiTheme.FAILURE,0xFFFF9DB8):UiTheme.TEXT;
            case PAPER:return primary?mode(WHITE,UiTheme.BACKGROUND):danger?UiTheme.FAILURE:UiTheme.TEXT;
            case INVENTORY:return WHITE;
            case CLASSIC:return lit?0xFFFFFFA0:danger?0xFFFF9A9A:primary?0xFFFFFFA0:0xFFE8E8E8;
            case NOIR:return primary?UiTheme.onAccent(UiTheme.accent()):danger?UiTheme.FAILURE:lit?WHITE:0xFFDDDDDD;
            case WAYPOINTS:return UiTheme.TEXT;
            default:return danger?UiTheme.FAILURE:UiTheme.TEXT;
        }
    }
    /** Writes a button label: with a shadow where Minecraft has one, and in bold on the main button. */
    static void buttonText(UiCanvas ui,String value,int x,int y,int color,boolean enabled,boolean primary){
        if(enabled&&(UiTheme.waypoints()||style()==ThemeManager.Appearance.INVENTORY))WaypointsMenu.shadow(ui,value,x,y,color);
        else if(primary&&enabled&&!UiTheme.pixel())ui.strongText(value,x,y,color,1);else ui.text(value,x,y,color);
    }
    static void field(UiCanvas ui,int x,int y,int w,int h,boolean focused){
        double r=Math.max(0,Math.min(UiTheme.radius()-1,h/2.0));
        switch(style()){
            case FROST:box(ui,x,y,w,h,r,mode(0xB8FFFFFF,0x5704101C),focused?UiTheme.accent():mode(0x4016324A,0x26FFFFFF));return;
            case MIDNIGHT:box(ui,x,y,w,h,r,mode(WHITE,0xFF24243F),focused?UiTheme.accent():mode(UiTheme.BORDER,0xFF2E2E50));return;
            case PAPER:box(ui,x,y,w,h,r,mode(WHITE,0xFF1F1E1B),focused?UiTheme.accent():UiTheme.BORDER);return;
            case INVENTORY:inset(ui,x,y,w,h,BLACK);if(focused)box(ui,x,y,w,h,0,0,WHITE);return;
            case CLASSIC:box(ui,x,y,w,h,0,BLACK,focused?WHITE:0xFFA0A0A0);return;
            case NOIR:if(focused)ui.rect(x,y,w,h,0xFF0E0E0E);hair(ui,x,y+h-1,w,focused?1:.5,focused?UiTheme.accent():0xFF5A5A5A);return;
            case WAYPOINTS:WaypointsMenu.field(ui,x,y,w,h,focused);return;
            default:box(ui,x,y,w,h,0,0x66000000,focused?UiTheme.LIGHT:0xFF2B313A);
        }
    }
    /** Text inside a field. Inventory keeps the black fields of the anvil. */
    static int fieldInk(boolean hint){return style()==ThemeManager.Appearance.INVENTORY?hint?0xFFA0A0A0:0xFFE0E0E0:hint?UiTheme.SECONDARY:UiTheme.TEXT;}
    /** Field that opens a list. */
    static void picker(UiCanvas ui,int x,int y,int w,int h,boolean open,boolean hover){
        switch(style()){
            case WAYPOINTS:box(ui,x,y,w,h,0,hover?0xFF14181B:0xFF080B0D,open?UiTheme.LIGHT:hover?0xFF8E99A6:UiTheme.LINE);return;
            case EXPLORER:box(ui,x,y,w,h,0,hover?0xFF2A2F36:UiTheme.RAISED,open?UiTheme.LIGHT:UiTheme.BORDER);return;
            case CLASSIC:case INVENTORY:button(ui,x,y,w,h,true,false,false,hover||open,false);return;
            default:field(ui,x,y,w,h,open||hover);
        }
    }
    static int pickerInk(boolean lit){return style()==ThemeManager.Appearance.CLASSIC||style()==ThemeManager.Appearance.INVENTORY?buttonInk(true,false,false,lit):UiTheme.TEXT;}
    static void arrow(UiCanvas ui,int x,int y,boolean open,int color){if(UiTheme.waypoints()){WaypointsMenu.arrow(ui,x,y,open);return;}for(int i=0;i<3;i++)ui.rect(x-3+i,open?y+2-i:y+i,6-2*i,1,color);}
    static final int SWITCH=30;
    /** Switch 30 units wide and 15 high. */
    static void toggle(UiCanvas ui,int x,int y,boolean on){
        switch(style()){
            case FROST:ui.roundedRect(x+2,y,28,14,7,on?mode(UiTheme.accent(),0xFFF4F9FF):mode(0x4016324A,0x33FFFFFF));ui.roundedRect(on?x+17:x+4,y+2,11,10,5,on?mode(WHITE,0xFF1F4B6E):mode(WHITE,0xFFD5E0EA));return;
            case MIDNIGHT:if(on)gradient(ui,x+2,y,28,14,7);else ui.roundedRect(x+2,y,28,14,7,mode(0xFFCDC7E8,0xFF33335A));ui.roundedRect(on?x+17:x+4,y+2,11,10,5,on?WHITE:mode(WHITE,0xFF8C8AB0));return;
            case PAPER:ui.roundedRect(x+2,y,28,14,7,on?UiTheme.TEXT:mode(0xFFCBC7BB,0xFF47443E));ui.roundedRect(on?x+17:x+4,y+2,11,10,5,on?mode(WHITE,UiTheme.BACKGROUND):mode(WHITE,0xFFA7A299));return;
            case INVENTORY:button(ui,x-2,y-1,32,16,true,on,false,false,false);state(ui,x-2,y,32,on,WHITE);return;
            case CLASSIC:widget(ui,x-4,y-2,34,18,1,WHITE);state(ui,x-4,y,34,on,on?UiTheme.SUCCESS:0xFFE0E0E0);return;
            case NOIR:ui.rect(x+2,y,28,13,on?UiTheme.accent():0xFF2A2A2A);ui.rect(on?x+18:x+4,y+2,10,9,on?0xFF0A0A0A:0xFF8A8A8A);return;
            default:WaypointsMenu.toggle(ui,x,y,on);
        }
    }
    private static void state(UiCanvas ui,int x,int y,int w,boolean on,int color){String value=on?"ON":"OFF";WaypointsMenu.shadow(ui,value,x+(w-ui.width(value)+1)/2,y+1,color);}
    static void slider(UiCanvas ui,int x,int y,int width,double progress,boolean enabled){
        int knob=x+(int)Math.round(width*progress);
        switch(style()){
            case WAYPOINTS:WaypointsMenu.slider(ui,x,y+1,width,progress,enabled);return;
            case FROST:case MIDNIGHT:case PAPER:
                ui.roundedRect(x,y,width,4,2,UiTheme.alpha(UiTheme.TEXT,.16));if(style()==ThemeManager.Appearance.MIDNIGHT&&enabled)gradient(ui,x,y,Math.max(4,width*progress),4,2);else ui.roundedRect(x,y,Math.max(4,width*progress),4,2,UiTheme.alpha(UiTheme.accent(),enabled?1:.4));
                ui.roundedRect(knob-6,y-4,12,12,6,!enabled?UiTheme.DISABLED_TEXT:UiTheme.light()?UiTheme.TEXT:WHITE);return;
            case INVENTORY:inset(ui,x,y-1,width,6,mode(0xFF8B8B8B,0xFF1F1F1F));bevel(ui,knob-4,y-5,8,14,enabled?mode(0xFFC6C6C6,0xFF8A8A8A):mode(0xFFA8A8A8,0xFF444444),mode(WHITE,0xFFC0C0C0),mode(0xFF6A6A6A,0xFF4A4A4A),BLACK);return;
            case CLASSIC:box(ui,x,y-1,width,6,0,BLACK,0xFF6A6A6A);widget(ui,knob-4,y-6,8,16,enabled?1:0,WHITE);return;
            case NOIR:ui.rect(x,y+1,width,1,0xFF3A3A3A);ui.rect(x,y+1,(int)(width*progress),1,UiTheme.alpha(UiTheme.accent(),enabled?1:.4));ui.rect(knob-2,y-4,4,11,enabled?UiTheme.accent():UiTheme.DISABLED_TEXT);return;
            default:ui.rect(x,y,width,4,UiTheme.alpha(UiTheme.TEXT,.12));ui.rect(x,y,(int)Math.max(4,width*progress),4,UiTheme.alpha(UiTheme.accent(),enabled?1:.4));ui.rect(knob-3,y-4,6,12,enabled?UiTheme.TEXT:UiTheme.SECONDARY);
        }
    }
    /** Tab inside a page. */
    static void tab(UiCanvas ui,int x,int y,int w,int h,boolean on,boolean hover){
        switch(style()){
            case WAYPOINTS:if(!on&&hover)ui.rect(x,y,w,h,UiTheme.HOVER);if(on)ui.rect(x,y+h-1,w,1,UiTheme.LIGHT);return;
            case EXPLORER:ui.rect(x,y,w,h,on?UiTheme.SELECTED:hover?0x33FFFFFF:0x33000000);if(on)ui.rect(x,y+h-1,w,1,UiTheme.LIGHT);return;
            case CLASSIC:case INVENTORY:button(ui,x,y,w,h,true,on,false,hover,false);return;
            case NOIR:if(hover&&!on)ui.rect(x,y,w,h,UiTheme.HOVER);ui.rect(x,y+h-1,w,1,on?UiTheme.accent():UiTheme.LINE);return;
            default:if(on)row(ui,x,y,w,h,true,false);else ui.roundedRect(x,y,w,h,Math.min(UiTheme.radius()-1,h/2.0),hover?UiTheme.HOVER:UiTheme.light()?0x0823262B:0x0CFFFFFF);
        }
    }
    static int tabInk(boolean on,boolean hover){return style()==ThemeManager.Appearance.CLASSIC||style()==ThemeManager.Appearance.INVENTORY?buttonInk(true,on,false,hover):on?UiTheme.TEXT:UiTheme.SECONDARY;}
    /** Line under the chosen name of a row of text tabs. */
    static void underline(UiCanvas ui,int x,int y,int w){if(style()==ThemeManager.Appearance.MIDNIGHT)gradient(ui,x,y,w,1.5,.7);else ui.roundedRect(x,y,w,UiTheme.pixel()?1:1.5,0,style()==ThemeManager.Appearance.FROST||style()==ThemeManager.Appearance.PAPER||UiTheme.pixel()&&!UiTheme.waypoints()&&!UiTheme.explorer()?UiTheme.TEXT:UiTheme.accent());}
    static void scrollbar(UiCanvas ui,int x,int y,int h,int from,int size){ui.roundedRect(x,y,4,h,UiTheme.radius()>0?2:0,UiTheme.alpha(UiTheme.SECONDARY,.2));ui.roundedRect(x,y+from,4,size,UiTheme.radius()>0?2:0,UiTheme.alpha(UiTheme.SECONDARY,.9));}
    /** Mark of a finished or failed run. */
    static void dot(UiCanvas ui,int x,int y,int color){switch(style()){case FROST:case MIDNIGHT:case PAPER:ui.roundedRect(x-.5,y-.5,5,5,2.5,color);return;case NOIR:ui.rect(x+1,y-1,2,7,color);return;default:ui.rect(x,y,4,4,color);}}

    // ---- Block slots ----
    static void slot(UiCanvas ui,int x,int y,int size,boolean hover){
        switch(style()){
            case INVENTORY:inset(ui,x,y,size,size,mode(0xFF8B8B8B,0xFF3A3A3A));break;
            case FROST:ui.roundedRect(x+.5,y+.5,size-1,size-1,4,mode(0x2016324A,0x17FFFFFF));break;
            case MIDNIGHT:ui.roundedRect(x+.5,y+.5,size-1,size-1,4,mode(0x18211D3F,0x14FFFFFF));break;
            case PAPER:ui.roundedRect(x+.5,y+.5,size-1,size-1,4,mode(0x1823262B,0x14FFFFFF));break;
            default:ui.rect(x+1,y+1,size-2,size-2,0x26FFFFFF);
        }
        if(hover)ui.roundedRect(x+1,y+1,size-2,size-2,UiTheme.radius()>0?4:0,UiTheme.light()&&style()!=ThemeManager.Appearance.INVENTORY?0x2823262B:0x48FFFFFF);
    }
    /** Frame of the chosen slot, drawn over its block. */
    static void chosen(UiCanvas ui,int x,int y,int size){
        if(style()==ThemeManager.Appearance.INVENTORY){box(ui,x-1,y-1,size+2,size+2,0,0,BLACK);box(ui,x,y,size,size,0,0,WHITE);box(ui,x+1,y+1,size-2,size-2,0,0,WHITE);return;}
        int color=style()==ThemeManager.Appearance.CLASSIC?WHITE:UiTheme.accent();double r=UiTheme.radius()>0?4:0;box(ui,x-.5,y-.5,size+1,size+1,r,0,color);box(ui,x+.5,y+.5,size-1,size-1,r,0,color);
    }
    /** Name of a block, in the look of Minecraft item names. */
    static void blockTip(UiCanvas ui,int x,int y,int w,int h){double r=UiTheme.radius()>0?4:0;ui.roundedRect(x-1,y+1,w+2,h+2,r,0x50000000);box(ui,x,y,w,h,r,0xF8100010,UiTheme.pixel()?0xFF4B2AA8:0xFF555566);}
    private MenuSkin(){}
}
