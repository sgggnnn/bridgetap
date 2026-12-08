package com.bridger.momentum;

/** Classic Minecraft menu textures and rectangular bevelled controls. */
public final class VanillaMenu {
 private VanillaMenu(){}
 public static void background(UiCanvas ui,int width,int height){
  ui.rect(0,0,width,height,0xFF202020);
  for(int y=0;y<height;y+=32)for(int x=0;x<width;x+=32){int right=Math.min(width,x+32),bottom=Math.min(height,y+32);ui.texturedPolygon(new double[]{x,right,right,x},new double[]{y,y,bottom,bottom},"minecraft:textures/gui/options_background.png",0xFF404040);}
  ui.rect(0,0,width,1,0xFF000000);ui.rect(0,height-1,width,1,0xFF000000);
 }
 public static void button(UiCanvas ui,int x,int y,int w,int h,boolean enabled,boolean hover){
  ui.rect(x,y,w,h,0xFF000000);ui.rect(x+1,y+1,w-2,h-2,!enabled?0xFF303030:hover?0xFF7E88BF:0xFF707070);
  ui.rect(x+1,y+1,w-2,1,!enabled?0xFF505050:hover?0xFFC6CBFF:0xFFAAAAAA);ui.rect(x+1,y+1,1,h-2,!enabled?0xFF505050:hover?0xFFC6CBFF:0xFFAAAAAA);
  ui.rect(x+1,y+h-2,w-2,1,0xFF383838);ui.rect(x+w-2,y+1,1,h-2,0xFF383838);
 }
}
