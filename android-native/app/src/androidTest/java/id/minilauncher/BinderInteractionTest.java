package id.minilauncher;

import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class BinderInteractionTest {
    private void tap(BinderView view,float x,float y) {
        float sx=view.getWidth()/960f,sy=view.getHeight()/600f;
        long time=SystemClock.uptimeMillis();
        MotionEvent down=MotionEvent.obtain(time,time,MotionEvent.ACTION_DOWN,x*sx,y*sy,0);
        MotionEvent up=MotionEvent.obtain(time,time+30,MotionEvent.ACTION_UP,x*sx,y*sy,0);
        view.dispatchTouchEvent(down);view.dispatchTouchEvent(up);down.recycle();up.recycle();
    }
    @Test public void searchIsEditableAndReturnsAfterTabTurn() {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(activity->{
                FrameLayout content=activity.findViewById(android.R.id.content);
                FrameLayout root=(FrameLayout)content.getChildAt(0);
                EditText input=(EditText)root.getChildAt(1);
                assertEquals(View.VISIBLE,input.getVisibility());
                assertNull(input.getHint());
                input.setText("Pengujian");assertEquals("Pengujian",input.getText().toString());
                tap((BinderView)root.getChildAt(0),950,80);
            });
            SystemClock.sleep(800);
            scenario.onActivity(activity->{
                FrameLayout content=activity.findViewById(android.R.id.content);
                FrameLayout root=(FrameLayout)content.getChildAt(0);
                assertEquals(View.INVISIBLE,root.getChildAt(1).getVisibility());
                tap((BinderView)root.getChildAt(0),10,80);
            });
            SystemClock.sleep(800);
            scenario.onActivity(activity->{
                FrameLayout content=activity.findViewById(android.R.id.content);
                FrameLayout root=(FrameLayout)content.getChildAt(0);
                EditText input=(EditText)root.getChildAt(1);
                assertEquals(View.VISIBLE,input.getVisibility());
                assertEquals("Pengujian",input.getText().toString());
            });
        }
    }
}
