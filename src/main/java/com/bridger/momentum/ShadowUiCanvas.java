package com.bridger.momentum;

/** Writes every text with the shadow of Minecraft's own menus. */
final class ShadowUiCanvas implements UiCanvas {
    private final UiCanvas parent;
    ShadowUiCanvas(UiCanvas parent){this.parent=parent;}
    UiCanvas parent(){return parent;}
    private static int dark(int color){return (color&0xFF000000)|((color&0xFCFCFC)>>2);}
    private static String plain(String value){return HudText.unformatted(value);}
    /** Bold is kept, because it changes the width of every letter. */
    private static String shadow(String value){return value.startsWith("\u00a7l")?"\u00a7l"+plain(value):plain(value);}
    public float pixelDensity(){return parent.pixelDensity();}
    public int width(String value){return parent.width(value);}
    public void text(String value,int x,int y,int color){parent.text(shadow(value),x+1,y+1,dark(color));parent.text(value,x,y,color);}
    public void textScaled(String value,int x,int y,int color,float scale){int step=Math.max(1,Math.round(scale));parent.textScaled(shadow(value),x+step,y+step,dark(color),scale);parent.textScaled(value,x,y,color,scale);}
    public void strongText(String value,int x,int y,int color,float scale){int step=Math.max(1,Math.round(scale));parent.strongText(shadow(value),x+step,y+step,dark(color),scale);parent.strongText(value,x,y,color,scale);}
    public void rect(int x,int y,int w,int h,int color){parent.rect(x,y,w,h,color);}
    public void roundedRect(double x,double y,double w,double h,double r,int color){parent.roundedRect(x,y,w,h,r,color);}
    public void glassRect(double x,double y,double w,double h,double r,int fill,int border,float reflection){parent.glassRect(x,y,w,h,r,fill,border,reflection);}
    public void polygon(double[] x,double[] y,int color){parent.polygon(x,y,color);}
    public void texturedPolygon(double[] x,double[] y,String texture,int tint){parent.texturedPolygon(x,y,texture,tint);}
    public void sprite(String texture,double u0,double v0,double u1,double v1,double x,double y,double w,double h,int tint){parent.sprite(texture,u0,v0,u1,v1,x,y,w,h,tint);}
    public void pixelImage(java.awt.image.BufferedImage image,double x,double y,double w,double h,int tint){parent.pixelImage(image,x,y,w,h,tint);}
    public void image(java.awt.image.BufferedImage image,double x,double y,double w,double h,int tint){parent.image(image,x,y,w,h,tint);}
}
