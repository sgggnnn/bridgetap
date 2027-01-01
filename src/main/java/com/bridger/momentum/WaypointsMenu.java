package com.bridger.momentum;

/** Controls of the Waypoints style: near-black surfaces, thin grey frames, blue headings and colored switches. */
final class WaypointsMenu {
    static final int TITLE=0xFF8CC4FF,LINE=0xFF3D3F40,STRIP=0xFF212627,FIELD=0xFF000000;
    private static final int FRAME=0xFF5B5C5D,FIELD_FRAME=0xFFA0A0A0,GLOW=0xFF3A6DB0,KNOB=0xFFE8EEF4,KNOB_EDGE=0xFFBABEC3,TRACK=0xFF3EA4E8;
    /** Size of a switch, in canvas units. */
    static final int SWITCH_WIDTH=30,SWITCH_HEIGHT=13;

    static void box(UiCanvas ui,int x,int y,int w,int h,int fill,int border){ui.glassRect(x,y,w,h,0,fill,border,0);}
    static void shadow(UiCanvas ui,String value,int x,int y,int color){ui.text(HudText.unformatted(value),x+1,y+1,(color&0xFF000000)|((color&0xFCFCFC)>>2));ui.text(value,x,y,color);}
    /** Bold text. Minecraft's own code keeps every glyph on whole font pixels. */
    static void heading(UiCanvas ui,String value,int x,int y,int color){ui.text("\u00a7l"+value,x,y,color);}
    /** Framed area with a lighter strip for its title. */
    static void section(UiCanvas ui,int x,int y,int w,int h,int strip){box(ui,x,y,w,h,0x40060B0D,LINE);ui.rect(x+1,y+1,w-2,strip-1,STRIP);}
    static void button(UiCanvas ui,int x,int y,int w,int h,boolean enabled,boolean primary,boolean danger,boolean lit,boolean pressed){
        int fill=!enabled?0xFF141516:danger?0xFF241616:primary?0xFF1D2A3E:0xFF222324,border=!enabled?0xFF2E3031:danger?0xFF5A2B2B:primary?0xFF3E5A86:FRAME;
        if(enabled&&lit){box(ui,x-1,y-1,w+2,h+2,0,danger?0xFF8A3B3B:GLOW);border=danger?0xFFB06A6A:primary?0xFF7FA6DA:0xFF8E99A6;fill=UiTheme.blend(fill,0xFFFFFFFF,.05);}
        if(enabled&&pressed)fill=UiTheme.blend(fill,0xFF000000,.35);
        box(ui,x,y,w,h,fill,border);if(enabled&&!pressed&&w>4&&h>6)ui.rect(x+1,y+1,w-2,1,0x12FFFFFF);
    }
    static void field(UiCanvas ui,int x,int y,int w,int h,boolean focused){box(ui,x,y,w,h,FIELD,focused?0xFFFFFFFF:FIELD_FRAME);}
    static void toggle(UiCanvas ui,int x,int y,boolean on){
        box(ui,x,y,SWITCH_WIDTH,SWITCH_HEIGHT,on?0xFF2D602F:0xFF3B1F1F,on?0xFF49754B:0xFF553D3D);
        box(ui,on?x+SWITCH_WIDTH-11:x+2,y+2,9,9,KNOB,KNOB_EDGE);
    }
    static void slider(UiCanvas ui,int x,int y,int width,double progress,boolean enabled){
        ui.rect(x,y,width,2,enabled?TRACK:0xFF35414B);ui.rect(x+(int)Math.round(width*progress)-4,y-4,9,9,enabled?0xFFE6E6E6:0xFF7C8288);
    }
    static void arrow(UiCanvas ui,int x,int y,boolean open){for(int i=0;i<3;i++)ui.rect(x-3+i,open?y+2-i:y+i,6-2*i,1,0xFFD6D8DA);}
    private WaypointsMenu(){}
}
