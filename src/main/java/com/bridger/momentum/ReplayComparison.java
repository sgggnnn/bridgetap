package com.bridger.momentum;

import java.util.*;

/** Two immutable recordings sampled on one clock, aligned by start and bridge axis. */
public final class ReplayComparison {
 public final ReplayData a,b;public final ReplayTimeline first,second;public final int endTick;
 public final List<ReplayBookmarks.Bookmark> jumpsA,jumpsB;
 private final int ax,az,bx,bz;private final float yawOffset;
 public ReplayComparison(ReplayData a,double secondsA,String axisA,ReplayData b,double secondsB,String axisB){
  this.a=Objects.requireNonNull(a);this.b=Objects.requireNonNull(b);first=new ReplayTimeline(a,secondsA);second=new ReplayTimeline(b,secondsB);first.pause();second.pause();endTick=Math.max(first.lastTick(),second.lastTick());
  int[] da=direction(a,axisA),db=direction(b,axisB);ax=da[0];az=da[1];bx=db[0];bz=db[1];yawOffset=(float)Math.toDegrees(Math.atan2(az,ax)-Math.atan2(bz,bx));
  jumpsA=ReplayJumpBookmarks.detect(a);jumpsB=ReplayJumpBookmarks.detect(b);
 }
 private static int[] direction(ReplayData data,String axis){ReplayData.Frame start=data.frames.get(0),last=data.frames.get(data.frames.size()-1);double dx=last.x-start.x,dz=last.z-start.z;boolean x="X".equalsIgnoreCase(axis)||!"Z".equalsIgnoreCase(axis)&&Math.abs(dx)>Math.abs(dz);return x?new int[]{dx<0?-1:1,0}:new int[]{0,dz<0?-1:1};}
 public void seek(double tick){first.seek(tick);second.seek(tick);}
 public double progress(boolean reference,ReplayData.Frame frame){ReplayData.Frame origin=(reference?b:a).frames.get(0);return (frame.x-origin.x)*(reference?bx:ax)+(frame.z-origin.z)*(reference?bz:az);}
 public double relativeHeight(boolean reference,ReplayData.Frame frame){return frame.y-(reference?b:a).frames.get(0).y;}
 public ReplayData.Frame referencePose(double tick){
  second.seek(tick);ReplayData.Frame f=second.pose(),originB=b.frames.get(0),originA=a.frames.get(0);double forward=(f.x-originB.x)*bx+(f.z-originB.z)*bz,side=-(f.x-originB.x)*bz+(f.z-originB.z)*bx;
  return new ReplayData.Frame(originA.x+forward*ax-side*az,originA.y+f.y-originB.y,originA.z+forward*az+side*ax,f.yaw+yawOffset,f.pitch,f.headYaw+yawOffset,f.bodyYaw+yawOffset,f.sneaking,f.onGround,f.swing,f.walkSpeed,f.walkProgress,f.itemId,f.itemDamage);
 }
 public double[] alignVector(double x,double y,double z){double forward=x*bx+z*bz,side=-x*bz+z*bx;return new double[]{forward*ax-side*az,y,forward*az+side*ax};}
 /** Positive means B reaches the same numbered takeoff later than A. */
 public double jumpDelta(int index){return index<0||index>=Math.min(jumpsA.size(),jumpsB.size())?Double.NaN:(jumpsB.get(index).tick-jumpsA.get(index).tick)/20.0;}
 public String caution(){
  if(a.truncated||b.truncated)return "Incomplete recording: durations and missing jumps need caution.";
  BridgeGeometry.Result ga=a.geometry(),gb=b.geometry();if(ga.available&&gb.available&&(Math.abs(ga.gap-gb.gap)>.1||Math.abs(ga.rise-gb.rise)>.1))return "Different platform distances or heights: compare technique, not final times.";
  return "Starts and axes aligned / jump rows match takeoff number / shorter recording holds its last pose.";
 }
}
