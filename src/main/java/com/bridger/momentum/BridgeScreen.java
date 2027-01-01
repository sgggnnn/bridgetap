package com.bridger.momentum;

import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.*;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

/** Shared visual language and scaled hit testing for BridgeTap's native screens. */
public abstract class BridgeScreen extends C_85740840 {
    public static final int WIDTH=860, HEIGHT=500;
    protected static int BG=UiTheme.BACKGROUND,PANEL=UiTheme.PANEL,RAISED=UiTheme.RAISED,BORDER=UiTheme.BORDER;
    protected static int TEXT=UiTheme.TEXT,MUTED=UiTheme.SECONDARY,GREEN=UiTheme.SUCCESS,RED=UiTheme.FAILURE;
    protected static int ACCENT=UiTheme.accent();
    protected UiCanvas ui;
    protected int mouseX,mouseY;
    protected String dropdown="",focus="";
    private final List<Action> actions=new ArrayList<>();
    private final List<Runnable> overlays=new ArrayList<>();
    private Field activeField;
    private Slider activeSlider;
    private static final class Slider {final String id;final int x,width,min,max;final java.util.function.IntConsumer change;Slider(String id,int x,int width,int min,int max,java.util.function.IntConsumer change){this.id=id;this.x=x;this.width=width;this.min=min;this.max=max;this.change=change;}}
    private void slide(int x){if(activeSlider!=null){double value=Math.max(0,Math.min(1,(x-activeSlider.x)/(double)activeSlider.width));activeSlider.change.accept((int)Math.round(activeSlider.min+value*(activeSlider.max-activeSlider.min)));}}

    private String keyboardFocus="",pressedControl="",tooltipText="";private long pressedUntil;private boolean forbidden;
    private String controlId(int x,int y,int w,int h){return x+":"+y+":"+w+":"+h;}

