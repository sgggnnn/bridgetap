package com.bridger.momentum;

import java.util.*;
import java.util.concurrent.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import net.minecraft.unmapped.C_85740840;

/** Full-fidelity tick and takeoff inspector for single and paired replays. */
public final class ReplayTelemetryScreen extends BridgeGlassScreen {
 private static final ExecutorService WORKER=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"BridgeTap replay telemetry");t.setDaemon(true);return t;});
 private final C_85740840 parent;private final RunHistory.Run a,b;private ReplayComparison alignment;private ReplayTelemetry first,second;
 private CompletableFuture<ReplayData> loading;private CompletableFuture<String> exporting;private String message="",number="0";private boolean jumps;private int cursor,offset;
 public ReplayTelemetryScreen(C_85740840 parent,RunHistory.Run run){this.parent=parent;a=run;b=null;loading=CompletableFuture.supplyAsync(()->{try{return BridgeTracker.history().replay(run);}catch(IOException e){throw new CompletionException(e);}},WORKER);}
 public ReplayTelemetryScreen(C_85740840 parent,RunHistory.Run a,RunHistory.Run b,ReplayComparison pair){this.parent=parent;this.a=a;this.b=b;alignment=pair;first=new ReplayTelemetry(pair.a);second=new ReplayTelemetry(pair.b);}
 private void poll(){if(loading!=null&&loading.isDone()){try{ReplayData data=loading.join();if(data!=null)first=new ReplayTelemetry(data);else message="This run has no recording.";}catch(Exception e){message="Could not load recording.";}loading=null;}if(exporting!=null&&exporting.isDone()){try{message=exporting.join();}catch(Exception e){message="CSV export failed.";}exporting=null;}}
 private int count(){return jumps?Math.max(first.jumps.size(),second==null?0:second.jumps.size()):Math.max(first.data.frames.size(),second==null?0:second.data.frames.size());}
 private static int at(ReplayTelemetry data,boolean jumps,int cursor){return data==null?-1:jumps?(cursor<data.jumps.size()?data.jumps.get(cursor).tick:-1):cursor<data.data.frames.size()?cursor:-1;}
 private int tick(ReplayTelemetry data){return at(data,jumps,cursor);}
 private void seek(int value){cursor=Math.max(0,Math.min(Math.max(0,count()-1),value));number=Integer.toString(jumps?cursor+1:cursor);}
 @Override protected void paint(){
  poll();windowHeader(second==null?"Replay telemetry":"Compare telemetry");button("Back",984,25,104,32,true,false,this::back);
  if(first==null){label(loading!=null?"Loading recording...":message,32,118);return;}
  button("Every tick",32,102,148,30,true,!jumps,()->{jumps=false;seek(0);});button("Every jump",192,102,148,30,true,jumps,()->{jumps=true;seek(0);});
  button("Previous",364,102,124,30,cursor>0,false,()->seek(cursor-1));button("Next",500,102,124,30,cursor+1<count(),false,()->seek(cursor+1));
  input("telemetry-index",number,jumps?"Jump #":"Tick #",660,102,112,8,value->number=value);button("Go",784,102,72,30,true,false,()->{try{seek(Integer.parseInt(number.trim())-(jumps?1:0));}catch(NumberFormatException e){message="Enter a whole tick or jump number.";}});
  button(exporting==null?"Export CSV":"Exporting...",876,102,212,30,exporting==null,false,this::export);
  slider("telemetry-tick",jumps?"Takeoff number (1-based)":"Recorded tick (0-based)",jumps?cursor+1:cursor,jumps?1:0,Math.max(jumps?2:1,jumps?count():count()-1),"",32,154,1056,count()>1,value->seek(value-(jumps?1:0)));
  int ta=tick(first),tb=tick(second);clipped("A / "+a.displayName()+" / "+(ta<0?"No sample":String.format(Locale.US,"tick %d / %.3fs",ta,ta/20.0)),32,206,1056,TEXT);
  if(second!=null)clipped("B / "+b.displayName()+" / "+(tb<0?"No sample":String.format(Locale.US,"tick %d / %.3fs",tb,tb/20.0)),32,228,1056,TEXT);
  text("METRIC",32,262,MUTED);text("A",396,262,TEXT);if(second!=null){text("B",652,262,TEXT);text("B - A (aligned)",898,262,MUTED);}
  offset=Math.max(0,Math.min(offset,((ReplayTelemetry.METRICS.length-1)/12)*12));
  for(int row=0;row<12&&row+offset<ReplayTelemetry.METRICS.length;row++){int metric=row+offset,y=286+row*23;clipped(ReplayTelemetry.METRICS[metric],32,y,344,MUTED);clipped(first.value(ta,metric),396,y,second==null?680:240,TEXT);
   if(second!=null){clipped(second.value(tb,metric),652,y,230,TEXT);double diff=first.delta(second,ta,tb,metric,alignment);clipped(Double.isFinite(diff)?String.format(Locale.US,"%+.6f",diff):"--",898,y,190,TEXT);}
  }
  button("Previous metrics",32,582,180,28,offset>0,false,()->offset=Math.max(0,offset-12));button("More metrics",224,582,180,28,offset+12<ReplayTelemetry.METRICS.length,false,()->offset+=12);
  button("Watch from A tick",832,582,256,28,ta>=0,false,()->{try{if(BridgeTracker.isBridging()){message="Finish your bridge first.";return;}if(second!=null){if(!ReplaySession.startComparison(a,b,alignment)){message="Join a world first.";return;}}else if(!a.id.equals(ReplaySession.recordingId())&&!ReplaySession.start(a,first.data)){message="Join a world first.";return;}ReplaySession.inspectTick(ta);open(null);}catch(Exception e){message="Could not open playback.";}});
  windowStatus(!message.isEmpty()?message:second==null?"Exact tick samples / b/t = blocks per tick / old velocity is labelled estimated / unavailable data: --":"Raw values A/B; delta aligns XYZ, vectors and yaw to A / missing samples: -- / jumps match by number");
 }
 private static String csv(String value){return "\""+value.replace("\"","\"\"")+"\"";}
 private void export(){
  final ReplayData da=first.data,db=second==null?null:second.data;final boolean mode=jumps;
  exporting=CompletableFuture.supplyAsync(()->{try{
   ReplayTelemetry aa=new ReplayTelemetry(da),bb=db==null?null:new ReplayTelemetry(db);ReplayComparison pair=db==null?null:new ReplayComparison(da,a.time,a.axis,db,b.time,b.axis);
   Path folder=BridgeTracker.history().exportsFolder();Files.createDirectories(folder);Path file=folder.resolve("telemetry-"+UUID.randomUUID()+".csv");
   try(BufferedWriter out=Files.newBufferedWriter(file,StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW)){
    out.write("Index");for(String metric:ReplayTelemetry.METRICS){out.write(","+csv("A "+metric));if(bb!=null)out.write(","+csv("B "+metric)+","+csv("Aligned delta "+metric));}out.newLine();
    int size=mode?Math.max(aa.jumps.size(),bb==null?0:bb.jumps.size()):Math.max(da.frames.size(),db==null?0:db.frames.size());
    for(int i=0;i<size;i++){int ta=at(aa,mode,i),tb=at(bb,mode,i);out.write(Integer.toString(mode?i+1:i));for(int m=0;m<ReplayTelemetry.METRICS.length;m++){out.write(","+csv(aa.value(ta,m)));if(bb!=null){double delta=aa.delta(bb,ta,tb,m,pair);out.write(","+csv(bb.value(tb,m))+","+csv(Double.isFinite(delta)?String.format(Locale.US,"%.9f",delta):""));}}out.newLine();}
   }return "CSV saved: "+file.getFileName()+" / replay exports";
  }catch(Exception e){throw new CompletionException(e);}},WORKER);
 }
 @Override protected void key(int key){if(first!=null&&(key==203||key==205))seek(cursor+(key==203?-1:1));}
 @Override protected void scroll(int x,int y,int direction){offset=Math.max(0,Math.min(((ReplayTelemetry.METRICS.length-1)/12)*12,offset+direction*3));}
 @Override protected void back(){open(parent);}
}
