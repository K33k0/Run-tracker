package com.runzone;

import android.graphics.*;
import android.text.*;
import java.util.*;

/** Renders a run as an image for social posts and stories. */
public final class ShareCard {
    public enum Format {
        POST("Post",1080,1350),STORY("Story",1080,1920),SQUARE("Square",1080,1080);
        public final String label;public final int width,height;
        Format(String label,int width,int height){this.label=label;this.width=width;this.height=height;}
    }
    public enum Theme {
        NIGHT("Night",0xff101819,0xff1b2627,0xfff2f5ee,0xff9eafaa,0xffc2f970),
        LIME("Lime",0xffc2f970,0xffb1e85f,0xff101819,0xff35502a,0xff101819),
        DAWN("Dawn",0xfff4f1ea,0xffe8e4da,0xff1a2422,0xff6c7a75,0xffe0603c),
        /** Your own photo behind the stats. Without a photo it falls back to a dark card. */
        PHOTO("Photo",0xff0b0d12,0x8c000000,0xffffffff,0xffd8d8d8,0xffc2f970);
        public final String label;public final int background,panel,text,muted,accent;
        Theme(String label,int background,int panel,int text,int muted,int accent){this.label=label;this.background=background;this.panel=panel;this.text=text;this.muted=muted;this.accent=accent;}
    }
    public static final class Stat {
        public final String label,value,unit;
        Stat(String label,String value,String unit){this.label=label;this.value=value;this.unit=unit;}
    }
    /** Free text placed on the card, Instagram-story style. Position is the centre of the text, 0–1 across and down. */
    public static final class Caption {
        public enum Font {
            CLASSIC("Classic","sans-serif-medium",Typeface.NORMAL),STRONG("Strong","sans-serif-black",Typeface.NORMAL),
            TYPEWRITER("Typewriter","monospace",Typeface.BOLD),SERIF("Serif","serif",Typeface.BOLD),SCRIPT("Script","cursive",Typeface.BOLD);
            public final String label,family;public final int style;
            Font(String label,String family,int style){this.label=label;this.family=family;this.style=style;}
        }
        public enum Backdrop{NONE("Plain"),BOX("Box"),SOFT("Soft"),SHADOW("Shadow");public final String label;Backdrop(String label){this.label=label;}}
        public String text="";
        public Font font=Font.STRONG;
        public Backdrop backdrop=Backdrop.NONE;
        public int color=0xffffffff;
        public Layout.Alignment align=Layout.Alignment.ALIGN_CENTER;
        public float size=1f,x=0.5f,y=0.42f;
        public boolean isEmpty(){return text==null||text.trim().isEmpty();}
        public Caption copy(){Caption c=new Caption();c.text=text;c.font=font;c.backdrop=backdrop;c.color=color;c.align=align;c.size=size;c.x=x;c.y=y;return c;}
    }
    /** How the photo sits on the card: offset of its centre (fraction of card width and height), zoom over a cover fit, and rotation in degrees. */
    public static final class PhotoFrame {
        public float dx,dy,zoom=1f,rotation;
        public PhotoFrame copy(){PhotoFrame f=new PhotoFrame();f.dx=dx;f.dy=dy;f.zoom=zoom;f.rotation=rotation;return f;}
        public void reset(){dx=dy=rotation=0;zoom=1f;}
    }
    private ShareCard(){}

    /** Most a card has room for: two rows of three. */
    public static final int MAX_STATS=6;

    /** The headline numbers, then the most interesting analysis figures this run has data for. */
    public static List<Stat> stats(RunRecord run,RunAnalysis a){List<Stat> all=allStats(run,a);return all.subList(0,Math.min(MAX_STATS,all.size()));}

