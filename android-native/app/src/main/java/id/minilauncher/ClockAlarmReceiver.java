package id.minilauncher;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.SystemClock;

public final class ClockAlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent intent){
        if(Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())){ClockAlarms.restore(c);return;}
        String kind=intent.getStringExtra("kind");if(!ClockAlarms.ALARM.equals(kind)&&!ClockAlarms.TIMER.equals(kind))return;
        long scheduled=ClockAlarms.prefs(c).getLong(kind,0);if(scheduled<=0)return;
        if(ClockAlarms.TIMER.equals(kind)){
            long now=SystemClock.elapsedRealtime(),boot=System.currentTimeMillis()-now;
            long savedBoot=ClockAlarms.prefs(c).getLong("timer_boot",boot),end=ClockAlarms.prefs(c).getLong("timer_elapsed",0);
            if(end>0 && Math.abs(savedBoot-boot)<60000 && end>now+1000)return;
        } else if(scheduled>System.currentTimeMillis()+1000)return;
        int days=ClockAlarms.prefs(c).getInt("alarm_days",0),hour=ClockAlarms.prefs(c).getInt("alarm_hour",0),minute=ClockAlarms.prefs(c).getInt("alarm_minute",0);
        ClockAlarms.prefs(c).edit().remove(kind).remove(kind+"_elapsed").remove(kind+"_boot").apply();
        if(ClockAlarms.ALARM.equals(kind) && days!=0){long next=ClockTiming.nextAlarm(java.util.Calendar.getInstance(),hour,minute,days);ClockAlarms.schedule(c,kind,next);}
        NotificationManager manager=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        String channel="clock_alert_v1";NotificationChannel ch=new NotificationChannel(channel,"Alarm dan timer",NotificationManager.IMPORTANCE_HIGH);
        Uri sound=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);if(sound==null)sound=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        ch.setSound(sound,new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());ch.enableVibration(true);ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);manager.createNotificationChannel(ch);
        Intent open=new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tap=PendingIntent.getActivity(c,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification notification=new Notification.Builder(c,channel).setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(kind.equals(ClockAlarms.ALARM)?"Alarm MiniLauncher":"Timer selesai").setContentText("Ketuk untuk membuka MiniLauncher.").setCategory(Notification.CATEGORY_ALARM).setPriority(Notification.PRIORITY_HIGH).setVisibility(Notification.VISIBILITY_PUBLIC).setAutoCancel(true).setContentIntent(tap).build();
        try{manager.notify(kind.equals(ClockAlarms.ALARM)?101:102,notification);}catch(SecurityException ignored){}
    }
}
