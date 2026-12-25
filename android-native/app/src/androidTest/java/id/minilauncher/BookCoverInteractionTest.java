package id.minilauncher;

import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class BookCoverInteractionTest {
    private static void swipe(BinderView v,float x,float y,float delta){float sx=v.getWidth()/960f,sy=v.getHeight()/600f;long t=SystemClock.uptimeMillis();MotionEvent d=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,x*sx,y*sy,0),m=MotionEvent.obtain(t,t+40,MotionEvent.ACTION_MOVE,(x+delta)*sx,y*sy,0),u=MotionEvent.obtain(t,t+80,MotionEvent.ACTION_UP,(x+delta)*sx,y*sy,0);v.dispatchTouchEvent(d);v.dispatchTouchEvent(m);v.dispatchTouchEvent(u);d.recycle();m.recycle();u.recycle();}
    @Test public void coverSwipesCloseAndReopenWithoutChangingPage() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);scenario.onActivity(a->{try{FrameLayout root=(FrameLayout)((FrameLayout)a.findViewById(android.R.id.content)).getChildAt(0);BinderView v=(BinderView)root.getChildAt(0);java.lang.reflect.Field closed=BinderView.class.getDeclaredField("bookClosed"),selected=BinderView.class.getDeclaredField("selectedTab");closed.setAccessible(true);selected.setAccessible(true);int before=selected.getInt(v);swipe(v,200,35,90);assertTrue(closed.getBoolean(v));assertEquals(before,selected.getInt(v));swipe(v,800,300,-90);assertFalse(closed.getBoolean(v));assertEquals(before,selected.getInt(v));}catch(Exception e){throw new AssertionError(e);}});
        }
    }
}
