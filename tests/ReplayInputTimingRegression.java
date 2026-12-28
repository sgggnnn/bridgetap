import com.bridger.momentum.*;
import java.util.*;
public class ReplayInputTimingRegression {
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 static ReplayData.Frame frame(int held,int press,int release){return new ReplayData.Frame(0,64,0).withStats(new ReplayData.TickStats(held,press,release,0,press==256?1:0,0,0,0,0,0,0,0));}
 static boolean space(ReplayTimeline t,double tick){
  t.seek(tick);
  ReplayData.TickStats keys=t.inputs();
  return keys!=null&&((keys.held|keys.pressed)&16)!=0;
 }
 static void testTakeoff(){
  ReplayCaptureTimeline capture=new ReplayCaptureTimeline();
  capture.start(50);
  capture.boundary(50,frame(0,0,0));
  capture.endTick(50,frame(0,0,0));
  ReplayData.Frame airborne=new ReplayData.Frame(0,64.42,0);
  capture.endTick(51,airborne.withStats(frame(16,16,0).stats));
  capture.endTick(52,airborne.withStats(frame(16,0,0).stats));
  ReplayTimeline t=new ReplayTimeline(new ReplayData(capture.frames(),Collections.emptyList(),false));
  for(boolean pressOnly:new boolean[]{false,true}){
   BridgeConfig.replayJumpPressOnly=pressOnly;
   check(!space(t,.999)&&t.pose().y==64,"Space anticipated the takeoff tick");
   check(space(t,1.5)&&t.pose().y>64&&t.pose().y<64.42,"Space must light during the first upward movement");
   check(space(t,2)==!pressOnly,"Only normal mode shows Space on the next held tick");
  }
  BridgeConfig.replayJumpPressOnly=false;
 }
 static void testSpacePressOnly(){
  ReplayData inputs=new ReplayData(Arrays.asList(
    frame(16,0,0),frame(16,0,0),frame(0,0,16),
    frame(16,16,0),frame(17,256,0),frame(16,16,0),frame(16,0,0),frame(16,0,0),
    frame(0,0,16),frame(0,16,16),frame(16,16,0),frame(16,16,16),frame(16,0,0)),
    Collections.emptyList(),false);
  ReplayTimeline t=new ReplayTimeline(inputs);t.pause();
  check(!BridgeConfig.replayJumpPressOnly&&space(t,0)&&space(t,3),"Default should show held Space");
  BridgeConfig.replayJumpPressOnly=true;
  check(!space(t,0),"Replay started during a hold");
  check(!space(t,2.99)&&space(t,3)&&space(t,3.99),"Space must flash only on the recorded press tick");
  for(int i=4;i<=8;i++)check(!space(t,i),"Hold or key repeat produced a tap at "+i);
  check(space(t,9)&&space(t,10)&&space(t,11),"Missed quick tap or release and re-press");
  check(!space(t,12),"Hold leaked past the last press");
  check(space(t,3)&&!space(t,4),"Paused seek changed tap timing");
  check(t.inputs().held==1&&t.inputs().pressed==256&&t.inputs().rightClicks==1,"Other keys or clicks changed");
  check(inputs.frames.get(4).stats.held==17&&t.sample().stats.held==17,"Raw recording changed");
  ReplayTimeline first=new ReplayTimeline(new ReplayData(Arrays.asList(frame(16,16,0),frame(16,0,0)),Collections.emptyList(),false));
  check(space(first,0)&&!space(first,1),"Opening press lost or duplicated");
  BridgeConfig.save();BridgeConfig.replayJumpPressOnly=false;BridgeConfig.load();
  check(BridgeConfig.replayJumpPressOnly,"Space preference not saved");
  BridgeConfig.replayJumpPressOnly=false;BridgeConfig.save();
  check(space(t,4),"Normal holds not restored");
 }
 public static void main(String[] args){
  ReplayData.Block block=new ReplayData.Block(0,63,0,24,0,2,true);
  ReplayData data=new ReplayData(Arrays.asList(frame(0,0,0),frame(16|256,256,0),frame(0,0,16|256),frame(4,128,128)),Collections.singletonList(block),false);
  ReplayTimeline t=new ReplayTimeline(data);t.pause();
  check(t.inputs().held==0&&t.inputs().rightClicks==0,"Jump or mouse press appeared early");
  check(t.sample().stats.held==0&&t.pose().stats.held==0&&t.blocks().isEmpty(),"HUD moved source telemetry or placement");
  t.seek(.99);check(t.inputs().rightClicks==0,"Fractional playback advanced keys early");
  t.skip(1);check(t.inputs().held==(16|256)&&t.inputs().rightClicks==1,"Recorded press tick missed");
  check(t.sample().stats.rightClicks==1&&t.blocks().isEmpty(),"Raw click or placement moved");
  t.seek(2);check(t.inputs().held==0&&t.inputs().released==(16|256)&&t.blocks().size()==1,"Release or placement moved");
  t.skip(1);check(t.inputs().held==4&&t.inputs().pressed==128&&t.inputs().released==128,"Last quick click missing");
  t.skip(-1);check(t.inputs().pressed==0&&t.inputs().released==(16|256),"Step back leaked future click");
  t.seek(0);check(t.inputs().rightClicks==0,"Rewind timing changed");
  t.loopStart(0);t.loopEnd(2);t.playLoop();t.advance(.1);
  check(t.tick()==0&&t.inputs().rightClicks==0,"Loop timing changed");
  t.advance(.05);check(t.tick()==1&&t.inputs().rightClicks==1,"Playback missed the click after a loop");
  ReplayTimeline padded=new ReplayTimeline(data,Double.NaN,8);
  padded.seek(7);check(padded.inputs().held==4&&padded.inputs().pressed==0,"Repeated click past last frame");
  ReplayTimeline single=new ReplayTimeline(new ReplayData(Collections.singletonList(frame(0,256,256)),Collections.emptyList(),false));
  check(single.inputs().rightClicks==1,"Only frame lost its click");
  ReplayTimeline missing=new ReplayTimeline(new ReplayData(Collections.singletonList(new ReplayData.Frame(0,0,0)),Collections.emptyList(),false));
  check(missing.inputs()==null,"Invented missing key data");
  testTakeoff();
  testSpacePressOnly();
  System.out.println("PASS: replay keys on the recorded tick, Space presses only, quick clicks, releases, seeking, loops and original placement clock");
 }
}
