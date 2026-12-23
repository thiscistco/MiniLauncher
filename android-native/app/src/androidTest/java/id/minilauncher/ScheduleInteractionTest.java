package id.minilauncher;

import android.content.Context;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class ScheduleInteractionTest {
    @Test public void editIconEnablesAndDisablesSelection() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).edit().clear().commit();
        context.getSharedPreferences("teaching_schedule",Context.MODE_PRIVATE).edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                try {
                    FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                    BinderView view=(BinderView)root.getChildAt(0);Field field=BinderView.class.getDeclaredField("scheduleEditing");field.setAccessible(true);
                    assertFalse(field.getBoolean(view));tap(view,430,325);assertTrue(field.getBoolean(view));tap(view,430,325);assertFalse(field.getBoolean(view));
                } catch(Exception e){throw new AssertionError(e);}
            });
        }
    }
    private static void tap(BinderView view,float x,float y){
        float sx=view.getWidth()/960f,sy=view.getHeight()/600f;long t=SystemClock.uptimeMillis();
        MotionEvent down=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,x*sx,y*sy,0),up=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_UP,x*sx,y*sy,0);
        view.dispatchTouchEvent(down);view.dispatchTouchEvent(up);down.recycle();up.recycle();
    }
}
