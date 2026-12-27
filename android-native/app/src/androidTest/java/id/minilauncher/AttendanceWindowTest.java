package id.minilauncher;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class AttendanceWindowTest {
    private static View field(MainActivity activity,String name){try{Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return (View)f.get(activity);}catch(Exception e){throw new AssertionError(e);}}
    private static void inside(AttendanceWindow window,FrameLayout root,boolean right){FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)window.getLayoutParams();float sx=root.getWidth()/960f,sy=root.getHeight()/600f,x=(right?506.1f:84f)*sx,y=97.2f*sy;assertTrue(p.leftMargin>=x-1);assertTrue(p.topMargin>=y-1);assertTrue(p.leftMargin+p.width<=x+36*10.2f*sx+1);assertTrue(p.topMargin+p.height<=y+45*9.5f*sy+1);}
    private static void drag(View target,float delta){long now=SystemClock.uptimeMillis();MotionEvent down=MotionEvent.obtain(now,now,MotionEvent.ACTION_DOWN,5,5,0),move=MotionEvent.obtain(now,now+10,MotionEvent.ACTION_MOVE,5+delta,5,0),up=MotionEvent.obtain(now,now+20,MotionEvent.ACTION_UP,5+delta,5,0);target.dispatchTouchEvent(down);target.dispatchTouchEvent(move);target.dispatchTouchEvent(up);down.recycle();move.recycle();up.recycle();}
    @Test public void fitsMovesAndMinimizes() throws Exception {AtomicReference<AttendanceWindow> ref=new AtomicReference<>();AtomicBoolean minimized=new AtomicBoolean(),closed=new AtomicBoolean();try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ViewTestUtils.awaitBinderLayout(scenario);scenario.onActivity(a->{FrameLayout root=a.attendanceRoot();View plus=field(a,"attendanceButton");FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)plus.getLayoutParams();float sx=root.getWidth()/960f,sy=root.getHeight()/600f;assertTrue(p.leftMargin+p.width<=84f*sx+1);assertTrue(p.topMargin+p.height<=97.2f*sy+1);AttendanceWindow window=new AttendanceWindow(a,root,new View(a),()->minimized.set(true),()->closed.set(true));ref.set(window);window.show();inside(window,root,true);});InstrumentationRegistry.getInstrumentation().waitForIdleSync();scenario.onActivity(a->{AttendanceWindow window=ref.get();FrameLayout root=a.attendanceRoot();android.view.ViewGroup column=(android.view.ViewGroup)window.getChildAt(0);android.view.ViewGroup header=(android.view.ViewGroup)column.getChildAt(0);View title=header.getChildAt(0);drag(title,-root.getWidth()*.5f);inside(window,root,false);window.minimize();assertTrue(minimized.get());assertFalse(window.isShowing());window.restore();assertTrue(window.isShowing());inside(window,root,false);window.dismiss();assertTrue(closed.get());});}}
}
