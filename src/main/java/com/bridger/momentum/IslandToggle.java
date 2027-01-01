package com.bridger.momentum;

import java.io.IOException;
import java.nio.file.*;

/** One shortcut: automatically apply the last placed island, or remove the current one. */
public final class IslandToggle {
 public interface Scene{
  boolean enabled();
  void remove();
  /** Returns null once placed, otherwise the reason. A failed attempt leaves nothing displayed. */
  String apply(IslandTemplate template,Path file);
 }
 private static final String LAST="last";
 private static final IslandToggle LOCAL=new IslandToggle(Paths.get("config","bridgetap","island-toggle"),new Scene(){
  public boolean enabled(){return IslandOverlay.enabled();}
  public void remove(){IslandOverlay.disable();}
  public String apply(IslandTemplate template,Path file){
   String reason;
   try{if(IslandOverlay.applyAutomatically(template,file))return null;reason=IslandOverlay.autoStatus();}
   catch(IllegalArgumentException ex){reason=ex.getMessage();}
   if(IslandOverlay.previewing())IslandOverlay.cancel();
   return reason==null||reason.isEmpty()?"No start island detected here":reason;
  }
 });
 public static IslandToggle local(){return LOCAL;}

 private final IslandReapplyMemory memory;private final Scene scene;
 private IslandTemplate last;private Path lastFile;private boolean hidden;
 public IslandToggle(Path folder,Scene scene){memory=new IslandReapplyMemory(folder);this.scene=scene;}
 /** True after the shortcut removed the island: automatic placement waits for the next press. */
 public boolean hidden(){return hidden;}
 public void resume(){hidden=false;}
 public void placed(IslandTemplate template,Path file){
  hidden=false;lastFile=file;if(template==last)return;last=template;
  try{memory.remember(LAST,template);}catch(IOException ex){System.err.println("[BridgeTap] Island shortcut: "+ex.getMessage());}
 }
 /** Returns the chat feedback for this press. */
 public String press(){
  if(scene.enabled()){scene.remove();hidden=true;return "Island removed.";}
  if(last==null)try{last=memory.load(LAST);}catch(IOException ex){return "Could not load the last island: "+ex.getMessage();}
  if(last==null)return "Choose an island in Islands & blocks and click Place island first.";
  String reason=scene.apply(last,lastFile);if(reason!=null)return reason;
  hidden=false;return "Island applied: "+last.name;
 }
}
