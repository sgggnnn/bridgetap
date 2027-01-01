package com.bridger.momentum;

/** Menu shapes on whole screen pixels. Minecraft text is drawn at a whole pixel size; Inter keeps its exact size. */
final class ExplorerUiCanvas implements UiCanvas {
    private final UiCanvas parent;private final float density;private final int offsetX,offsetY;private final boolean whole,inter=!UiTheme.pixel();
    /** Turn whole font pixels off where the text must keep its exact HUD size. */
    ExplorerUiCanvas(UiCanvas parent,int offsetX,int offsetY,boolean whole){this.whole=whole;this.parent=parent;this.offsetX=offsetX;this.offsetY=offsetY;density=Math.max(.1f,parent.pixelDensity());}
    /** Size of one font pixel, rounded to screen pixels unless that would make the text too small. */
    static float textScale(float density,float wanted){float exact=density*wanted,whole=Math.max(1,Math.round(exact))/exact;return wanted*(whole<.85f?1:whole);}
    private float size(float wanted){return whole&&!inter?textScale(density,wanted):wanted;}
    private double snap(double value,int offset){return Math.round((value+offset)*density)/(double)density-offset;}
    private void fill(double x,double y,double w,double h,int color){
        if(w<=0||h<=0||(color>>>24)==0)return;
        if(density==Math.round(density)&&x==(int)x&&y==(int)y&&w==(int)w&&h==(int)h){parent.rect((int)x,(int)y,(int)w,(int)h,color);return;}
        double left=snap(x,offsetX),top=snap(y,offsetY),thin=Math.max(1,Math.round(Math.min(w,h)*density))/(double)density;
        double right=w<=2?left+Math.max(1,Math.round(w*density))/(double)density:snap(x+w,offsetX),bottom=h<=2?top+Math.max(1,Math.round(h*density))/(double)density:snap(y+h,offsetY);
        if(right<=left)right=left+thin;if(bottom<=top)bottom=top+thin;
        parent.polygon(new double[]{left,right,right,left},new double[]{top,top,bottom,bottom},color);
    }
    public float pixelDensity(){return density;}
    public int width(String value){return (int)Math.ceil(parent.width(value)*size(1));}
    /** Width of a text drawn with textScaled at this scale. */
    float width(String value,float scale){return parent.width(value)*size(scale);}
    public void rect(int x,int y,int w,int h,int color){fill(x,y,w,h,color);}
    public void text(String value,int x,int y,int color){textScaled(value,x,y,color,1);}
    public void strongText(String value,int x,int y,int color,float scale){if(inter)parent.strongText(value,x,y-Math.round(1.3f*scale),color,scale);else textScaled(UiTheme.explorer()?value:"\u00a7l"+value,x,y,color,scale);}
    /** Callers place a 12 unit line box; Minecraft capitals are 7 font pixels high. */
    public void textScaled(String value,int x,int y,int color,float scale){
        // Inter sits a little low in the same line.
        if(inter){parent.textScaled(value,x,y-Math.round(1.3f*scale),color,scale);return;}float size=size(scale);parent.textScaled(value,x,y+Math.max(0,Math.round((12*scale-7*size)/2-1)),color,size);}
    public void roundedRect(double x,double y,double w,double h,double r,int color){
        if(r<=0||UiTheme.radius()==0){fill(x,y,w,h,color);return;}double left=snap(x,offsetX),top=snap(y,offsetY);parent.roundedRect(left,top,snap(x+w,offsetX)-left,snap(y+h,offsetY)-top,r,color);
    }
    public void glassRect(double x,double y,double w,double h,double r,int fill,int border,float reflection){
        if(r>0&&UiTheme.radius()>0){double left=snap(x,offsetX),top=snap(y,offsetY);parent.glassRect(left,top,snap(x+w,offsetX)-left,snap(y+h,offsetY)-top,r,fill,border,reflection);return;}
        fill(x,y,w,h,fill);if((border>>>24)==0||w<2||h<2)return;
        fill(x,y,w,1,border);fill(x,y+h-1,w,1,border);fill(x,y+1,1,h-2,border);fill(x+w-1,y+1,1,h-2,border);
    }
    public void polygon(double[] x,double[] y,int color){parent.polygon(x,y,color);}
    public void pixelImage(java.awt.image.BufferedImage image,double x,double y,double w,double h,int tint){parent.pixelImage(image,x,y,w,h,tint);}
    public void image(java.awt.image.BufferedImage image,double x,double y,double w,double h,int tint){parent.image(image,x,y,w,h,tint);}
    public void sprite(String texture,double u0,double v0,double u1,double v1,double x,double y,double w,double h,int tint){parent.sprite(texture,u0,v0,u1,v1,x,y,w,h,tint);}
    public void texturedPolygon(double[] x,double[] y,String texture,int tint){parent.texturedPolygon(x,y,texture,tint);}
}
