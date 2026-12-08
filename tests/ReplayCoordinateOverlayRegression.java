import com.bridger.momentum.*;
import java.util.*;

public final class ReplayCoordinateOverlayRegression {
 static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
 public static void main(String[] args){
  List<ReplayData.Frame> frames=new ArrayList<>();for(int i=0;i<=30;i++)frames.add(new ReplayData.Frame(0,65,i*.1));ReplayData data=new ReplayData(frames,Collections.emptyList(),false);
  List<String> rows=Arrays.asList("\u00a7b\u00bb 1.0 Flat: \u00a7e.584 +.n/a (3t) [Gain]","\u00a7b\u00bb Tap Speed #1: \u00a7e.403 -.181 (9t) [Gain]","\u00a7b\u00bb Turn: \u00a7e.385 -.018 (12t)","\u00a7b\u00bb Fail Tap: \u00a7e.642 +.239 (9t)","\u00a7b\u00bb Fail 4b: \u00a7e.485 -.157 (12t)");
  List<String> colored=new ArrayList<>();for(String row:rows)colored.add(row.replace("\\u00a7","\u00a7").replace("\\u00bb","\u00bb"));
  ReplayCoordinateLog log=new ReplayCoordinateLog("FAILED",1.5,2,"Z",colored,data);
  check(log.lines(3).isEmpty(),"Jump row must wait for its takeoff frame, not the tick before");check(log.lines(4).size()==1,"Opening tick wrong");check(log.lines(12).size()==1&&log.lines(13).size()==2,"Tap timing did not accumulate from opening");check(log.lines(21).size()==3,"Fail sample timing wrong");check(log.lines(24).size()==5,"Turn and fail sample times wrong");check(log.lines(30).equals(colored),"Saved colors, gain or coordinates changed");check(log.lines(4).size()==1,"Rewind retained future rows");check(ReplayCoordinateLog.plain(log.header(30,"")).contains("Failed 1.500s 2 jumps, axis: Z"),"Replay header wrong");
  List<ReplayData.Frame> jump=Arrays.asList(new ReplayData.Frame(.25,65,-3.584,0,0,0,0,false,true,0,0,0,0,0),new ReplayData.Frame(.25,65.42,-3.384,0,0,0,0,false,false,0,0,0,0,0));
  ReplayCoordinateLog recovered=new ReplayCoordinateLog("SUCCESS",.05,1,"Z",Collections.emptyList(),new ReplayData(jump,Collections.emptyList(),false));String plain=ReplayCoordinateLog.plain(recovered.lines(1).get(0));check(plain.contains("Jump #1")&&plain.contains(".584")&&!plain.contains("Flat"),"Fallback invented a technique or wrong negative decimal");
  ReplayCoordinateLog old=new ReplayCoordinateLog("FAILED",1.5,0,"Z",Collections.emptyList(),data);check(old.lines(10).get(0).contains("1.0000"),"Capture without jumps needs current coordinates");check(old.lines(2).get(0).contains("0.2000"),"Fallback seek wrong");
  ReplayCoordinateLog ticksOnly=new ReplayCoordinateLog("SUCCESS",.05,1,"Z",Collections.singletonList("Tap Speed (9t) [Yaw: 56.333]"),new ReplayData(jump,Collections.emptyList(),false));check(ReplayCoordinateLog.plain(ticksOnly.lines(1).get(0)).contains("Jump #1"),"Yaw decimals were mistaken for saved coordinates");
  System.out.println("PASS replay coordinate overlay: exact saved rows/colors, opening/tap/turn/fail timing, seek/rewind, old recordings and honest fallback labels");
 }
}
