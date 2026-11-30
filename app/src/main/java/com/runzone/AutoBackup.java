package com.runzone;

import android.app.job.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.*;
import android.provider.DocumentsContract;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Automatic backups: after a run or HRV check is saved, a background job writes a backup zip
 * into a folder the runner picked once. One file per day, newest {@link #KEEP} days kept. The
 * folder lives outside the app, so the backups survive an uninstall.
 */
public final class AutoBackup extends JobService {
    static final int JOB=1311;
    static final int KEEP=7;
    static final String PREFIX="RunZone backup ",SUFFIX=".zip";
    private static final long DELAY=10*60*1000L;

    static SharedPreferences prefs(Context c){return c.getSharedPreferences("autobackup",0);}
    static Uri folder(Context c){String s=prefs(c).getString("folder",null);return s==null?null:Uri.parse(s);}

    /** Remembers the picked folder (from ACTION_OPEN_DOCUMENT_TREE) and backs up straight away. */
    static void setFolder(Context c,Uri tree){
        c.getContentResolver().takePersistableUriPermission(tree,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        Uri old=folder(c);
        if(old!=null&&!old.equals(tree))try{c.getContentResolver().releasePersistableUriPermission(old,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);}catch(RuntimeException ignored){}
        prefs(c).edit().putString("folder",tree.toString()).remove("error").apply();
        schedule(c,0);
    }

    static void turnOff(Context c){
        Uri old=folder(c);
        if(old!=null)try{c.getContentResolver().releasePersistableUriPermission(old,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);}catch(RuntimeException ignored){}
        prefs(c).edit().clear().apply();
        try{c.getSystemService(JobScheduler.class).cancel(JOB);}catch(RuntimeException ignored){}
    }

    /** Call whenever backed-up data changes. Batches changes into one backup a few minutes later. */
    static void changed(Context c){if(folder(c)!=null)schedule(c,DELAY);}

    private static void schedule(Context c,long delay){
        try{c.getSystemService(JobScheduler.class).schedule(new JobInfo.Builder(JOB,new ComponentName(c,AutoBackup.class))
            .setMinimumLatency(delay).setPersisted(true).setRequiresStorageNotLow(true)
            .setBackoffCriteria(60*60*1000L,JobInfo.BACKOFF_POLICY_EXPONENTIAL).build());}catch(RuntimeException ignored){}
    }

    /** For the settings row: where backups go and how the last one went. */
    static String summary(Context c){
        Uri tree=folder(c);if(tree==null)return "Off. Pick a folder to keep a daily backup automatically.";
        String where=folderName(tree);SharedPreferences p=prefs(c);
        if(p.contains("error"))return "Last backup failed: "+p.getString("error","")+". Tap to pick the folder again.";
        long last=p.getLong("last",0);
        return "To "+where+(last==0?". Waiting for the first backup.":". Last backup "+(System.currentTimeMillis()-last<60000?"just now":android.text.format.DateUtils.getRelativeTimeSpanString(last,System.currentTimeMillis(),android.text.format.DateUtils.MINUTE_IN_MILLIS))+".");
    }

    static String folderName(Uri tree){
        String id=DocumentsContract.getTreeDocumentId(tree);int colon=id.indexOf(':');
        String path=colon>=0?id.substring(colon+1):id;return path.isEmpty()?"the top folder":path;
    }

    static String fileName(long time){return PREFIX+new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new Date(time))+SUFFIX;}

    /** Writes today's backup and prunes old ones. Returns true when it should be retried later. */
    static boolean run(Context c){
        Uri tree=folder(c);if(tree==null)return false;
        ContentResolver resolver=c.getContentResolver();
        try{
            Uri dir=DocumentsContract.buildDocumentUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree));
            Map<String,Uri> existing=list(resolver,tree);
            String name=fileName(System.currentTimeMillis());
            Uri target=existing.get(name);
            if(target==null){target=DocumentsContract.createDocument(resolver,dir,Backup.MIME,name);if(target==null)throw new java.io.IOException("can't create file");existing.put(name,target);}
            try(OutputStream out=resolver.openOutputStream(target,"wt")){if(out==null)throw new java.io.IOException("can't open file");Backup.write(c,out);}
            List<String> names=new ArrayList<>(existing.keySet());Collections.sort(names,Collections.reverseOrder());
            for(int i=KEEP;i<names.size();i++)try{DocumentsContract.deleteDocument(resolver,existing.get(names.get(i)));}catch(Exception ignored){}
            prefs(c).edit().putLong("last",System.currentTimeMillis()).remove("error").apply();
            return false;
        }catch(SecurityException e){
            android.util.Log.w("RunZone","Auto backup lost folder access",e);
            prefs(c).edit().putString("error","no access to the folder").apply();return false;
        }catch(Exception e){
            android.util.Log.w("RunZone","Auto backup failed",e);
            prefs(c).edit().putString("error","couldn't write the file").apply();return true;
        }
    }

    /** Backups this app made in the folder, by display name. */
    private static Map<String,Uri> list(ContentResolver resolver,Uri tree){
        Map<String,Uri> found=new HashMap<>();
        Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree));
        try(Cursor cursor=resolver.query(children,new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null)){
            while(cursor!=null&&cursor.moveToNext()){String name=cursor.getString(1);
                if(isBackupName(name))found.put(name,DocumentsContract.buildDocumentUriUsingTree(tree,cursor.getString(0)));}
        }
        return found;
    }

    static boolean isBackupName(String name){return name!=null&&name.matches("RunZone backup [0-9]{4}-[0-9]{2}-[0-9]{2}\\.zip");}

    private final Map<JobParameters,Thread> tasks=new java.util.concurrent.ConcurrentHashMap<>();
    @Override public boolean onStartJob(JobParameters parameters){
        Thread t=new Thread(()->{boolean retry=run(getApplicationContext());new Handler(Looper.getMainLooper()).post(()->{if(tasks.remove(parameters)!=null)jobFinished(parameters,retry);});},"runzone-backup");
        tasks.put(parameters,t);t.start();return true;
    }
    @Override public boolean onStopJob(JobParameters parameters){return tasks.remove(parameters)!=null;}
}
