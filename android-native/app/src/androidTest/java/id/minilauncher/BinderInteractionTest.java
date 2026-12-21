package id.minilauncher;

import android.os.SystemClock;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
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
    @Test public void activityIsAvailableAsHomeWithoutChangingDefault() throws Exception {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent home=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .addCategory(Intent.CATEGORY_DEFAULT).setPackage(context.getPackageName());
        boolean found=false;
        for(ResolveInfo info:context.getPackageManager().queryIntentActivities(home,PackageManager.MATCH_DEFAULT_ONLY)) {
            if(info.activityInfo!=null && MainActivity.class.getName().equals(info.activityInfo.name))found=true;
        }
        assertTrue("MainActivity must resolve as a HOME candidate",found);
    }
    @Test public void restoredSelectedPageHidesSearchAfterRecreation() throws Exception {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        android.content.SharedPreferences prefs=context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        new BinderStateStore(prefs).save(java.util.Arrays.asList("Absen","Jurnal","Nilai","Materi","Soal","Belajar"),5,5,1);
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity->{
                FrameLayout content=activity.findViewById(android.R.id.content);
                FrameLayout root=(FrameLayout)content.getChildAt(0);
                assertEquals(View.INVISIBLE,root.getChildAt(1).getVisibility());
            });
            scenario.recreate();
            scenario.onActivity(activity->{
                FrameLayout content=activity.findViewById(android.R.id.content);
                FrameLayout root=(FrameLayout)content.getChildAt(0);
                assertEquals(View.INVISIBLE,root.getChildAt(1).getVisibility());
            });
        } finally { prefs.edit().clear().commit(); }
    }
    @Test public void searchIsEditableAndReturnsAfterTabTurn() throws Exception {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout content=activity.findViewById(android.R.id.content);
                FrameLayout root=(FrameLayout)content.getChildAt(0);
                EditText input=(EditText)root.getChildAt(1);
                assertEquals(View.VISIBLE,input.getVisibility());
                assertNull(input.getHint());
                input.setText("Pengujian");assertEquals("Pengujian",input.getText().toString());
                tap((BinderView)root.getChildAt(0),922,100);
            });
            SystemClock.sleep(800);
            scenario.onActivity(activity->{
                FrameLayout content=activity.findViewById(android.R.id.content);
                FrameLayout root=(FrameLayout)content.getChildAt(0);
                assertEquals(View.INVISIBLE,root.getChildAt(1).getVisibility());
                tap((BinderView)root.getChildAt(0),35,100);
            });
            SystemClock.sleep(800);
            scenario.onActivity(activity->{
                FrameLayout content=activity.findViewById(android.R.id.content);
                FrameLayout root=(FrameLayout)content.getChildAt(0);
                EditText input=(EditText)root.getChildAt(1);
                assertEquals(View.VISIBLE,input.getVisibility());
                assertEquals("Pengujian",input.getText().toString());
            });
        } finally {
            context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).edit().clear().commit();
        }
    }
}
