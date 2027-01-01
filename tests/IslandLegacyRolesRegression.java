import com.bridger.momentum.*;
public class IslandLegacyRolesRegression {
 static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
 public static void main(String[] args)throws Exception{
  IslandTemplate t=TestIslands.paired("Practice");IslandParts p=new IslandParts(t);
  check(p.paired&&p.axis==1&&p.direction==1,"start/finish reversed");
  for(int i=0;i<t.blocks.size();i++)if(t.blocks.get(i).key.equals("minecraft:light_weighted_pressure_plate"))check(p.finish[i],"finish plate assigned to start");
  int[] a=IslandAutoPlacement.deck(t,p,0),b=IslandAutoPlacement.deck(t,p,1);
  check(a[2]<b[2],"deck order reversed");
  check(a[4]==TestIslands.DECK+1,"copied walkway elevation drifted into decoration");
  for(int q=0;q<4;q++){int[] v=IslandRotation.point(0,1,0,0,q);IslandAutoPlacement.Plan plan=IslandAutoPlacement.fit(t,new IslandAutoPlacement.Point(-120,65,40),new IslandAutoPlacement.Point(-120+v[0]*29,68,40+v[1]*29));check(plan.rotation==q,"wrong orientation");check(a[4]+plan.y==65&&b[4]+plan.y+plan.finishY==68,"wrong floor height");}
  System.out.println("PASS untagged paired island roles, four orientations and deck elevations");
 }
}
