package com.bridger.momentum;

import java.nio.*;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

/** GPU screenshots of the real screens over a textured test diorama, not a live session. */
public final class BridgeGlassVisualPreview {
 private static int w,h;private static final Map<String,Integer> textures=new HashMap<>();private static ZipFile minecraft;
 private static final class Canvas implements UiCanvas {
  private final MinecraftUiCanvas ui=new MinecraftUiCanvas(null,true,1);
  public void rect(int x,int y,int width,int height,int color){ui.rect(x,y,width,height,color);}public void polygon(double[] x,double[] y,int color){ui.polygon(x,y,color);}
  public void roundedRect(double x,double y,double width,double height,double radius,int color){ui.roundedRect(x,y,width,height,radius,color);}
  public void glassRect(double x,double y,double width,double height,double radius,int fill,int border,float reflection){ui.glassRect(x,y,width,height,radius,fill,border,reflection);}
  public int width(String s){return ui.width(s);}public void text(String s,int x,int y,int color){ui.text(s,x,y,color);}public void textScaled(String s,int x,int y,int color,float scale){ui.textScaled(s,x,y,color,scale);}
  public void strongText(String s,int x,int y,int color,float scale){ui.strongText(s,x,y,color,scale);}
  public void pixelImage(BufferedImage image,double x,double y,double w,double h,int tint){MenuImageRenderer.draw(image,x,y,w,h,tint,true);}
  public void image(BufferedImage image,double x,double y,double w,double h,int tint){MenuImageRenderer.draw(image,x,y,w,h,tint);}
  public void texturedPolygon(double[] x,double[] y,String texture,int tint){
   try{Integer id=textures.get(texture);if(id==null){ZipEntry entry=minecraft.getEntry("assets/"+texture.replace(':','/'));if(entry==null){polygon(x,y,tint);return;}BufferedImage image=ImageIO.read(minecraft.getInputStream(entry));ByteBuffer pixels=BufferUtils.createByteBuffer(image.getWidth()*image.getHeight()*4);for(int py=0;py<image.getHeight();py++)for(int px=0;px<image.getWidth();px++){int c=image.getRGB(px,py);pixels.put((byte)(c>>16)).put((byte)(c>>8)).put((byte)c).put((byte)(c>>>24));}pixels.flip();id=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,id);GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA8,image.getWidth(),image.getHeight(),0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);textures.put(texture,id);}
    int old=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);GlPrograms.Program shader=GlPrograms.get("image",false);GL20.glUseProgram(shader.id);shader.i("image",0);shader.color("color",tint);GL11.glBindTexture(GL11.GL_TEXTURE_2D,id);GlUiState.blend();GL11.glBegin(GL11.GL_QUADS);for(int i=0;i<4;i++){GL11.glTexCoord2f(i==1||i==2?1:0,i>=2?1:0);GL11.glVertex2d(x[i],y[i]);}GL11.glEnd();GL20.glUseProgram(old);
   }catch(Exception invalid){throw new RuntimeException(invalid);}
  }
 }
 private static void setup(int width,int height){w=width;h=height;GL11.glViewport(0,0,w,h);GL11.glMatrixMode(GL11.GL_PROJECTION);GL11.glLoadIdentity();GL11.glOrtho(0,w,h,0,-1,1);GL11.glMatrixMode(GL11.GL_MODELVIEW);GL11.glLoadIdentity();GL11.glClearColor(.1f,.16f,.24f,1);GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);}
 private static void background(Canvas ui){for(int y=0;y<h;y+=4){int color=UiTheme.blend(0xFF3D7894,0xFF101C30,y/(double)h);ui.rect(0,y,w,4,color);}new TutorialScene().paint(ui,0,7,-.65,1,0,0,w,h);}
 private static void save(String name)throws Exception{ByteBuffer pixels=BufferUtils.createByteBuffer(w*h*4);GL11.glReadPixels(0,0,w,h,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);BufferedImage image=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);for(int y=0;y<h;y++)for(int x=0;x<w;x++){int i=((h-y-1)*w+x)*4;image.setRGB(x,y,0xFF000000|((pixels.get(i)&255)<<16)|((pixels.get(i+1)&255)<<8)|(pixels.get(i+2)&255));}ImageIO.write(image,"png",Paths.get(name+".png").toFile());}
 public static void main(String[] args)throws Exception{
  Pbuffer buffer=new Pbuffer(1120,720,new PixelFormat(),null,null);try{
   buffer.makeCurrent();minecraft=new ZipFile(args[0]);Canvas canvas=new Canvas();RunHistory history=BridgeTracker.history();if(ReplayFolders.local().autoServers())ReplayFolders.local().toggleAutoServers();String folder=ReplayFolders.local().create("mcplayhd.net"),practice=ReplayFolders.local().create("Practice sessions");
   ReplayData data=new ReplayData(Arrays.asList(new ReplayData.Frame(0,65,0),new ReplayData.Frame(1,65,0)),Collections.emptyList(),false);
   for(int i=0;i<18;i++){history.add(i%4==0?"FAILED":"SUCCESS",3.85+i*.05,7+i%3,i%2==0?"Z":"X",Collections.emptyList(),data,"mcplayhd.net");RunHistory.Run run=history.recent().get(0);run.observeMeasurement(new ServerMode.Measurement(true,i%3==0?51:i%3==1?28:83,0));for(int retry=0;;retry++)try{history.rename(run,i==17?"Evening practice / clean run":"Bridge practice "+(i+1));break;}catch(java.nio.file.AccessDeniedException busy){if(retry==5)throw busy;Thread.sleep(10L<<retry);}ReplayFolders.local().move(run.id,i%3==0?practice:folder);}
   history.saved();ReplayFolderScreen replays=new ReplayFolderScreen(new BridgeHistoryScreen(),null);
   for(ThemeManager.Appearance mode:ThemeManager.Appearance.values()){
    ThemeManager.Settings s=ThemeManager.Settings.defaults().appearance(mode).surface(mode==ThemeManager.Appearance.LIGHT_GLASS?ThemeManager.Surface.FROSTED:ThemeManager.Surface.SEE_THROUGH);ThemeManager.local().set(s);UiTheme.refresh();setup(1120,640);background(canvas);BackdropBlur.render(s,1);replays.drawPreview(canvas,-1,-1);save("replays-"+mode.name().toLowerCase(Locale.ROOT));
    setup(1120,640);background(canvas);BackdropBlur.render(s,1);new MenuThemeScreen(null).drawPreview(canvas,-1,-1);save("theme-"+mode.name().toLowerCase(Locale.ROOT));
   }
   ThemeManager.local().set(ThemeManager.Settings.defaults().surface(ThemeManager.Surface.FLAT));UiTheme.refresh();setup(1120,640);background(canvas);replays.drawPreview(canvas,-1,-1);save("replays-flat");
   ThemeManager.local().set(ThemeManager.Settings.defaults().surface(ThemeManager.Surface.FLAT));UiTheme.refresh();
   BridgeTutorialScreen guide=new BridgeTutorialScreen(null);java.lang.reflect.Method select=BridgeTutorialScreen.class.getDeclaredMethod("select",int.class);select.setAccessible(true);java.lang.reflect.Field clock=BridgeTutorialScreen.class.getDeclaredField("playback");clock.setAccessible(true);
   for(int lesson:new int[]{0,7,13}){select.invoke(guide,lesson);TutorialPlayback timeline=(TutorialPlayback)clock.get(guide);timeline.toggle();timeline.seek(9);setup(860,620);guide.drawPreview(canvas,-1,-1);save("guide-"+lesson);}
   ThemeManager.local().set(ThemeManager.Settings.defaults());UiTheme.refresh();
   setup(1120,640);background(canvas);BackdropBlur.render(ThemeManager.local().current(),1);new BridgeSettingsScreen().drawPreview(canvas,-1,-1);save("settings-switches");
   setup(1120,640);background(canvas);BackdropBlur.render(ThemeManager.local().current(),1);new BridgeReplayDetailsScreen(null,history.recent().get(0)).drawPreview(canvas,-1,-1);save("replay-details");
   setup(860,620);new ReplayBookmarksScreen(null,history.recent().get(0)).drawPreview(canvas,-1,-1);save("replay-timeline");
   setup(1120,640);background(canvas);BackdropBlur.render(ThemeManager.local().current(),1);new ReplayToolsScreen(replays,new BridgeHistoryScreen(),history.recent().get(0)).drawPreview(canvas,-1,-1);save("tools-categories");
   setup(860,720);new SkyOverlayScreen(null,true).drawPreview(canvas,-1,-1);save("sandstone-creator");
   Path pack=Paths.get("recolor-pack");Path assets=Files.createDirectories(pack.resolve("assets/minecraft/textures/blocks"));BufferedImage sandstone=ImageIO.read(minecraft.getInputStream(minecraft.getEntry("assets/minecraft/textures/blocks/sandstone_normal.png")));ImageIO.write(sandstone,"png",assets.resolve("sandstone_normal.png").toFile());
   SkyOverlayScreen creator=new SkyOverlayScreen(null,true);java.lang.reflect.Field indexing=SkyOverlayScreen.class.getDeclaredField("compatibleWork");indexing.setAccessible(true);indexing.set(creator,null);java.lang.reflect.Method pick=SkyOverlayScreen.class.getDeclaredMethod("selectPack",SkyOverlayCreator.PackEntry.class);pick.setAccessible(true);pick.invoke(creator,new SkyOverlayCreator.PackEntry("Sample sandstone",pack.toFile(),false));
   for(String field:new String[]{"recolorEnabled","recolorColor"}){java.lang.reflect.Field f=SkyOverlayScreen.class.getDeclaredField(field);f.setAccessible(true);if(field.equals("recolorColor"))f.setInt(creator,0x22D3EE);else f.setBoolean(creator,true);}
   Thread.sleep(150);setup(860,720);creator.drawPreview(canvas,-1,-1);java.lang.reflect.Field work=SkyOverlayScreen.class.getDeclaredField("previewWork");work.setAccessible(true);java.util.concurrent.CompletableFuture<?> pending=(java.util.concurrent.CompletableFuture<?>)work.get(creator);if(pending==null)throw new AssertionError("Preview was not scheduled");pending.get(10,java.util.concurrent.TimeUnit.SECONDS);setup(860,720);creator.drawPreview(canvas,-1,-1);save("sandstone-recolor-preview");
   OverlayRecolor.Preview selectionSource=OverlayRecolor.preview(pack.toFile(),true,true,0,OverlayRecolor.Settings.original());OverlaySelectionScreen selectionScreen=new OverlaySelectionScreen(creator,selectionSource,0x8B5CF6,null,mask->{});setup(1120,640);selectionScreen.drawPreview(canvas,-1,-1);selectionScreen.clickPreview(800,285,0);selectionScreen.drawPreview(canvas,-1,-1);selectionScreen.clickPreview(220,230,0);selectionScreen.dragPreview(470,440);selectionScreen.releasePreview();setup(1120,640);selectionScreen.drawPreview(canvas,-1,-1);save("selective-recolor");
   if(GL11.glGetError()!=GL11.GL_NO_ERROR)throw new AssertionError("GPU screenshot GL error");System.out.println("PASS: native GPU replay/theme screenshots in Dark Glass, Light Glass, OLED and Flat");
  }finally{if(minecraft!=null)minecraft.close();buffer.destroy();}
 }
}
