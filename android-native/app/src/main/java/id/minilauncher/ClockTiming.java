package id.minilauncher;

import java.util.Calendar;

final class ClockTiming {
    static long nextAlarm(Calendar now,int hour,int minute){
        Calendar target=(Calendar)now.clone();target.set(Calendar.HOUR_OF_DAY,hour);target.set(Calendar.MINUTE,minute);target.set(Calendar.SECOND,0);target.set(Calendar.MILLISECOND,0);
        if(target.getTimeInMillis()<=now.getTimeInMillis())target.add(Calendar.DAY_OF_YEAR,1);
        return target.getTimeInMillis();
    }
    // Bits follow Calendar.SUNDAY through Calendar.SATURDAY; zero means once.
    static long nextAlarm(Calendar now,int hour,int minute,int days){
        if(days==0)return nextAlarm(now,hour,minute);
        Calendar candidate=(Calendar)now.clone();candidate.set(Calendar.HOUR_OF_DAY,hour);candidate.set(Calendar.MINUTE,minute);candidate.set(Calendar.SECOND,0);candidate.set(Calendar.MILLISECOND,0);
        for(int i=0;i<8;i++){if(candidate.after(now) && (days & (1 << (candidate.get(Calendar.DAY_OF_WEEK)-1)))!=0)return candidate.getTimeInMillis();candidate.add(Calendar.DAY_OF_YEAR,1);}
        throw new IllegalArgumentException("Hari alarm tidak valid");
    }
    static long timerMillis(int hour,int minute,int second){return (hour*3600L+minute*60L+second)*1000L;}
    static long stopwatch(long base,long start,long now){return base+(start>0?Math.max(0,now-start):0);}
    private ClockTiming(){}
}
