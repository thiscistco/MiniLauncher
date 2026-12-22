package id.minilauncher;

import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class LauncherSettingsTest {
    @Test public void settingsOpensAsGridAlignedPagePanelAndCloses() throws Exception {
        android.content.Context context=androidx.test.core.app.ApplicationProvider.getApplicationContext();
        context.getSharedPreferences(BinderStateStore.PREFERENCES,android.content.Context.MODE_PRIVATE).edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                BinderView binder=(BinderView)root.getChildAt(0);
                root.getChildAt(2).performClick();assertTrue(binder.isSettingsPanelOpen());
                float sx=root.getWidth()/960f,sy=root.getHeight()/600f;
                for(int i=0;i<3;i++) {
                    View button=root.getChildAt(3+i);assertEquals(View.VISIBLE,button.getVisibility());
                    assertTrue(button.isClickable());
                    FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)button.getLayoutParams();
                    assertEquals(Math.round((506.1f+10.2f)*sx),p.leftMargin);
                    assertEquals(Math.round((97.2f+3*9.5f+i*2*9.5f)*sy),p.topMargin);
                    assertEquals(Math.round(33*10.2f*sx),p.width);
                }
                assertEquals("Tutup pengaturan",root.getChildAt(6).getContentDescription());
                root.getChildAt(6).performClick();assertFalse(binder.isSettingsPanelOpen());
                assertEquals(View.INVISIBLE,root.getChildAt(3).getVisibility());
            });
        } finally {context.getSharedPreferences(BinderStateStore.PREFERENCES,android.content.Context.MODE_PRIVATE).edit().clear().commit();}
    }
    @Test public void settingsButtonIsAccessibleAndReceivesTouch() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            java.util.concurrent.CountDownLatch positioned=new java.util.concurrent.CountDownLatch(1);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                View button=root.getChildAt(2);
                if(button.getLeft()>1 && button.getWidth()>1) { positioned.countDown(); return; }
                button.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    @Override public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int oright,int ob) {
                        if(l>1 && r-l>1) {v.removeOnLayoutChangeListener(this);positioned.countDown();}
                    }
                });
            });
            assertTrue("Settings control was not positioned",positioned.await(15,java.util.concurrent.TimeUnit.SECONDS));
            final boolean[] clicked={false};
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                View button=root.getChildAt(2);
                assertEquals("Pengaturan MiniLauncher",button.getContentDescription());
                assertEquals(View.VISIBLE,button.getVisibility());
                assertTrue(button.isClickable());
                FrameLayout.LayoutParams bounds=(FrameLayout.LayoutParams)button.getLayoutParams();
                assertEquals(Math.round((84f+33*10.2f)*root.getWidth()/960f),bounds.leftMargin);
                assertEquals(Math.round(70.5f*root.getHeight()/600f),bounds.topMargin);
                button.setOnClickListener(v->clicked[0]=true);
                long now=SystemClock.uptimeMillis();
                float x=bounds.leftMargin+bounds.width/2f,y=bounds.topMargin+bounds.height/2f;
                MotionEvent down=MotionEvent.obtain(now,now,MotionEvent.ACTION_DOWN,x,y,0);
                MotionEvent up=MotionEvent.obtain(now,now+20,MotionEvent.ACTION_UP,x,y,0);
                root.dispatchTouchEvent(down);root.dispatchTouchEvent(up);down.recycle();up.recycle();
            });
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            assertTrue("Touch on the icon must reach the settings control",clicked[0]);
        }
    }
}
