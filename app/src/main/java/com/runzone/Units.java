package com.runzone;

import java.util.Locale;

/** Display units. Recordings are always stored in metres and seconds per km; only what is shown changes. */
public final class Units {
    public static final double MILE_METERS=1609.344;
    static final String PREF="units";
    private static volatile boolean imperial;
    private Units(){}

    static void load(android.content.Context c){set("mi".equals(c.getSharedPreferences("settings",0).getString(PREF,"km")));}
    static void set(boolean miles){imperial=miles;}
    public static boolean imperial(){return imperial;}

    /** Metres in one display unit: a kilometre or a mile. */
    public static double unitMeters(){return imperial?MILE_METERS:1000;}
    public static String distanceUnit(){return imperial?"mi":"km";}
    public static String distanceWord(){return imperial?"miles":"kilometres";}
    public static String splitName(){return imperial?"Mile":"Kilometre";}
    /** Distance in the display unit with two decimals, without the unit. */
    public static String distance(double meters){return String.format(Locale.getDefault(),"%.2f",meters/unitMeters());}
    /** Pace suffix such as "/km". */
    public static String paceUnit(){return imperial?"/mi":"/km";}
    /** Longer pace unit for stat captions such as "min / km". */
    public static String paceCaption(){return imperial?"min / mi":"min / km";}
    /** Converts seconds per km to seconds per display unit. */
    public static double perUnit(double secondsPerKm){return imperial?secondsPerKm*MILE_METERS/1000:secondsPerKm;}
    /** Formats a pace given in seconds per km as m:ss per display unit, or "—". */
    public static String pace(double secondsPerKm){return RunAnalysis.pace(perUnit(secondsPerKm));}
}
