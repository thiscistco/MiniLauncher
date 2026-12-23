package id.minilauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Method;
import java.util.Calendar;
import java.util.GregorianCalendar;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class CalendarPencilHatchTest {
    private static Calendar date(int year,int month,int day,int hour){return new GregorianCalendar(year,month-1,day,hour,0,0);}
    @Test public void marksLocalDatesAcrossMonthsYearsAndLeapDays() {
        Calendar today=date(2028,3,1,1);
        assertEquals(1,BinderView.calendarDayMarker(date(2028,3,1,23),today));
        assertEquals(2,BinderView.calendarDayMarker(date(2028,2,29,23),today));
        assertEquals(2,BinderView.calendarDayMarker(date(2027,12,31,23),today));
        assertEquals(0,BinderView.calendarDayMarker(date(2028,3,2,0),today));
        assertEquals(0,BinderView.calendarDayMarker(date(2029,1,1,0),today));
    }
    @Test public void earlierDaysAreDarkerAndBothHavePencilTexture() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();BinderView view=new BinderView(context);
        Method hatch=BinderView.class.getDeclaredMethod("drawCalendarHatch",Canvas.class,float.class,float.class,float.class,float.class,boolean.class);
        hatch.setAccessible(true);Bitmap bitmap=Bitmap.createBitmap(80,30,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(bitmap);
        bitmap.eraseColor(Color.WHITE);hatch.invoke(view,canvas,2f,2f,30f,20f,true);hatch.invoke(view,canvas,42f,2f,30f,20f,false);
        int[] min={255,255},max={0,0},sum={0,0};int count=0;
        for(int y=4;y<20;y++)for(int x=4;x<30;x++) {
            for(int i=0;i<2;i++) {int p=bitmap.getPixel(x+i*40,y),r=Color.red(p);
                assertEquals(r,Color.green(p));assertEquals(r,Color.blue(p));
                min[i]=Math.min(min[i],r);max[i]=Math.max(max[i],r);sum[i]+=r;}
            count++;
        }
        assertTrue("today has pencil strokes",max[0]>min[0]);assertTrue("past has pencil strokes",max[1]>min[1]);
        assertTrue("past must be darker than today",sum[1]/count<sum[0]/count);bitmap.recycle();
    }
}
