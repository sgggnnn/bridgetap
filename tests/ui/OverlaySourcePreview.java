import com.bridger.momentum.*;
import java.nio.file.*;import java.util.*;import java.util.concurrent.*;import java.awt.image.BufferedImage;import javax.imageio.ImageIO;import java.util.zip.*;import java.io.*;
/** Exercise the actual screen's automatic source choice, async preview and recolor controls. */
public final class OverlaySourcePreview {
 static java.lang.reflect.Field field(String n)throws Exception{java.lang.reflect.Field f=SkyOverlayScreen.class.getDeclaredField(n);f.setAccessible(true);return f;}
 static void check(boolean b,String text){if(!b)throw new AssertionError(text);}
 static void update(SkyOverlayScreen screen,String name)throws Exception{java.lang.reflect.Method m=SkyOverlayScreen.class.getDeclaredMethod(name);m.setAccessible(true);m.invoke(screen);}
 static void awaitPreview(SkyOverlayScreen screen)throws Exception{
  Thread.sleep(140);update(screen,"updatePreview");CompletableFuture<?> work=(CompletableFuture<?>)field("previewWork").get(screen);check(work!=null,"Preview was not scheduled");work.get(20,TimeUnit.SECONDS);update(screen,"updatePreview");check(field("preview").get(screen)!=null,"Preview failed: "+field("previewStatus").get(screen));
 }
 public static void main(String[] args)throws Exception{
  Path root=Files.createTempDirectory("overlay-browser");BufferedImage image=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);for(int y=0;y<16;y++)for(int x=0;x<16;x++)image.setRGB(x,y,0xFFFF0000);ByteArrayOutputStream bytes=new ByteArrayOutputStream();ImageIO.write(image,"png",bytes);
  for(boolean sandstone:new boolean[]{false,true}){
   Path zip=root.resolve(sandstone?"sandstone.zip":"sky.zip");try(ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(zip))){out.putNextEntry(new ZipEntry(sandstone?"assets/minecraft/textures/blocks/sandstone_normal.png":"assets/minecraft/mcpatcher/sky/world0/cloud.png"));out.write(bytes.toByteArray());out.closeEntry();}
   SkyOverlayScreen screen=new SkyOverlayScreen(null,sandstone);
   List<SkyOverlayCreator.PackEntry> packs=(List<SkyOverlayCreator.PackEntry>)field("allPacks").get(screen);
   packs.add(new SkyOverlayCreator.PackEntry("Unrelated active font pack",root.resolve("font.zip").toFile(),true));
   packs.add(new SkyOverlayCreator.PackEntry("Compatible source",zip.toFile(),false,zip.getFileName().toString(),"Skies"));
   Map<File,Integer> inventory=new HashMap<>();inventory.put(zip.toFile(),OverlayRecolor.textures(zip.toFile(),sandstone,true).size());
   field("compatibleWork").set(screen,CompletableFuture.completedFuture(inventory));update(screen,"finishSources");
   check(((SkyOverlayCreator.PackEntry)field("selectedPack").get(screen)).file.equals(zip.toFile()),"Selected an unrelated pack");
   check(((List<?>)field("filteredPacks").get(screen)).size()==1,"Unsupported packs remain selectable");
   awaitPreview(screen);OverlayRecolor.Preview original=(OverlayRecolor.Preview)field("preview").get(screen);check(original.original.getRGB(0,0)==0xFFFF0000,"Wrong preview source");
   field("recolorEnabled").setBoolean(screen,true);field("recolorColor").setInt(screen,0x00FF00);update(screen,"previewChanged");awaitPreview(screen);
   OverlayRecolor.Preview colored=(OverlayRecolor.Preview)field("preview").get(screen);check(colored.colored.getRGB(0,0)==0xFF00FF00,"Recolor not applied by screen");check(colored.original==original.original,"Recolor reloaded original");
  }
  System.out.println("PASS: actual sky/sandstone screens choose a compatible source, hide unrelated packs and show asynchronous recolors");
 }
}