    /** Every stat this run has data for, in card order. */
    public static List<Stat> allStats(RunRecord run,RunAnalysis a){
        ArrayList<Stat> stats=new ArrayList<>();
        long seconds=run.durationMs/1000;
        stats.add(new Stat("TIME",SeriesChart.clock(seconds),seconds>=3600?"h:mm:ss":"min:sec"));
        stats.add(new Stat("PACE",run.meters>=20?RunAnalysis.pace(run.durationMs/run.meters):"—","/km"));
        if(run.averageBpm()>0)stats.add(new Stat("AVG HR",Integer.toString(run.averageBpm()),"bpm"));
        if(a.hasAltitude&&Double.isFinite(a.gapSecondsPerKm))stats.add(new Stat("GRADE-ADJ.",RunAnalysis.pace(a.gapSecondsPerKm),"/km"));
        if(Double.isFinite(a.metresPerBeat))stats.add(new Stat("PER BEAT",String.format(Locale.getDefault(),"%.2f",a.metresPerBeat),"metres"));
        if(a.hasAltitude&&Double.isFinite(a.elevationGain)&&a.elevationGain>=5)stats.add(new Stat("CLIMB",String.format(Locale.getDefault(),"%.0f",a.elevationGain),"m"));
        long zone=a.secondsBelow+a.secondsIn+a.secondsAbove;
        if(zone>=60)stats.add(new Stat("IN ZONE",Math.round(100.0*a.secondsIn/zone)+"%",run.low+"–"+run.high));
        if(Double.isFinite(a.averageCadence))stats.add(new Stat("CADENCE",String.format(Locale.getDefault(),"%.0f",a.averageCadence),"spm"));
        if(Double.isFinite(a.decouplingPercent))stats.add(new Stat("DRIFT",String.format(Locale.getDefault(),"%.1f%%",a.decouplingPercent),"Pa:HR"));
        return stats;
    }

    /** One line worth bragging about, or null. */
    public static String highlight(RunRecord run,RunAnalysis a){
        for(int i=a.bestEfforts.length-1;i>=0;i--)if(a.bestEfforts[i]>0&&RunAnalysis.BEST_EFFORT_METERS[i]>=1000&&run.meters<RunAnalysis.BEST_EFFORT_METERS[i]*1.6)
            return "Fastest "+RunAnalysis.BEST_EFFORT_NAMES[i]+" · "+SeriesChart.clock(a.bestEfforts[i]);
        if(Double.isFinite(a.decouplingPercent)&&a.decouplingPercent<5&&run.durationMs>=45*60000L)return "Rock-steady aerobic run · "+String.format(Locale.getDefault(),"%.1f%%",a.decouplingPercent)+" drift";
        if(a.recovery60>=20)return "Heart rate dropped "+a.recovery60+" bpm in 1 minute after finishing";
        long zone=a.secondsBelow+a.secondsIn+a.secondsAbove;
        if(zone>=600&&a.secondsIn>=zone*0.8)return Math.round(100.0*a.secondsIn/zone)+"% of the run in the target zone";
        return null;
    }

    /** Route positions scaled to fit a box, keeping its shape. Null entries mark breaks. Returns null without a route. */
    static float[][] fitRoute(List<RunRecord.Point> points,float left,float top,float width,float height){
        if(points.size()<2)return null;
        double lat0=points.get(0).lat,cos=Math.cos(Math.toRadians(lat0));
        double minX=Double.MAX_VALUE,maxX=-Double.MAX_VALUE,minY=Double.MAX_VALUE,maxY=-Double.MAX_VALUE;
        for(RunRecord.Point p:points){double x=p.lon*cos,y=-p.lat;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}
        double spanX=Math.max(1e-6,maxX-minX),spanY=Math.max(1e-6,maxY-minY);
        if(spanX<5e-5&&spanY<5e-5)return null;
        double scale=Math.min(width/spanX,height/spanY);
        double offsetX=left+(width-spanX*scale)/2,offsetY=top+(height-spanY*scale)/2;
        float[][] out=new float[points.size()][];int track=points.get(0).track;
        for(int i=0;i<points.size();i++){RunRecord.Point p=points.get(i);out[i]=new float[]{(float)(offsetX+(p.lon*cos-minX)*scale),(float)(offsetY+(-p.lat-minY)*scale),p.track!=track?1:0};track=p.track;}
        return out;
    }

