import com.bridger.momentum.*;
import java.nio.file.*;
import java.util.*;
public final class DefaultIslandsRegression {
 static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
 public static void main(String[] args)throws Exception{
  int savedBefore=IslandLibrary.list("saved").size();
  Path personal=IslandLibrary.save(new IslandTemplate("Winter",1,1,1,0,64,0,Collections.singletonList(new IslandTemplate.Block(0,0,0,"minecraft:stone",0))),"saved");byte[] original=Files.readAllBytes(personal);
  Path legacy=IslandLibrary.folder("defaults").resolve("Bastion.btisland"),existingImport=IslandLibrary.folder("imports").resolve("Bastion.btisland");
  Files.write(existingImport,original);
  try(java.io.InputStream in=DefaultIslandsRegression.class.getResourceAsStream("/assets/bridgetap/islands/examples/Bastion.btisland")){Files.copy(in,legacy);}
  List<Path> files=IslandLibrary.list("defaults");check(files.size()==7,"Fresh installation must include seven default islands");
  check(!Files.exists(legacy)&&Arrays.equals(original,Files.readAllBytes(existingImport))&&IslandLibrary.list("imports").size()==2,"Legacy Bastion must move to imports without overwriting an existing island");
  Map<String,Integer> expected=new HashMap<>();expected.put("Anniversary",689);expected.put("Default",715);expected.put("Fall Island",703);expected.put("Halloween",703);expected.put("Speedcubing",665);expected.put("Summer",703);expected.put("Winter",701);
  for(Path file:files){
   IslandTemplate island=IslandTemplate.read(file);check(expected.containsKey(island.name)&&expected.get(island.name)==island.blocks.size(),"Missing or altered bundled model");
   IslandParts parts=new IslandParts(island);check(island.bothIslands&&parts.paired,"Start/finish split lost");int finish=0;for(boolean end:parts.finish)if(end)finish++;check(finish>0&&finish<island.blocks.size(),"Empty start or finish island");
   try{IslandLibrary.delete(file,"defaults");throw new AssertionError("Default template can be deleted");}catch(java.io.IOException expectedFailure){}
  }
  check(Arrays.equals(original,Files.readAllBytes(personal))&&IslandLibrary.list("saved").size()==savedBefore+1,"Defaults overwrite or duplicate personal library");
  Path first=files.get(0);byte[] bytes=Files.readAllBytes(first);check(IslandLibrary.list("defaults").size()==7&&Arrays.equals(bytes,Files.readAllBytes(first)),"Refresh duplicates or rewrites defaults");
  Path copy=IslandLibrary.save(IslandTemplate.read(first),"saved");IslandLibrary.rename(copy,"My custom default");IslandLibrary.delete(copy,"saved");check(Arrays.equals(bytes,Files.readAllBytes(first)),"Editing a personal copy changed the bundled model");
  Path sameName=IslandLibrary.folder("defaults").resolve("Winter.btisland");Files.write(sameName,original);IslandLibrary.list("defaults");check(Arrays.equals(original,Files.readAllBytes(sameName)),"Existing local default file overwritten");
  Path edited=IslandLibrary.folder("defaults").resolve("Christmas.btisland");Files.write(edited,original);IslandLibrary.list("defaults");check(Arrays.equals(original,Files.readAllBytes(edited)),"An edited Christmas island must be kept");
  if(args.length>0){Files.copy(Paths.get(args[0]),edited,StandardCopyOption.REPLACE_EXISTING);Path mine=IslandLibrary.folder("saved").resolve("Christmas.btisland");Files.copy(Paths.get(args[0]),mine);IslandLibrary.list("defaults");check(!Files.exists(edited)&&Files.exists(mine),"The withdrawn Christmas island must leave Default islands only");System.out.println("PASS: installed Christmas copy withdrawn, personal copy kept");}
  System.out.println("PASS: seven bundled paired islands, fresh-install/refresh, separate personal files, protected originals and editable copies");
 }
}
