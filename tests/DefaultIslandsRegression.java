import com.bridger.momentum.*;
import java.nio.file.*;
import java.util.*;
public final class DefaultIslandsRegression {
 static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
 public static void main(String[] args)throws Exception{
  for(String name:new String[]{"defaults/Anniversary","defaults/Default","defaults/Fall Island","defaults/Halloween","defaults/Speedcubing","defaults/Summer","defaults/Winter","examples/Bastion"})check(DefaultIslands.class.getResource("/assets/bridgetap/islands/"+name+".btisland")==null,"Withdrawn island is still bundled: "+name);
  check(IslandLibrary.list("defaults").isEmpty(),"A fresh installation must not add any island");
  int savedBefore=IslandLibrary.list("saved").size();Path personal=IslandLibrary.save(TestIslands.paired("Personal"),"saved");byte[] original=Files.readAllBytes(personal);
  Path installed=IslandLibrary.folder("defaults").resolve("Practice.btisland");TestIslands.paired("Practice").write(installed);byte[] bytes=Files.readAllBytes(installed);
  check(IslandLibrary.list("defaults").equals(Collections.singletonList(installed))&&Arrays.equals(bytes,Files.readAllBytes(installed)),"An island installed by an earlier version must stay unchanged");
  try{IslandLibrary.delete(installed,"defaults");throw new AssertionError("Default template can be deleted");}catch(java.io.IOException expected){}
  Path copy=IslandLibrary.save(IslandTemplate.read(installed),"saved");IslandLibrary.rename(copy,"My custom default");IslandLibrary.delete(copy,"saved");check(Arrays.equals(bytes,Files.readAllBytes(installed)),"Editing a personal copy changed the installed island");
  check(Arrays.equals(original,Files.readAllBytes(personal))&&IslandLibrary.list("saved").size()==savedBefore+1,"Defaults overwrite or duplicate personal library");
  Path edited=IslandLibrary.folder("defaults").resolve("Christmas.btisland");Files.write(edited,original);IslandLibrary.list("defaults");check(Arrays.equals(original,Files.readAllBytes(edited)),"An edited Christmas island must be kept");
  if(args.length>0){Files.copy(Paths.get(args[0]),edited,StandardCopyOption.REPLACE_EXISTING);Path mine=IslandLibrary.folder("saved").resolve("Christmas.btisland");Files.copy(Paths.get(args[0]),mine);IslandLibrary.list("defaults");check(!Files.exists(edited)&&Files.exists(mine),"The withdrawn Christmas island must leave Default islands only");System.out.println("PASS: installed Christmas copy withdrawn, personal copy kept");}
  System.out.println("PASS: no bundled island, earlier local islands kept, separate personal files and editable copies");
 }
}
