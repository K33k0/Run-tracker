package com.runzone;

import java.util.*;

/**
 * Short, friendly "what does this graph mean for me" blurbs for each run-detail section:
 * what the chart shows, how this run looked, and one thing to try next time. Returns null when
 * there is not enough data to say anything useful.
 */
public final class RunInsights {
    private RunInsights(){}

    private static String f(String format,Object... args){return String.format(Locale.getDefault(),format,args);}

    private static double mean(double[] v,int from,int to){double s=0;int c=0;for(int i=Math.max(0,from);i<Math.min(v.length,to);i++)if(Double.isFinite(v[i])&&v[i]>0){s+=v[i];c++;}return c==0?Double.NaN:s/c;}

    public static String heartRate(RunAnalysis a){
        if(!a.hasHeart||a.heart.length<120)return null;
        int half=a.heart.length/2;double first=mean(a.heart,0,half),second=mean(a.heart,half,a.heart.length);
        if(!Double.isFinite(first)||!Double.isFinite(second))return null;
        String what="This line is how hard your heart was working, second by second. ";
        double rise=second-first;
        if(rise<=3)return what+f("It stayed nice and flat (%+.0f bpm from first half to second) — that’s what a well-judged effort looks like. Keep doing exactly this.",rise);
        if(rise<=8)return what+f("It crept up about %.0f bpm in the second half, which is normal as you tire. Next time, start a touch easier and see if you can keep the line flatter.",rise);
        return what+f("It climbed %.0f bpm in the second half — you were working noticeably harder by the end. Try backing the pace off early, and bring water if it’s warm.",rise);
    }

    public static String efficiency(RunAnalysis a){
        if(!Double.isFinite(a.metresPerBeat))return null;
        String what=f("Think of this as fuel economy: every heartbeat moved you about %.2f m. Higher is better, and a line that stays level means you didn’t fade. ",a.metresPerBeat);
        if(!Double.isFinite(a.decouplingPercent))return what+"Run 20+ minutes next time and we can tell you how well you held it.";
        if(a.decouplingPercent<5)return what+"Yours held steady — a sign your aerobic engine is in good shape. Lots of easy miles will keep nudging this number up.";
        if(a.decouplingPercent<10)return what+"Yours sagged a bit later on. Usually that’s heat, hills, or not enough fuel — easy runs and a snack beforehand help.";
        return what+"Yours dropped quite a bit later on, so this run was a stretch for your current fitness. More slow, conversational runs will build the base you need.";
    }

    public static String pace(RunRecord run,RunAnalysis a){
        if(run.meters<500)return null;
        String what=a.hasAltitude&&Double.isFinite(a.elevationGain)&&a.elevationGain>=20?"This shows your pace with hills ironed out — the shaded bit behind is the elevation. Up on the chart means faster. ":"Up on the chart means faster. ";
        List<RunRecord.Split> splits=run.splits();
        if(splits.size()>=2){
            RunRecord.Split s0=splits.get(0),last=null;for(RunRecord.Split s:splits)if(s.meters>=999.5)last=s;
            if(last!=null&&last!=s0&&s0.meters>0){
                double p0=s0.durationMs/s0.meters,pl=last.durationMs/last.meters,d=pl-p0;
                if(d<=-5)return what+"You finished faster than you started — a negative split, the gold standard. Nicely done.";
                if(d<=10)return what+"Your pace was really even from start to finish. That’s a sign of good judgement — keep it up.";
                return what+f("You slowed by about %d s per km from the first km to the last. Try starting 10–15 s per km slower than feels natural; you’ll likely finish stronger.",Math.round(d));
            }
        }
        return what+"Look for big dips — they usually line up with a climb, a crossing or a tough patch.";
    }

    public static String zones(RunAnalysis a){
        int total=a.secondsBelow+a.secondsIn+a.secondsAbove;if(total<300)return null;
        double in=a.secondsIn*100.0/total,above=a.secondsAbove*100.0/total,below=a.secondsBelow*100.0/total;
        String what="These bars show how long you spent under, inside and over the heart-rate range you aimed for. ";
        if(in>=70)return what+f("%.0f%% in zone — bang on target. That’s exactly how a planned workout should go.",in);
        if(above>=below)return what+f("You were over your zone %.0f%% of the time, so this was harder than planned. Slow down (walk breaks are fine!) when the coach buzzes — easy days should feel easy.",above);
        return what+f("You were under your zone %.0f%% of the time — a gentler run than planned. Totally fine for recovery; if you wanted the workout, nudge the pace up a little.",below);
    }

    public static String stride(RunAnalysis a){
        if(!Double.isFinite(a.averageCadence)||a.averageCadence<=0)return null;
        String what=f("Cadence is how many steps you take per minute — you averaged %.0f. ",a.averageCadence);
        if(a.averageCadence>=170)return what+"That’s a quick, light rhythm that’s kind to your joints. Nothing to change here.";
        if(a.averageCadence>=155)return what+"That’s in a normal range. If you want to feel lighter on your feet, try slightly shorter, quicker steps — about 5% more.";
        return what+"That’s on the slow side, which often means overstriding (landing with your foot far out in front). Try shorter, quicker steps — a metronome app at 5–10% higher can help.";
    }

    public static String hrv(RunAnalysis a){
        if(a.hrvWindows.isEmpty()||!Double.isFinite(a.alpha1))return null;
        int easy=0;for(RunAnalysis.HrvWindow w:a.hrvWindows)if(w.alpha1>=0.75)easy++;
        int pct=Math.round(100f*easy/a.hrvWindows.size());
        String what="The purple line is a clever reading of how “relaxed” your heartbeat rhythm is. Above the dashed line means truly easy, fat-burning effort; well below it means you’re pushing hard. ";
        if(pct>=75)return what+f("%d%% of your steady stretches were above it — this was a genuinely easy run. Perfect for building endurance.",pct);
        if(pct>=35)return what+f("About %d%% of your steady stretches were above it, so you drifted between easy and moderate. If this was meant to be easy, ease off a little when it dips.",pct);
        return what+f("Only %d%% of your steady stretches were above it, so your body treated this as a hard effort. Great for a workout — but on easy days, slow right down.",pct);
    }

    public static String recovery(RunAnalysis a){
        if(a.recovery60<0)return null;
        String what=f("This shows how fast your heart calmed down once you stopped — it dropped %d bpm in the first minute. A faster drop usually means a fitter heart. ",a.recovery60);
        if(a.recovery60>=20)return what+"Yours bounced back quickly. Great sign.";
        if(a.recovery60>=12)return what+"That’s a solid, typical recovery. It tends to get quicker as your fitness grows.";
        return what+"That’s a bit slow today. Tiredness, heat or a cold can all do it — if it keeps happening, take an extra rest day.";
    }
}
