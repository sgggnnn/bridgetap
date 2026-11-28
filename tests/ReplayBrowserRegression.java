import com.bridger.momentum.*;
import java.nio.file.*;
import java.util.*;
public final class ReplayBrowserRegression {
 private static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args)throws Exception{
  Path root=Files.createTempDirectory("browser-regression-");RunHistory history=new RunHistory(root.resolve("saved"));
  history.add("SUCCESS",4,4,"Z",Collections.emptyList(),null,"mcplayhd.net");RunHistory.Run normal=history.recent().get(0);normal.observeMeasurement(new ServerMode.Measurement(true,51,0));history.rename(normal,"Normal");
  history.add("FAILED",3,3,"X",Collections.emptyList(),null,"mcplayhd.net");RunHistory.Run shortRun=history.recent().get(0);shortRun.observeMeasurement(new ServerMode.Measurement(true,28,3));history.rename(shortRun,"Short");
  List<RunHistory.Run> rows=new ArrayList<>(history.saved());for(int key=0;key<4;key++){rows.sort(ReplayBrowserModel.order(key,true));List<String> forward=new ArrayList<>();for(RunHistory.Run r:rows)forward.add(r.id);rows.sort(ReplayBrowserModel.order(key,false));check(!rows.get(0).id.equals(forward.get(0)),"Sort column did not reverse: "+key);}
  ReplayFolders folders=new ReplayFolders(root.resolve("folders.properties"));String id=folders.create("Training");folders.move(normal.id,id);Map<String,Integer> counts=ReplayBrowserModel.counts(rows,folders,Collections.emptySet());check(counts.get(ReplayFolders.ALL)==2&&counts.get(id)==1&&counts.get(ReplayFolders.SAVED)==2,"Folder counts are wrong");
  byte[] source=Files.readAllBytes(root.resolve("saved").resolve(normal.id+".properties"));ReplayBrowserPreferences p=new ReplayBrowserPreferences(root.resolve("browser.properties"));p.folder=id;p.search="Normal";p.sort=3;p.ascending=true;p.status="SUCCESS";p.source="LOCAL";p.mode="NORMAL";p.trash.add(normal.id);p.changed();p.flush();
  ReplayBrowserPreferences restored=new ReplayBrowserPreferences(root.resolve("browser.properties"));check(restored.folder.equals(id)&&restored.search.equals("Normal")&&restored.sort==3&&restored.ascending&&restored.status.equals("SUCCESS")&&restored.trash.contains(normal.id),"Browser state did not persist");
  check(Arrays.equals(source,Files.readAllBytes(root.resolve("saved").resolve(normal.id+".properties"))),"Library Trash rewrote source replay metadata");counts=ReplayBrowserModel.counts(rows,folders,restored.trash);check(counts.get(ReplayFolders.ALL)==1&&counts.get("browser-trash")==1,"Trash counts wrong");
  restored.trash.clear();restored.changed();restored.flush();check(!new ReplayBrowserPreferences(root.resolve("browser.properties")).trash.contains(normal.id),"Restore did not persist");
  System.out.println("PASS: all-column stable sorting, folder counts, browser preferences and reversible source-preserving Trash");
 }
}
