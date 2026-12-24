package id.minilauncher;

import android.content.Context;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.lang.reflect.Field;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class PageEdgeSwipeTest {
    private static BinderView binder(MainActivity a){
        return (BinderView)((FrameLayout)((FrameLayout)a.findViewById(android.R.id.content)).getChildAt(0)).getChildAt(0);
    }
    private static int selected(BinderView v){try{Field f=BinderView.class.getDeclaredField("selectedTab");f.setAccessible(true);return f.getInt(v);}catch(Exception e){throw new AssertionError(e);}}
    private static void swipe(BinderView v,float x,float y,float dx){
        float sx=v.getWidth()/960f,sy=v.getHeight()/600f;long t=SystemClock.uptimeMillis();
        MotionEvent d=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,x*sx,y*sy,0);
        MotionEvent m=MotionEvent.obtain(t,t+40,MotionEvent.ACTION_MOVE,(x+dx)*sx,y*sy,0);
        MotionEvent u=MotionEvent.obtain(t,t+80,MotionEvent.ACTION_UP,(x+dx)*sx,y*sy,0);
        v.dispatchTouchEvent(d);v.dispatchTouchEvent(m);v.dispatchTouchEvent(u);d.recycle();m.recycle();u.recycle();
    }
    @Test public void marginTurnsOnePageWithoutGridInterference() throws Exception {
        Context c=ApplicationProvider.getApplicationContext();c.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(a->{BinderView v=binder(a);assertEquals(-1,selected(v));swipe(v,700,200,-100);assertEquals(-1,selected(v));swipe(v,800,60,-100);});
            SystemClock.sleep(800);
            scenario.onActivity(a->{BinderView v=binder(a);assertEquals(0,selected(v));swipe(v,150,60,100);});
            SystemClock.sleep(800);
            scenario.onActivity(a->assertEquals(-1,selected(binder(a))));
        }
    }
}
