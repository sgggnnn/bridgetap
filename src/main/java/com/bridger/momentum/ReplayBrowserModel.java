package com.bridger.momentum;
import java.util.*;
/** Pure table ordering and counts; never opens recording files. */
public final class ReplayBrowserModel {
 public static Comparator<RunHistory.Run> order(int key,boolean ascending){
  Comparator<RunHistory.Run> result=key==1?Comparator.comparing(RunHistory.Run::displayName,String.CASE_INSENSITIVE_ORDER):key==2?Comparator.comparingDouble(r->r.time):key==3?Comparator.comparing(r->r.mode().label,String.CASE_INSENSITIVE_ORDER):key==4?Comparator.comparing(r->r.status):key==5?Comparator.comparingInt(r->r.jumps):Comparator.comparingLong(r->r.created);
  if(key==6||key==7){
   // Unread block counts and runs without a gain stay last in both directions.
   Comparator<RunHistory.Run> known=Comparator.comparing(r->key==6?r.blocks()<0:Double.isNaN(r.coordinates().best));
   Comparator<RunHistory.Run> value=Comparator.comparingDouble(r->key==6?r.blocks():r.coordinates().best);
   return known.thenComparing(ascending?value:value.reversed()).thenComparing(r->r.id);
  }
  if(!ascending)result=result.reversed();return result.thenComparing(r->r.id);
 }
 public static Map<String,Integer> counts(Collection<RunHistory.Run> runs,ReplayFolders folders,Set<String> trash){
  Map<String,Integer> counts=new HashMap<>();for(RunHistory.Run run:runs){if(trash.contains(run.id)){counts.merge("browser-trash",1,Integer::sum);continue;}counts.merge(ReplayFolders.ALL,1,Integer::sum);if(run.isProtected())counts.merge(ReplayFolders.SAVED,1,Integer::sum);String at=folders.folderOf(run.id);while(!at.isEmpty()){counts.merge(at,1,Integer::sum);at=folders.parentOf(at);}}return counts;
 }
 private ReplayBrowserModel(){}
}
