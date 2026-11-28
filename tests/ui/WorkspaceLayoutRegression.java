import com.bridger.momentum.*;import java.util.*;
/** Verify identical window geometry and no controls/status overlap across workspace pages. */
public final class WorkspaceLayoutRegression {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static class Canvas implements UiCanvas {
  int shells,fill;double radius;
  public void rect(int x,int y,int w,int h,int c){}
  public void text(String s,int x,int y,int c){}
  public int width(String s){return s.length()*6;}
  public void textScaled(String s,int x,int y,int c,float scale){}
  public void roundedRect(double x,double y,double w,double h,double r,int c){}
  public void glassRect(double x,double y,double w,double h,double r,int c,int border,float reflection){
   if(w>500&&h>80){check(x==0&&y==0&&w==1120&&h==640,"Unexpected nested window or wrong shell bounds");shells++;fill=c;radius=r;}
  }
 }
 public static void main(String[] args)throws Exception{
  RunHistory history=BridgeTracker.history();List<String> samples=new ArrayList<>();for(int i=0;i<25;i++)samples.add("Tap #"+i+": 584 / 289");history.add("SUCCESS",3.85,9,"Z",samples,null,"mcplayhd.net");RunHistory.Run run=history.recent().get(0);
  ReplayFolderScreen replay=new ReplayFolderScreen(new BridgeHistoryScreen(),run);Canvas reference=new Canvas();replay.drawPreview(reference,-1,-1);
  for(BridgeGlassScreen screen:new BridgeGlassScreen[]{new BridgeSettingsScreen(),new ReplayToolsScreen(replay,new BridgeHistoryScreen(),run),new BridgeReplayDetailsScreen(replay,run),new MenuThemeScreen(replay)}){
   int categories=screen instanceof BridgeSettingsScreen?5:screen instanceof ReplayToolsScreen?4:1;
   for(int i=0;i<categories;i++){
    if(categories>1){java.lang.reflect.Field category=screen.getClass().getDeclaredField("category");category.setAccessible(true);category.setInt(screen,i);}
    Canvas canvas=new Canvas();screen.drawPreview(canvas,-1,-1);check(canvas.shells==1&&canvas.radius==reference.radius&&canvas.fill==reference.fill,"Workspace shell differs from Replays: "+screen.getClass());
    java.lang.reflect.Field actions=BridgeScreen.class.getDeclaredField("actions");actions.setAccessible(true);
    for(Object action:(List<?>)actions.get(screen)){Class<?> c=action.getClass();java.lang.reflect.Field fy=c.getDeclaredField("y"),fh=c.getDeclaredField("h");fy.setAccessible(true);fh.setAccessible(true);check(fy.getInt(action)+fh.getInt(action)<=618,"Control overlaps status bar: "+screen.getClass());}
   }
  }
  BridgeReplayDetailsScreen details=new BridgeReplayDetailsScreen(replay,run);details.drawPreview(new Canvas(),-1,-1);details.clickPreview(180,564,0);java.lang.reflect.Field offset=details.getClass().getDeclaredField("offset");offset.setAccessible(true);check(offset.getInt(details)==10,"Next button not accessible");details.drawPreview(new Canvas(),-1,-1);details.clickPreview(70,564,0);check(offset.getInt(details)==0,"Previous button not accessible");
  System.out.println("PASS: identical replay glass/window geometry, all Settings/Tools categories, no footer overlap, detail navigation");
 }
}
