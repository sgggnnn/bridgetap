package com.bridger.momentum;

import java.util.*;
import java.util.regex.*;

/** Saved coordinate lines, their tap gains, and the recorded ticks each line covers. */
public final class ReplayCoordinates {
    public static final class Row {
        public final String text,label;
        /** NaN when the line has no measured difference. */
        public final double delta;
        /** Ticks since the previous jump, or -1. */
        public final int ticks;
        public final boolean fail,speed,turn;
        Row(String line){
            int mark=line.indexOf('\u00bb');text=mark>=0&&mark<12?line.substring(mark+1).trim():line;
            String plain=HudText.unformatted(text).trim();int end=plain.indexOf(':');if(end<0)end=plain.indexOf(" (");
            label=end<0?plain:plain.substring(0,end);String rest=end<0?"":plain.substring(end),lower=label.toLowerCase(Locale.ROOT);
            fail=lower.startsWith("fail");turn=lower.startsWith("turn");speed=!fail&&(lower.contains("tap")||lower.contains("hold"));
            Matcher gain=DELTA.matcher(rest);delta=gain.find()?Double.parseDouble(gain.group(1)+"0"+gain.group(2)):Double.NaN;
            Matcher count=TICKS.matcher(rest);ticks=count.find()?Integer.parseInt(count.group(1)):-1;
        }
    }
    private static final Pattern DELTA=Pattern.compile("(?<=\\s)([+-])(\\.\\d{3})(?!\\d)"),TICKS=Pattern.compile("\\((\\d{1,4})t\\b");
    public final List<Row> rows;
    /** Speed changes only: turns and failed taps would hide the real gains. NaN without any. */
    public final double best,average;
    public ReplayCoordinates(List<String> details){
        List<Row> parsed=new ArrayList<>();double high=Double.NaN,sum=0;int count=0;
        for(String line:details){Row row=new Row(line);parsed.add(row);if(row.speed&&!Double.isNaN(row.delta)){high=count==0?row.delta:Math.max(high,row.delta);sum+=row.delta;count++;}}
        rows=Collections.unmodifiableList(parsed);best=high;average=count==0?Double.NaN:sum/count;
    }
    /** First and last recorded tick of each row, or null for rows that do not measure a jump. */
    public int[][] ranges(List<Integer> takeoffs,int last){
        int[][] best=new int[rows.size()][];int score=0;
        // The recording can hold a jump before the first measured one, so try the first few takeoffs.
        for(int first=0;first<Math.min(3,takeoffs.size());first++){
            int[][] ranges=new int[rows.size()][];int matched=0,from=-1;
            for(int i=0;i<ranges.length;i++){
                int ticks=rows.get(i).ticks;if(ticks<0)continue;
                int expected=from<0?takeoffs.get(first):from+ticks,takeoff=-1;
                if(!rows.get(i).turn)for(int tick:takeoffs)if(Math.abs(tick-expected)<=1&&(takeoff<0||Math.abs(tick-expected)<Math.abs(takeoff-expected)))takeoff=tick;
                int end=Math.min(last,takeoff<0?expected:takeoff),start=from<0?Math.max(0,end-ticks+1):from+1;
                if(start<=end)ranges[i]=new int[]{start,end};
                // A turn is measured in the air and a missed tap has no takeoff, so the next row still counts from the last jump.
                if(takeoff>=0){matched++;from=takeoff;}
            }
            if(matched>score){score=matched;best=ranges;}
        }
        return best;
    }
    public static String signed(double value){return Double.isNaN(value)?"-":String.format(Locale.US,"%s.%03d",value<0?"-":"+",Math.round(Math.abs(value)*1000));}
}
