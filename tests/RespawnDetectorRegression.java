import com.bridger.momentum.RespawnDetector;

public class RespawnDetectorRegression {
    static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    static final Object PLAYER=new Object();
    /** Bridges on blocks until tick 100, optionally holding an item at itemTick, then moves by the given offset. */
    static boolean teleport(int itemTick,double dx,double dy,double dz){
        RespawnDetector d=new RespawnDetector();d.startRun();
        for(int tick=60;tick<=100;tick++)d.endTick(PLAYER,20,70,.5,tick,tick==itemTick);
        return d.respawned(PLAYER,20+dx,70+dy,.5+dz,101);
    }
    public static void main(String[] args){
        check(teleport(98,-18,0,0),"Respawn item at the same height missed on X");
        check(teleport(98,0,0,18),"Respawn item at the same height missed on Z");
        check(teleport(98,-2,0,0),"Respawn item close to the start missed");
        check(teleport(81,-2,0,0)&&!teleport(80,-2,0,0),"The item must have been held within the last second");
        check(!teleport(98,0,0,0),"Holding an item without a teleport must not end the run");
        check(!teleport(98,.4,0,0),"Tiny position corrections must not end the run");
        check(teleport(0,-18,0,0)&&teleport(0,0,-18,0),"Teleports without an item missed");
        check(!teleport(0,-4,0,0),"Short setbacks while holding blocks must not end the run");

        RespawnDetector d=new RespawnDetector();
        check(!d.respawned(PLAYER,50,70,0,1),"No teleport without a previous position");
        d.endTick(PLAYER,0,70,0,1,false);
        check(!d.respawned(PLAYER,50,70,0,5),"Stale positions must be ignored");
        check(d.respawned(new Object(),0,70,0,2),"A replaced player entity is a respawn");
        d.endTick(PLAYER,0,70,0,2,true);d.startRun();
        check(!d.respawned(PLAYER,2,70,0,3),"An item held before the run must not count");
        d.clear();check(!d.respawned(PLAYER,50,70,0,3),"Clear forgets the last position");
        System.out.println("PASS: respawn item and teleport detection, setbacks, item delay and run resets");
    }
}
