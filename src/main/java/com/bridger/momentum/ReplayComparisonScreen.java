package com.bridger.momentum;

import java.util.*;
import java.util.concurrent.*;
import net.minecraft.unmapped.C_85740840;

/** Pair picker and shared-clock analysis; never changes either recording. */
public final class ReplayComparisonScreen extends BridgeGlassScreen {
 private static final ExecutorService LOADER=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"BridgeTap replay comparison");t.setDaemon(true);return t;});
 private final C_85740840 parent;private final List<RunHistory.Run> candidates;
 private RunHistory.Run a,b;private ReplayComparison comparison;private CompletableFuture<ReplayComparison> loading;
 private String search="",message="";private int page,jumpOffset;private double tick,speed=1,minProgress,maxProgress,minHeight,maxHeight;private boolean playing;private long last=System.nanoTime();
 private static final int BLUE=0xFF63CFFF,PINK=0xFFFF80CF;
 public ReplayComparisonScreen(C_85740840 parent,RunHistory.Run first,List<RunHistory.Run> runs){this.parent=parent;a=first;candidates=new ArrayList<>(runs);}
 private void choose(RunHistory.Run reference){b=reference;message="";loading=CompletableFuture.supplyAsync(()->{try{ReplayData da=BridgeTracker.history().replay(a),db=BridgeTracker.history().replay(reference);if(da==null||db==null)throw new IllegalArgumentException("Both runs need a recording.");return new ReplayComparison(da,a.time,a.axis,db,reference.time,reference.axis);}catch(Exception e){throw new CompletionException(e);}},LOADER);}
 private void ready(){
  if(loading==null||!loading.isDone())return;
  try{comparison=loading.join();tick=0;playing=false;last=System.nanoTime();jumpOffset=0;minProgress=0;maxProgress=1;minHeight=0;maxHeight=1;
   for(boolean ref:new boolean[]{false,true})for(ReplayData.Frame f:(ref?comparison.b:comparison.a).frames){double p=comparison.progress(ref,f),y=comparison.relativeHeight(ref,f);minProgress=Math.min(minProgress,p);maxProgress=Math.max(maxProgress,p);minHeight=Math.min(minHeight,y);maxHeight=Math.max(maxHeight,y);}
  }catch(CompletionException ex){message="Could not load this pair. Choose another replay.";}finally{loading=null;}
 }
 @Override protected void paint(){
  ready();windowHeader("Compare replays");if(comparison!=null)button("Tick / jump data",744,25,224,32,true,false,()->{playing=false;open(new ReplayTelemetryScreen(this,a,b,comparison));});button("Back",984,25,104,32,true,false,this::back);
  if(comparison==null){picker();return;}
  long now=System.nanoTime();if(playing){tick=Math.min(comparison.endTick,tick+Math.min(.1,Math.max(0,(now-last)/1e9))*20*speed);if(tick>=comparison.endTick)playing=false;}last=now;comparison.seek(tick);
  clipped("A / "+a.displayName(),32,108,500,BLUE);clipped("B / "+b.displayName(),584,108,360,PINK);
  label(String.format(Locale.US,"%.3fs / %d jumps / %s",a.time,a.jumps,a.status),32,138);label(String.format(Locale.US,"%.3fs / %d jumps / %s",b.time,b.jumps,b.status),584,138);
  button("Change B",964,102,124,30,true,false,()->{comparison=null;playing=false;});
  String result=String.format(Locale.US,"Duration B - A: %+.3fs",b.time-a.time);clipped(result,32,178,560,TEXT);button("Swap A / B",916,170,172,30,true,false,()->{RunHistory.Run old=a;a=b;choose(old);comparison=null;});
  label("SIDE VIEW / aligned starts / horizontal progress and height",32,218);plot();
  button(playing?"Pause":"Play",32,402,104,30,true,true,()->{if(tick>=comparison.endTick)tick=0;playing=!playing;last=System.nanoTime();});
  button(speed+"x",148,402,84,30,true,false,()->speed=speed==.25?.5:speed==.5?1:speed==1?2:speed==2?4:.25);
  button("Restart",244,402,104,30,true,false,()->{tick=0;playing=false;});
  label(String.format(Locale.US,"%.3fs / %.3fs",tick/20,comparison.endTick/20.0),374,412);
  button("Watch 3D overlay",864,402,224,30,true,false,()->{
   if(BridgeTracker.isBridging()){message="Finish your bridge first.";return;}
   try{if(!ReplaySession.startComparison(a,b,comparison)){message="Join a world to watch the 3D overlay.";return;}ReplaySession.inspectTick(tick);}catch(Exception error){message="Could not start the 3D comparison.";}
  });
  slider("compare-time","Shared timeline",(int)Math.round(tick),0,Math.max(1,comparison.endTick)," t",32,444,1056,comparison.endTick>0,value->{tick=value;playing=false;});
  text("TAKEOFF",32,494,MUTED);text("A",412,494,BLUE);text("B",592,494,PINK);text("B - A",772,494,MUTED);
  int count=Math.max(comparison.jumpsA.size(),comparison.jumpsB.size());jumpOffset=Math.min(jumpOffset,Math.max(0,count-3));
  for(int row=0;row<3&&row+jumpOffset<count;row++){final int index=row+jumpOffset;int y=518+row*22;int ta=index<comparison.jumpsA.size()?comparison.jumpsA.get(index).tick:-1,tb=index<comparison.jumpsB.size()?comparison.jumpsB.get(index).tick:-1;
   text("Jump "+(index+1),32,y,TEXT);text(ta<0?"--":String.format(Locale.US,"%.3fs",ta/20.0),412,y,BLUE);text(tb<0?"--":String.format(Locale.US,"%.3fs",tb/20.0),592,y,PINK);double delta=comparison.jumpDelta(index);text(Double.isNaN(delta)?"--":String.format(Locale.US,"%+.3fs",delta),772,y,TEXT);
   button("Go",996,y-3,92,20,true,false,()->{tick=ta>=0?ta:tb;playing=false;});
  }
  if(count==0)label("No reliable takeoffs were recorded in this pair.",32,528);
  button("Previous jumps",32,582,152,28,jumpOffset>0,false,()->jumpOffset=Math.max(0,jumpOffset-3));button("Next jumps",196,582,152,28,jumpOffset+3<count,false,()->jumpOffset+=3);
  clipped(String.format(Locale.US,"At cursor: A %.2fb / B %.2fb",comparison.progress(false,comparison.first.pose()),comparison.progress(true,comparison.second.pose())),384,590,700,TEXT);
  windowStatus(message.isEmpty()?comparison.caution():message);
 }
 private void picker(){
  clipped("A / "+a.displayName(),32,108,1056,BLUE);label("Choose replay B to compare with A",32,140);
  if(loading!=null){label("Loading both recordings...",32,200);windowStatus("Reading saved recordings. Original files stay unchanged.");return;}
  input("compare-search",search,"Search another replay...",32,176,1056,64,value->{search=value;page=0;});
  List<RunHistory.Run> matches=new ArrayList<>();String query=search.toLowerCase(Locale.ROOT);for(RunHistory.Run r:candidates)if(!r.id.equals(a.id)&&BridgeTracker.history().hasReplay(r)&&(r.displayName()+" "+r.serverLabel()).toLowerCase(Locale.ROOT).contains(query))matches.add(r);
  page=Math.max(0,Math.min(page,Math.max(0,(matches.size()-1)/7)));
  for(int i=page*7;i<Math.min(matches.size(),page*7+7);i++){RunHistory.Run r=matches.get(i);int y=224+(i-page*7)*46;clipped(r.displayName(),32,y+6,480,TEXT);clipped(String.format(Locale.US,"%.3fs / %d jumps / %s",r.time,r.jumps,r.serverLabel()),536,y+6,396,MUTED);button("Compare",956,y,132,32,true,false,()->choose(r));}
  if(matches.isEmpty())label("No other playable recording found. Save another run first.",32,244);
  button("Previous",32,568,128,30,page>0,false,()->page--);button("Next",172,568,128,30,(page+1)*7<matches.size(),false,()->page++);windowStatus(message.isEmpty()?"Both recordings use the same elapsed time. Different distances are flagged.":message);
 }
 private void segment(double x,double y,double nx,double ny,int color){double dx=nx-x,dy=ny-y,len=Math.hypot(dx,dy);if(len<.01)return;double sx=-dy/len,sy=dx/len;ui.polygon(new double[]{x+sx,nx+sx,nx-sx,x-sx},new double[]{y+sy,ny+sy,ny-sy,y-sy},color);}
 private double px(boolean ref,ReplayData.Frame f){return 48+(comparison.progress(ref,f)-minProgress)/(maxProgress-minProgress)*1024;}
 private double py(boolean ref,ReplayData.Frame f){return 376-(comparison.relativeHeight(ref,f)-minHeight)/(maxHeight-minHeight)*128;}
 private void plot(){
  rounded(32,242,1056,150,UiTheme.alpha(TEXT,.04));
  for(boolean ref:new boolean[]{false,true}){List<ReplayData.Frame> frames=(ref?comparison.b:comparison.a).frames;int stride=Math.max(1,(frames.size()+599)/600);ReplayData.Frame previous=frames.get(0);for(int i=stride;i<frames.size()+stride;i+=stride){ReplayData.Frame f=frames.get(Math.min(frames.size()-1,i));segment(px(ref,previous),py(ref,previous),px(ref,f),py(ref,f),UiTheme.alpha(ref?PINK:BLUE,.55));previous=f;}
   ReplayData.Frame current=(ref?comparison.second:comparison.first).pose();ui.roundedRect(px(ref,current)-5,py(ref,current)-5,10,10,5,ref?PINK:BLUE);
  }
 }
 @Override protected void key(int key){if(comparison==null)return;if(key==57){playing=!playing;last=System.nanoTime();}if(key==203||key==205){tick=Math.max(0,Math.min(comparison.endTick,tick+(key==203?-1:1)));playing=false;}}
 @Override protected void back(){playing=false;open(parent);}
}
