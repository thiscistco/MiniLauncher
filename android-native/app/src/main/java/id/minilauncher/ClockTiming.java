package id.minilauncher;

import java.util.Calendar;

final class ClockTiming {
    static long nextAlarm(Calendar now,int hour,int minute){
        Calendar target=(Calendar)now.clone();target.set(Calendar.HOUR_OF_DAY,hour);target.set(Calendar.MINUTE,minute);target.set(Calendar.SECOND,0);target.set(Calendar.MILLISECOND,0);
        if(target.getTimeInMillis()<=now.getTimeInMillis())target.add(Calendar.DAY_OF_YEAR,1);
        return target.getTimeInMillis();
    }
    static long timerMillis(int hour,int minute,int second){return (hour*3600L+minute*60L+second)*1000L;}
    static long stopwatch(long base,long start,long now){return base+(start>0?Math.max(0,now-start):0);}
    private ClockTiming(){}
}
