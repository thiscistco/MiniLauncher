package id.minilauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.PopupWindow;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class InkColorPickerTest {
    private static void tap(BinderView v,float x,float y) {
        long t=SystemClock.uptimeMillis();float sx=v.getWidth()/960f,sy=v.getHeight()/600f;
        MotionEvent down=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,x*sx,y*sy,0);
        MotionEvent up=MotionEvent.obtain(t,t+20,MotionEvent.ACTION_UP,x*sx,y*sy,0);
        v.dispatchTouchEvent(down);v.dispatchTouchEvent(up);down.recycle();up.recycle();
    }
    private static void pen(BinderView v,int action,float x,float y,long t) {
        MotionEvent.PointerProperties p=new MotionEvent.PointerProperties();p.id=0;p.toolType=MotionEvent.TOOL_TYPE_STYLUS;
        MotionEvent.PointerCoords c=new MotionEvent.PointerCoords();c.x=x*v.getWidth()/960f;c.y=y*v.getHeight()/600f;c.pressure=1;c.size=1;
        MotionEvent event=MotionEvent.obtain(t,t,action,1,new MotionEvent.PointerProperties[]{p},new MotionEvent.PointerCoords[]{c},0,0,1,1,0,0,InputDevice.SOURCE_STYLUS,0);
        v.dispatchTouchEvent(event);event.recycle();
    }
    @Test public void legacyInkMigratesAndColorSurvivesEraseAndRecreation() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        SharedPreferences prefs=context.getSharedPreferences("home_page_ink",Context.MODE_PRIVATE);
        SharedPreferences state=context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE);
        prefs.edit().clear().putString("home_right_ink_v1","{\"version\":1,\"strokes\":[{\"tool\":0,\"points\":[[550,220],[650,220]]}]}").commit();
        state.edit().clear().commit();
        int chosen=InkColorPalette.colorAt(6,5);
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                try {
                    FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                    BinderView binder=(BinderView)root.getChildAt(0);View picker=root.getChildAt(7);
                    assertEquals(View.INVISIBLE,picker.getVisibility());binder.toggleGeometryToolbar();assertEquals(View.VISIBLE,picker.getVisibility());tap(binder,517,82);
                    FrameLayout.LayoutParams bounds=(FrameLayout.LayoutParams)picker.getLayoutParams();
                    float scale=root.getWidth()/960f;
                    assertEquals(Math.round(BinderView.GEOMETRY_X*scale),bounds.leftMargin);
                    float sy=root.getHeight()/600f;assertEquals(Math.round(BinderView.GEOMETRY_W*scale),bounds.width);assertEquals(Math.round(BinderView.GEOMETRY_H*sy),bounds.height);assertEquals(Math.round((BinderView.GEOMETRY_Y+3*BinderView.GEOMETRY_H)*sy),bounds.topMargin);
                    Field geometryField=MainActivity.class.getDeclaredField("geometryToggle"),plusField=MainActivity.class.getDeclaredField("addPageButton"),leftField=MainActivity.class.getDeclaredField("attendanceButton"),calculatorField=MainActivity.class.getDeclaredField("calculatorDock");geometryField.setAccessible(true);plusField.setAccessible(true);leftField.setAccessible(true);calculatorField.setAccessible(true);FrameLayout.LayoutParams toggle=(FrameLayout.LayoutParams)((View)geometryField.get(activity)).getLayoutParams(),plus=(FrameLayout.LayoutParams)((View)plusField.get(activity)).getLayoutParams(),left=(FrameLayout.LayoutParams)((View)leftField.get(activity)).getLayoutParams(),calculator=(FrameLayout.LayoutParams)((View)calculatorField.get(activity)).getLayoutParams();
                    assertEquals(Math.round(BinderView.GEOMETRY_Y*sy),toggle.topMargin);assertEquals(bounds.width,toggle.width);assertEquals(bounds.height,toggle.height);assertEquals(bounds.leftMargin,plus.leftMargin);assertEquals(bounds.width,calculator.width);assertEquals(bounds.height,calculator.height);assertTrue(Math.abs((84f*scale-left.leftMargin-left.width)-(plus.leftMargin-(506.1f+36*10.2f)*scale))<=2f);

                    picker.performClick();
                    Field field=MainActivity.class.getDeclaredField("inkPalettePopup");field.setAccessible(true);
                    PopupWindow popup=(PopupWindow)field.get(activity);assertTrue(popup.isShowing());
                    FrameLayout frame=(FrameLayout)popup.getContentView();GridLayout grid=(GridLayout)frame.getChildAt(0);
                    assertEquals(190,grid.getChildCount());grid.getChildAt(6*19+5).performClick();
                    assertEquals(Integer.valueOf(chosen),binder.getSelectedInkColor());
                    long t=SystemClock.uptimeMillis();pen(binder,MotionEvent.ACTION_DOWN,550,260,t);pen(binder,MotionEvent.ACTION_UP,650,260,t+20);
                    tap(binder,605,82);pen(binder,MotionEvent.ACTION_DOWN,600,260,t+40);pen(binder,MotionEvent.ACTION_UP,600,260,t+60);
                } catch(Exception e){throw new AssertionError(e);}
            });
            List<PageInkStore.Stroke> strokes=new PageInkStore(prefs).load();
            assertEquals(3,strokes.size());assertEquals(0xff515151,strokes.get(0).color);
            assertEquals(chosen,strokes.get(1).color);assertEquals(chosen,strokes.get(2).color);
            assertEquals(2,new org.json.JSONObject(prefs.getString("home_right_ink_v1","")).getInt("version"));
            scenario.recreate();ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                assertEquals(Integer.valueOf(chosen),((BinderView)root.getChildAt(0)).getSelectedInkColor());
            });
            assertEquals(chosen,new PageInkStore(prefs).load().get(1).color);
        } finally {prefs.edit().clear().commit();state.edit().clear().commit();}
    }
    @Test public void paletteContainsHueAndBlackWhiteEndpoints() {
        assertEquals(0xffffffff,InkColorPalette.colorAt(0,18));
        assertEquals(0xff000000,InkColorPalette.colorAt(9,18));
        assertNotEquals(InkColorPalette.colorAt(5,0),InkColorPalette.colorAt(5,9));
    }
}
