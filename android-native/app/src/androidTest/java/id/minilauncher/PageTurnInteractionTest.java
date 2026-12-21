package id.minilauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class PageTurnInteractionTest {
    private void send(BinderView view,long time,int action,float x,float y) {
        MotionEvent e=MotionEvent.obtain(time,time,action,x*view.getWidth()/960f,y*view.getHeight()/600f,0);
        view.dispatchTouchEvent(e);e.recycle();
    }
    @Test public void homeCalendarRemainsVisibleDuringEarlyForwardDrag() throws Exception {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        android.content.SharedPreferences prefs=context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                BinderView view=(BinderView)root.getChildAt(0);
                Bitmap before=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
                Bitmap during=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
                view.draw(new Canvas(before));
                long time=SystemClock.uptimeMillis();
                send(view,time,MotionEvent.ACTION_DOWN,922,100);
                send(view,time+30,MotionEvent.ACTION_MOVE,850,100);
                view.draw(new Canvas(during));
                int different=0,total=0,dark=0;
                for(int y=184;y<203;y+=2)for(int x=100;x<305;x+=2) {
                    int px=Math.round(x*view.getWidth()/960f),py=Math.round(y*view.getHeight()/600f);
                    int previous=before.getPixel(px,py);
                    if(android.graphics.Color.red(previous)<100)dark++;
                    if(previous!=during.getPixel(px,py))different++;
                    total++;
                }
                assertTrue("Calendar must be present in the test region",dark>10);
                assertTrue("Home calendar disappeared during early turn: "+different+"/"+total,different<total/20);
                send(view,time+40,MotionEvent.ACTION_CANCEL,850,100);
                before.recycle();during.recycle();
            });
        } finally {prefs.edit().clear().commit();}
    }
    @Test public void turningPaperCoversRingAtTheSpine() throws Exception {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        android.content.SharedPreferences prefs=context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                BinderView view=(BinderView)root.getChildAt(0);
                Bitmap before=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
                Bitmap during=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
                view.draw(new Canvas(before));
                long time=SystemClock.uptimeMillis();
                send(view,time,MotionEvent.ACTION_DOWN,922,100);
                send(view,time+30,MotionEvent.ACTION_MOVE,80,100);
                view.draw(new Canvas(during));
                int x=Math.round(480*view.getWidth()/960f),y=Math.round(80.8f*view.getHeight()/600f);
                int visible=android.graphics.Color.red(before.getPixel(x,y));
                int covered=android.graphics.Color.red(during.getPixel(x,y));
                assertTrue("ring should be visible before turning",visible<180);
                assertTrue("turning sheet should cover the ring at the spine",covered>visible+40);
                send(view,time+40,MotionEvent.ACTION_CANCEL,80,100);
                before.recycle();during.recycle();
            });
        } finally {prefs.edit().clear().commit();}
    }
    @Test public void draggingSecondRightTabDoesNotMoveBottomTab() throws Exception {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        android.content.SharedPreferences prefs=context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                BinderView view=(BinderView)root.getChildAt(0);
                Bitmap before=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
                Bitmap during=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
                view.draw(new Canvas(before));
                long time=SystemClock.uptimeMillis();
                send(view,time,MotionEvent.ACTION_DOWN,922,200);
                send(view,time+30,MotionEvent.ACTION_MOVE,750,200);
                view.draw(new Canvas(during));
                int different=0,total=0;
                for(int y=440;y<480;y+=2)for(int x=914;x<935;x+=2) {
                    int px=Math.round(x*view.getWidth()/960f),py=Math.round(y*view.getHeight()/600f);
                    if(before.getPixel(px,py)!=during.getPixel(px,py))different++;
                    total++;
                }
                assertTrue("Unmoved lower tab changed during drag: "+different+"/"+total,different<total/20);
                send(view,time+40,MotionEvent.ACTION_CANCEL,750,200);
                before.recycle();during.recycle();
            });
        } finally {prefs.edit().clear().commit();}
    }
}
