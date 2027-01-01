package com.bridger.momentum;

import net.minecraft.unmapped.C_23014920;
import org.lwjgl.opengl.GL11;

/** Menu shapes with the player's Minecraft font at its natural size. */
final class PixelUiCanvas implements UiCanvas {
    private final MinecraftUiCanvas shapes;private final C_23014920 font;private final float density;
    PixelUiCanvas(C_23014920 font,float density){this.font=font;this.density=density;shapes=new MinecraftUiCanvas(font,true,density);}
    public float pixelDensity(){return density;}
    public void rect(int x,int y,int width,int height,int color){shapes.rect(x,y,width,height,color);}
    public void polygon(double[] x,double[] y,int color){shapes.polygon(x,y,color);}
    public void roundedRect(double x,double y,double width,double height,double radius,int color){shapes.roundedRect(x,y,width,height,radius,color);}
    public void glassRect(double x,double y,double width,double height,double radius,int fill,int border,float reflection){shapes.glassRect(x,y,width,height,radius,fill,border,reflection);}
    public void texturedPolygon(double[] x,double[] y,String texture,int tint){shapes.texturedPolygon(x,y,texture,tint);}
    public void sprite(String texture,double u0,double v0,double u1,double v1,double x,double y,double w,double h,int tint){shapes.sprite(texture,u0,v0,u1,v1,x,y,w,h,tint);}
    public void pixelImage(java.awt.image.BufferedImage image,double x,double y,double width,double height,int tint){shapes.pixelImage(image,x,y,width,height,tint);}
    public void image(java.awt.image.BufferedImage image,double x,double y,double width,double height,int tint){shapes.image(image,x,y,width,height,tint);}
    public int width(String value){return HudText.width(font,value);}
    public void text(String value,int x,int y,int color){
        // Menus turn alpha testing off; without it Minecraft glyphs would get solid backgrounds.
        GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT);
        try{GL11.glEnable(GL11.GL_ALPHA_TEST);GL11.glAlphaFunc(GL11.GL_GREATER,.1f);GlUiState.blend();HudText.draw(font,value,x,y,color,false);}finally{GL11.glPopAttrib();}
    }
    public void textScaled(String value,int x,int y,int color,float scale){GL11.glPushMatrix();try{GL11.glTranslatef(x,y,0);GL11.glScalef(scale,scale,1);text(value,0,0,color);}finally{GL11.glPopMatrix();}}
}
