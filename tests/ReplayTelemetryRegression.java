import com.bridger.momentum.*;
import java.util.*;

public final class ReplayTelemetryRegression {
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 static void near(double a,double b,String why){check(Math.abs(a-b)<.000001,why);}
 static ReplayData.Frame frame(double x,double y,double z,float yaw,boolean ground,ReplayData.TickStats stats){return new ReplayData.Frame(x,y,z,yaw,45,yaw,yaw,false,ground,0,0,0,0,0,stats);}
 public static void main(String[] args){
  ReplayData.TickStats stats=new ReplayData.TickStats(16|256,16,1,1,2,3,4,5,6,.1,.2,.3);
  List<ReplayData.Frame> frames=Arrays.asList(frame(10.123456,65,-3.584,179,true,stats),frame(10.223456,65.42,-3.284,-179,false,stats),frame(10.323456,65,-2.984,-178,true,stats),frame(10.423456,65.42,-2.684,-177,false,stats));
  ReplayData data=new ReplayData(frames,Arrays.asList(new ReplayData.Block(1,64,1,1,0,1,true)),false);ReplayTelemetry t=new ReplayTelemetry(data);
  near(t.number(0,2),10.123456,"Raw coordinates changed");near(t.number(0,7),.584,"Negative fraction convention");near(t.number(1,12),2,"Yaw wrapped through a full turn");near(t.number(0,17),Math.hypot(.1,.3),"Recorded horizontal speed");near(t.number(0,19),Math.hypot(.1,.3)*20,"Blocks per second");near(t.number(1,33),1,"Placement tick");check(t.value(0,28).contains("Jump")&&t.value(0,28).contains("RMB"),"Inputs missing");check(t.value(0,31).equals("1 / 2 / 3"),"Clicks missing");
  check(t.jumpTag(0).equals("J1 / Z 584"),"First jump decimal");check(t.jumpTag(2).equals("J2 / Z 984"),"Second jump decimal");check(t.jumpTag(0).equals("J1 / Z 584"),"Rewinding did not restore old tag");check(t.frame(20)==null&&t.value(20,2).equals("--"),"Missing ticks were fabricated");
  ReplayData old=new ReplayData(Arrays.asList(new ReplayData.Frame(0,65,0),new ReplayData.Frame(.2,65.1,.3)),Collections.emptyList(),false);ReplayTelemetry estimated=new ReplayTelemetry(old);check(estimated.value(1,34).equals("Estimated from positions"),"Old velocity not labelled");near(estimated.number(1,14),.2,"Estimated velocity");check(Double.isNaN(estimated.number(0,14))&&estimated.value(0,28).equals("Unavailable"),"Unavailable data became zero");
  ReplayData still=new ReplayData(Collections.singletonList(new ReplayData.Frame(0,65,0)),Collections.emptyList(),false);check(new ReplayTelemetry(still).jumpTag(0).equals("Z --"),"Invented takeoff");
  ReplayData a=new ReplayData(Arrays.asList(frame(0,65,0,0,true,null),frame(0,65,1,0,true,null)),Collections.emptyList(),false),b=new ReplayData(Arrays.asList(frame(20,70,30,-90,true,null),frame(21,70,30,-90,true,null)),Collections.emptyList(),false);ReplayComparison alignment=new ReplayComparison(a,.05,"Z",b,.05,"X");ReplayTelemetry aa=new ReplayTelemetry(a),bb=new ReplayTelemetry(b);near(aa.delta(bb,1,1,2,alignment),0,"Aligned X delta");near(aa.delta(bb,1,1,4,alignment),0,"Aligned Z delta");near(aa.delta(bb,1,1,16,alignment),0,"Aligned velocity delta");near(aa.delta(bb,1,1,8,alignment),0,"Aligned yaw delta");
  System.out.println("PASS exact coordinates, fractions, angles/wrap, recorded/estimated velocities, inputs, clicks, placements, aligned deltas and jump nametag seek/rewind");
 }
}
