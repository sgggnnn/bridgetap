import com.bridger.momentum.*;
import java.util.*;

public final class ReplayComparisonRegression {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static void near(double a,double b,String why){check(Math.abs(a-b)<.00001,why+": "+a+" != "+b);}
 static ReplayData run(int dx,int dz,int count,double x,double y,double z){List<ReplayData.Frame> frames=new ArrayList<>();for(int i=0;i<count;i++){boolean grounded=i%4==0;double height=grounded?0:.42;frames.add(new ReplayData.Frame(x+dx*i*.2,y+height,z+dz*i*.2,0,45,0,0,false,grounded,0,0,0,0,0));}return new ReplayData(frames,Collections.emptyList(),false);}
 public static void main(String[] args){
  int[][] axes={{1,0},{-1,0},{0,1},{0,-1}};
  for(int[] a:axes)for(int[] b:axes){ReplayData da=run(a[0],a[1],13,100,65,-40),db=run(b[0],b[1],9,-80,70,200);ReplayComparison c=new ReplayComparison(da,.6,a[0]!=0?"X":"Z",db,.4,b[0]!=0?"X":"Z");
   ReplayData.Frame aligned=c.referencePose(3.5);ReplayTimeline expected=new ReplayTimeline(da);expected.seek(3.5);ReplayData.Frame e=expected.pose();near(aligned.x,e.x,"Aligned X");near(aligned.z,e.z,"Aligned Z");near(aligned.y,e.y,"Aligned height");
   check(c.endTick==12,"Common clock must include the longer recording");c.seek(12);near(c.second.pose().x,db.frames.get(8).x,"Short recording holds final position");
   check(c.jumpsA.size()==3&&c.jumpsB.size()==2,"Recorded takeoffs lost");near(c.jumpDelta(1),0,"Takeoff timing");check(Double.isNaN(c.jumpDelta(2)),"Missing jump must not invent a delta");
   near(db.frames.get(0).x,-80,"Comparison modified source X");near(db.frames.get(0).y,70,"Comparison modified source Y");
   ReplayTimeline shared=new ReplayTimeline(da,.6,24);shared.advance(1.2);near(shared.tick(),24,"Extended session clock");near(shared.pose().x,da.frames.get(12).x,"Extended clock must hold primary final pose");
  }
  ReplayData first=run(0,1,13,0,65,0);List<ReplayData.Frame> delayed=new ArrayList<>();delayed.add(first.frames.get(0));delayed.addAll(first.frames);ReplayData second=new ReplayData(delayed,Collections.emptyList(),false);ReplayComparison delta=new ReplayComparison(first,.6,"Z",second,.65,"Z");near(delta.jumpDelta(0),.05,"Positive delta means B is later");
  ReplayComparison incomplete=new ReplayComparison(new ReplayData(first.frames,Collections.emptyList(),true),.6,"Z",second,.65,"Z");check(incomplete.caution().contains("Incomplete"),"Truncation warning missing");
  ReplayData single=new ReplayData(Collections.singletonList(new ReplayData.Frame(0,65,0)),Collections.emptyList(),false);ReplayComparison minimal=new ReplayComparison(single,0,"AUTO",single,0,"AUTO");near(minimal.referencePose(100).y,65,"Single-frame recording");check(minimal.endTick==0&&minimal.jumpsA.isEmpty(),"Single-frame boundaries");
  System.out.println("PASS comparison: 16 axis/direction pairs, interpolated alignment, unequal durations, shared clock, takeoff deltas, incomplete/single-frame recordings and source isolation");
 }
}
