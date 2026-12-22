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
    private void touch(BinderView v,int action,long t,int tool,float... coords) {
        int count=coords.length/2;
        MotionEvent.PointerProperties[] ps=new MotionEvent.PointerProperties[count];
        MotionEvent.PointerCoords[] cs=new MotionEvent.PointerCoords[count];
        for(int i=0;i<count;i++) {
            ps[i]=new MotionEvent.PointerProperties();ps[i].id=i;ps[i].toolType=tool;
            cs[i]=new MotionEvent.PointerCoords();cs[i].x=coords[2*i]*v.getWidth()/960f;cs[i].y=coords[2*i+1]*v.getHeight()/600f;cs[i].pressure=1;cs[i].size=1;
        }
        MotionEvent e=MotionEvent.obtain(t,t,action,count,ps,cs,0,0,1,1,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);
        v.dispatchTouchEvent(e);e.recycle();
    }
    @Test public void twoFingerRulerMovesAndConstrainsStylusStroke() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        SharedPreferences notes=context.getSharedPreferences("home_page_ink",Context.MODE_PRIVATE);
        SharedPreferences state=context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE);
        notes.edit().clear().commit();state.edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                BinderView v=(BinderView)root.getChildAt(0);long t=SystemClock.uptimeMillis();
                touch(v,MotionEvent.ACTION_DOWN,t,MotionEvent.TOOL_TYPE_FINGER,517,82);
                touch(v,MotionEvent.ACTION_UP,t+20,MotionEvent.TOOL_TYPE_FINGER,517,82);
                touch(v,MotionEvent.ACTION_DOWN,t+40,MotionEvent.TOOL_TYPE_FINGER,627,82);
                touch(v,MotionEvent.ACTION_UP,t+60,MotionEvent.TOOL_TYPE_FINGER,627,82);
                touch(v,MotionEvent.ACTION_DOWN,t+80,MotionEvent.TOOL_TYPE_FINGER,640,300);
                touch(v,MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),t+100,MotionEvent.TOOL_TYPE_FINGER,640,300,740,300);
                touch(v,MotionEvent.ACTION_MOVE,t+120,MotionEvent.TOOL_TYPE_FINGER,710,270,710,370);
                touch(v,MotionEvent.ACTION_POINTER_UP|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),t+140,MotionEvent.TOOL_TYPE_FINGER,710,270,710,370);
                touch(v,MotionEvent.ACTION_UP,t+160,MotionEvent.TOOL_TYPE_FINGER,710,270);
                stylus(v,MotionEvent.ACTION_DOWN,710,300,t+180);
                stylus(v,MotionEvent.ACTION_MOVE,710,320,t+200);
                stylus(v,MotionEvent.ACTION_UP,710,340,t+220);
            });
            java.util.List<PageInkStore.Stroke> strokes=new PageInkStore(notes).load();
            assertEquals(1,strokes.size());assertEquals(2,strokes.get(0).points.size());
            assertEquals(722,strokes.get(0).points.get(0).x,.2f);
            assertEquals(722,strokes.get(0).points.get(1).x,.2f);
            assertEquals(300,strokes.get(0).points.get(0).y,.2f);
            assertEquals(340,strokes.get(0).points.get(1).y,.2f);
        } finally {notes.edit().clear().commit();state.edit().clear().commit();}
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
