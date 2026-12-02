package com.runzone;

/** Detects each completed kilometre (or mile) and its split time. */
public final class KmSplits {
    private int completed;
    private long lapStartMs;
    private double unitMeters=1000;
    public void reset(){reset(1000);}
    /** Starts over with splits of {@code unit} metres: 1000 for kilometres, {@link Units#MILE_METERS} for miles. */
    public void reset(double unit){completed=0;lapStartMs=0;unitMeters=unit>0?unit:1000;}
    /** Returns the split in ms when a new unit was just completed, otherwise -1. */
    public long accept(double meters,long activeMs){
        int km=(int)Math.floor(meters/unitMeters);
        if(km<=completed)return -1;
        long split=activeMs-lapStartMs;
        completed=km;lapStartMs=activeMs;
        return split;
    }
    public int completed(){return completed;}
    static String announcement(int km,long splitMs){return announcement("Kilometre",km,splitMs);}
    static String announcement(String unitName,int number,long splitMs){
        long s=Math.round(splitMs/1000.0);
        return unitName+" "+number+". "+(s/60)+" minutes "+(s%60)+" seconds.";
    }
}
