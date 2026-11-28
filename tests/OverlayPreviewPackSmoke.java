import com.bridger.momentum.*;import java.io.*;import java.nio.file.*;import java.nio.charset.StandardCharsets;import java.util.*;
/** Optional local-pack smoke test: reads only, writes no resource packs. */
public final class OverlayPreviewPackSmoke {
 public static void main(String[] args)throws Exception{
  int packs=0,layers=0;for(String path:Files.readAllLines(Paths.get(args[0]),StandardCharsets.UTF_8)){
   if(path.trim().isEmpty())continue;boolean sandstone=path.startsWith("sandstone\t");if(sandstone)path=path.substring(10);File pack=new File(path);if(OverlayRecolor.textures(pack,sandstone,true).isEmpty())throw new AssertionError("Compatible source not indexed: "+pack.getName());OverlayRecolor.Preview first=OverlayRecolor.preview(pack,sandstone,true,0,new OverlayRecolor.Settings(true,120,130,110));
   for(int i=0;i<Math.min(4,first.total);i++){
    OverlayRecolor.Preview p=i==0?first:OverlayRecolor.preview(pack,sandstone,true,i,OverlayRecolor.Settings.original());
    if(p.original.getWidth()>512||p.original.getHeight()>256)throw new AssertionError("Unbounded thumbnail");
    OverlayRecolor.Preview next=OverlayRecolor.recolor(p,new OverlayRecolor.Settings(true,-70,80,90));if(next.original!=p.original)throw new AssertionError("Color changes reread source instead of reusing the thumbnail");layers++;
   }packs++;
  }
  if(packs==0)throw new AssertionError("No pack fixtures supplied");System.out.println("PASS: "+packs+" real sky/sandstone packs / "+layers+" layers preview and recolor under a bounded heap; no pack written");
 }
}
