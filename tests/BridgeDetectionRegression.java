import com.bridger.momentum.*;

public class BridgeDetectionRegression {
    static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    /** Replays placements {tick, column} after a takeoff at tick 100, along either axis and direction. */
    static int advance(boolean xAxis,int direction,double start,double end,int front,int[][] blocks){
        PlacementEvidence.reset();place(xAxis,direction,98,front);
        for(int[] block:blocks)place(xAxis,direction,100+block[0],block[1]);
        return PlacementEvidence.advance(100,blocks[blocks.length-1][0]>9?110:109,start*direction,end*direction,xAxis);
    }
    /** An opening row of columns 0 to row-1, then the given columns before the next takeoff nine ticks later. */
    static String late(boolean xAxis,int direction,double start,double end,int row,int... columns){
        PlacementEvidence.reset();for(int i=0;i<row;i++)place(xAxis,direction,96+i,i);
        for(int i=0;i<columns.length;i++)place(xAxis,direction,101+i,columns[i]);
        return BridgeDetection.lateLabel(1,9,end-start,1,PlacementEvidence.length(109,start*direction,end*direction,xAxis));
    }
    static boolean qualifies(boolean xAxis,int direction,int ticks,double start,double end,int count,double[][] placed){
        PlacementEvidence.reset();
        for(double[] e:placed){int block=direction>0?(int)e[1]:-(int)e[1]-1;double player=e[2]*direction;
            PlacementEvidence.record(100+(int)e[0],xAxis?block:0,xAxis?0:block,xAxis?player:.5,xAxis?.5:player);}
        return PlacementEvidence.qualifies(100,100+ticks,start*direction,end*direction,xAxis,count);
    }
    static void place(boolean xAxis,int direction,int tick,int column){
        int block=direction>0?column:-column-1;PlacementEvidence.record(tick,xAxis?block:0,xAxis?0:block,0,0);
    }
    public static void main(String[] args){
        check("4b Tap Speed".equals(BridgeDetection.speedTellyLabel(9,64,65,4))&&"4b Hold Speed".equals(BridgeDetection.speedTellyLabel(10,64,65,4)),"4b tap/hold speed missed");
        check(BridgeDetection.speedTellyLabel(11,64,65,4)==null,"Wrong speed telly timing accepted");
        check(BridgeDetection.speedTellyLabel(9,64,65,3)==null&&BridgeDetection.speedTellyLabel(9,64,65,5)==null,"Only four new columns make a 4b speed");
        check(BridgeDetection.speedTellyLabel(9,64,64,4)==null,"Flat jump mislabelled as raised telly");
        for(boolean xAxis:new boolean[]{false,true})for(int direction:new int[]{-1,1}){
            // Recorded false positive: five blocks and three columns, but .967 to .049 crosses four block edges.
            check(advance(xAxis,direction,13.967,17.049,13,new int[][]{{3,14},{4,14},{5,15},{6,15},{7,16}})==3,"Momentum across a block edge mislabelled as a 4b speed");
            // Recorded 4b speeds: six blocks and four columns, although the player only crosses three block edges.
            check(advance(xAxis,direction,16.535,19.542,15,new int[][]{{3,16},{4,16},{5,17},{6,17},{7,18},{8,19}})==4,"4b tap speed missed");
            check(advance(xAxis,direction,19.250,22.502,18,new int[][]{{3,19},{4,19},{5,20},{6,20},{8,21},{10,22}})==4,"4b hold speed with its last block on the landing tick missed");
            check(advance(xAxis,direction,16.535,19.542,15,new int[][]{{3,16},{4,16},{5,17},{7,19}})==0,"A gap in the row is not a 4b speed");
            check(advance(xAxis,direction,16.535,19.542,15,new int[][]{{3,16},{4,16},{5,17},{6,17},{7,18},{8,22}})==3,"A head hitter ahead of the player extended the row");
        }
        PlacementEvidence.reset();PlacementEvidence.record(5,1,0,2,0);check(PlacementEvidence.advance(4,13,.5,4.5,true)==0,"A row with an unknown start is not a 4b speed");
        RunStartCooldown cooldown=new RunStartCooldown();check(cooldown.ready(0),"First run has no cooldown");cooldown.finish(100);
        for(int tick=100;tick<105;tick++)check(!cooldown.ready(tick),"Placements cannot restart a bridge before tick 105");
        check(cooldown.ready(105),"The next bridge is allowed exactly five ticks after completion");
        cooldown.finish(105);check(!cooldown.ready(109)&&cooldown.ready(110),"Each completed attempt starts a fresh cooldown");
        cooldown.reset();check(cooldown.ready(0),"Explicit reset clears cooldown");
        check("1.0 Flat".equals(BridgeDetection.flatLabel(3,1.20)),"Three ticks override a delayed scoreboard reading");
        check(!"1.0 Flat".equals(BridgeDetection.flatLabel(2,1.0)),"A scoreboard time alone cannot create a three-tick flat");
        check("1.05 Flat".equals(BridgeDetection.flatLabel(4,1.0)),"Existing four-tick flat remains distinct");
        check("1.1 Flat".equals(BridgeDetection.flatLabel(5,1.1)),"Existing flat labels remain supported");
        check("4b Flat".equals(BridgeDetection.flatLabel(12,1.05)),"Four-block flat still supported");
        for(boolean xAxis:new boolean[]{false,true})for(int direction:new int[]{-1,1}){
            // Recorded lates: the backwards jump covers two blocks, a speed three.
            check("5b Late".equals(late(xAxis,direction,3.352,5.326,3,3,3,3,4)),"Recorded 5b late missed");
            check("6b Late".equals(late(xAxis,direction,4.177,6.160,4,3,4,4,4,5,5)),"Recorded 6b late missed");
            check("5b Late".equals(late(xAxis,direction,3.352,5.326,3,3,4)),"The number of placed blocks must not matter");
            check(late(xAxis,direction,3.352,6.352,3,3,3,4,4,5)==null,"A speed after a 1.0 flat mislabelled as a late");
            check(late(xAxis,direction,4.358,7.246,4,4,4,5,5,6)==null,"A speed after a 1.05 flat mislabelled as a late");
        }
        check(BridgeDetection.lateLabel(2,9,1.97,1,5)==null,"Lates cannot be labeled later in a bridge");
        check(BridgeDetection.lateLabel(1,12,1.97,1,5)==null,"Wrong late timing accepted");
        check(BridgeDetection.lateLabel(1,9,1.97,0,5)==null,"A late must rise one block");
        check(BridgeDetection.lateLabel(1,9,1.2,1,5)==null,"A slow opening is not a late");
        check(BridgeDetection.lateLabel(1,9,1.97,1,4)==null&&BridgeDetection.lateLabel(1,9,1.97,1,7)==null,"Only five and six column openings have a late label");
        PlacementEvidence.reset();PlacementEvidence.record(5,1,0,2,0);PlacementEvidence.record(8,2,0,3,0);
        check(PlacementEvidence.qualifies(4,12,.5,3.5,true,2),"Two extra observed block columns qualify");
        check(!PlacementEvidence.qualifies(6,12,.5,3.5,true,2),"Evidence outside the jump interval is excluded");
        for(boolean xAxis:new boolean[]{false,true})for(int direction:new int[]{-1,1}){
            // {tick, column, player position}: recorded jumps with a block placed just over 0.3 ahead of the player.
            check(qualifies(xAxis,direction,9,8.55,11.49,1,new double[][]{{-1,7,7.9},{3,8,9.0},{5,9,9.61},{7,10,10.19}}),"A tap speed placed 0.31 ahead became a plain jump");
            check(qualifies(xAxis,direction,12,4.5,8.4,4,new double[][]{{-1,3,4.1},{7,4,4.9},{8,5,5.6},{9,6,6.3},{10,7,7.15},{11,8,8.15}}),"A 4b flat placed 0.35 ahead became a plain jump");
            check(qualifies(xAxis,direction,5,2.99,4.36,1,new double[][]{{0,0,2.99},{1,1,3.3},{2,2,3.6},{3,3,3.9},{4,4,4.1}}),"A 1.1 flat with a five-block row became a plain jump");
            check(!qualifies(xAxis,direction,10,11.41,14.98,1,new double[][]{{-1,10,10.9},{5,15,13.31},{6,14,13.63},{10,18,14.98}}),"A gap jump onto the finish is not a hold speed");
            check(!qualifies(xAxis,direction,5,13.45,15.13,1,new double[][]{{0,15,13.45},{2,14,14.1},{5,18,15.13}}),"Blocks placed back from the finish are not a flat");
        }
        System.out.println("PASS: flats, 5b/6b lates and 4b speeds from recorded runs, on both axes and directions");
    }
}
