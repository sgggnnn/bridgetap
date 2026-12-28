package com.bridger.momentum;
import java.util.*;

/** Pure playback state: seeking reconstructs the environment as well as the actor. */
public final class ReplayTimeline {
 private static final int JUMP=1<<4;
 private final ReplayData data;
 private final int endTick;
 private double tick,speed=1;
 private boolean playing=true;
 private int loopStart=-1,loopEnd=-1;private boolean looping;
 public ReplayTimeline(ReplayData data){this(data,Double.NaN);}
 public ReplayTimeline(ReplayData data,double recordedSeconds){this(data,recordedSeconds,0);}
 public ReplayTimeline(ReplayData data,double recordedSeconds,int minimumEndTick){
  this.data=data;
  int last=data.frames.size()-1;
  // Legacy recordings omitted the arrival sample: hold their final known pose
  // for that one tick, preserving the run's saved duration without inventing data.
  double expected=recordedSeconds*20;
  endTick=Math.max(Math.min(ReplayData.MAX_FRAMES,Math.max(0,minimumEndTick)),!data.truncated&&Double.isFinite(expected)&&Math.abs(expected-(last+1))<.0001?last+1:last);
 }
 public double tick(){return tick;}
 public double seconds(){return tick/20;}
 public int lastTick(){return endTick;}
 public double duration(){return endTick/20.0;}
 public boolean playing(){return playing;}
 public boolean finished(){return tick>=endTick;}
 public void pause(){playing=false;}
 public double speed(){return speed;}
 public void advance(double seconds){if(playing&&Double.isFinite(seconds)){
  double next=tick+Math.max(0,seconds)*20*speed;
  if(looping){if(next>=loopEnd)next=loopStart+(next-loopStart)%(loopEnd-loopStart);else if(next<loopStart)next=loopStart;}
  seek(next);if(finished()&&!looping)playing=false;
 }}
 public int loopStart(){return loopStart;}
 public int loopEnd(){return loopEnd;}
 public boolean looping(){return looping;}
 public void loopStart(int value){loopStart=Math.max(0,Math.min(endTick,value));if(loopEnd<=loopStart){loopEnd=-1;looping=false;}}
 public void loopEnd(int value){int end=Math.max(0,Math.min(endTick,value));if(loopStart<0||end<=loopStart)throw new IllegalArgumentException("Set A before B; choose an end tick after A.");loopEnd=end;}
 public void looping(boolean enabled){if(enabled&&(loopStart<0||loopEnd<=loopStart))throw new IllegalArgumentException("Set A and B before enabling the loop.");looping=enabled;}
 public void clearLoop(){loopStart=loopEnd=-1;looping=false;}
 public void playLoop(){looping(true);seek(loopStart);playing=true;}

 public void seek(double tick){this.tick=Math.max(0,Math.min(endTick,tick));}
 public void toggle(){if(!playing&&finished())seek(0);playing=!playing;}
 public void restart(){tick=0;playing=true;}
 public void cycleSpeed(){double[] speeds={.25,.5,1,2,4};for(int i=0;i<speeds.length;i++)if(speed==speeds[i]){speed=speeds[(i+1)%speeds.length];return;}}
 public int skip(int direction){int step=playing?20:1;seek((playing?tick:Math.floor(tick))+(direction<0?-step:step));return step;}
 public static int eventFrameTick(ReplayData data,int tick){return data.formatVersion<5&&data.placementTags?Math.max(0,tick-1):tick;}
 public static int eventTick(ReplayData data,ReplayData.Block block){return block.placed?eventFrameTick(data,block.tick):block.tick;}
 private ReplayData.TickStats stats(int i){
  int index=i+(data.formatVersion<5&&data.placementTags?1:0);
  int last=data.frames.size()-1;
  ReplayData.TickStats stats=data.frames.get(Math.min(index,last)).stats;
  // Hold the final key state without replaying the last press, release or click.
  return index>last&&stats!=null?stats.withoutEdges():stats;
 }
 /** Read the displayed tick. stats() already corrects the phase of older recordings. */
 public ReplayData.TickStats inputs(){
  int index=(int)tick;
  ReplayData.TickStats keys=stats(index);
  if(!BridgeConfig.replayJumpPressOnly||keys==null)return keys;

  // Suppress key repeats, but keep a release and new press within one tick.
  int pressed=keys.pressed;
  if(index>0&&(pressed&JUMP)!=0&&(keys.released&JUMP)==0){
   ReplayData.TickStats previous=stats(index-1);
   if(previous!=null&&(previous.held&JUMP)!=0)pressed&=~JUMP;
  }
  int held=keys.held&~JUMP;
  if(held==keys.held&&pressed==keys.pressed)return keys;
  return new ReplayData.TickStats(held,pressed,keys.released,keys.leftClicks,keys.rightClicks,keys.middleClicks,
      keys.leftCps,keys.rightCps,keys.middleCps,keys.vx,keys.vy,keys.vz);
 }
 public ReplayData.Frame sample(){int i=Math.min((int)tick,data.frames.size()-1);ReplayData.Frame frame=data.frames.get(i);return data.formatVersion<5&&data.placementTags?frame.withStats(stats(i)):frame;}
 public ReplayData.Frame pose(){
  return interpolate(data.frames,tick,stats(Math.min((int)tick,data.frames.size()-1)));
 }
 // The TAS editor also interpolates its own frame list with this method.
 static ReplayData.Frame interpolate(List<ReplayData.Frame> frames,double tick,ReplayData.TickStats stats){
  int i=Math.min((int)tick,frames.size()-1);ReplayData.Frame a=frames.get(i),b=frames.get(Math.min(i+1,frames.size()-1));double t=Math.min(1,tick-i);
  return new ReplayData.Frame(lerp(a.x,b.x,t),lerp(a.y,b.y,t),lerp(a.z,b.z,t),angle(a.yaw,b.yaw,t),(float)lerp(a.pitch,b.pitch,t),angle(a.headYaw,b.headYaw,t),angle(a.bodyYaw,b.bodyYaw,t),a.sneaking,a.onGround,(float)lerp(a.swing,b.swing< a.swing?b.swing+1:b.swing,t)%1,(float)lerp(a.walkSpeed,b.walkSpeed,t),(float)lerp(a.walkProgress,b.walkProgress,t),a.itemId,a.itemDamage,stats);
 }
 private static double lerp(double a,double b,double t){return a+(b-a)*t;}
 private static float angle(float a,float b,double t){double d=(b-a)%360;if(d>180)d-=360;if(d< -180)d+=360;return (float)(a+d*t);}
 public Map<Long,ReplayData.Block> blocks(){
  Map<Long,ReplayData.Block> result=new LinkedHashMap<>();
  for(ReplayData.Block b:data.blocks)if(eventTick(data,b)<=tick)result.put(b.key(),b);
  return result;
 }
}
