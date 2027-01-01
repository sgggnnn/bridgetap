import com.bridger.momentum.*;
import java.nio.file.*;
import java.util.*;
import java.lang.reflect.*;
public final class ModernIslandRegression {
    public static void main(String[] args)throws Exception{
        Field field=ModernAppearance.class.getDeclaredField("catalog");field.setAccessible(true);Object before=field.get(null);
        try{
            field.set(null,null);
            try{ModernAppearance.prepareIsland(Collections.singleton("modern:blackstone"));throw new AssertionError("Missing resources silently accepted");}catch(java.io.IOException expected){}
            ModernBlockCatalog catalog=new ModernBlockCatalog(Paths.get(args[0]));field.set(null,catalog);
            Field selected=ModernAppearance.class.getDeclaredField("selected");selected.setAccessible(true);Object placement=selected.get(null);
            List<String> palette=Arrays.asList("minecraft:stone_slab","modern:basalt","modern:blackstone","modern:gilded_blackstone","modern:polished_blackstone_bricks","modern:cracked_polished_blackstone_bricks","modern:chiseled_polished_blackstone","modern:crying_obsidian","modern:crimson_roots");
            ModernAppearance.prepareIsland(palette);
            for(String key:palette)if(IslandMaterials.modern(key))for(String texture:ModernBlockCatalog.textures(catalog.models(key)))catalog.resource("bridgetap","textures/"+texture.substring(10)+".png");
            ModernAppearance.prepareIsland(Arrays.asList("modern:cherry_planks","modern:bamboo_block","modern:amethyst_block"));
            if(!Objects.equals(placement,selected.get(null)))throw new AssertionError("Island material changed the placement appearance");
            try{ModernAppearance.prepareIsland(Collections.singleton("modern:missing_block_for_test"));throw new AssertionError("Unknown modern block accepted");}catch(java.io.IOException expected){}
            System.out.println("PASS: blackstone palette modern models/textures, multiple materials, missing-resource errors and independent placement selection");
        }finally{field.set(null,before);}
    }
}
