package id.minilauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class PageInkInteractionTest {
    private void stylus(BinderView view,int action,float x,float y,long time) {
        MotionEvent.PointerProperties p=new MotionEvent.PointerProperties();p.id=0;p.toolType=MotionEvent.TOOL_TYPE_STYLUS;
        MotionEvent.PointerCoords c=new MotionEvent.PointerCoords();c.x=x*view.getWidth()/960f;c.y=y*view.getHeight()/600f;c.pressure=1;c.size=1;
        MotionEvent e=MotionEvent.obtain(time,time,action,1,new MotionEvent.PointerProperties[]{p},new MotionEvent.PointerCoords[]{c},0,0,1,1,0,0,InputDevice.SOURCE_STYLUS,0);
        view.dispatchTouchEvent(e);e.recycle();
    }
    @Test public void homeInkIsRestrictedToRightPageAndPersists() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        SharedPreferences notes=context.getSharedPreferences("home_page_ink",Context.MODE_PRIVATE);
        SharedPreferences state=context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE);
        notes.edit().clear().commit();state.edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                BinderView view=(BinderView)root.getChildAt(0);long t=SystemClock.uptimeMillis();
                stylus(view,MotionEvent.ACTION_DOWN,140,250,t);stylus(view,MotionEvent.ACTION_UP,180,250,t+20);
                stylus(view,MotionEvent.ACTION_DOWN,550,250,t+40);stylus(view,MotionEvent.ACTION_MOVE,570,260,t+60);stylus(view,MotionEvent.ACTION_UP,590,270,t+80);
            });
            PageInkStore store=new PageInkStore(notes);
            assertEquals(1,store.load().size());assertTrue(store.load().get(0).points.size()>=2);
            scenario.recreate();ViewTestUtils.awaitBinderLayout(scenario);
            assertEquals(1,store.load().size());
        } finally {notes.edit().clear().commit();state.edit().clear().commit();}
    }
}
