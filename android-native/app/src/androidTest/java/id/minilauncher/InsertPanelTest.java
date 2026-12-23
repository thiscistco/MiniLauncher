package id.minilauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class InsertPanelTest {
    private static void tap(BinderView view,float x,float y) {
        long t=SystemClock.uptimeMillis();float sx=view.getWidth()/960f,sy=view.getHeight()/600f;
        MotionEvent down=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,x*sx,y*sy,0);
        MotionEvent up=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_UP,x*sx,y*sy,0);
        view.dispatchTouchEvent(down);view.dispatchTouchEvent(up);down.recycle();up.recycle();
    }
    @Test public void anchoredPanelClosesAndInsertsGraph() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        SharedPreferences state=context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE);
        SharedPreferences objects=context.getSharedPreferences("home_page_objects",Context.MODE_PRIVATE);
        state.edit().clear().commit();objects.edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                BinderView view=(BinderView)root.getChildAt(0);
                tap(view,517,82);tap(view,649,82);assertTrue(view.isInsertPanelOpen());
                for(int i=8;i<=14;i++)assertEquals(View.VISIBLE,root.getChildAt(i).getVisibility());
                FrameLayout.LayoutParams row=(FrameLayout.LayoutParams)root.getChildAt(8).getLayoutParams();
                assertEquals(Math.round(BinderView.INSERT_X*root.getWidth()/960f),row.leftMargin);
                assertEquals(Math.round((BinderView.INSERT_Y+BinderView.INSERT_ROW)*root.getHeight()/600f),row.topMargin);
                root.getChildAt(14).performClick();assertFalse(view.isInsertPanelOpen());
                tap(view,649,82);assertTrue(view.isInsertPanelOpen());
                root.getChildAt(10).performClick();assertFalse(view.isInsertPanelOpen());
                tap(view,649,82);assertTrue(view.isInsertPanelOpen());activity.onBackPressed();assertFalse(view.isInsertPanelOpen());
            });
            assertEquals(PageObjectStore.GRAPH,new PageObjectStore(objects).load().get(0).type);
        } finally {state.edit().clear().commit();objects.edit().clear().commit();}
    }
    @Test public void todayHatchHasLightGrayBackgroundAndNoRing() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        BinderView view=new BinderView(context);
        Method hatch=BinderView.class.getDeclaredMethod("drawCalendarHatch",Canvas.class,float.class,float.class,float.class,float.class,boolean.class);
        hatch.setAccessible(true);Bitmap image=Bitmap.createBitmap(40,30,Bitmap.Config.ARGB_8888);
        image.eraseColor(Color.WHITE);hatch.invoke(view,new Canvas(image),2f,2f,30f,20f,true);
        int min=255,max=0;for(int y=4;y<20;y++)for(int x=4;x<30;x++) {
            int color=image.getPixel(x,y);assertEquals(Color.red(color),Color.green(color));assertEquals(Color.red(color),Color.blue(color));
            min=Math.min(min,Color.red(color));max=Math.max(max,Color.red(color));
        }
        assertTrue("hatch stays light",min>=200);assertTrue("hatch has visible lines",max>min);image.recycle();
    }
}