    private final UiMotion motion=new UiMotion();private long openedAt;
    private float controlScale=1;private int controlX,controlY;
    private static final class Action {
        int x,y,w,h;Runnable action;boolean enabled=true,focusable;String id;
        Action(int x,int y,int w,int h,Runnable action){this.x=x;this.y=y;this.w=w;this.h=h;this.action=action;this.id=x+":"+y+":"+w+":"+h;}
        boolean hit(int a,int b){return a>=x&&a<x+w&&b>=y&&b<y+h;}
    }
    private static final class Field {
        String value;int max;Consumer<String> change;
        Field(String value,int max,Consumer<String> change){this.value=value;this.max=max;this.change=change;}
    }
    protected abstract void paint();
    public final void drawPreview(UiCanvas canvas,int mx,int my) {
        UiTheme.refresh();BG=UiTheme.BACKGROUND;PANEL=UiTheme.PANEL;RAISED=UiTheme.RAISED;BORDER=UiTheme.BORDER;TEXT=UiTheme.TEXT;MUTED=UiTheme.SECONDARY;GREEN=UiTheme.SUCCESS;RED=UiTheme.FAILURE;ACCENT=UiTheme.accent();ThemeManager.local().tick();motion.frame(System.nanoTime());spaceX=f_05230747>0?Math.max(0,originX(scale())+1-side()):0;spaceY=f_07021018>0?Math.max(0,originY(scale())+1):0;ui=ownLayout()&&UiTheme.pixel()?canvas:new ExplorerUiCanvas(canvas,Math.max(0,spaceX+side()-1),Math.max(0,spaceY-1),!(this instanceof BridgeLayoutScreen));if(UiTheme.style()==ThemeManager.Appearance.CLASSIC)ui=new ShadowUiCanvas(ui);mouseX=mx;mouseY=my;actions.clear();overlays.clear();activeField=null;tooltipText="";forbidden=false;
        paintBackground();paintTabs();paintTools();ui=content(ui);paint();
        for(int i=0;i<overlays.size();i++)overlays.get(i).run();
        // Modal/dropdown backdrops also trap keyboard focus, not only mouse clicks.
        int blocker=0;for(int i=0;i<actions.size();i++){Action a=actions.get(i);if(a.x==0&&a.y==0&&a.w==canvasWidth()&&a.h==canvasHeight()&&!a.focusable)blocker=i;}if(blocker>0)actions.subList(0,blocker).clear();
        if(forbidden){int x=mouseX+10,y=mouseY+12;rect(x,y,10,1,RED);rect(x,y+9,10,1,RED);rect(x,y,1,10,RED);rect(x+9,y,1,10,RED);for(int i=0;i<8;i++)rect(x+i+1,y+i+1,1,1,RED);}
        paintTooltip();
    }
    /** Canvas for the contents of this screen, below the menu bar. */
    protected UiCanvas content(UiCanvas canvas){return canvas;}
    /** Section of the menu bar this screen belongs to, or "" to hide the bar. */
    protected String tab(){return MenuTabs.of(getClass());}
    /** Called before the bar opens another menu. Return false to stay. */
    protected boolean leaving(){return true;}
    /** Bar unit in window units: the same in every menu, whatever the size of its canvas. */
    private float barUnit(){return Math.min(f_05230747/960f,f_07021018/(float)(MenuTabs.BASE+MenuTabs.HEIGHT));}
    /** Column of the Islands & blocks tools on the left of the window, in window units. */
    private float sideWindow(){return BlockTools.of(this).isEmpty()?0:BlockTools.WIDTH*barUnit();}
    private int side(){return BlockTools.of(this).isEmpty()?0:f_05230747>0?Math.round(sideWindow()/scale()):Math.round(BlockTools.WIDTH*barScale());}
    /** Width of a canvas with the given height that fills its part of the window. */
    protected final int fillWidth(int height,int least,int most){
        if(f_05230747<=0||f_07021018<=0)return least;float bar=tab().isEmpty()?0:MenuTabs.HEIGHT*barUnit();
        return Math.max(least,Math.min(most,Math.round(height*(f_05230747-sideWindow())/(f_07021018-bar))));
    }
    private float barScale(){return f_05230747>0?barUnit()/scale():canvasHeight()/(float)MenuTabs.BASE;}
    /** The bar sits above the canvas, at negative y, so layouts keep their own coordinates. */
    protected final int barHeight(){return tab().isEmpty()?0:Math.round(MenuTabs.HEIGHT*barScale());}
    private int barWidth(){return canvasWidth()+2*spaceX+side();}
    private int barLeft(){return -spaceX-side();}
    private void leave(BridgeScreen next){if(leaving())open(next);}
    private void paintTabs(){
        String current=tab();if(current.isEmpty())return;
        float k=barScale();int bar=barHeight(),left=barLeft(),width=barWidth(),high=Math.round(16*k),y=-bar+Math.round(4*k),top=-Math.max(spaceY,bar);
        MenuSkin.bar(ui,left,top,width,-top);int x=left+Math.round((MenuSkin.brand()?16:8)*k);
        if(MenuSkin.brand()){int mark=MenuSkin.brandMark(ui,x,y+high/2,k);barText(UiTheme.style()==ThemeManager.Appearance.NOIR?"BRIDGETAP":"BridgeTap",mark,y+high/2,UiTheme.style()==ThemeManager.Appearance.NOIR?ACCENT:UiTheme.LIGHT,true,false);x=mark+Math.round(74*k);}
        for(int i=0;i<MenuTabs.NAMES.length;i++){
            String name=MenuTabs.NAMES[i];int w=Math.round(MenuTabs.WIDTHS[i]*k);boolean on=name.equals(current),hover=over(x,y,w,high);
            MenuSkin.barTab(ui,x,y,w,high,k,on,hover);barText(name,x+w/2,y+high/2,MenuSkin.barInk(on,hover),false,true);
            region(x,y,w,high,()->{focus="";dropdown="";if(!on||!MenuTabs.root(getClass()))leave(MenuTabs.screen(name));});x+=w+Math.round(4*k);
        }
        int close=high,cx=left+width-close-Math.round(8*k);boolean classic=UiTheme.style()==ThemeManager.Appearance.CLASSIC||UiTheme.style()==ThemeManager.Appearance.INVENTORY;
        if(classic)MenuSkin.button(ui,cx,y,close,high,true,false,false,over(cx,y,close,high),false);else if(over(cx,y,close,high))ui.roundedRect(cx,y,close,high,UiTheme.radius()*.7*k,UiTheme.alpha(TEXT,.16));
        double mx=cx+close/2.0,my=y+high/2.0,arm=3.2*k,thick=.45*k;int cross=classic?0xFFFFFFFF:TEXT;for(int side=-1;side<=1;side+=2)ui.polygon(new double[]{mx-arm-thick,mx-arm+thick,mx+arm+thick,mx+arm-thick},new double[]{my-side*arm+side*thick,my-side*arm-side*thick,my+side*arm-side*thick,my+side*arm+side*thick},cross);
        region(cx,y,close,high,()->leave(null));tooltip("Close",cx,y,close,high);
    }
    private void paintTools(){
        int side=side();if(side==0)return;
        String current=BlockTools.of(this);float k=barScale();int left=-spaceX-side,width=side,high=canvasHeight()+below();
        if(UiTheme.waypoints()||UiTheme.explorer()){ui.rect(left,0,width,high+spaceY,UiTheme.waypoints()?0x26000000:0x33000000);if(UiTheme.explorer())ui.rect(left+width-1,0,1,high+spaceY,UiTheme.LINE);}else MenuSkin.split(ui,left+width-1,Math.round(4*k),high-Math.round(8*k));
        int inset=Math.round(12*k),x=left+inset,w=width-2*inset,h=Math.round(36*k),y=inset,icon=Math.round(28*k);
        for(BlockTools.Tool tool:BlockTools.ALL){
            boolean on=tool.id.equals(current),hover=over(x,y,w,h);if(UiTheme.explorer()){if(on){ui.rect(x,y,w,h,UiTheme.SELECTED);ui.rect(x,y+h-1,w,1,UiTheme.LIGHT);}else if(hover)ui.rect(x,y,w,h,UiTheme.alpha(TEXT,.08));}else if(UiTheme.waypoints()&&!on){if(hover)ui.rect(x,y,w,h,UiTheme.alpha(TEXT,.08));}else MenuSkin.row(ui,x,y,w,h,on,hover);
            java.awt.image.BufferedImage image=tool.icon.get();if(image!=null)picture(image,x+Math.round(6*k),y+Math.round(4*k),icon,icon);
            int tx=x+Math.round(42*k),room=w-Math.round(46*k);barText(fitted(tool.title,room),tx,y+Math.round(12.5f*k),on?TEXT:UiTheme.blend(TEXT,MUTED,.25)|0xFF000000,on&&!UiTheme.pixel(),false);barText(fitted(tool.state.get(),room),tx,y+Math.round(24.5f*k),MUTED,false,false);
            region(x,y,w,h,()->{focus="";dropdown="";if(!on||BlockTools.nested(this))leave(tool.menu.apply(home()));});y+=Math.round(40*k);
        }
    }
    /** Menu a tool goes back to. */
    private BridgeScreen home(){return this instanceof IslandScreen?this:MenuTabs.screen(MenuTabs.BLOCKS);}
    /** Largest size that fits the frame, centered, without changing the proportions. */
    protected final void picture(java.awt.image.BufferedImage image,double x,double y,double w,double h){double size=Math.min(w/image.getWidth(),h/image.getHeight()),iw=image.getWidth()*size,ih=image.getHeight()*size;ui.image(image,x+(w-iw)/2,y+(h-ih)/2,iw,ih,0xFFFFFFFF);}
    private float barTextSize(){return barScale()*(UiTheme.pixel()?1:.78f);}
    private String fitted(String value,int room){
        float size=barTextSize();if(ui.width(value)*size<=room)return value;
        while(!value.isEmpty()&&ui.width(value+"\u2026")*size>room)value=value.substring(0,value.offsetByCodePoints(value.length(),-1));return value+"\u2026";
    }
    /** Text centered on y, at the same size on the screen in every menu. */
    private void barText(String value,int x,int y,int color,boolean strong,boolean centered){
        boolean pixel=UiTheme.pixel();float size=barTextSize();if(strong&&pixel)value="\u00a7l"+value;
        // Snapped canvases place text in a 12 unit line; raw Minecraft glyphs are 8 units high.
        ExplorerUiCanvas snapped=canvasOf(ui);float box=(snapped!=null?12:8)*size;
        float width=snapped!=null?snapped.width(value,size):ui.width(value)*size;int left=centered?Math.round(x-width/2):x,top=Math.round(y-box/2);
        if(strong&&!pixel)ui.strongText(value,left,top,color,size*(x==left&&y<0?1.1f:1));else ui.textScaled(value,left,top,color,size);
    }
    private static ExplorerUiCanvas canvasOf(UiCanvas canvas){if(canvas instanceof ShadowUiCanvas)canvas=((ShadowUiCanvas)canvas).parent();return canvas instanceof ExplorerUiCanvas?(ExplorerUiCanvas)canvas:null;}
    /** True when this screen draws its own explorer layout in font pixels and only shares the controls. */
    protected boolean ownLayout(){return false;}
    private int spaceX,spaceY;
    /** Free space between the canvas and the window edge, in canvas units. */
    protected final int spaceX(){return spaceX;}
    /** Explorer controls stay compact inside their original hit box. */
    private int compact(int height){return height>44?height:Math.min(height,Math.max(14,Math.round(canvasHeight()/25f)));}
    protected final void titleBar(String title,String subtitle,int x,int height){
        int top=barHeight()>0?0:-spaceY;MenuSkin.strip(ui,-spaceX,top,canvasWidth()+2*spaceX,height-top,false);
        if(subtitle.isEmpty()){heading(title,x,height/2-9,UiTheme.LIGHT,1.35f);return;}
        heading(title,x,height/2-14,UiTheme.LIGHT,UiTheme.pixel()?1:1.15f);clipped(subtitle,x,height/2+2,390-x,MUTED);
    }
    /** Bold text in the font of the style. */
    protected final void heading(String value,int x,int y,int color,float size){MenuSkin.strong(ui,value,x,y,color,UiTheme.pixel()?1:size);}
    protected final int headingWidth(String value){return MenuSkin.strongWidth(ui,value);}
    protected final void statusBar(String value,int x){
        int top=canvasHeight()-28+below();MenuSkin.strip(ui,-spaceX,top,canvasWidth()+2*spaceX,28+spaceY,true);clipped(value,x,top+8,canvasWidth()-2*x,MUTED);
    }
    protected void paintBackground(){
        int color=backgroundColor(),x=-spaceX-side(),w=canvasWidth()+2*spaceX+side();if((color>>>24)==0)return;
        // Screens above the world choose their own tint.
        if(color!=BG){rect(x,-spaceY,w,canvasHeight()+below()+2*spaceY,color);return;}
        int bar=barHeight(),top=-Math.max(spaceY,bar);MenuSkin.background(ui,x,top,w,canvasHeight()+below()+spaceY-top,bar);
    }
    protected UiCanvas nativeCanvas(float density){return UiTheme.pixel()?new PixelUiCanvas(f_11884601,density):new MinecraftUiCanvas(f_11884601,true,density);}
    protected double controlRadius(int height){return Math.min(UiTheme.radius(),height/2.0);}
    protected int canvasWidth(){return WIDTH;}
    protected int canvasHeight(){return HEIGHT;}
    protected float scale(){
        boolean bar=!tab().isEmpty();float high=f_07021018-(bar?MenuTabs.HEIGHT*barUnit():0),wide=f_05230747-sideWindow();if(wide<f_05230747)high=Math.min(high,MenuTabs.BASE*barUnit());if(f_05230747>0)return Math.min(wide/canvasWidth(),high/canvasHeight());
        return 1;
    }
    protected int originX(float s){return (int)(((f_05230747+sideWindow())/s-canvasWidth())/2);}
    /** Room left under the canvas by a menu that is less high than the window, in canvas units. Its footer and its background use it. */
    private int below(){if(side()==0||f_07021018<=0)return 0;float s=scale(),u=barUnit();return Math.max(0,(int)(((f_07021018+(MenuTabs.BASE+MenuTabs.HEIGHT)*u)/2)/s)-originY(s)-canvasHeight());}
    protected int originY(float s){if(side()>0&&f_07021018>0){float u=barUnit();return Math.round(((f_07021018-(MenuTabs.BASE+MenuTabs.HEIGHT)*u)/2+MenuTabs.HEIGHT*u)/s);}int bar=barHeight();return (int)((f_07021018/s-canvasHeight()-bar)/2)+bar;}
    @Override public final void m_93956703(int mx,int my,float partial) {
        if(openedAt==0)openedAt=System.nanoTime();float opening=(float)Math.min(1,(System.nanoTime()-openedAt)/180000000.0);opening=1-(1-opening)*(1-opening)*(1-opening);
        UiTheme.refresh();float s=scale();int x=originX(s),y=originY(s);
        try(GlUiState state=new GlUiState()){
            state.clean();

            // Actual pixel density, not Minecraft's nominal GUI scale, drives the glyph atlas.
            java.nio.IntBuffer viewport=org.lwjgl.BufferUtils.createIntBuffer(16);GL11.glGetInteger(GL11.GL_VIEWPORT,viewport);
            boolean covered=backdropColor()!=0&&backgroundColor()==BG;
            if(covered&&UiTheme.style().blurred())MenuSkin.blurred=BackdropBlur.render(ThemeManager.local().current(),opening)||ThemeManager.local().current().blurRadius==0;
            UiCanvas nativeUi=nativeCanvas(s*viewport.get(2)/(float)Math.max(1,f_05230747));
            if(backdropColor()!=0&&!(covered&&UiTheme.style().blurred()))nativeUi.rect(0,0,f_05230747,f_07021018,UiTheme.alpha(0x050914,.08));
            GL11.glMatrixMode(GL11.GL_MODELVIEW);GL11.glPushMatrix();GL11.glScalef(s,s,1);GL11.glTranslatef(x,y,0);
            try{drawPreview(new FadedUiCanvas(nativeUi,opening),(int)(mx/s)-x,(int)(my/s)-y);}finally{GL11.glPopMatrix();}
        }
    }
    public final boolean clickPreview(int x,int y,int button) {
        mouseX=x;mouseY=y;
        if(button==1){rightClick(x,y);return true;}
        if(button!=0)return false;
        for(int i=actions.size()-1;i>=0;i--){Action a=actions.get(i);if(a.hit(x,y)){if(a.enabled){keyboardFocus=a.focusable?a.id:"";pressedControl=a.id;pressedUntil=System.nanoTime()+140000000L;a.action.run();}return true;}}
        focus="";dropdown="";return false;
    }
    @Override protected final void m_23755539(int x,int y,int button){float s=scale();clickPreview((int)(x/s)-originX(s),(int)(y/s)-originY(s),button);}
    protected void rightClick(int x,int y){}
    protected int backgroundColor(){return BG;}
    protected int backdropColor(){return 0x55080D15;}
    public void dragPreview(int x,int y){mouseX=x;mouseY=y;slide(x);}
    public void releasePreview(){activeSlider=null;BridgeConfig.save();}
    @Override protected void m_52921597(int x,int y,int button,long elapsed){float s=scale();if(button==0)dragPreview((int)(x/s)-originX(s),(int)(y/s)-originY(s));}
    @Override protected void m_47537840(int x,int y,int button){if(button==0){float s=scale();mouseX=(int)(x/s)-originX(s);mouseY=(int)(y/s)-originY(s);releasePreview();}}
    protected void scroll(int x,int y,int direction){}
    @Override public void m_29921564(){super.m_29921564();int d=Mouse.getEventDWheel();if(d!=0&&dropdown.isEmpty())scroll(mouseX,mouseY,d>0?-1:1);}
    @Override protected final void m_29116903(char c,int key){
        if(key==1){if(!dropdown.isEmpty()){dropdown="";return;}if(escapeModal())return;back();return;}
        boolean control=org.lwjgl.input.Keyboard.isCreated()&&(org.lwjgl.input.Keyboard.isKeyDown(29)||org.lwjgl.input.Keyboard.isKeyDown(157));
        if(shortcut(key,control))return;
        if(keyboardNavigation()&&key==15){focus="";cycleFocus(org.lwjgl.input.Keyboard.isCreated()&&(org.lwjgl.input.Keyboard.isKeyDown(42)||org.lwjgl.input.Keyboard.isKeyDown(54)));return;}
        if(keyboardNavigation()&&(key==28||key==156||key==57)&&focus.isEmpty()&&!keyboardFocus.isEmpty()){
            for(Action a:actions)if(a.id.equals(keyboardFocus)&&a.enabled&&a.focusable){a.action.run();return;}
        }
        if(activeField!=null&&!focus.isEmpty()){
            if(key==28||key==156){focus="";return;}
            if(key==14){String v=activeField.value;if(!v.isEmpty()){int n=v.length();activeField.value=v.substring(0,n-Character.charCount(v.codePointBefore(n)));activeField.change.accept(activeField.value);}return;}
            String append=m_34591428(key)?m_38845775():String.valueOf(c);
            StringBuilder value=new StringBuilder(activeField.value);
            for(int i=0;i<append.length()&&value.length()<activeField.max;i++)if(append.charAt(i)>=32&&append.charAt(i)!=127&&append.charAt(i)!='\u00a7')value.append(append.charAt(i));
            activeField.value=value.toString();activeField.change.accept(activeField.value);return;
        }
        key(key);
    }
    protected boolean shortcut(int key,boolean control){return false;}
    protected boolean keyboardNavigation(){return false;}
    protected final boolean hasButtonFocus(){return !keyboardFocus.isEmpty();}
    protected final void clearButtonFocus(){keyboardFocus="";}
    protected final void suppressTooltips(){tooltipText="";forbidden=false;}
    private void cycleFocus(boolean backwards){List<Action> enabled=new ArrayList<>();for(Action a:actions)if(a.enabled&&a.focusable)enabled.add(a);if(enabled.isEmpty())return;int index=-1;for(int i=0;i<enabled.size();i++)if(enabled.get(i).id.equals(keyboardFocus))index=i;keyboardFocus=enabled.get(index<0?(backwards?enabled.size()-1:0):Math.floorMod(index+(backwards?-1:1),enabled.size())).id;}
    protected void key(int key){}
    protected boolean escapeModal(){return false;}
    protected void back(){Minecraft.m_20213497().m_52715402(null);}
    protected final void open(C_85740840 screen){BridgeConfig.save();Minecraft mc=Minecraft.m_20213497();if(mc!=null)mc.m_52715402(screen);}
    protected final boolean over(int x,int y,int w,int h){return mouseX>=x&&mouseX<x+w&&mouseY>=y&&mouseY<y+h;}
    protected final void region(int x,int y,int w,int h,Runnable callback){actions.add(new Action(controlX+Math.round(x*controlScale),controlY+Math.round(y*controlScale),Math.round(w*controlScale),Math.round(h*controlScale),callback));}
    protected final void controlsAt(int x,int y,float scale,Runnable draw){
        UiCanvas previous=ui;int mx=mouseX,my=mouseY,ox=controlX,oy=controlY;float oldScale=controlScale;
        ui=new ScaledUiCanvas(previous,x,y,scale);mouseX=Math.round((mx-x)/scale);mouseY=Math.round((my-y)/scale);controlX=x;controlY=y;controlScale=scale;
        try{draw.run();}finally{ui=previous;mouseX=mx;mouseY=my;controlX=ox;controlY=oy;controlScale=oldScale;}
    }
    protected final void rect(int x,int y,int w,int h,int color){
        // A dimmed backdrop also covers the space beside the canvas.
        if(x==0&&y==0&&w==canvasWidth()&&h==canvasHeight()&&controlScale==1){
            int above=Math.max(spaceY,barHeight());ui.rect(-spaceX-side(),-above,w+2*spaceX+side(),h+above+spaceY+below(),color);return;
        }
        ui.rect(x,y,w,h,color);}
    protected final void text(String value,int x,int y,int color){ui.text(value,x,y,color);}
    protected final void label(String value,int x,int y){text(value,x,y,MUTED);}
    protected final void clipped(String value,int x,int y,int width,int color){
        if(ui.width(value)<=width){text(value,x,y,color);return;}
        tooltip(value,x,y,width,16);
        while(!value.isEmpty()&&ui.width(value+"\u2026")>width)value=value.substring(0,value.offsetByCodePoints(value.length(),-1));
        if(width>=ui.width("\u2026"))text(value+"\u2026",x,y,color);
    }
    protected final void line(int x,int y,int width){rect(x,y,width,1,BORDER);}
    protected final float animate(String key,float target,float speed){return motion.value(key,target,speed);}
    protected final void rounded(int x,int y,int width,int height,int color){ui.roundedRect(x,y,width,height,Math.min(UiTheme.radius(),Math.min(width,height)/2.0),color);}
    /** Above the world, a panel needs the solid surface of a popup in the styles with light panels. */
    protected final void panel(int x,int y,int width,int height){if(backgroundColor()!=BG&&!UiTheme.explorer()&&!UiTheme.waypoints())MenuSkin.popup(ui,x,y,width,height);else MenuSkin.panel(ui,x,y,width,height);}
    protected final void header(String title,String subtitle){titleBar(title,subtitle,22,56);}
    protected final void footer(String value){statusBar(value,22);}
    protected final void tooltip(String value,int x,int y,int width,int height){if(!value.isEmpty()&&over(x,y,width,height))tooltipText=value;}
    private void paintTooltip(){
        if(tooltipText.isEmpty())return;int max=Math.min(360,canvasWidth()-32);List<String> lines=new ArrayList<>();String row="";
        for(String word:tooltipText.replace('\n',' ').split(" ")){
            if(!row.isEmpty()&&ui.width(row+" "+word)>max-20){lines.add(row);row="";}
            for(int offset=0;offset<word.length();offset++){String next=word.substring(offset,offset+1);if(ui.width(row+next)>max-20){lines.add(row);row="";}row+=next;}
            row+=" ";
        }if(!row.trim().isEmpty())lines.add(row.trim());
        int width=0;for(String line:lines)width=Math.max(width,Math.min(max-20,ui.width(line)));width+=20;int height=lines.size()*16+16;
        int x=Math.max(8,Math.min(mouseX+12,canvasWidth()-width-8)),y=Math.max(8,Math.min(mouseY+18,canvasHeight()-height-8));
        MenuSkin.popup(ui,x,y,width,height);for(int i=0;i<lines.size();i++)clippedTooltip(lines.get(i),x+10,y+8+i*16,width-20);
    }
    private void clippedTooltip(String value,int x,int y,int width){while(!value.isEmpty()&&ui.width(value)>width)value=value.substring(0,value.offsetByCodePoints(value.length(),-1));text(value,x,y,TEXT);}
    protected final void button(String title,int x,int y,int width,int height,boolean enabled,boolean primary,Runnable action){button(title,x,y,width,height,enabled,primary,false,"",action);}
    protected final void dangerButton(String title,int x,int y,int width,int height,boolean enabled,String hint,Runnable action){button(title,x,y,width,height,enabled,false,true,hint,action);}
    protected final void button(String title,int x,int y,int width,int height,boolean enabled,boolean primary,boolean danger,String hint,Runnable action){
        boolean hover=over(x,y,width,height);String id=controlId(controlX+Math.round(x*controlScale),controlY+Math.round(y*controlScale),Math.round(width*controlScale),Math.round(height*controlScale));
        boolean lit=hover||id.equals(keyboardFocus),pressed=id.equals(pressedControl)&&System.nanoTime()<pressedUntil;
        // An empty title is a surface with its own content, so it keeps its full height.
        int high=title.isEmpty()||ownLayout()?height:compact(height),top=y+(height-high)/2;
        MenuSkin.button(ui,x,top,width,high,enabled,primary,danger,lit,pressed);
        int ink=MenuSkin.buttonInk(enabled,primary,danger,lit),wide=primary&&enabled&&!UiTheme.pixel()?headingWidth(title):ui.width(title),tx=x+Math.max(5,(width-wide)/2),ty=y+(height-12)/2;
        if(wide<=width-10)MenuSkin.buttonText(ui,title,tx,ty,ink,enabled,primary);else clipped(title,tx,ty,width-10,ink);
        region(x,y,width,height,()->{focus="";if(enabled)action.run();});Action target=actions.get(actions.size()-1);target.enabled=enabled;target.focusable=true;
        if(hover&&!enabled){forbidden=true;tooltipText=hint.isEmpty()?"Unavailable right now":hint;}else if(hover&&!hint.isEmpty())tooltipText=hint;
    }
    protected final void tabular(String value,int center,int y,int color){int width=0;for(int i=0;i<value.length();i++)width+=Character.isDigit(value.charAt(i))?7:ui.width(value.substring(i,i+1));int x=center-width/2;for(int i=0;i<value.length();i++){String glyph=value.substring(i,i+1);int cell=Character.isDigit(value.charAt(i))?7:ui.width(glyph);text(glyph,x+(cell-ui.width(glyph))/2,y,color);x+=cell;}}
    protected final void statusBadge(boolean success,int x,int y,boolean compact){text(success?"Success":"Failed",x+4,y+4,success?GREEN:RED);}
    /** One entry of a selectable list: a flat row with its text. */
    protected final void listItem(String title,int x,int y,int width,int height,boolean enabled,boolean selected,Runnable action){
        int high=compact(height)+2,top=y+(height-high)/2;boolean hover=enabled&&over(x,y,width,height);if(!UiTheme.waypoints())MenuSkin.row(ui,x,top,width,high,selected,hover);else if(selected||hover)rect(x,top,width,high,selected?UiTheme.ACTIVE:0x22FFFFFF);
        clipped(title,x+8,y+(height-12)/2,width-14,enabled?TEXT:UiTheme.DISABLED_TEXT);region(x,y,width,height,()->{focus="";if(enabled)action.run();});Action target=actions.get(actions.size()-1);target.enabled=enabled;target.focusable=true;
    }
    protected final void button(String title,int x,int y,int width,Runnable action){button(title,x,y,width,24,true,false,action);}
    protected final void tab(String title,int x,int y,int width,boolean selected,Runnable action){
        int high=compact(29)+2,top=y+(29-high)/2;boolean hover=over(x,y,width,30);MenuSkin.tab(ui,x,top,width,high,selected,hover);
        clipped(title,x+Math.max(5,(width-ui.width(title))/2),top+(high-12)/2,width-10,MenuSkin.tabInk(selected,hover));
        region(x,y,width,30,()->{focus="";dropdown="";action.run();});
    }
    protected final void toggle(String title,boolean value,int x,int y,int width,Runnable action){
        if(UiTheme.explorer()){
            if(over(x,y,width,26))rect(x-4,y+3,width+8,20,0x1CFFFFFF);clipped(title,x,y+7,width-46,value?TEXT:MUTED);String state=value?"ON":"OFF";
            int bw=34,bh=compact(26)-2,bx=x+width-bw,by=y+(26-bh)/2;MenuSkin.box(ui,bx,by,bw,bh,0,value?UiTheme.ACTIVE:RAISED,value?0xFF4A7AB5:BORDER);text(state,bx+(bw-ui.width(state))/2+1,y+7,value?TEXT:MUTED);
        }else{
            if(over(x,y,width,26))ui.roundedRect(x-4,y+3,width+8,20,controlRadius(20),UiTheme.waypoints()?0x12FFFFFF:UiTheme.alpha(TEXT,.05));clipped(title,x,y+7,width-46,TEXT);MenuSkin.toggle(ui,x+width-MenuSkin.SWITCH,y+6,value);
        }
        region(x,y,width,26,()->{action.run();BridgeConfig.save();});
    }
    protected final void slider(String id,String title,int value,int min,int max,String suffix,int x,int y,int width,boolean enabled,java.util.function.IntConsumer change){
        String number=value+suffix;
        int box=Math.max(34,ui.width(number)+12);text(title,x,y,enabled?TEXT:MUTED);MenuSkin.field(ui,x+width-box,y-4,box,18,false);text(number,x+width-box+(box-ui.width(number))/2,y,MenuSkin.fieldInk(!enabled));
        int top=y+23,track=width-12,tx=x+6;MenuSkin.slider(ui,tx,top,track,(value-min)/(double)Math.max(1,max-min),enabled);
        Slider model=new Slider(id,tx,track,min,max,change);if(activeSlider!=null&&activeSlider.id.equals(id))activeSlider=model;
        region(x,y+14,width,24,()->{focus="";if(enabled){activeSlider=model;slide(mouseX);}});
    }
    protected final void stepper(String title,String value,int x,int y,int width,Runnable minus,Runnable plus){
        label(title,x,y+8);int rx=x+width-122;button("-",rx,y,25,24,true,false,()->{minus.run();BridgeConfig.save();});
        int high=compact(24);MenuSkin.field(ui,rx+28,y+(24-high)/2,64,high,false);clipped(value,rx+28+Math.max(4,(64-ui.width(value))/2),y+6,56,MenuSkin.fieldInk(false));
        button("+",rx+95,y,27,24,true,false,()->{plus.run();BridgeConfig.save();});
    }
    protected final void input(String id,String value,String hint,int x,int y,int width,int max,Consumer<String> change){input(id,value,hint,x,y,width,26,max,change);}
    protected final void input(String id,String value,String hint,int x,int y,int width,int height,int max,Consumer<String> change){
        int high=ownLayout()?height:compact(height),line=ownLayout()?8:12,top=y+(height-high)/2;if(ownLayout()&&(UiTheme.explorer()||UiTheme.waypoints()))MenuSkin.box(ui,x,top,width,high,0,RAISED,focus.equals(id)?UiTheme.alpha(ACCENT,.75):BORDER);else MenuSkin.field(ui,x,top,width,high,focus.equals(id));boolean empty=value.isEmpty()&&!focus.equals(id);
        clipped(empty?hint:value+(focus.equals(id)?"|":""),x+6,y+(height-line)/2,width-12,MenuSkin.fieldInk(empty));
        region(x,y,width,height,()->{focus=id;dropdown="";});if(focus.equals(id))activeField=new Field(value,max,change);
    }
    protected final void dropdown(String id,String title,String[] options,int selected,int x,int y,int width,Consumer<Integer> change){
        int high=compact(26);boolean open=dropdown.equals(id),on=over(x,y,width,26);MenuSkin.picker(ui,x,y+(26-high)/2,width,high,open,on);region(x,y,width,26,()->{focus="";dropdown=dropdown.equals(id)?"":id;});actions.get(actions.size()-1).focusable=true;
        int ink=MenuSkin.pickerInk(on||open),titleWidth=Math.min(ui.width(title),width-38),cx=x+width-16,cy=y+11;clipped(title,x+(UiTheme.explorer()?Math.max(8,(width-22-titleWidth)/2):10),y+7,width-34,ink);
        if(UiTheme.explorer())for(int i=0;i<4;i++){int yy=open?cy+3-i:cy+i;rect(cx-3+i,yy,1,1,MUTED);rect(cx+3-i,yy,1,1,MUTED);}else MenuSkin.arrow(ui,cx,cy+1,open,UiTheme.pixel()?ink:MUTED);
        if(!dropdown.equals(id))return;
        overlays.add(()->{
            int top=Math.min(y+30,canvasHeight()-12-options.length*22);
            region(0,0,canvasWidth(),canvasHeight(),()->{dropdown="";focus="";});
            MenuSkin.popup(ui,x-1,top-1,width+2,options.length*22+2);
            for(int i=0;i<options.length;i++){
                final int index=i;int ry=top+i*22;if(over(x,ry,width,22))MenuSkin.popupRow(ui,x+1,ry,width-2,22,true);if(selected==i)check(x+7,ry+6,GREEN);
                clipped(options[i],x+20,ry+5,width-26,TEXT);region(x,ry,width,22,()->{dropdown="";change.accept(index);});
            }
        });
    }
    /** Draws above everything else of this frame. */
    protected final void later(Runnable draw){overlays.add(draw);}
    protected final void star(int x,int y){
        String[] pixels={"0001000","0001000","1111111","0111110","0011100","0110110","0100010"};
        for(int row=0;row<7;row++)for(int col=0;col<7;col++)if(pixels[row].charAt(col)=='1')rect(x+col,y+row,1,1,0xFFE8C66B);
    }
    protected final void check(int x,int y,int color){rect(x,y+3,2,2,color);rect(x+2,y+5,2,2,color);rect(x+4,y+3,2,2,color);rect(x+6,y+1,2,2,color);}
}
