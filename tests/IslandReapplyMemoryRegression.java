import com.bridger.momentum.*;
import java.nio.file.*;
import java.util.*;

public final class IslandReapplyMemoryRegression {
 static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
 static IslandTemplate island(String name){return new IslandTemplate(name,2,1,1,0,64,0,Arrays.asList(new IslandTemplate.Block(0,0,0,"minecraft:stone",0),new IslandTemplate.Block(1,0,0,"minecraft:stone",0)),0,1,0);}
 public static void main(String[] args)throws Exception{
  if(args.length>0){IslandTemplate restored=new IslandReapplyMemory(Paths.get(args[0])).load("PLAY.EXAMPLE.NET:25565");check(restored!=null&&restored.name.equals("Unsaved custom island")&&restored.blocks.size()==2,"Restart lost custom island");return;}
  Path root=Files.createTempDirectory("island-reapply-");IslandReapplyMemory first=new IslandReapplyMemory(root);
  check(first.load("play.example.net")==null,"Unexpected initial memory");
  first.remember("play.example.net",island("Unsaved custom island"));
  Process child=new ProcessBuilder(Paths.get(System.getProperty("java.home"),"bin","java").toString(),"-cp",System.getProperty("java.class.path"),"IslandReapplyMemoryRegression",root.toString()).inheritIO().start();check(child.waitFor()==0,"Fresh JVM did not restore saved island");
  IslandReapplyMemory restarted=new IslandReapplyMemory(root);check(restarted.load("other.example.net")==null,"Island leaked to another server");
  restarted.remember("other.example.net",island("Other server"));restarted.remember("play.example.net",island("Replacement"));
  check(new IslandReapplyMemory(root).load("play.example.net").name.equals("Replacement"),"Latest choice did not replace snapshot");
  check(new IslandReapplyMemory(root).load("other.example.net").name.equals("Other server"),"Replacing one server changed another");
  try(java.util.stream.Stream<Path> files=Files.list(root)){check(files.noneMatch(p->p.toString().endsWith(".part")),"Temporary file left behind");}
  System.out.println("PASS island memory survives a fresh JVM, unsaved templates, server isolation, replacement and atomic snapshot cleanup");
 }
}
