package com.bridger.momentum;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.*;
import org.lwjgl.opengl.GL11;

/** The live bridge HUD's position, palette and font, independent of chat/replay-info modes. */
public final class ReplayCoordinateOverlay {
 private ReplayCoordinateOverlay(){}
 private static final class Table{final String header;final List<String> lines;final int width,height;Table(C_23014920 font,String header,List<String> lines){this.header=header;this.lines=lines;int w=HudText.width(font,header);for(String line:lines)w=Math.max(w,HudText.width(font,line));width=w+8;height=(lines.size()+1)*(font.f_30706543+2)+8;}}
 public static void paint(UiCanvas ui,String header,List<String> lines,int width,int height,int lineHeight){
  if(BridgeConfig.backgroundEnabled){ui.rect(0,0,width,height,OverlayStyle.background(0));int border=OverlayStyle.part(9);ui.rect(0,0,width,1,border);ui.rect(0,height-1,width,1,border);ui.rect(0,0,1,height,border);ui.rect(width-1,0,1,height,border);}
  ui.text(header,4,4,0xFFFFFFFF);int y=4+lineHeight;for(String line:lines){ui.text(line,4,y,0xFFFFFFFF);y+=lineHeight;}
 }
 private static void draw(C_23014920 font,Table table,int x,int y,float scale){GL11.glPushMatrix();try{GL11.glTranslatef(x,y,0);GL11.glScalef(scale,scale,1);paint(new MinecraftUiCanvas(font,0),table.header,table.lines,table.width,table.height,font.f_30706543+2);}finally{GL11.glPopMatrix();}}
 public static void render(ReplayCoordinateLog a,ReplayCoordinateLog b,double tick){
  Minecraft mc=Minecraft.m_20213497();if(mc==null||mc.f_21497584==null)return;C_23014920 font=mc.f_21497584;C_43718703 screen=new C_43718703(mc);Table left=new Table(font,a.header(tick,b==null?"":"A / "),a.lines(tick)),right=b==null?null:new Table(font,b.header(tick,"B / "),b.lines(tick));
  int width=left.width+(right==null?0:right.width+8),height=right==null?left.height:Math.max(left.height,right.height);float scale=(float)Math.min(BridgeConfig.hudScale,Math.min((screen.m_39119333()-8.0)/Math.max(1,width),(screen.m_16103615()-8.0)/Math.max(1,height)));
  int x=OverlayPlacement.clamp(BridgeConfig.hudX,(int)Math.ceil(width*scale),screen.m_39119333()),y=OverlayPlacement.clamp(BridgeConfig.hudY,(int)Math.ceil(height*scale),screen.m_16103615());OneClientIntegration.recordSize(0,width,height);
  if(BridgeConfig.showReplayInputs){int ih=ReplayInputOverlay.height(ReplaySession.recordedInputs());float is=(float)Math.min(BridgeConfig.inputHudScale,Math.min((screen.m_39119333()-8f)/76,(screen.m_16103615()-8f)/ih));int iw=(int)Math.ceil(76*is),iph=(int)Math.ceil(ih*is),ix=OverlayPlacement.clamp(BridgeConfig.inputHudX,iw,screen.m_39119333()),iy=OverlayPlacement.clamp(BridgeConfig.inputHudY,iph,screen.m_16103615()),cw=(int)Math.ceil(width*scale),ch=(int)Math.ceil(height*scale);if(x<ix+iw&&x+cw>ix&&y<iy+iph&&y+ch>iy){if(iy+iph+8+ch<=screen.m_16103615())y=iy+iph+8;else if(ix+iw+8+cw<=screen.m_39119333())x=ix+iw+8;}}
  draw(font,left,x,y,scale);if(right!=null)draw(font,right,x+(int)Math.ceil((left.width+8)*scale),y,scale);
 }
}