    public static Bitmap render(RunRecord run,RunAnalysis a,Format format,Theme theme){return render(run,a,format,theme,null,null);}

    /** Renders the card. {@code photo} is used only by the Photo theme; {@code caption} may be null. */
    public static Bitmap render(RunRecord run,RunAnalysis a,Format format,Theme theme,Bitmap photo,Caption caption){return render(run,a,format,theme,photo,null,caption);}

    public static Bitmap render(RunRecord run,RunAnalysis a,Format format,Theme theme,Bitmap photo,PhotoFrame frame,Caption caption){return render(run,a,format,theme,photo,frame,caption,null,true);}

    /** {@code chosen} lists the stat labels to show, in any order (null shows the default six). {@code showHighlight} turns the highlight line on or off. */
    public static Bitmap render(RunRecord run,RunAnalysis a,Format format,Theme theme,Bitmap photo,PhotoFrame frame,Caption caption,Collection<String> chosen,boolean showHighlight){
        int w=format.width,h=format.height;
        Bitmap bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bitmap);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);Typeface medium=Typeface.create("sans-serif-medium",Typeface.NORMAL),regular=Typeface.create("sans-serif",Typeface.NORMAL),black=Typeface.create("sans-serif-black",Typeface.NORMAL);
        float m=72;
        c.drawColor(theme.background);
        boolean onPhoto=theme==Theme.PHOTO&&photo!=null&&!photo.isRecycled();
        if(onPhoto){
            // Fit the photo to cover the card, apply the person's move, zoom and rotation, then darken the top and bottom so the numbers stay readable.
            if(frame==null)frame=new PhotoFrame();
            float scale=Math.max(w/(float)photo.getWidth(),h/(float)photo.getHeight())*frame.zoom;
            Matrix pm=new Matrix();pm.postTranslate(-photo.getWidth()/2f,-photo.getHeight()/2f);pm.postScale(scale,scale);pm.postRotate(frame.rotation);pm.postTranslate(w/2f+frame.dx*w,h/2f+frame.dy*h);
            c.drawBitmap(photo,pm,p);
            p.setShader(new LinearGradient(0,0,0,h,new int[]{0x99000000,0x00000000,0x00000000,0xb3000000},new float[]{0f,0.28f,0.5f,1f},Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
            p.setShadowLayer(10,0,2,0x80000000);
        }else{
            // Soft accent glow in the corner.
            p.setShader(new RadialGradient(w*0.9f,h*0.08f,w*0.9f,(theme.accent&0x00ffffff)|0x30000000,theme.background&0x00ffffff,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
        }

        // Header.
        p.setTypeface(black);p.setTextSize(44);p.setColor(theme.accent);c.drawText("r/",m,m+40,p);
        float rx=m+p.measureText("r/ ");p.setTypeface(medium);p.setColor(theme.text);c.drawText("runzone",rx,m+40,p);
        p.setTypeface(regular);p.setTextSize(32);p.setColor(theme.muted);
        String date=new java.text.SimpleDateFormat("EEE d MMM yyyy",Locale.getDefault()).format(new Date(run.startTime)).toUpperCase(Locale.getDefault());
        c.drawText(date,w-m-p.measureText(date),m+38,p);
        p.setTextSize(24);p.setLetterSpacing(0.04f);c.drawText("by For The Wynne",rx,m+78,p);p.setLetterSpacing(0);

        // Distance hero.
        float y=m+40+(format==Format.SQUARE?110:150);
        p.setTypeface(black);p.setColor(theme.text);p.setTextSize(format==Format.SQUARE?170:210);
        String km=String.format(Locale.getDefault(),"%.2f",run.meters/1000);c.drawText(km,m-8,y+(format==Format.SQUARE?30:60),p);
        float kmw=p.measureText(km);p.setTypeface(medium);p.setTextSize(56);p.setColor(theme.accent);c.drawText("km",m+kmw+12,y+(format==Format.SQUARE?30:60),p);
        y+=format==Format.SQUARE?70:110;

        // Stats grid at the bottom, highlight above it.
        List<Stat> stats;
        if(chosen==null)stats=stats(run,a);else{stats=new ArrayList<>();for(Stat s:allStats(run,a))if(chosen.contains(s.label)&&stats.size()<MAX_STATS)stats.add(s);}
        int columns=3,rows=(stats.size()+columns-1)/columns;
        float cell=format==Format.SQUARE?140:170,gridTop=h-m-rows*cell;
        String line=showHighlight?highlight(run,a):null;
        float routeBottom=gridTop-(line!=null?140:40);
        if(line!=null){
            // Pill: 32 px dot inset, 22 px gap, text, 32 px right padding.
            p.setTypeface(medium);p.setTextSize(34);float tw=Math.min(w-2*m,p.measureText(line)+86);
            p.setColor(theme.panel);c.drawRoundRect(m,routeBottom+18,m+tw,routeBottom+86,34,34,p);
            p.setColor(theme.accent);c.drawCircle(m+32,routeBottom+52,9,p);
            p.setColor(theme.text);c.drawText(ellipsize(line,p,tw-86),m+54,routeBottom+64,p);
        }

        // Route, or the heart-rate trace when there's no GPS.
        float boxTop=y+30,boxH=routeBottom-boxTop-20;
        float[][] route=boxH>120?fitRoute(run.points,m+20,boxTop,w-2*m-40,boxH):null;
        if(route!=null){
            Path path=new Path();boolean first=true;
            for(float[] pt:route){if(first||pt[2]>0){path.moveTo(pt[0],pt[1]);first=false;}else path.lineTo(pt[0],pt[1]);}
            p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
            p.setColor((theme.accent&0x00ffffff)|0x33000000);p.setStrokeWidth(30);c.drawPath(path,p);
            p.setColor(theme.accent);p.setStrokeWidth(10);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
            float[] s=route[0],e=route[route.length-1];
            p.setColor(theme.text);c.drawCircle(s[0],s[1],16,p);p.setColor(theme.background);c.drawCircle(s[0],s[1],8,p);
            p.setColor(theme.accent);c.drawCircle(e[0],e[1],18,p);p.setColor(theme.text);c.drawCircle(e[0],e[1],7,p);
        }else if(a.hasHeart&&boxH>120){
            double min=255,max=0;for(double v:a.heart)if(!Double.isNaN(v)){min=Math.min(min,v);max=Math.max(max,v);}
            if(max>min){
                Path path=new Path();boolean open=false;int stride=Math.max(1,a.n/600);
                for(int i=0;i<a.n;i+=stride){double v=a.heart[i];if(Double.isNaN(v)){open=false;continue;}
                    float px=m+(w-2*m)*i/(float)Math.max(1,a.n-1),py=(float)(boxTop+boxH-(v-min)/(max-min)*boxH*0.8f-boxH*0.1f);
                    if(open)path.lineTo(px,py);else path.moveTo(px,py);open=true;}
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(8);p.setStrokeJoin(Paint.Join.ROUND);p.setColor(theme.accent);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
                p.setTypeface(regular);p.setTextSize(30);p.setColor(theme.muted);c.drawText("♥ heart rate",m,boxTop+boxH+10,p);
            }
        }

        // Stats grid.
        p.clearShadowLayer();if(!stats.isEmpty()){p.setColor(theme.panel);c.drawRoundRect(m-24,gridTop-30,w-m+24,h-m+24,40,40,p);}
        float colW=(w-2*m)/columns;
        for(int i=0;i<stats.size();i++){
            Stat s=stats.get(i);float x=m+(i%columns)*colW,top=gridTop+(i/columns)*cell;
            p.setTypeface(medium);p.setTextSize(26);p.setColor(theme.muted);p.setLetterSpacing(0.1f);c.drawText(s.label,x,top+28,p);p.setLetterSpacing(0);
            p.setTypeface(medium);p.setTextSize(format==Format.SQUARE?54:62);p.setColor(theme.text);c.drawText(s.value,x,top+(format==Format.SQUARE?88:100),p);
            p.setTypeface(regular);p.setTextSize(26);p.setColor(theme.muted);c.drawText(s.unit,x,top+(format==Format.SQUARE?122:140),p);
        }
        if(caption!=null&&!caption.isEmpty())drawCaption(c,caption,w,h);
        return bitmap;
    }

    private static float captionPad(Caption caption){return 26*caption.size;}

    private static StaticLayout captionLayout(Caption caption,int w){
        TextPaint tp=new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tp.setTypeface(Typeface.create(caption.font.family,caption.font.style));tp.setTextSize(76*caption.size);tp.setColor(caption.color);
        String text=caption.text.trim();
        int max=Math.round(w*0.82f),width=0;
        for(String line:text.split("\n"))width=Math.max(width,(int)Math.ceil(tp.measureText(line)));
        width=Math.max(1,Math.min(max,width));
        return StaticLayout.Builder.obtain(text,0,text.length(),tp,width).setAlignment(caption.align).setLineSpacing(0,1.08f).setIncludePad(false).build();
    }

    /** The caption's text area on a card of this size, after it is kept on the card. Used to tell when the text is touched. */
    public static RectF captionBounds(Caption caption,int w,int h){
        StaticLayout layout=captionLayout(caption,w);float pad=captionPad(caption);
        float left=Math.max(pad,Math.min(w-pad-layout.getWidth(),caption.x*w-layout.getWidth()/2f)),top=Math.max(pad,Math.min(h-pad-layout.getHeight(),caption.y*h-layout.getHeight()/2f));
        return new RectF(left,top,left+layout.getWidth(),top+layout.getHeight());
    }

    private static void drawCaption(Canvas c,Caption caption,int w,int h){
        StaticLayout layout=captionLayout(caption,w);
        float pad=captionPad(caption);
        RectF at=captionBounds(caption,w,h);float left=at.left,top=at.top;
        TextPaint tp=layout.getPaint();
        int lum=(int)(0.299*Color.red(caption.color)+0.587*Color.green(caption.color)+0.114*Color.blue(caption.color));
        if(caption.backdrop==Caption.Backdrop.BOX||caption.backdrop==Caption.Backdrop.SOFT){
            // One rounded highlight per line, like a story caption. Box is solid and contrasting; Soft is translucent dark.
            Paint bg=new Paint(Paint.ANTI_ALIAS_FLAG);
            bg.setColor(caption.backdrop==Caption.Backdrop.SOFT?0x80000000:(lum>150?0xff111111:0xffffffff));
            Path path=new Path();float r=18*caption.size,hp=pad*0.7f,vp=pad*0.25f;
            for(int i=0;i<layout.getLineCount();i++){
                float l=layout.getLineLeft(i),rgt=layout.getLineRight(i);if(rgt-l<1)continue;
                path.addRoundRect(new RectF(left+l-hp,top+layout.getLineTop(i)-vp,left+rgt+hp,top+layout.getLineBottom(i)+vp),r,r,Path.Direction.CW);
            }
            c.drawPath(path,bg);
        }else if(caption.backdrop==Caption.Backdrop.SHADOW){
            tp.setShadowLayer(14*caption.size,0,3,lum>150?0xcc000000:0xccffffff);
        }
        c.save();c.translate(left,top);layout.draw(c);c.restore();
        tp.clearShadowLayer();
    }

    private static String ellipsize(String text,Paint p,float width){
        if(p.measureText(text)<=width)return text;
        while(text.length()>1&&p.measureText(text+"…")>width)text=text.substring(0,text.length()-1);
        return text+"…";
    }
}
