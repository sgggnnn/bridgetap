package com.bridger.momentum;
/** Square menu surfaces, preserving content and hit boxes. */
final class VanillaUiCanvas implements UiCanvas {
 private final UiCanvas parent;
 VanillaUiCanvas(UiCanvas parent){this.parent=parent;}
 public float pixelDensity(){return parent.pixelDensity();}
 public int width(String value){return parent.width(value);}
 public void rect(int x,int y,int w,int h,int color){parent.rect(x,y,w,h,color);}
 public void text(String value,int x,int y,int color){parent.text(value,x,y,color);}
 public void strongText(String value,int x,int y,int color,float scale){parent.strongText(value,x,y,color,scale);}
 public void textScaled(String value,int x,int y,int color,float scale){parent.textScaled(value,x,y,color,scale);}
 public void roundedRect(double x,double y,double w,double h,double r,int color){parent.rect((int)x,(int)y,(int)w,(int)h,color);}
 public void glassRect(double x,double y,double w,double h,double r,int fill,int border,float reflection){
  int left=(int)x,top=(int)y,width=(int)w,height=(int)h;parent.rect(left,top,width,height,fill);
  if((border>>>24)!=0){parent.rect(left,top,width,1,border);parent.rect(left,top+height-1,width,1,border);parent.rect(left,top,1,height,border);parent.rect(left+width-1,top,1,height,border);}
 }
 public void polygon(double[] x,double[] y,int color){parent.polygon(x,y,color);}
 public void pixelImage(java.awt.image.BufferedImage image,double x,double y,double w,double h,int tint){parent.pixelImage(image,x,y,w,h,tint);}
 public void image(java.awt.image.BufferedImage image,double x,double y,double w,double h,int tint){parent.image(image,x,y,w,h,tint);}
 public void texturedPolygon(double[] x,double[] y,String texture,int tint){parent.texturedPolygon(x,y,texture,tint);}
}
