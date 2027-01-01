package com.bridger.momentum;

import com.bridger.momentum.ThemeManager.Appearance;
import java.util.Locale;
import net.minecraft.unmapped.C_85740840;

/** Gallery of the menu styles. Each card is drawn by the style it shows. */
public final class MenuThemeScreen extends BridgeGlassScreen {
    public static final int VIEW_WIDTH=1120,VIEW_HEIGHT=640;
    private static final Appearance[] ORDER={Appearance.EXPLORER,Appearance.WAYPOINTS,Appearance.FROST,Appearance.MIDNIGHT,Appearance.PAPER,Appearance.INVENTORY,Appearance.CLASSIC,Appearance.NOIR};
    private static final int[] COLORS={0xFF6B00,0xFACC15,0xC8FF3E,0x10B981,0x22D3EE,0x3B82F6,0x8B5CF6,0xEC4899};
    private static final int CARD=255,CARD_HEIGHT=166,GAP=12,LEFT=32,TOP=96;
    private final C_85740840 parent;private String hex=code(ThemeManager.local().current().accent),message="";
    public MenuThemeScreen(C_85740840 parent){this.parent=parent;}
    private static String code(int color){return color==0?"":String.format(Locale.ROOT,"%06X",color&0xFFFFFF);}
    static String about(Appearance style){
        switch(style){
            case FROST:return "Clear glass over your world.";
            case MIDNIGHT:return "Violet with soft corners.";
            case PAPER:return "Clean and simple, like a page.";
            case INVENTORY:return "A chest window with folder tabs.";
            case CLASSIC:return "The buttons of your resource pack.";
            case NOIR:return "Pure black with one bright color.";
            case WAYPOINTS:return "Near-black with thin frames.";
            default:return "Dark, with blue highlights.";
        }
    }
    @Override protected boolean keyboardNavigation(){return true;}
    private ThemeManager.Settings settings(){return ThemeManager.local().current();}
    private void update(ThemeManager.Settings value){ThemeManager.local().set(value);hex=code(value.accent);message="";}
    private void save(){try{ThemeManager.local().flush();}catch(java.io.IOException ex){message="Could not save the style. Check folder permissions.";}}
    @Override protected void paint(){
        ThemeManager.Settings s=settings();windowHeader("Menu style");
        button("Reset colors",844,25,128,32,true,false,false,"Puts the original colors and blur of this style back",()->update(s.accent(0).blur(ThemeManager.Settings.defaults().blurRadius).tint(ThemeManager.Settings.defaults().tint)));button("Back",984,25,104,32,true,false,this::back);
        for(int i=0;i<ORDER.length;i++)card(ORDER[i],LEFT+i%4*(CARD+GAP),TOP+i/4*(CARD_HEIGHT+GAP),s.appearance==ORDER[i]);
        int y=TOP+2*(CARD_HEIGHT+GAP);modes(s,LEFT,y,166);colors(s,LEFT+178,y,522);background(s,LEFT+712,y,344);
        windowStatus(message.isEmpty()?"The style changes every BridgeTap menu. The colors of your HUD stay the same / Saved automatically":message);
    }
    private void card(Appearance style,int x,int y,boolean on){
        MenuSkin.card(ui,x,y,CARD,CARD_HEIGHT,on,over(x,y,CARD,CARD_HEIGHT));int w=CARD-12,h=CARD_HEIGHT-46;
        ui.image(BlockScenes.sky(CARD-12,CARD_HEIGHT-46,0),x+6,y+6,w,h,0xFFFFFFFF);
        boolean blurred=MenuSkin.blurred;UiTheme.show(style);MenuSkin.blurred=true;try{sample(new ScaledUiCanvas(ui,x+6,y+6,.5f),w*2,h*2);}finally{UiTheme.refresh();MenuSkin.blurred=blurred;}
        int ink=MenuSkin.cardInk(on);heading(style.title,x+10,y+h+11,ink,1.05f);if(on){String used="In use";text(used,x+CARD-10-ui.width(used),y+h+11,UiTheme.style()==Appearance.INVENTORY?GREEN:ACCENT);}
        clipped(about(style),x+10,y+h+26,CARD-20,UiTheme.style()==Appearance.INVENTORY?ink:MUTED);region(x,y,CARD,CARD_HEIGHT,()->update(settings().appearance(style)));
    }
    /** A small page with the real controls of a style, without text because its font may not be loaded. */
    private static void sample(UiCanvas ui,int w,int h){
        int bar=24;ScaledUiCanvas page=new ScaledUiCanvas(ui,0,bar,1);MenuSkin.background(page,0,-bar,w,h,bar);MenuSkin.bar(page,0,-bar,w,bar);int x=MenuSkin.brand()?14:8;
        if(MenuSkin.brand()){int at=MenuSkin.brandMark(page,x,-12,1);line(page,at,-15,44,UiTheme.style()==Appearance.NOIR?UiTheme.accent():UiTheme.LIGHT);x=at+58;}
        for(int i=0;i<4;i++){int width=i==1?78:54;MenuSkin.barTab(page,x,-20,width,16,1,i==1,false);line(page,x+10,-15,width-20,MenuSkin.barInk(i==1,false));x+=width+4;}
        int left=16,side=124,top=14,high=h-bar-28;
        for(int i=0;i<4;i++){int y=top+i*36;MenuSkin.row(page,left,y,side,32,i==0,false);line(page,left+12,y+9,70-i*8,UiTheme.TEXT);line(page,left+12,y+19,88-i*13,UiTheme.SECONDARY);}
        int px=left+side+14,pw=w-px-16;MenuSkin.section(page,px,top,pw,high-34,17);line(page,px+10,top+6,64,UiTheme.TEXT);
        for(int i=0;i<4;i++){int y=top+30+i*24;line(page,px+12,y+4,92-i*9,UiTheme.TEXT);if(i<3)MenuSkin.toggle(page,px+pw-44,y,i!=1);else MenuSkin.field(page,px+pw-76,y-1,62,17,false);}
        int by=top+high-22;MenuSkin.button(page,px,by,pw-92,20,true,true,false,false,false);line(page,px+(pw-92)/2-34,by+7,68,MenuSkin.buttonInk(true,true,false,false));MenuSkin.button(page,px+pw-84,by,84,20,true,false,false,false,false);line(page,px+pw-66,by+7,48,MenuSkin.buttonInk(true,false,false,false));
    }
    private static void line(UiCanvas ui,int x,int y,int width,int color){ui.roundedRect(x,y,width,5,UiTheme.radius()>0?2.5:0,UiTheme.alpha(color,.8));}
    /** Each style remembers its mode, so its card always shows the page it opens. */
    private void modes(ThemeManager.Settings s,int x,int y,int w){
        group("Mode",x,y,w,128);if(!s.appearance.modes()){clipped(s.appearance.title+" has one look.",x+14,y+44,w-20,MUTED);return;}
        boolean light=s.light(s.appearance);button("Light",x+14,y+38,w-28,30,true,light,()->update(settings().light(true)));button("Dark",x+14,y+78,w-28,30,true,!light,()->update(settings().light(false)));
    }
    private void colors(ThemeManager.Settings s,int x,int y,int w){
        group("Color",x,y,w,128);if(!s.appearance.colored()){clipped(s.appearance.title+" keeps its own colors.",x+14,y+44,w-28,MUTED);clipped("Frost, Midnight, Paper and Noir let you choose one.",x+14,y+62,w-28,MUTED);return;}
        button("Original",x+14,y+38,84,26,true,s.accent==0,()->update(settings().accent(0)));
        for(int i=0;i<COLORS.length;i++){
            final int color=COLORS[i];int at=x+108+i*50;boolean on=(s.accent&0xFFFFFF)==color&&s.accent!=0;ui.glassRect(at,y+38,42,26,controlRadius(26),0xFF000000|color,UiTheme.alpha(TEXT,.25),0);
            if(on)check(at+17,y+46,UiTheme.onAccent(color));region(at,y+38,42,26,()->update(settings().accent(color)));tooltip("#"+code(color),at,y+38,42,26);
        }
        text("Your own color",x+14,y+90,TEXT);input("hex",hex,"8B5CF6",x+126,y+83,100,6,value->{hex=value;if(value.matches("[0-9a-fA-F]{6}")){int color=Integer.parseInt(value,16);ThemeManager.local().set(settings().accent(color==0?0x010101:color));}});
        clipped("Six letters or digits, for example 8B5CF6.",x+238,y+90,w-250,MUTED);
    }
    private void background(ThemeManager.Settings s,int x,int y,int w){
        group("Background",x,y,w,128);if(!s.appearance.blurred()){clipped("This style does not blur your world.",x+14,y+44,w-28,MUTED);clipped("Frost and Classic do.",x+14,y+62,w-28,MUTED);return;}
        slider("blur","Blur",s.blurRadius,0,30,"",x+14,y+38,w-28,true,v->update(settings().blur(v)));
        if(s.appearance==Appearance.FROST)slider("tint",s.light(s.appearance)?"Brightness":"Darkness",s.tint,30,95,"%",x+14,y+84,w-28,true,v->update(settings().tint(v)));
        if(!MenuSkin.blurred)clipped("Your graphics card cannot blur.",x+14,y+(s.appearance==Appearance.FROST?8:92),w-28,MUTED);
    }
    @Override public void releasePreview(){super.releasePreview();save();}
    @Override public void m_47002234(){save();}
    @Override protected void back(){save();open(parent);}
}
