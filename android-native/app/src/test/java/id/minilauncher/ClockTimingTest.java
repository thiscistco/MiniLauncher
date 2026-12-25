package id.minilauncher;

import java.util.Calendar;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;

public final class ClockTimingTest {
    private Calendar time(int day,int hour,int minute){Calendar c=Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta"));c.clear();c.set(2026,Calendar.DECEMBER,day,hour,minute,0);return c;}
    @Test public void alarmUsesNextOccurrence(){Calendar now=time(15,10,30);assertEquals(time(15,11,0).getTimeInMillis(),ClockTiming.nextAlarm(now,11,0));assertEquals(time(16,10,30).getTimeInMillis(),ClockTiming.nextAlarm(now,10,30));assertEquals(time(16,9,0).getTimeInMillis(),ClockTiming.nextAlarm(now,9,0));}
    @Test public void weeklyAlarmSelectsNextDay(){Calendar now=time(15,10,30);int monday=1<<(Calendar.MONDAY-1);assertEquals(time(21,9,0).getTimeInMillis(),ClockTiming.nextAlarm(now,9,0,monday));int tuesday=1<<(Calendar.TUESDAY-1);assertEquals(time(15,11,0).getTimeInMillis(),ClockTiming.nextAlarm(now,11,0,tuesday));assertEquals(time(22,9,0).getTimeInMillis(),ClockTiming.nextAlarm(now,9,0,tuesday));}
    @Test public void timerAndStopwatchArithmetic(){assertEquals(3723000,ClockTiming.timerMillis(1,2,3));assertEquals(0,ClockTiming.timerMillis(0,0,0));assertEquals(2500,ClockTiming.stopwatch(500,1000,3000));assertEquals(500,ClockTiming.stopwatch(500,0,3000));}
}
