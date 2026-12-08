package com.bridger.momentum;
import java.awt.Desktop;
import java.net.URI;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import net.minecraft.unmapped.C_85740840;

/** Explicit privacy review before copying or exporting a prepared shared replay. */
public final class ReplayShareScreen extends BridgeScreen {
 private final C_85740840 parent;private final RunHistory.Run run;private boolean anonymize=BridgeConfig.anonymizeSharedReplays;
 private final boolean browserEntry;
 private CompletableFuture<Prepared> preparing;private CompletableFuture<Path> exporting;private Prepared prepared;private String message="";
 private CompletableFuture<String> publishing;
 private boolean openAfterPublishing;
 private String publishedLink;
 private static final class Prepared {final byte[] archive;final String code,warning;final int version;Prepared(byte[] bytes)throws IOException{archive=bytes;version=ReplayArchive.read(bytes).replay.formatVersion;String text=null,error="";try{text=ReplayShareCode.encode(bytes);}catch(IOException tooLarge){error=tooLarge.getMessage();}code=text;warning=error;}}
 public ReplayShareScreen(C_85740840 parent,RunHistory.Run run){this(parent,run,false);}
 public ReplayShareScreen(C_85740840 parent,RunHistory.Run run,boolean browserEntry){this.parent=parent;this.run=run;this.browserEntry=browserEntry;prepare();}
 private void prepare(){prepared=null;publishedLink=null;message="";final boolean hide=anonymize;preparing=CompletableFuture.supplyAsync(()->{try{return new Prepared(ReplaySharing.prepare(BridgeTracker.history(),run,hide));}catch(IOException ex){throw new CompletionException(ex);}},ReplaySharing.WORKER);}
 private void copy(){try{m_80874759(prepared.code);message="Share code copied. Paste it into your message.";}catch(RuntimeException ex){message="Clipboard unavailable. Export a file instead.";}}
 private void export(){final byte[] bytes=prepared.archive;exporting=CompletableFuture.supplyAsync(()->{try{Path file=BridgeTracker.history().exportsFolder().resolve("shared-replay-"+UUID.randomUUID()+".btreplay");Files.createDirectories(file.getParent());Files.write(file,bytes,StandardOpenOption.CREATE_NEW);return file;}catch(IOException ex){throw new CompletionException(ex);}},ReplaySharing.WORKER);}
 private void publish(boolean openBrowser){
  if(publishedLink!=null){if(openBrowser)openBrowser();else copyLink();return;}
  final byte[] bytes=prepared.archive;
  openAfterPublishing=openBrowser;
  message="Publishing replay…";
  publishing=CompletableFuture.supplyAsync(()->{
   try{return ReplayWebPublisher.publish(bytes);}
   catch(IOException ex){throw new CompletionException(ex);}
  },ReplaySharing.WORKER);
 }
 private void copyLink(){
  try{m_80874759(publishedLink);message="Lien copié. Tu peux l’envoyer à tes amis.";}
  catch(RuntimeException ex){message=publishedLink;}
 }
 private void openBrowser(){
  try{
   Desktop.getDesktop().browse(URI.create(publishedLink));
   message="Replay opened in your browser.";
  }catch(IOException|RuntimeException ex){message="Could not open the browser. Use Copy Link to open it manually.";}
 }
 @Override protected int canvasHeight(){return 550;}
 @Override protected void paint(){
  if(publishing!=null&&publishing.isDone()){
   try{publishedLink=publishing.join();if(openAfterPublishing)openBrowser();else copyLink();}catch(Exception ex){message="Publishing failed: "+ReplaySharing.error(ex);}
   publishing=null;
  }
  if(preparing!=null&&preparing.isDone()){try{prepared=preparing.join();}catch(Exception ex){message=ReplaySharing.error(ex);}preparing=null;}
  if(exporting!=null&&exporting.isDone()){try{exporting.join();message="Shared replay exported. Use Open exports to find it.";}catch(Exception ex){message=ReplaySharing.error(ex);}exporting=null;}
  header(browserEntry?"Open in Browser":"Share replay",browserEntry?"Review what will be published, then open the replay in your browser.":"Shared file, offline code or web link");button("Back",752,15,88,this::back);
  panel(20,74,820,160);clipped(run.displayName(),38,92,780,TEXT);
  label(String.format(Locale.US,"%.3fs / Axis %s / %d jumps",run.time,run.axis,run.jumps),38,121);
  clipped("Technique: "+ReplaySharing.techniques(run),38,148,780,ACCENT);
  label(prepared==null?"Preparing full replay...":"Recording v"+prepared.version+" / "+prepared.archive.length+" bytes / Code limit: 1900 characters",38,184);
  panel(20,250,820,154);text("WHAT WILL BE SHARED",38,270,ACCENT);
  label("Movement, rotations, blocks, items, inputs and world/sky context.",38,298);
  label(anonymize?"Custom name, server, date and free-text notes are removed.":"Player name, UUID, skin, run name, server, date and saved rows are included.",38,321);
  toggle("Anonymize shared replays (hide identity, server, date and notes)",anonymize,38,349,780,()->{if(publishing==null){anonymize=!anonymize;BridgeConfig.anonymizeSharedReplays=anonymize;BridgeConfig.save();prepare();}});
  text(anonymize?"Recorded player identity is removed. Your original replay is unchanged.":"Sharing includes your player identity. Turn on Anonymize to hide it.",38,384,anonymize?MUTED:ACCENT);
  boolean ready=prepared!=null&&exporting==null&&publishing==null;
  button("Copy share code",20,420,246,30,ready&&prepared.code!=null,true,this::copy);
  button("Export shared file",286,420,246,30,ready,false,this::export);
  button("Open exports",552,420,288,30,true,false,()->{try{message=BridgeFileActions.open(BridgeTracker.history().exportsFolder());}catch(Exception ex){message="Could not open exports folder.";}});
  boolean webSize=prepared!=null&&prepared.archive.length<=ReplayWebPublisher.LIMIT;
  button(publishedLink!=null?"Copy Link":"Publish and Copy Link",20,461,246,30,ready&&webSize,!browserEntry,()->publish(false));
  button(publishedLink!=null?"Open in Browser":"Publish and Open in Browser",286,461,286,30,ready&&webSize,browserEntry,()->publish(true));
  clipped(prepared!=null&&!webSize?"Web publishing is limited to 4 MiB.":"Anyone with the published link can watch and download this replay.",20,504,820,MUTED);
  footer(!message.isEmpty()?message:prepared!=null&&!prepared.warning.isEmpty()?prepared.warning:anonymize?"Identite masquee. Choisis un fichier, un code ou un lien a partager.":"Replay complet avec ton identite. Active Anonymize pour la masquer.");
 }
 @Override protected void back(){open(parent);}
}
