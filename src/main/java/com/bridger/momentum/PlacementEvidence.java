package com.bridger.momentum;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
/** Client-observed placements used to qualify bridging labels. */
public class PlacementEvidence {
 private static final List<Event> events=new ArrayList<>();
 private static final class Event {
  int tick,x,z; double px,pz;
  Event(int tick,int x,int z,double px,double pz){this.tick=tick;this.x=x;this.z=z;this.px=px;this.pz=pz;}
 }
 public static void reset(){events.clear();}
 public static void record(int tick,int x,int z,double playerX,double playerZ){
  events.removeIf(e -> tick-e.tick>81);
  events.add(new Event(tick,x,z,playerX,playerZ));
 }
 public static boolean qualifies(int from,int to,double start,double end,boolean xAxis,int count){
  double distance=end-start;if(Math.abs(distance)<0.1)return false;
  // An unbroken row is a bridge even when a block was placed slightly further ahead than the limit below.
  if(advance(from,to,start,end,xAxis)>=count)return true;
  Set<String> blocks=new HashSet<>();
  for(Event e:events){
   if(e.tick<from||e.tick>to)continue;
   double block=(xAxis?e.x:e.z)+0.5, player=xAxis?e.px:e.pz;
   if((block-player)*Math.signum(distance)>0.3)return false;
   blocks.add(e.x+":"+e.z);
  }
  return blocks.size()>=count;
 }
 /**
  * Block columns by which the bridge end moved between two takeoffs, or 0 when
  * any of those columns was not placed during the jump. Player coordinates cannot
  * tell: .950 to .078 crosses four block edges on an ordinary three-column speed.
  */
 public static int advance(int launchTick,int landingTick,double start,double end,boolean xAxis){
  int direction=end>start?1:-1;
  Integer before=front(launchTick,start,xAxis,direction),after=front(landingTick,end,xAxis,direction);
  if(before==null||after==null||after<=before)return 0;
  Set<Integer> placed=new HashSet<>();
  for(Event e:events)if(e.tick>launchTick&&e.tick<=landingTick)placed.add(direction*(xAxis?e.x:e.z));
  for(int column=before+1;column<=after;column++)if(!placed.contains(column))return 0;
  return after-before;
 }
 /** Columns between the first block of the run and the bridge end at this takeoff, 0 when unknown. */
 public static int length(int landingTick,double start,double end,boolean xAxis){
  int direction=end>start?1:-1;Integer front=front(landingTick,end,xAxis,direction);
  if(front==null)return 0;
  int first=front;
  for(Event e:events)if(e.tick<=landingTick)first=Math.min(first,direction*(xAxis?e.x:e.z));
  return front-first+1;
 }
 /** Furthest column placed by this tick, excluding blocks ahead of the player such as a head hitter. */
 private static Integer front(int tick,double player,boolean xAxis,int direction){
  Integer result=null;
  for(Event e:events){
   int block=xAxis?e.x:e.z;
   if(e.tick>tick||(block+0.5-player)*direction>1.5)continue;
   if(result==null||direction*block>result)result=direction*block;
  }
  return result;
 }
}
