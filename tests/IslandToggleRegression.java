import com.bridger.momentum.*;
import java.nio.file.*;
import java.util.*;

public final class IslandToggleRegression {
 static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
 static IslandTemplate island(String name){return new IslandTemplate(name,1,1,1,0,64,0,Arrays.asList(new IslandTemplate.Block(0,0,0,"minecraft:stone",0)),0,1,0);}
 static final class Scene implements IslandToggle.Scene{
  IslandToggle owner;IslandTemplate shown;Path file;String failure;int applied;
  public boolean enabled(){return shown!=null;}
  public void remove(){shown=null;}
  public String apply(IslandTemplate template,Path source){applied++;if(failure!=null)return failure;shown=template;file=source;owner.placed(template,source);return null;}
 }
 static Scene scene(Path root){Scene scene=new Scene();scene.owner=new IslandToggle(root,scene);return scene;}
 public static void main(String[] args)throws Exception{
  Path root=Files.createTempDirectory("island-toggle-");Scene s=scene(root);
  check(s.owner.press().contains("Choose an island")&&s.applied==0&&!s.owner.hidden(),"First press without an island must explain what to do");
  Path source=Paths.get("winter.btisland");IslandTemplate winter=island("Winter");s.shown=winter;s.owner.placed(winter,source);
  s.owner.press();check(s.shown==null&&s.owner.hidden(),"Press did not remove the island or pause automatic placement");
  check(s.owner.press().contains("Winter")&&s.shown==winter&&source.equals(s.file)&&!s.owner.hidden(),"Second press did not restore the same island");
  s.owner.press();s.failure="No start island";check(s.owner.press().equals("No start island")&&s.shown==null&&s.owner.hidden(),"Failed placement lost the reason or resumed automatic placement");
  s.failure=null;s.owner.press();check(s.shown==winter,"Press after a failure did not retry");
  s.shown=null;check(!s.owner.hidden(),"Leaving a world must not pause automatic placement");s.owner.press();check(s.shown==winter,"Island not applied in the next world");
  IslandTemplate halloween=island("Halloween");s.shown=halloween;s.owner.placed(halloween,null);s.owner.press();s.owner.press();check(s.shown==halloween,"Shortcut kept an older island");
  s.owner.press();s.owner.resume();check(!s.owner.hidden(),"Automatic options did not resume placement");
  Scene restarted=scene(root);restarted.owner.press();check(restarted.shown!=null&&restarted.shown.name.equals("Halloween"),"Last island lost after a restart");
  System.out.println("PASS island shortcut applies, removes, retries, follows the latest island and survives a restart");
 }
}
