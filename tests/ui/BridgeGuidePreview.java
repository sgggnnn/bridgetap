import com.bridger.momentum.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

public final class BridgeGuidePreview {
 private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args)throws Exception{
  UiPreview.textureArchive=args[0];BufferedImage font;try(ZipFile z=new ZipFile(args[0])){font=ImageIO.read(z.getInputStream(z.getEntry("assets/minecraft/textures/font/ascii.png")));}
  java.lang.reflect.Method save=UiPreview.class.getDeclaredMethod("save",String.class);save.setAccessible(true);
  BridgeTutorialScreen guide=new BridgeTutorialScreen(null);
  UiPreview canvas=new UiPreview(font,true,860,620);guide.drawPreview(canvas,-1,-1);save.invoke(canvas,"guide-gallery");
  java.lang.reflect.Method select=BridgeTutorialScreen.class.getDeclaredMethod("select",int.class);select.setAccessible(true);
  java.lang.reflect.Field clock=BridgeTutorialScreen.class.getDeclaredField("playback");clock.setAccessible(true);
  java.lang.reflect.Field field=BridgeTutorialScreen.class.getDeclaredField("lesson");field.setAccessible(true);
  for(int i=0;i<23;i++){
   select.invoke(guide,i);TutorialPlayback timeline=(TutorialPlayback)clock.get(guide);timeline.toggle();
   for(int step=0;step<4;step++){timeline.seek(step*6+3);UiPreview ui=new UiPreview(font,true,860,620);guide.drawPreview(ui,-1,-1);check(field.getInt(guide)==i,"Wrong lesson");check(timeline.step()==step,"Wrong step");if(i==0||i==7||i==13||i==9)save.invoke(ui,"guide-scene-"+i+"-step-"+step);}
   guide.clickPreview(280,506,0);check(timeline.playing(),"Pause/play did not toggle");
  }
  BridgeSettingsScreen settings=new BridgeSettingsScreen();canvas=new UiPreview(font,true,1120,640);settings.drawPreview(canvas,-1,-1);save.invoke(canvas,"modern-settings-hud");UiPreview.Labels.click(settings,font,"Replays");canvas=new UiPreview(font,true,1120,640);settings.drawPreview(canvas,-1,-1);save.invoke(canvas,"modern-settings-visuals");
  System.out.println("PASS: 23 illustrated lessons / 92 steps, playback controls and modern settings");
 }
}
