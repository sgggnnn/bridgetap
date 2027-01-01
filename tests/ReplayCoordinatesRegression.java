import com.bridger.momentum.*;
import java.util.*;

/** Coordinate lines, tap gains, and which recorded ticks belong to each jump. */
public final class ReplayCoordinatesRegression {
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    static final String S="\u00a7";
    static String line(String label,String rest){return S+"9\u00bb "+S+"b"+label+": "+S+"f"+rest;}
    static boolean near(double a,double b){return Math.abs(a-b)<1e-9;}
    static int[] range(int[][] ranges,int row){return ranges[row]==null?new int[]{-1,-1}:ranges[row];}
    public static void main(String[] args){
        List<String> details=Arrays.asList(line("1.1 Flat",".543 "+S+"2+.n/a "+S+"7(5t) "+S+"b[No Gain]"),line("Tap Speed #1",".534 "+S+"4-.010 "+S+"7(9t) -69.2\u00b0"),line("Hold Speed #2",".524 "+S+"2+.140 "+S+"7(9t) "+S+"5[Gain]"),line("Turn",".533 "+S+"2+.900 "+S+"7(12t)"),line("Jump #3",".384 "+S+"4-.140 "+S+"7(13t)"),line("Head hitter",".117"),line("Fail Tap",".589 "+S+"2+.500 "+S+"7(9t)"));
        ReplayCoordinates parsed=new ReplayCoordinates(details);
        check(parsed.rows.get(0).label.equals("1.1 Flat")&&!parsed.rows.get(0).text.contains("\u00bb"),"Label or marker parsing");check(Double.isNaN(parsed.rows.get(0).delta)&&parsed.rows.get(0).ticks==5,"Missing gain must stay unknown");
        check(near(parsed.rows.get(1).delta,-.01),"The angle was read as a gain");check(near(parsed.best,.14)&&near(parsed.average,.065),"Best and average must use tap and hold speeds only");
        check(ReplayCoordinates.signed(parsed.best).equals("+.140")&&ReplayCoordinates.signed(-.235).equals("-.235")&&ReplayCoordinates.signed(Double.NaN).equals("-"),"Gain text");

        // One hop before the first measured flat, then takeoffs 9, 9 and 13 ticks apart.
        int[][] ranges=parsed.ranges(Arrays.asList(4,20,29,38,51),70);
        check(Arrays.equals(range(ranges,0),new int[]{16,20}),"Flat ticks: "+Arrays.toString(range(ranges,0)));check(Arrays.equals(range(ranges,1),new int[]{21,29})&&Arrays.equals(range(ranges,2),new int[]{30,38}),"Tap ticks");
        check(Arrays.equals(range(ranges,3),new int[]{39,50}),"A turn counts from the last jump");check(Arrays.equals(range(ranges,4),new int[]{39,51}),"The jump after a turn counts from the same jump");check(ranges[5]==null,"Head hitters have no ticks");check(Arrays.equals(range(ranges,6),new int[]{52,60}),"A failed tap has no takeoff");
        check(parsed.ranges(Collections.emptyList(),70)[0]==null,"No takeoffs means no links");for(int[] range:parsed.ranges(Arrays.asList(4,20,29,38,51),55))check(range==null||range[1]<=55&&range[0]<=range[1],"Range outside the recording");
        ReplayCoordinates empty=new ReplayCoordinates(Collections.emptyList());check(Double.isNaN(empty.best)&&Double.isNaN(empty.average)&&empty.ranges(Arrays.asList(1,2),5).length==0,"Empty run");
        ReplayCoordinates single=new ReplayCoordinates(Collections.singletonList("Tap Speed #1: .016 -.235 (9t)"));check(near(single.best,-.235),"One negative gain is still the best one");
        System.out.println("PASS: coordinate labels, tap gains, missing values, and tick ranges for flats, taps, turns and failed taps");
    }
}
