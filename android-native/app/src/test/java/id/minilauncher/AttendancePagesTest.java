package id.minilauncher;
import org.junit.Test;
import static org.junit.Assert.*;
public final class AttendancePagesTest {
    @Test public void everyMeetingAppearsExactlyOnceBeforeRecap(){for(int count=2;count<=60;count++){int next=1;int recap=AttendancePages.recapSpread(count);for(int spread=0;spread<recap;spread++)for(int side=0;side<2;side++){int first=AttendancePages.first(spread,side),last=AttendancePages.last(count,spread,side);if(first<=last){assertEquals(next,first);next=last+1;assertTrue(last-first+1<=(side==0?7:17));}}assertEquals(count+1,next);}assertEquals(2,AttendancePages.recapSpread(30));assertEquals(3,AttendancePages.recapSpread(60));}
}
