import com.bridger.momentum.*;
import java.nio.file.*;
import java.util.*;
public final class IslandMaterialsRegression {
    private static void check(boolean condition,String why){if(!condition)throw new AssertionError(why);}
    private static IslandTemplate bundled(String name)throws Exception{
        Path file=Files.createTempFile("island-material-",".btisland");try(java.io.InputStream in=IslandMaterialsRegression.class.getResourceAsStream("/assets/bridgetap/islands/"+(name.equals("Bastion")?"examples/":"defaults/")+name+".btisland")){Files.copy(in,file,StandardCopyOption.REPLACE_EXISTING);return IslandTemplate.read(file);}finally{Files.deleteIfExists(file);}
    }
    public static void main(String[] args)throws Exception{
        IslandTemplate base=bundled("Default"),bastion=bundled("Bastion");
        check(base.width==bastion.width&&base.height==bastion.height&&base.depth==bastion.depth&&base.blocks.size()==bastion.blocks.size(),"Bastion changed the base shape");
        check(base.anchorX==bastion.anchorX&&base.anchorY==bastion.anchorY&&base.anchorZ==bastion.anchorZ&&bastion.bothIslands,"Bastion lost attachment points");
        IslandParts originalParts=new IslandParts(base),bastionParts=new IslandParts(bastion);
        for(int i=0;i<base.blocks.size();i++){
            IslandTemplate.Block a=base.blocks.get(i),b=bastion.blocks.get(i);
            check(a.x==b.x&&a.y==b.y&&a.z==b.z&&a.part==b.part&&originalParts.finish[i]==bastionParts.finish[i],"Bastion moved geometry or roles");
            if(a.key.contains("pressure_plate"))check(a.key.equals(b.key)&&a.meta==b.meta,"Bastion changed a pressure plate");
            if(a.key.endsWith("stairs"))check(a.meta==b.meta,"Bastion rotated an original stair");
        }
        check(IslandMaterials.palette(bastion).contains("modern:polished_blackstone_bricks")&&IslandMaterials.palette(bastion).contains("modern:gilded_blackstone"),"Bastion lacks its modern palette");
        IslandTemplate custom=IslandMaterials.replace(base,"Cherry islands","minecraft:stone","modern:cherry_planks",0);
        for(int i=0;i<base.blocks.size();i++){
            IslandTemplate.Block a=base.blocks.get(i),b=custom.blocks.get(i);check(a.x==b.x&&a.y==b.y&&a.z==b.z&&a.part==b.part,"Palette edit moved blocks");
            check(a.key.equals("minecraft:stone")?b.key.equals("modern:cherry_planks")&&b.meta==0:a.key.equals(b.key)&&a.meta==b.meta,"Palette edit changed another material");
        }
        Path path=Files.createTempDirectory("island-palette-").resolve("custom.btisland");try{
            custom.write(path);IslandTemplate restored=IslandTemplate.read(path);check(IslandMaterials.palette(restored).contains("modern:cherry_planks")&&restored.anchorY==base.anchorY&&restored.bothIslands,"Modern material lost on export/import");
        }finally{Files.deleteIfExists(path);Files.delete(path.getParent());}
        try{IslandMaterials.replace(base,"Invalid","missing:block","minecraft:stone",0);throw new AssertionError("Missing source accepted");}catch(IllegalArgumentException expected){}
        System.out.println("PASS: Bastion geometry, paired roles, pressure plates, stair orientation and modern palette round-trip");
    }
}
