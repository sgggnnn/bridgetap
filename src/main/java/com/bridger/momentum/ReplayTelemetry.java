package com.bridger.momentum;

import java.util.*;

/** Exact recorded ticks; absent telemetry is distinguished from position-derived estimates. */
public final class ReplayTelemetry {
 public static final String[] METRICS={"Tick","Time (s)","X","Y","Z","X fraction","Y fraction","Z fraction","View yaw (deg)","View pitch (deg)","Head yaw (deg)","Body yaw (deg)","Yaw change (deg/t)","Pitch change (deg/t)","Velocity X (b/t)","Velocity Y (b/t)","Velocity Z (b/t)","Horizontal speed (b/t)","3D speed (b/t)","Horizontal speed (b/s)","Move X (b/t)","Move Y (b/t)","Move Z (b/t)","Acceleration X (b/t2)","Acceleration Y (b/t2)","Acceleration Z (b/t2)","On ground","Sneaking","Held inputs","Pressed inputs","Released inputs","Clicks L/R/M","CPS L/R/M","Placed blocks this tick","Velocity source"};
 public final ReplayData data;public final List<ReplayBookmarks.Bookmark> jumps;private final ReplayTimeline timeline;private final int[] placements;
 public ReplayTelemetry(ReplayData data){this.data=Objects.requireNonNull(data);jumps=ReplayJumpBookmarks.detect(data);timeline=new ReplayTimeline(data);timeline.pause();placements=new int[data.frames.size()];for(ReplayData.Block block:data.blocks)if(block.placed&&block.id>0){int t=ReplayTimeline.eventTick(data,block);if(t>=0&&t<placements.length)placements[t]++;}}
 public ReplayData.Frame frame(int tick){if(tick<0||tick>=data.frames.size())return null;timeline.seek(tick);return timeline.sample();}
 public static double angle(double value){value%=360;if(value>180)value-=360;if(value< -180)value+=360;return value;}
 private double velocity(int tick,int axis){ReplayData.Frame f=frame(tick);if(f==null)return Double.NaN;if(f.stats!=null)return axis==0?f.stats.vx:axis==1?f.stats.vy:f.stats.vz;if(tick==0)return Double.NaN;ReplayData.Frame p=data.frames.get(tick-1);return axis==0?f.x-p.x:axis==1?f.y-p.y:f.z-p.z;}
 private static double fraction(double value){double a=Math.abs(value);return a-Math.floor(a);}
 public double number(int tick,int metric){ReplayData.Frame f=frame(tick);if(f==null)return Double.NaN;ReplayData.Frame p=tick>0?data.frames.get(tick-1):null;double x=velocity(tick,0),y=velocity(tick,1),z=velocity(tick,2);
  switch(metric){case 0:return tick;case 1:return tick/20.0;case 2:return f.x;case 3:return f.y;case 4:return f.z;case 5:return fraction(f.x);case 6:return fraction(f.y);case 7:return fraction(f.z);case 8:return angle(f.yaw);case 9:return f.pitch;case 10:return angle(f.headYaw);case 11:return angle(f.bodyYaw);case 12:return p==null?Double.NaN:angle(f.yaw-p.yaw);case 13:return p==null?Double.NaN:f.pitch-p.pitch;case 14:return x;case 15:return y;case 16:return z;case 17:return Math.hypot(x,z);case 18:return Math.sqrt(x*x+y*y+z*z);case 19:return Math.hypot(x,z)*20;case 20:return p==null?Double.NaN:f.x-p.x;case 21:return p==null?Double.NaN:f.y-p.y;case 22:return p==null?Double.NaN:f.z-p.z;case 23:return x-velocity(tick-1,0);case 24:return y-velocity(tick-1,1);case 25:return z-velocity(tick-1,2);case 33:return placements[tick];default:return Double.NaN;}
 }
 private static String inputs(int mask){String[] labels={"Fwd","Back","Left","Right","Jump","Sneak","Sprint","LMB","RMB","MMB"};StringJoiner out=new StringJoiner(" ");for(int i=0;i<labels.length;i++)if((mask&(1<<i))!=0)out.add(labels[i]);return out.length()==0?"None":out.toString();}
 public String value(int tick,int metric){ReplayData.Frame f=frame(tick);if(f==null)return "--";double n=number(tick,metric);if(Double.isFinite(n))return metric==0||metric==33?Integer.toString((int)n):String.format(Locale.US,"%.6f",n);
  switch(metric){case 26:return f.onGround?"Yes":"No";case 27:return f.sneaking?"Yes":"No";case 28:return f.stats==null?"Unavailable":inputs(f.stats.held);case 29:return f.stats==null?"Unavailable":inputs(f.stats.pressed);case 30:return f.stats==null?"Unavailable":inputs(f.stats.released);case 31:return f.stats==null?"Unavailable":f.stats.leftClicks+" / "+f.stats.rightClicks+" / "+f.stats.middleClicks;case 32:return f.stats==null?"Unavailable":f.stats.leftCps+" / "+f.stats.rightCps+" / "+f.stats.middleCps;case 34:return f.stats!=null?"Recorded":tick>0?"Estimated from positions":"Unavailable";default:return "--";}
 }
 public double delta(ReplayTelemetry other,int ta,int tb,int metric,ReplayComparison alignment){
  if(frame(ta)==null||other.frame(tb)==null)return Double.NaN;double va=number(ta,metric),vb=other.number(tb,metric);
  if(alignment!=null){
   if(metric>=2&&metric<=4){ReplayData.Frame aligned=alignment.referencePose(tb);vb=metric==2?aligned.x:metric==3?aligned.y:aligned.z;}
   if(metric==8||metric==10||metric==11){ReplayData.Frame aligned=alignment.referencePose(tb);vb=metric==8?aligned.yaw:metric==10?aligned.headYaw:aligned.bodyYaw;}
   int base=metric>=14&&metric<=16?14:metric>=20&&metric<=22?20:metric>=23&&metric<=25?23:-1;
   if(base>=0){double[] v=alignment.alignVector(other.number(tb,base),other.number(tb,base+1),other.number(tb,base+2));vb=v[metric-base];}
  }
  double diff=vb-va;return metric==8||metric==10||metric==11||metric==12?angle(diff):diff;
 }
 public String hud(int tick,String label){ReplayData.Frame f=frame(tick);if(f==null)return label+": end of recorded samples";return String.format(Locale.US,"%s XYZ %.4f / %.4f / %.4f | Yaw %.2f Pitch %.2f | %s",label,f.x,f.y,f.z,angle(f.yaw),f.pitch,jumpTag(tick));}
 public String velocityHud(int tick,String label){ReplayData.Frame f=frame(tick);if(f==null)return label+": --";return label+" velocity b/t: "+value(tick,14)+" / "+value(tick,15)+" / "+value(tick,16)+" | H "+value(tick,17)+(f.stats==null?" (estimated)":"");}
 public String jumpTag(int tick){int lo=0,hi=jumps.size()-1,found=-1;while(lo<=hi){int mid=(lo+hi)>>>1;if(jumps.get(mid).tick<=tick){found=mid;lo=mid+1;}else hi=mid-1;}if(found<0)return "Z --";double z=data.frames.get(jumps.get(found).tick).z;int fraction=(int)Math.round((Math.abs(z)-Math.floor(Math.abs(z)))*1000)%1000;return String.format(Locale.US,"J%d / Z %03d",found+1,fraction);}
}
