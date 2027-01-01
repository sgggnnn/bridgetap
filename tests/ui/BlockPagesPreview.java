import com.bridger.momentum.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/** The block grid and its pages, with the real block registry. args: Minecraft 1.8.9 JAR, optional 26.2 client JAR */
public final class BlockPagesPreview {
 private static BufferedImage font;
 private static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 private static Object get(Object owner,String name)throws Exception{for(Class<?> c=owner instanceof Class?(Class<?>)owner:owner.getClass();;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(owner);}catch(NoSuchFieldException up){}}
 private static void set(Object owner,String name,Object value)throws Exception{for(Class<?> c=owner instanceof Class?(Class<?>)owner:owner.getClass();;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);f.set(owner,value);return;}catch(NoSuchFieldException up){}}
 private static void draw(BridgeScreen screen){screen.drawPreview(new UiPreview(font),-10,-10);}
 private static void save(BridgeScreen screen,String name)throws Exception{UiPreview canvas=new UiPreview(font,!UiTheme.pixel(),800,516);screen.drawPreview(canvas,-10,-10);Method save=UiPreview.class.getDeclaredMethod("save",String.class);save.setAccessible(true);save.invoke(canvas,name);}
 /** Clicks the slot of the grid that shows the first result of a search. */
 private static void pick(BridgeScreen screen,String search)throws Exception{Object picker=get(screen,"picker");set(picker,"search",search);draw(screen);screen.clickPreview((Integer)get(picker,"left")+12,(Integer)get(picker,"top")+12,0);set(picker,"search","");draw(screen);}
 private static List<?> list(int category,int version,String search)throws Exception{Method m=Class.forName("com.bridger.momentum.BlockList").getDeclaredMethod("list",int.class,int.class,String.class);m.setAccessible(true);List<Object> found=new ArrayList<>((List<?>)m.invoke(null,category,version,search));found.removeIf(Objects::isNull);return found;}
 private static int count(IslandTemplate island,String key,int meta){int n=0;for(IslandTemplate.Block b:island.blocks)if(b.key.equals(key)&&b.meta==meta)n++;return n;}
 public static void main(String[] args)throws Exception{
  net.minecraft.unmapped.C_32220415.m_84022598();UiPreview.textureArchive=args[0];try(ZipFile zip=new ZipFile(args[0])){font=ImageIO.read(zip.getInputStream(zip.getEntry("assets/minecraft/textures/font/ascii.png")));}
  boolean modern=args.length>1;if(modern){Files.createDirectories(Paths.get("config/bridgetap/modern-blocks"));Files.copy(Paths.get(args[1]),Paths.get("config/bridgetap/modern-blocks/client-26.2.jar"),StandardCopyOption.REPLACE_EXISTING);set(ModernAppearance.class,"catalog",new ModernBlockCatalog(Paths.get("config/bridgetap/modern-blocks/client-26.2.jar")));}

  // Every block of the list exists in the game, has a name of its own and belongs to one tab.
  List<?> all=list(0,0,"");Set<String> names=new HashSet<>(),ids=new HashSet<>();for(Object block:all){check(names.add(get(block,"name")+"/"+get(block,"modern")),"Two blocks are called "+get(block,"name"));check(ids.add((String)get(block,"id")),"Block listed twice: "+get(block,"id"));}
  int grouped=0;for(int i=1;i<7;i++)grouped+=list(i,0,"").size();check(grouped==all.size(),"The tabs do not hold every block: "+grouped+" / "+all.size());
  List<?> old=list(0,1,"");check(old.size()>280,"Too few 1.8.9 blocks: "+old.size());for(Object block:old){PlacementAppearance.apply((String)get(block,"key"),(Integer)get(block,"meta"),true);check(PlacementAppearance.block().equals(get(block,"key"))&&PlacementAppearance.metadata()==(Integer)get(block,"meta"),"Cannot place "+get(block,"id"));}
  check(get(list(0,0,"red wool").get(0),"id").equals("minecraft:wool:14")&&get(list(0,1,"wool red").get(0),"id").equals("minecraft:wool:14"),"Search misses red wool");check(list(0,2,"").isEmpty()!=modern,"Wrong 26.2 list");

  PlacementAppearance.apply("minecraft:glass",0,false);PlacementAppearanceScreen placed=new PlacementAppearanceScreen(null);pick(placed,"red wool");check(PlacementAppearance.enabled()&&PlacementAppearance.block().equals("minecraft:wool")&&PlacementAppearance.metadata()==14,"One click did not apply the block");
  save(placed,"placed-blocks");UiPreview.Labels.click(placed,font,"Normal block");check(!PlacementAppearance.enabled()&&PlacementAppearance.metadata()==14,"Normal block did not turn the look off");UiPreview.Labels.click(placed,font,"Change my blocks");check(PlacementAppearance.enabled(),"The switch forgot the block");
  pick(placed,"bookshelf");check(Files.readAllLines(Paths.get("config/bridgetap/recent-blocks.txt")).get(0).equals("minecraft:bookshelf:0"),"The last block is not remembered");UiPreview.Labels.click(placed,font,"Random block");check(AttemptRandomizer.blocks(),"Random block did not turn on");UiPreview.Labels.click(placed,font,"Random block");check(!AttemptRandomizer.blocks(),"Random block did not turn off");
  for(ThemeManager.Appearance style:ThemeManager.Appearance.values()){ThemeManager.local().set(ThemeManager.Settings.defaults().appearance(style));placed.drawPreview(new UiPreview(font,!UiTheme.pixel(),800,516),300,200);}ThemeManager.local().set(ThemeManager.Settings.defaults());

  Path sample=Files.createTempFile("island-",".btisland");IslandTemplate island;try(java.io.InputStream in=BlockPagesPreview.class.getResourceAsStream("/assets/bridgetap/islands/defaults/Default.btisland")){Files.copy(in,sample,StandardCopyOption.REPLACE_EXISTING);island=IslandTemplate.read(sample);}finally{Files.deleteIfExists(sample);}
  IslandMaterialsScreen screen=new IslandMaterialsScreen(new IslandScreen(null),island);draw(screen);Object from=get(screen,"from");int amount=(Integer)((Map<?,?>)get(screen,"kinds")).get(from),before=count(island,"minecraft:wool",14);
  pick(screen,"red wool");IslandTemplate edited=(IslandTemplate)get(screen,"island");check(count(edited,"minecraft:wool",14)==before+amount&&edited.blocks.size()==island.blocks.size(),"The block was not replaced");
  pick(screen,"bookshelf");edited=(IslandTemplate)get(screen,"island");check(count(edited,"minecraft:bookshelf",0)==amount&&count(edited,"minecraft:wool",14)==before,"A second choice must replace the same blocks");check(((Deque<?>)get(screen,"undo")).size()==1,"One change must be one step back");
  if(modern){pick(screen,"prismarine bricks");check(!((IslandTemplate)get(screen,"island")).blocks.isEmpty(),"A 26.2 block broke the island");}save(screen,"island-blocks");
  int files=IslandLibrary.list("saved").size();UiPreview.Labels.click(screen,font,"Save as new island");check(IslandLibrary.list("saved").size()==files+1,"The new island was not saved");
  UiPreview.Labels.click(screen,font,"Undo");check(((IslandTemplate)get(screen,"island")).blocks.size()==island.blocks.size()&&get(screen,"island")==island,"Undo did not bring the island back");pick(screen,"bookshelf");UiPreview.Labels.click(screen,font,"Original block");check(get(screen,"island")==island,"Original block did not bring the block back");
  pick(screen,"bookshelf");UiPreview.Labels.click(screen,font,"Reset the island");check(get(screen,"island")==island&&((Deque<?>)get(screen,"undo")).isEmpty(),"Reset kept a change");
  System.out.println("PASS: "+all.size()+" blocks with their own names, "+old.size()+" accepted by the game, one-click placed blocks, recent blocks and island blocks with undo");System.exit(0);
 }
}
