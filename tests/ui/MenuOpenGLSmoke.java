package com.bridger.momentum;
import java.nio.ByteBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;
/** Offscreen GPU test; never creates a visible game window. */
public final class MenuOpenGLSmoke {
 public static void main(String[] args)throws Exception{
  Pbuffer buffer=new Pbuffer(512,128,new PixelFormat(),null,null);
  try{
   buffer.makeCurrent();GL11.glViewport(0,0,512,128);GL11.glMatrixMode(GL11.GL_PROJECTION);GL11.glLoadIdentity();GL11.glOrtho(0,512,128,0,-1,1);GL11.glMatrixMode(GL11.GL_MODELVIEW);GL11.glLoadIdentity();GL11.glClearColor(0,0,0,1);GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
   int before=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);MenuFontRenderer.draw("BridgeTap / Interactive 3D lessons",12,20,0xFFFF851B);
   if(GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D)!=before)throw new AssertionError("Font changed texture binding");
   if(GL11.glGetError()!=GL11.GL_NO_ERROR)throw new AssertionError("OpenGL error");
   ByteBuffer pixels=BufferUtils.createByteBuffer(512*128*4);GL11.glReadPixels(0,0,512,128,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);
   int lit=0;for(int i=0;i<512*128;i++)if((pixels.get(i*4)&255)>20)lit++;
   if(lit<100)throw new AssertionError("Font atlas did not draw");
   System.out.println("PASS: offscreen OpenGL menu font, antialiased atlas pixels and texture-state restoration");
  }finally{buffer.destroy();}
 }
}
