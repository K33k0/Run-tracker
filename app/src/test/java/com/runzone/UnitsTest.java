package com.runzone;

import static org.junit.Assert.*;
import org.junit.After;
import org.junit.Test;

public class UnitsTest {
    @After public void metric(){Units.set(false);}

    @Test public void metricIsTheDefault(){
        assertEquals(1000,Units.unitMeters(),0);
        assertEquals("km",Units.distanceUnit());
        assertEquals("/km",Units.paceUnit());
        assertEquals(300,Units.perUnit(300),0);
    }

    @Test public void milesConvertDistanceAndPace(){
        Units.set(true);
        assertEquals("mi",Units.distanceUnit());
        assertEquals("/mi",Units.paceUnit());
        assertEquals(String.format(java.util.Locale.getDefault(),"%.2f",1.0),Units.distance(Units.MILE_METERS));
        // 5:00 /km is 8:03 /mi.
        assertEquals(482.8,Units.perUnit(300),0.1);
        assertEquals(RunAnalysis.pace(Units.perUnit(300)),Units.pace(300));
    }

    @Test public void missingPaceStaysADash(){
        Units.set(true);
        assertEquals("—",Units.pace(Double.NaN));
    }

    @Test public void splitsFollowTheUnitLength(){
        KmSplits splits=new KmSplits();splits.reset(Units.MILE_METERS);
        assertEquals(-1,splits.accept(1500,400_000));
        assertEquals(480_000,splits.accept(1610,480_000));
        assertEquals(1,splits.completed());
        assertEquals("Mile 1. 8 minutes 0 seconds.",KmSplits.announcement("Mile",1,480_000));
    }
}
