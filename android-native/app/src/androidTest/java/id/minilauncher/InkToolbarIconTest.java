package id.minilauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class InkToolbarIconTest {
    private static long iconHash(BinderView view) {
        float sx=view.getWidth()/960f,sy=view.getHeight()/600f;
        Bitmap image=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(image));long hash=0;
        for(int y=3;y<=19;y++)for(int x=3;x<=19;x++) {
            int color=image.getPixel(Math.round((506.1f+x)*sx),Math.round((71.925f+y)*sy));
            hash=hash*31+(Color.red(color)<110?1:0);
        }
        image.recycle();return hash;
    }
    private static void toggle(BinderView view) {
        float sx=view.getWidth()/960f,sy=view.getHeight()/600f;long t=SystemClock.uptimeMillis();
        MotionEvent down=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,517*sx,82*sy,0);
        MotionEvent up=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_UP,517*sx,82*sy,0);
        view.dispatchTouchEvent(down);view.dispatchTouchEvent(up);down.recycle();up.recycle();
    }
    @Test public void collapsedIconChangesWithToolbarAndReturnsWhenClosed() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                BinderView view=(BinderView)root.getChildAt(0);
                long collapsed=iconHash(view);toggle(view);long expanded=iconHash(view);
                assertNotEquals("Collapsed edit icon should differ from expanded M-Pen icon",collapsed,expanded);
                toggle(view);assertEquals("Closing restores the reference icon",collapsed,iconHash(view));
            });
        } finally {context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).edit().clear().commit();}
    }
    @Test public void expandedToolsHaveDistinctVisibleIcons() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                BinderView view=(BinderView)root.getChildAt(0);
                float sx=view.getWidth()/960f,sy=view.getHeight()/600f;
                long now=SystemClock.uptimeMillis();
                MotionEvent down=MotionEvent.obtain(now,now,MotionEvent.ACTION_DOWN,517*sx,82*sy,0);
                MotionEvent up=MotionEvent.obtain(now,now+20,MotionEvent.ACTION_UP,517*sx,82*sy,0);
                view.dispatchTouchEvent(down);view.dispatchTouchEvent(up);down.recycle();up.recycle();
                Bitmap image=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
                view.draw(new Canvas(image));
                Set<Long> shapes=new HashSet<>();
                for(int i=1;i<=5;i++) {
                    long hash=0;int dark=0;
                    for(int y=4;y<=19;y++)for(int x=3;x<=19;x++) {
                        int color=image.getPixel(Math.round((506.1f+22*i+x)*sx),Math.round((71.925f+y)*sy));
                        boolean ink=Color.red(color)<110;if(ink)dark++;
                        hash=hash*31+(ink?1:0);
                    }
                    assertTrue("Each tool needs a visible icon",dark>4);shapes.add(hash);
                }
                assertEquals("Tool icons should be visually distinct",5,shapes.size());image.recycle();
            });
        } finally {context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).edit().clear().commit();}
    }
}
