package com.bridger.momentum;

/** Draws every text at a smaller size, for dense views in the styles written with Inter. */
final class CompactTextCanvas implements UiCanvas {
    private final UiCanvas parent;private final float size;private final int rise;
    /** Rise moves the text up, for layouts measured with the 8 unit line of raw Minecraft letters. */
    CompactTextCanvas(UiCanvas parent,float size,int rise){this.parent=parent;this.size=size;this.rise=rise;}
    private int line(int y){return y-rise;}
    public float pixelDensity(){return parent.pixelDensity();}
    public int width(String value){return (int)Math.ceil(parent.width(value)*size);}
    public void text(String value,int x,int y,int color){parent.textScaled(value,x,line(y),color,size);}
    public void textScaled(String value,int x,int y,int color,float scale){parent.textScaled(value,x,line(y),color,size*scale);}
    public void strongText(String value,int x,int y,int color,float scale){parent.strongText(value,x,line(y),color,size*scale);}
    public void rect(int x,int y,int w,int h,int color){parent.rect(x,y,w,h,color);}
    public void roundedRect(double x,double y,double w,double h,double r,int color){parent.roundedRect(x,y,w,h,r,color);}
    public void glassRect(double x,double y,double w,double h,double r,int fill,int border,float reflection){parent.glassRect(x,y,w,h,r,fill,border,reflection);}
    public void polygon(double[] x,double[] y,int color){parent.polygon(x,y,color);}
    public void sprite(String texture,double u0,double v0,double u1,double v1,double x,double y,double w,double h,int tint){parent.sprite(texture,u0,v0,u1,v1,x,y,w,h,tint);}
    public void texturedPolygon(double[] x,double[] y,String texture,int tint){parent.texturedPolygon(x,y,texture,tint);}
    public void pixelImage(java.awt.image.BufferedImage image,double x,double y,double w,double h,int tint){parent.pixelImage(image,x,y,w,h,tint);}
    public void image(java.awt.image.BufferedImage image,double x,double y,double w,double h,int tint){parent.image(image,x,y,w,h,tint);}
}
