import com.bridger.momentum.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public final class TutorialRegression {
 private static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
 private static final class Canvas implements UiCanvas {
  long hash=17;int faces;
  public void rect(int x,int y,int w,int h,int color){hash=hash*31+x+y+w+h+color;}
  public void polygon(double[] x,double[] y,int color){faces++;hash=hash*31+color;for(int i=0;i<x.length;i++){check(Double.isFinite(x[i])&&Double.isFinite(y[i]),"Invalid projection");hash=hash*31+(long)(x[i]*100)+(long)(y[i]*100);}}
  public void text(String s,int x,int y,int c){}public void textScaled(String s,int x,int y,int c,float f){}public int width(String s){return s.length()*6;}
 }
 public static void main(String[] args)throws Exception{
  TutorialPlayback p=new TutorialPlayback();p.advance(.1);double t=p.time();p.toggle();p.advance(2);check(p.time()==t,"Paused timeline moved");p.seek(13);check(p.step()==2,"Seek wrong step");p.step(-1);check(p.time()==0,"Negative step");p.seek(24);p.toggle();check(p.playing()&&p.time()==0,"Replay did not restart");p.seek(Double.NaN);check(p.time()==0,"NaN seek");
  TutorialScene scene=new TutorialScene();for(int topic=0;topic<23;topic++)for(int step=0;step<4;step++){Canvas a=new Canvas(),b=new Canvas();scene.paint(a,topic,step*6+3,-.65,.9,0,0,596,214);scene.paint(b,topic,step*6+3,-.65,.9,0,0,596,214);check((TutorialScene.spatial(topic)?a.faces>0:a.faces==0)&&a.hash==b.hash,"Necessary 3D / diagram selection or determinism failed");Canvas rotated=new Canvas();scene.paint(rotated,topic,step*6+3,.5,.9,0,0,596,214);check(TutorialScene.spatial(topic)?rotated.hash!=a.hash:rotated.hash==a.hash,"Spatial camera / fixed 2D guide behavior");}
  check(MenuTypography.width("Hello")>0,"Font has no width");check(MenuTypography.width("Hello")==MenuTypography.width("\u00a76Hello"),"Format affected width");
  String config;try(InputStream in=TutorialRegression.class.getResourceAsStream("/bridgetap.mixins.json")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[1024];int n;while((n=in.read(b))!=-1)out.write(b,0,n);config=new String(out.toByteArray(),StandardCharsets.UTF_8);}
  check(!config.contains("ResourcePackRepositoryMixin")&&!config.contains("ResourcePackRepositoryEntryMixin"),"Native resource pack ordering still overridden");
  System.out.println("PASS: tutorial timeline, deterministic 3D scenes, camera, font metrics and native pack isolation");
 }
}
