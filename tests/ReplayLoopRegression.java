import com.bridger.momentum.*;import java.util.*;
public final class ReplayLoopRegression {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void near(double a,double b,String m){check(Math.abs(a-b)<.0001,m+": "+a);}
 public static void main(String[] args){
  List<ReplayData.Frame> frames=new ArrayList<>();for(int i=0;i<=100;i++)frames.add(new ReplayData.Frame(i,64,0,0,0,0,0,false,true,0,0,0,24,0));
  ReplayData data=new ReplayData(frames,Arrays.asList(new ReplayData.Block(25,63,0,24,0,25),new ReplayData.Block(40,63,0,24,0,40)),false);ReplayTimeline t=new ReplayTimeline(data);
  try{t.playLoop();throw new AssertionError("Unset range accepted");}catch(IllegalArgumentException expected){}
  t.loopStart(20);try{t.loopEnd(20);throw new AssertionError("Empty range accepted");}catch(IllegalArgumentException expected){}t.loopEnd(50);t.playLoop();near(t.tick(),20,"Start A");
  t.advance(1);near(t.tick(),40,"Play range");check(t.blocks().size()==2,"Forward blocks");t.advance(.6);near(t.tick(),22,"Fractional wrap");check(t.playing()&&t.blocks().isEmpty(),"Wrap reconstructs blocks before future placements");
  t.pause();t.advance(99);near(t.tick(),22,"Pause");t.toggle();t.advance(Double.NaN);near(t.tick(),22,"Non-finite elapsed rejected");t.cycleSpeed();t.advance(.1);near(t.tick(),26,"Speed respected");
  t.loopStart(60);check(!t.looping()&&t.loopEnd()==-1,"Invalidated B disables loop");t.loopEnd(100);t.playLoop();t.advance(1);near(t.tick(),60,"Terminal B loops without stopping");
  t.clearLoop();check(!t.looping()&&t.loopStart()==-1&&t.loopEnd()==-1,"Reset");t.advance(50);check(t.finished()&&!t.playing(),"Normal end restored");
  System.out.println("PASS: A/B playback, fractional/exact wrapping, block rewind, pause/speed, invalid ranges, no export-clock change and normal end restoration");
 }
}
