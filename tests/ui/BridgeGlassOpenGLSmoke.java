package com.bridger.momentum;
import java.nio.*;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

/** Offscreen pixel tests for actual shaders and blur, not mocked draw commands. */
public final class BridgeGlassOpenGLSmoke {
 private static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
 private static void setup(int w,int h){GL11.glViewport(0,0,w,h);GL11.glMatrixMode(GL11.GL_PROJECTION);GL11.glLoadIdentity();GL11.glOrtho(0,w,h,0,-1,1);GL11.glMatrixMode(GL11.GL_MODELVIEW);GL11.glLoadIdentity();GL11.glDisable(GL11.GL_SCISSOR_TEST);GL11.glClearColor(0,0,0,1);GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);}
 private static ByteBuffer pixels(int w,int h){ByteBuffer b=BufferUtils.createByteBuffer(w*h*4);GL11.glReadPixels(0,0,w,h,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,b);return b;}
 private static int pixel(ByteBuffer b,int w,int x,int y){return b.get((y*w+x)*4)&255;}
 private static double variation(ByteBuffer b,int w,int h){long total=0;for(int y=4;y<h-4;y++)for(int x=4;x<w-4;x++)total+=Math.abs(pixel(b,w,x,y)-pixel(b,w,x-1,y));return total;}
 public static void main(String[] args)throws Exception{
  Pbuffer buffer=new Pbuffer(320,192,new PixelFormat(),null,null);
  try{
   buffer.makeCurrent();setup(320,192);check(GlassRenderer.rounded(16,16,100,70,16,0xFFFFFFFF,0,0),"SDF shader unavailable");ByteBuffer rounded=pixels(320,192);check(pixel(rounded,320,16,192-17)==0,"Rounded corner is square");check(pixel(rounded,320,60,192-45)>245,"SDF interior is missing");int partial=0;for(int y=16;y<86;y++)for(int x=16;x<116;x++){int c=pixel(rounded,320,x,192-y-1);if(c>0&&c<255)partial++;}check(partial>10,"SDF corners are not antialiased");
   for(int density=1;density<=4;density++){setup(320,192);MenuFontRenderer.draw("A gjpq / BridgeTap",12,20,0xFFFFFFFF,density);ByteBuffer text=pixels(320,192);int lit=0,below=0;for(int y=0;y<192;y++)for(int x=0;x<320;x++){int c=pixel(text,320,x,y);if(c>5)lit++;if(y<192-42&&c>5)below++;}check(lit>100&&below==0,"Font bleed/row artifacts at density "+density);}
   int foreignTexture=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,foreignTexture);GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA8,320,192,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,(ByteBuffer)null);int foreignFbo=GL30.glGenFramebuffers();GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,foreignFbo);GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,foreignTexture,0);GL11.glDrawBuffer(GL30.GL_COLOR_ATTACHMENT0);GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);check(GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER)==GL30.GL_FRAMEBUFFER_COMPLETE,"Foreign FBO fixture failed");
   setup(320,192);GL11.glEnable(GL11.GL_SCISSOR_TEST);for(int x=0;x<320;x+=8){GL11.glScissor(x,0,8,192);GL11.glClearColor((x/8)%2,0,0,1);GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);}GL11.glDisable(GL11.GL_SCISSOR_TEST);ByteBuffer sharp=pixels(320,192);
   GlPrograms.Program foreign=GlPrograms.get("solid",false);GL20.glUseProgram(foreign.id);foreign.color("color",0xFF123456);GL13.glActiveTexture(GL13.GL_TEXTURE1);GL11.glEnable(GL11.GL_SCISSOR_TEST);GL11.glScissor(7,9,113,97);GL11.glEnable(GL11.GL_DEPTH_TEST);GL11.glDepthMask(true);
   int unitOne=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,unitOne);GL11.glEnable(GL11.GL_ALPHA_TEST);GL11.glAlphaFunc(GL11.GL_GREATER,.37f);GL11.glColorMask(true,false,true,false);
   int fbo=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING),oldProgram=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);ThemeManager.Settings settings=ThemeManager.Settings.defaults().appearance(ThemeManager.Appearance.FROST).blur(24);
   check(BackdropBlur.render(settings,1),"Actual blur failed: "+BackdropBlur.status());check(GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM)==oldProgram,"Blur replaced foreign shader");check(GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING)==fbo,"Blur replaced game framebuffer");check(GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE)==GL13.GL_TEXTURE1,"Blur leaked active texture unit");check(GL11.glIsEnabled(GL11.GL_SCISSOR_TEST)&&GL11.glIsEnabled(GL11.GL_DEPTH_TEST)&&GL11.glIsEnabled(GL11.GL_ALPHA_TEST),"Blur leaked enable state");check(GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK),"Depth write mask leaked");check(GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D)==unitOne,"Texture binding leaked into texture unit 1");ByteBuffer mask=BufferUtils.createByteBuffer(16);GL11.glGetBoolean(GL11.GL_COLOR_WRITEMASK,mask);check(mask.get(0)!=0&&mask.get(1)==0&&mask.get(2)!=0&&mask.get(3)==0,"Color write mask leaked");GL11.glColorMask(true,true,true,true);GL11.glDisable(GL11.GL_ALPHA_TEST);IntBuffer scissor=BufferUtils.createIntBuffer(16);GL11.glGetInteger(GL11.GL_SCISSOR_BOX,scissor);check(scissor.get(0)==7&&scissor.get(1)==9&&scissor.get(2)==113,"Blur changed scissor bounds");
   GL11.glDisable(GL11.GL_SCISSOR_TEST);GL20.glUseProgram(0);GL13.glActiveTexture(GL13.GL_TEXTURE0);ByteBuffer blurred=pixels(320,192);check(variation(blurred,320,192)<variation(sharp,320,192)*.65,"Framebuffer was not genuinely blurred");int allocated=BackdropBlur.allocations();check(BackdropBlur.render(settings,1)&&BackdropBlur.allocations()==allocated,"Blur reallocates targets each frame");
   for(ThemeManager.Appearance style:ThemeManager.Appearance.values())check(style.blurred()||!BackdropBlur.render(settings.appearance(style),1),"Blur ran in "+style);check(!BackdropBlur.render(settings.blur(0),1),"Blur 0 ran blur");
   setup(320,192);GL20.glUseProgram(0);GL11.glEnable(GL11.GL_SCISSOR_TEST);GL11.glScissor(159,95,2,2);GL11.glClearColor(1,1,1,1);GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);GL11.glDisable(GL11.GL_SCISSOR_TEST);
   check(BackdropBlur.render(settings.blur(30),1),"Point-light Gaussian failed");ByteBuffer highlight=pixels(320,192);
   for(int direction=0;direction<2;direction++){int previous=255;for(int d=0;d<42;d++){int level=pixel(highlight,320,160+d,96+(direction==0?0:d));check(level<=previous+1,"Separated star-shaped blur lobe at "+d);previous=level;}}
   setup(320,192);GL11.glEnable(GL11.GL_SCISSOR_TEST);for(int x=0;x<320;x+=8){GL11.glScissor(x,0,8,192);GL11.glClearColor((x/8)%2,0,0,1);GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);}GL11.glDisable(GL11.GL_SCISSOR_TEST);
   ByteBuffer beforeMask=pixels(320,192);check(BackdropBlur.render(settings,1,80,40,160,112,16),"Window blur failed");ByteBuffer afterMask=pixels(320,192);
   for(int y=0;y<192;y++)for(int x=0;x<320;x++)if(x<79||x>241||y<39||y>153)check(pixel(beforeMask,320,x,y)==pixel(afterMask,320,x,y),"Blur escaped the floating window");
   check(pixel(beforeMask,320,80,40)==pixel(afterMask,320,80,40),"Window blur has square corners");
   check(Math.abs(pixel(beforeMask,320,160,96)-pixel(afterMask,320,160,96))>20,"Window interior stayed sharp");
   setup(160,96);check(BackdropBlur.render(settings,1),"Resize broke blur");check(BackdropBlur.allocations()==allocated+3,"Resize did not replace all private targets");
   check(GL11.glGetError()==GL11.GL_NO_ERROR,"OpenGL error after menu pipeline");BackdropBlur.release();GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,0);GL30.glDeleteFramebuffers(foreignFbo);GL11.glDeleteTextures(foreignTexture);GL11.glDeleteTextures(unitOne);System.out.println("PASS: real Gaussian pixels, no separated star lobes, SDF antialiasing, padded Inter 1x-4x, foreign shader/FBO/texture/scissor/depth restoration, target reuse, resize and bypass in solid styles");
  }finally{buffer.destroy();}
 }
}
