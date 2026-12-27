package id.minilauncher;

import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class AttendanceInkCellTest {
    private static MotionEvent stylus(long down,long when,int action,float x,float y){MotionEvent.PointerProperties p=new MotionEvent.PointerProperties();p.id=0;p.toolType=MotionEvent.TOOL_TYPE_STYLUS;MotionEvent.PointerCoords c=new MotionEvent.PointerCoords();c.x=x;c.y=y;c.pressure=1;c.size=1;return MotionEvent.obtain(down,when,action,1,new MotionEvent.PointerProperties[]{p},new MotionEvent.PointerCoords[]{c},0,0,1,1,0,0,InputDevice.SOURCE_STYLUS,0);}
    private static void stroke(AttendanceInkCell cell,float x1,float y1,float x2,float y2){long t=SystemClock.uptimeMillis();MotionEvent a=stylus(t,t,MotionEvent.ACTION_DOWN,x1,y1),b=stylus(t,t+10,MotionEvent.ACTION_MOVE,x2,y2),c=stylus(t,t+20,MotionEvent.ACTION_UP,x2,y2);cell.dispatchTouchEvent(a);cell.dispatchTouchEvent(b);cell.dispatchTouchEvent(c);a.recycle();b.recycle();c.recycle();}
    @Test public void stylusStrokesAreGroupedAndTapStillOpensManualChoice() throws Exception {
        AtomicInteger calls=new AtomicInteger(),clicks=new AtomicInteger();CountDownLatch recognized=new CountDownLatch(1);AtomicReference<AttendanceInkCell> ref=new AtomicReference<>();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ViewTestUtils.awaitBinderLayout(scenario);scenario.onActivity(a->{FrameLayout root=a.attendanceRoot();AttendanceInkCell cell=new AttendanceInkCell(a,(target,ink,revision)->{assertTrue(target.finish(revision));calls.incrementAndGet();target.clearInk();recognized.countDown();});cell.setOnClickListener(v->clicks.incrementAndGet());root.addView(cell,new FrameLayout.LayoutParams(100,100));ref.set(cell);});InstrumentationRegistry.getInstrumentation().waitForIdleSync();scenario.onActivity(a->{AttendanceInkCell cell=ref.get();stroke(cell,10,10,10,80);stroke(cell,10,45,70,45);stroke(cell,70,10,70,80);});assertTrue("No grouped handwriting submitted",recognized.await(5,TimeUnit.SECONDS));assertEquals(1,calls.get());scenario.onActivity(a->{AttendanceInkCell cell=ref.get();stroke(cell,10,10,10,10);assertEquals(1,clicks.get());((ViewGroup)cell.getParent()).removeView(cell);});}
    }
}
