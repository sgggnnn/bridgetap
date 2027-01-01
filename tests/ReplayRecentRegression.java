import com.bridger.momentum.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Recent replays: exact limit, no limit, restart, and nothing deleted that the player saved. */
public final class ReplayRecentRegression {
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    static ReplayData recording(){return new ReplayData(Arrays.asList(new ReplayData.Frame(1,65,1),new ReplayData.Frame(2,65,1)),Arrays.asList(new ReplayData.Block(1,64,1,24,0,0,true),new ReplayData.Block(2,64,1,24,0,1,true),new ReplayData.Block(3,64,1,24,0,0,false)),false);}
    static void add(RunHistory history,int count)throws Exception{for(int i=0;i<count;i++){history.add(i%2==0?"SUCCESS":"FAILED",3+i,4,"Z",Collections.singletonList("Tap Speed #1: .500 +.010 (9t)"),recording(),"example.net");history.syncRecent();Thread.sleep(2);}}
    static long files(Path folder)throws IOException{if(!Files.isDirectory(folder))return 0;try(java.util.stream.Stream<Path> found=Files.list(folder)){return found.count();}}
    static void drain()throws Exception{java.lang.reflect.Field field=ReplayStorage.class.getDeclaredField("IO");field.setAccessible(true);((java.util.concurrent.ExecutorService)field.get(null)).submit(()->{}).get(10,java.util.concurrent.TimeUnit.SECONDS);}
    public static void main(String[] args)throws Exception{
        Path root=Files.createTempDirectory("recent-"),saved=root.resolve("saved");RunHistory history=new RunHistory(saved);
        add(history,3);check(files(history.recentFolder())==0,"Memory storage wrote recent files");

        history.recentPolicy(0,true);history.syncRecent();check(files(history.recentFolder())==6,"Switching to disk did not keep the runs already in memory");
        add(history,37);check(history.recent().size()==40&&files(history.recentFolder())==80,"Without auto-delete every recent replay must stay");
        int loaded=0;for(RunHistory.Run run:history.recent()){if(run.replay!=null)loaded++;check(run.blocks()==2,"Placed block count lost");check(history.hasReplay(run)&&history.replay(run).frames.size()==2,"A recent recording cannot be read back");}
        check(loaded<=10,"Unlimited recents kept every recording in memory: "+loaded);check(history.saved().isEmpty(),"Recent storage filled the saved library");

        RunHistory restarted=new RunHistory(saved);restarted.recentPolicy(0,true);restarted.add("SUCCESS",99,1,"Z",Collections.emptyList(),recording(),"example.net");restarted.syncRecent();
        List<RunHistory.Run> back=restarted.recent();check(back.size()==41&&back.get(0).time==99&&back.get(1).id.equals(history.recent().get(0).id),"Recents did not survive a restart in date order");
        check(restarted.replay(back.get(30)).blocks.size()==3&&back.get(30).blocks()==2,"A restarted recent lost its recording");

        // Keep old runs through every way of protecting them, then lower the limit.
        RunHistory.Run manual=back.get(20),pinned=back.get(21),named=back.get(22),lost=back.get(23);restarted.save(manual);restarted.toggleFavorite(pinned);restarted.rename(named,"My run");
        restarted.recentPolicy(7,true);restarted.syncRecent();check(restarted.recent().size()==7&&files(restarted.recentFolder())==14,"The exact limit was not applied: "+files(restarted.recentFolder()));
        for(RunHistory.Run kept:Arrays.asList(manual,pinned,named))check(restarted.replay(kept)!=null&&Files.isRegularFile(saved.resolve(kept.id+".btr")),"The limit removed a saved recording");
        check(restarted.replay(lost)==null&&!restarted.hasReplay(lost),"A removed recent still claims a recording");
        add(restarted,5);check(restarted.recent().size()==7&&files(restarted.recentFolder())==14,"New runs did not rotate the oldest ones");

        RunHistory.Run shown=restarted.recent().get(0);restarted.save(shown);restarted.rename(shown,"Renamed");RunHistory again=new RunHistory(saved);again.recentPolicy(7,true);again.syncRecent();
        RunHistory.Run reread=again.recent().get(0);check(reread.id.equals(shown.id)&&reread.isProtected()&&reread.name().equals("Renamed"),"A saved recent lost its name or protection after a restart");

        RunHistory memory=new RunHistory(saved);memory.recentPolicy(7,false);memory.syncRecent();check(memory.recent().isEmpty()&&files(memory.recentFolder())==14,"Memory storage must leave existing files alone");
        Files.write(again.recentFolder().resolve(UUID.randomUUID()+".properties"),"broken".getBytes("UTF-8"));RunHistory damaged=new RunHistory(saved);damaged.recentPolicy(0,true);damaged.syncRecent();check(damaged.recent().size()==7,"One damaged file hid the other recents");

        // Archiving the automatic library must not empty the recent list.
        for(RunHistory.Run run:again.recent())again.saveAutomatic(run);again.saved();again.archiveAutomatic(0);check(again.recent().size()==7,"Archiving removed recent replays");for(RunHistory.Run run:again.recent())check(again.replay(run)!=null,"Archiving broke a recent recording");

        check(ReplayStorage.recentDisk()&&ReplayStorage.recentAutoDelete()&&ReplayStorage.recentLimit()==100,"Unexpected default storage");
        RunHistory live=ReplayStorage.attach(new RunHistory(root.resolve("live").resolve("saved")));ReplayStorage.recent(live,true,true,37);drain();
        for(int i=0;i<60;i++){live.add("FAILED",i,1,"Z",Collections.emptyList(),recording(),"");ReplayStorage.completed(live,live.recent().get(0));if(i%8==7)drain();}drain();check(live.recent().size()==37&&files(live.recentFolder())==74,"The configured limit is not used by the game callback");
        ReplayStorage.recent(live,true,false,37);for(int i=0;i<30;i++){live.add("FAILED",i,1,"Z",Collections.emptyList(),recording(),"");ReplayStorage.completed(live,live.recent().get(0));if(i%8==7)drain();}drain();check(live.recent().size()==67,"Turning auto-delete off still removed a replay");
        Properties stored=new Properties();try(InputStream in=Files.newInputStream(Paths.get("config/bridgetap/replay-storage.properties"))){stored.load(in);}check("false".equals(stored.getProperty("recentAutoDelete"))&&"37".equals(stored.getProperty("recentLimit"))&&"disk".equals(stored.getProperty("recentStorage")),"Storage choices were not saved");
        ReplayStorage.recent(live,false,false,50);check(ReplayStorage.recentAutoDelete(),"Memory storage must keep a limit");
        ReplayStorage.limit(0);check(ReplayStorage.limit()==0,"The automatic archive cannot be turned off");ReplayStorage.limit(137);check(ReplayStorage.limit()==137,"The automatic limit is not exact");
        System.out.println("PASS: recent replays on disk, exact and unlimited retention, restart, light memory, protected runs, archive independence and saved settings");
    }
}
