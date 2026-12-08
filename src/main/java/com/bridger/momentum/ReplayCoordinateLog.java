package com.bridger.momentum;

import java.util.*;
import java.util.regex.*;

/** Recorded bridge-coordinate rows, revealed without mutating the live tracker. */
public final class ReplayCoordinateLog {
 private static final Pattern TICKS=Pattern.compile("\\((\\d+)t\\)");
 private static final Pattern COORDINATE=Pattern.compile("(?:^|:\\s*)(?:X\\s+)?(?:\\.\\d{3}|\\d{3}/)");
 private static final class Row{final int tick;final String text;Row(int tick,String text){this.tick=tick;this.text=text;}}
 private final List<Row> rows=new ArrayList<>();private final ReplayData data;private final String status,axis;private final double seconds;private final int jumps,end;
 public ReplayCoordinateLog(RunHistory.Run run,ReplayData data){this(run.status,run.time,run.jumps,run.axis,run.details,data);}
 public ReplayCoordinateLog(String status,double seconds,int jumps,String axis,List<String> details,ReplayData data){
  this.status=status;this.seconds=seconds;this.jumps=jumps;this.axis=axis;this.data=data;end=new ReplayTimeline(data,seconds).lastTick();
  boolean saved=false;for(String line:details)if(COORDINATE.matcher(plain(line)).find()){saved=true;break;}
  if(saved){int anchor=0;for(String text:details){if(text==null||text.isEmpty())continue;String label=plain(text).replaceFirst("^[»>\\s]+", "").toLowerCase(Locale.ROOT);Matcher timing=TICKS.matcher(label);int tick=end;
   if(timing.find()){int elapsed;try{elapsed=Integer.parseInt(timing.group(1));}catch(NumberFormatException malformed){elapsed=end;}elapsed=Math.min(end,elapsed);boolean jump=!label.startsWith("fail")&&(label.contains("flat")||label.startsWith("tap")||label.startsWith("hold")||label.startsWith("jump")||label.startsWith("5b late")||label.startsWith("6b late")||label.startsWith("4b tap")||label.startsWith("4b hold"));if(jump){anchor=Math.min(end,anchor+elapsed);tick=takeoff(anchor);}else tick=Math.min(end,anchor+elapsed);
   }else if(label.startsWith("plates-1t"))tick=Math.max(0,end-1);
   rows.add(new Row(tick,text));
  }}else reconstruct();
 }
 /** A saved jump tick counts to the tick the jump happened in; frame N is the END of tick N-1, so the jump's own pose is the next frame. */
 private int takeoff(int tick){Set<Integer> lifted=new HashSet<>();for(ReplayBookmarks.Bookmark jump:ReplayJumpBookmarks.detect(data))lifted.add(jump.tick+1);
  return Math.min(end,lifted.contains(tick+1)?tick+1:lifted.contains(tick)?tick:tick+(data.formatVersion>=5?1:0));}
 public static String plain(String line){return line==null?"":line.replaceAll("\u00a7#[0-9a-fA-F]{6}|\u00a7[0-9a-fk-orA-FK-OR]","");}
 private void reconstruct(){
  ReplayData.Frame first=data.frames.get(0),last=data.frames.get(data.frames.size()-1);boolean x="X".equalsIgnoreCase(axis)||!"Z".equalsIgnoreCase(axis)&&Math.abs(last.x-first.x)>Math.abs(last.z-first.z);double previous=Double.NaN;int lastTick=0,index=0;
  for(ReplayBookmarks.Bookmark jump:ReplayJumpBookmarks.detect(data)){ReplayData.Frame f=data.frames.get(jump.tick);double value=Math.abs(x?f.x:f.z),fraction=value-Math.floor(value),delta=fraction-previous;String change=Double.isNaN(delta)?"+.n/a":String.format(Locale.US,"%s.%03d",delta>=0?"+":"-",(int)Math.round(Math.abs(delta)*1000));String text="\u00a7b» Jump #"+(++index)+": \u00a7e"+String.format(Locale.US,".%03d",(int)Math.round(fraction*1000)%1000)+" "+(Double.isNaN(delta)||delta>=0?"\u00a7a":"\u00a7c")+change+" \u00a77("+(jump.tick-lastTick)+"t)";rows.add(new Row(Math.min(end,jump.tick+1),text));previous=fraction;lastTick=jump.tick;}
 }
 public String header(double tick,String prefix){boolean finished=tick>=end;String state=finished?("SUCCESS".equals(status)?"Success":"FAILED".equals(status)?"Failed":"Replay"):"Replay";return "\u00a7f"+prefix+String.format(Locale.US,"%s %.3fs %d jumps, axis: %s",state,finished?seconds:Math.max(0,tick)/20,jumps,axis);}
 public List<String> lines(double tick){List<String> visible=new ArrayList<>();for(Row row:rows)if(row.tick<=tick)visible.add(row.text);if(rows.isEmpty()){ReplayData.Frame f=data.frames.get(Math.max(0,Math.min(data.frames.size()-1,(int)tick)));visible.add(String.format(Locale.US,"\u00a7b» XYZ: \u00a7e%.4f / %.4f / %.4f",f.x,f.y,f.z));}return visible;}
}
