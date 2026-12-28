package id.minilauncher;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;

/** Durable one-shot alarm and timer schedules. */
final class ClockAlarms {
    static final String PREFS="clock_alarm_v1", ALARM="alarm", TIMER="timer";
    private static int id(String kind){return ALARM.equals(kind)?101:102;}
    private static PendingIntent intent(Context c,String kind){
        Intent i=new Intent(c,ClockAlarmReceiver.class).setAction("id.minilauncher.CLOCK_"+kind).putExtra("kind",kind);
        return PendingIntent.getBroadcast(c,id(kind),i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    static SharedPreferences prefs(Context c){return c.getSharedPreferences(PREFS,Context.MODE_PRIVATE);}
    static boolean permissionReady(MainActivity activity){
        NotificationManager nm=(NotificationManager)activity.getSystemService(Context.NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=33 && activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){activity.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},207);return false;}
        if(!nm.areNotificationsEnabled()){Intent i=new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,activity.getPackageName());try{activity.startActivity(i);}catch(Exception ignored){}return false;}
        AlarmManager am=(AlarmManager)activity.getSystemService(Context.ALARM_SERVICE);
        if(Build.VERSION.SDK_INT>=31&&!am.canScheduleExactAlarms()){try{activity.startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+activity.getPackageName())));}catch(Exception ignored){}return false;}
        return true;
    }
    static boolean schedule(Context c,String kind,long when){
        if(when<=System.currentTimeMillis())return false;
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        Intent open=new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent show=PendingIntent.getActivity(c,id(kind),open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        try {
            long elapsed=SystemClock.elapsedRealtime(),wall=System.currentTimeMillis();
            if(TIMER.equals(kind))am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,elapsed+Math.max(0,when-wall),intent(c,kind));
            else am.setAlarmClock(new AlarmManager.AlarmClockInfo(when,show),intent(c,kind));
            SharedPreferences.Editor edit=prefs(c).edit().putLong(kind,when);
            if(TIMER.equals(kind))edit.putLong("timer_elapsed",elapsed+Math.max(0,when-wall)).putLong("timer_boot",wall-elapsed);
            edit.apply();return true;
        }catch(SecurityException|IllegalStateException e){return false;}
    }
    static void cancel(Context c,String kind){((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(intent(c,kind));SharedPreferences.Editor edit=prefs(c).edit().remove(kind).remove(kind+"_elapsed").remove(kind+"_boot");if(ALARM.equals(kind))edit.remove("alarm_days").remove("alarm_hour").remove("alarm_minute");edit.apply();}
    static void cancelScheduledOnly(Context c){AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(am!=null)for(String kind:new String[]{ALARM,TIMER})am.cancel(intent(c,kind));}
    static void restore(Context c){for(String kind:new String[]{ALARM,TIMER}){long when=prefs(c).getLong(kind,0);if(when>0){if(when<System.currentTimeMillis())when=System.currentTimeMillis()+1500;schedule(c,kind,when);}}}
}
