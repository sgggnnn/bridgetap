package com.bridger.momentum;
import net.minecraft.unmapped.C_85740840;
public final class ReplayStorageScreen extends BridgeScreen {
 private final C_85740840 parent;private String error="";private long version=-1;private int total,automatic;
 private String recentText,automaticText;private boolean confirming,nextDisk,nextDelete;private int nextLimit;
 public ReplayStorageScreen(C_85740840 parent){this.parent=parent;recentText=String.valueOf(ReplayStorage.recentLimit());automaticText=String.valueOf(ReplayStorage.limit()>0?ReplayStorage.limit():100);}
 @Override protected void paint(){RunHistory history=BridgeTracker.history();long observed=history.catalogVersion();java.util.List<RunHistory.Run> saved=history.savedCached();if(version!=observed){version=observed;total=saved.size();automatic=0;for(RunHistory.Run run:saved)try{if(!run.isProtected()&&!run.isImported()&&!history.isFavorite(run))automatic++;}catch(Exception ignored){}}
  header("Replay storage","Choose how many replays to keep, and where");button("Back",696,15,144,this::back);
  boolean disk=ReplayStorage.recentDisk(),remove=ReplayStorage.recentAutoDelete();int recent=history.recent().size();
  panel(20,66,820,166);text("RECENT REPLAYS",40,80,TEXT);label(recent+" kept now",700,80);
  String[] places={"On disk - kept after closing the game","In memory only - cleared when the game closes"};dropdown("recent-place",places[disk?0:1],places,disk?0:1,40,102,778,i->request(i==0,remove,ReplayStorage.recentLimit()));
  toggle("Automatically delete the oldest recent replays",remove,40,138,778,()->{if(disk)request(true,!remove,ReplayStorage.recentLimit());else error="Memory needs a limit. Choose On disk to keep everything.";});
  if(remove){label("Recent replays to keep (1 to "+ReplayStorage.MAX_RECENT+")",40,176);number("recent-limit",recentText,560,170,value->recentText=value);
   int value=parse(recentText,ReplayStorage.MAX_RECENT);button("Apply",698,170,120,26,value>0&&value!=ReplayStorage.recentLimit(),true,()->request(disk,true,value));}
  else label("Every recent replay is kept on disk until you turn this on again.",40,176);
  label("Saved, pinned and imported replays are never deleted by this limit.",40,208);
  panel(20,242,820,214);text("AUTOMATIC SAVES TO THE LIBRARY",40,256,TEXT);label(history.loadingSaved()?"Loading library...":total+" saved / "+automatic+" automatic",600,256);
  String[] modes={"Off - save the ones you want yourself","Auto-save successful runs","Auto-save all runs"};dropdown("auto-save",modes[ReplayStorage.mode()],modes,ReplayStorage.mode(),40,278,778,ReplayStorage::mode);
  boolean archive=ReplayStorage.limit()>0;toggle("Move the oldest automatic saves to the archive",archive,40,314,778,()->ReplayStorage.limit(archive?0:Math.max(1,parse(automaticText,ReplayStorage.MAX_AUTOMATIC))));
  if(archive){label("Automatic saves to keep in the library",40,352);number("automatic-limit",automaticText,560,346,value->automaticText=value);
   int value=parse(automaticText,ReplayStorage.MAX_AUTOMATIC);button("Apply",698,346,120,26,value>0&&value!=ReplayStorage.limit(),true,()->ReplayStorage.limit(value));}
  else label("Automatic saves are never archived.",40,352);
  button(ReplayStorage.archiving()?"Archiving...":"Archive older automatic saves now",40,386,480,28,archive&&!ReplayStorage.archiving(),false,false,archive?"":"Turn the archive on first",()->ReplayStorage.archive(history));button("Open archive",536,386,282,28,true,false,()->{try{error=BridgeFileActions.open(history.archiveFolder());}catch(Exception ex){error=ex.getMessage();}});
  label("The archive only moves files. Nothing is deleted.",40,430);
  footer(error.isEmpty()?ReplayStorage.message():error);
  if(confirming)confirmation(recent);
 }
 private void number(String id,String value,int x,int y,java.util.function.Consumer<String> change){input(id,value,"Number",x,y,126,6,typed->change.accept(typed.replaceAll("[^0-9]","")));}
 private static int parse(String value,int max){try{int number=Integer.parseInt(value);return number>max?-1:number;}catch(NumberFormatException empty){return -1;}}
 /** Ask first whenever a change would delete replays that exist now. */
 private void request(boolean disk,boolean remove,int limit){error="";nextDisk=disk;nextDelete=!disk||remove;nextLimit=limit;focus="";if(nextDelete&&BridgeTracker.history().recent().size()>limit)confirming=true;else apply();}
 private void apply(){confirming=false;ReplayStorage.recent(BridgeTracker.history(),nextDisk,nextDelete,nextLimit);recentText=String.valueOf(ReplayStorage.recentLimit());}
 private void confirmation(int recent){
  suppressTooltips();rect(0,0,WIDTH,HEIGHT,UiTheme.alpha(0x05080F,.65));region(0,0,WIDTH,HEIGHT,()->{});panel(210,170,440,150);
  int count=Math.max(0,recent-nextLimit);text("Delete "+count+" older recent replay"+(count==1?"":"s")+"?",232,192,TEXT);label("Only the newest "+nextLimit+" stay in Recent. This cannot be undone.",232,222);label("Replays you saved or pinned are kept.",232,242);
  button("Cancel",232,274,190,28,true,false,()->confirming=false);dangerButton("Delete",438,274,190,28,true,"",this::apply);
 }
 @Override protected boolean escapeModal(){if(confirming){confirming=false;return true;}if(!focus.isEmpty()){focus="";return true;}return false;}
 @Override protected void back(){open(parent);}
}
