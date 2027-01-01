import com.bridger.momentum.IslandTemplate;
import java.util.*;

/** Plain paired scenery made for the tests. The mod bundles no island. */
public final class TestIslands {
    public static final int ROW=4,DECK=11;
    private TestIslands(){}
    /** Untagged start and finish platforms, side posts and a start anchor inside the empty corridor. */
    public static IslandTemplate paired(String name){
        List<IslandTemplate.Block> blocks=new ArrayList<>();platform(blocks,0,DECK);platform(blocks,34,DECK+2);
        for(int x=ROW-1;x<=ROW+1;x++)add(blocks,x,DECK+3,35,"minecraft:light_weighted_pressure_plate",0);
        return new IslandTemplate(name,9,DECK+8,40,0,60,0,blocks,ROW,DECK+1,8,true);
    }
    private static void platform(List<IslandTemplate.Block> blocks,int z,int deck){
        for(int x=0;x<9;x++)for(int depth=0;depth<6;depth++){add(blocks,x,deck,z+depth,(x+depth)%3==0?"minecraft:cobblestone":"minecraft:stone",0);add(blocks,x,deck-1,z+depth,"minecraft:dirt",0);}
        for(int x=1;x<8;x++)add(blocks,x,deck-2,z+2,"minecraft:stone_brick_stairs",6);
        for(int x:new int[]{0,8}){for(int y=1;y<4;y++)add(blocks,x,deck+y,z+3,"minecraft:fence",0);add(blocks,x,deck+4,z+3,"minecraft:wool",4);add(blocks,x,deck+1,z+4,"minecraft:stone_slab",0);}
    }
    private static void add(List<IslandTemplate.Block> blocks,int x,int y,int z,String key,int meta){blocks.add(new IslandTemplate.Block(x,y,z,key,meta));}
}
