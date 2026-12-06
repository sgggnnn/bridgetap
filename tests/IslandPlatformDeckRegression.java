import com.bridger.momentum.*;
import java.util.*;
public final class IslandPlatformDeckRegression {
 static long key(int x,int y,int z){return ((long)x&0x3ffffff)<<38|((long)z&0x3ffffff)<<12|(y&4095L);}
 public static void main(String[] args){
  List<ReplayData.Block> blocks=new ArrayList<>();Map<Long,Integer> grid=new HashMap<>();
  for(int x=0;x<5;x++)for(int z=0;z<5;z++)blocks.add(new ReplayData.Block(x,64,z,1,0,0,false));
  for(int x=0;x<2;x++)for(int z=0;z<5;z++)blocks.add(new ReplayData.Block(x,65,z,1,0,0,false));
  blocks.add(new ReplayData.Block(3,65,2,1,0,0,false));blocks.add(new ReplayData.Block(5,64,2,1,0,0,false));
  for(ReplayData.Block b:blocks)grid.put(b.key(),b.id);IslandAutoDetector.Grid access=(x,y,z)->grid.getOrDefault(key(x,y,z),0);
  for(int i=0;i<10;i++){Collections.shuffle(blocks,new Random(i));IslandPlatformDeck deck=IslandPlatformDeck.find(access,blocks,66.2,2,2);for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){int[] out=deck.outward(2.5+d[0]*2,2.5+d[1]*2);if(out[0]!=d[0]||out[1]!=d[1])throw new AssertionError("Standing edge must determine bridge direction independently of camera yaw");}if(deck.surface!=65||deck.centerX!=2||deck.centerZ!=2||deck.edge(1,0,2).x!=5||deck.edge(1,0,1).x!=4)throw new AssertionError("Decorations changed floor height or centre, or the bridging nose was not followed to its tip");}
  List<IslandTemplate.Block> custom=new ArrayList<>();for(int x=0;x<5;x++)for(int z=0;z<5;z++)custom.add(new IslandTemplate.Block(x,0,z,"minecraft:stone",0));for(int z=0;z<5;z++)custom.add(new IslandTemplate.Block(0,1,z,"minecraft:stone",0));IslandTemplate t=new IslandTemplate("Deck with wall",5,2,5,0,64,0,custom,2,2,2);int[] box=IslandAutoPlacement.deck(t,new IslandParts(t),0);if(box[0]!=0||box[3]!=5||box[4]!=1)throw new AssertionError("Copied wall shifted or raised the deck");
  // Half-slab start floor over a block layer: feet at 65.5 must pick the slab layer, not the one below.
  List<ReplayData.Block> slab=new ArrayList<>();Map<Long,Integer> slabGrid=new HashMap<>();
  for(int x=0;x<5;x++)for(int z=0;z<7;z++){slab.add(new ReplayData.Block(x,64,z,1,0,0,false));if(z<6)slab.add(new ReplayData.Block(x,65,z,44,0,0,false));}
  for(ReplayData.Block b:slab)slabGrid.put(b.key(),b.id);
  IslandPlatformDeck onSlab=IslandPlatformDeck.find((x,y,z)->slabGrid.getOrDefault(key(x,y,z),0),slab,65.5,2,2);
  if(onSlab.surface!=66||onSlab.maxZ!=5)throw new AssertionError("Slab floor must be the standing layer: surface="+onSlab.surface+" maxZ="+onSlab.maxZ);
  IslandPlatformDeck onBlock=IslandPlatformDeck.find((x,y,z)->slabGrid.getOrDefault(key(x,y,z),0),slab,65.0,2,6);
  if(onBlock.surface!=65)throw new AssertionError("Full-block standing floor must stay at its own top: surface="+onBlock.surface);
  // A narrow nose in the bridge row is where bridging starts: native and copied edges both end at its tip.
  List<ReplayData.Block> nose=new ArrayList<>();Map<Long,Integer> noseGrid=new HashMap<>();
  for(int x=0;x<5;x++)for(int z=0;z<5;z++)nose.add(new ReplayData.Block(x,64,z,1,0,0,false));nose.add(new ReplayData.Block(2,64,5,1,0,0,false));nose.add(new ReplayData.Block(2,64,6,1,0,0,false));nose.add(new ReplayData.Block(1,64,5,78,0,0,false));
  for(ReplayData.Block b:nose)noseGrid.put(b.key(),b.id);
  IslandPlatformDeck noseDeck=IslandPlatformDeck.find((x,y,z)->noseGrid.getOrDefault(key(x,y,z),0),nose,65.0,2,2);
  IslandAutoPlacement.Point tip=noseDeck.edge(0,1,2);if(tip.z!=6)throw new AssertionError("Native nose tip expected at z=6, got "+tip.z);
  List<IslandTemplate.Block> copied=new ArrayList<>();for(int x=0;x<5;x++)for(int z=0;z<5;z++)copied.add(new IslandTemplate.Block(x,0,z,"minecraft:stone",0));copied.add(new IslandTemplate.Block(2,0,5,"minecraft:stone",0));copied.add(new IslandTemplate.Block(1,0,5,"minecraft:snow_layer",0));
  IslandTemplate noseCopy=new IslandTemplate("Nose",5,1,6,0,64,0,copied,2,1,2);
  IslandAutoPlacement.Plan fitted=IslandAutoPlacement.fitStart(noseCopy,tip,0,1);int[] copyTip=IslandRotation.point(2,5,noseCopy.anchorX,noseCopy.anchorZ,fitted.rotation);
  if(copyTip[0]+fitted.x!=tip.x||copyTip[1]+fitted.z!=tip.z)throw new AssertionError("Copied nose tip must land on the native nose tip");
  System.out.println("PASS stable floor, centre and broad edges despite walls, raised seed, thin protrusions and shuffled cells");
 }
}
