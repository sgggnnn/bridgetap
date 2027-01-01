import com.bridger.momentum.*;
import java.nio.file.*;
import java.util.*;
public final class IslandMaterialsRegression {
    private static void check(boolean condition,String why){if(!condition)throw new AssertionError(why);}
    public static void main(String[] args)throws Exception{
        IslandTemplate base=TestIslands.paired("Practice"),themed=base;
        String[][] theme={{"minecraft:stone","modern:polished_blackstone_bricks"},{"minecraft:cobblestone","modern:gilded_blackstone"},{"minecraft:dirt","modern:blackstone"}};
        for(String[] change:theme)themed=IslandMaterials.replace(themed,"Blackstone practice",change[0],change[1],0);
        check(base.width==themed.width&&base.height==themed.height&&base.depth==themed.depth&&base.blocks.size()==themed.blocks.size(),"New materials changed the base shape");
        check(base.anchorX==themed.anchorX&&base.anchorY==themed.anchorY&&base.anchorZ==themed.anchorZ&&themed.bothIslands,"New materials lost attachment points");
        IslandParts originalParts=new IslandParts(base),themedParts=new IslandParts(themed);
        for(int i=0;i<base.blocks.size();i++){
            IslandTemplate.Block a=base.blocks.get(i),b=themed.blocks.get(i);
            check(a.x==b.x&&a.y==b.y&&a.z==b.z&&a.part==b.part&&originalParts.finish[i]==themedParts.finish[i],"New materials moved geometry or roles");
            if(a.key.contains("pressure_plate"))check(a.key.equals(b.key)&&a.meta==b.meta,"New materials changed a pressure plate");
            if(a.key.endsWith("stairs"))check(a.key.equals(b.key)&&a.meta==b.meta,"New materials rotated an original stair");
        }
        for(String[] change:theme)check(IslandMaterials.palette(themed).contains(change[1])&&!IslandMaterials.palette(themed).contains(change[0]),"Missing new material: "+change[1]);
        IslandTemplate custom=IslandMaterials.replace(base,"Cherry islands","minecraft:stone","modern:cherry_planks",0);
        for(int i=0;i<base.blocks.size();i++){
            IslandTemplate.Block a=base.blocks.get(i),b=custom.blocks.get(i);check(a.x==b.x&&a.y==b.y&&a.z==b.z&&a.part==b.part,"Palette edit moved blocks");
            check(a.key.equals("minecraft:stone")?b.key.equals("modern:cherry_planks")&&b.meta==0:a.key.equals(b.key)&&a.meta==b.meta,"Palette edit changed another material");
        }
        Path path=Files.createTempDirectory("island-palette-").resolve("custom.btisland");try{
            custom.write(path);IslandTemplate restored=IslandTemplate.read(path);check(IslandMaterials.palette(restored).contains("modern:cherry_planks")&&restored.anchorY==base.anchorY&&restored.bothIslands,"Modern material lost on export/import");
        }finally{Files.deleteIfExists(path);Files.delete(path.getParent());}
        try{IslandMaterials.replace(base,"Invalid","missing:block","minecraft:stone",0);throw new AssertionError("Missing source accepted");}catch(IllegalArgumentException expected){}
        System.out.println("PASS: re-themed island geometry, paired roles, pressure plates, stair orientation and modern palette round-trip");
    }
}
