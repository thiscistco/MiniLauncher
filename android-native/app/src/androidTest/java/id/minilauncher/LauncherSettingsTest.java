package id.minilauncher;

import android.app.UiAutomation;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class LauncherSettingsTest {
    @Test public void settingsButtonOpensLauncherMenuAndNotificationExplanation() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                View button=root.getChildAt(2);
                assertEquals("Pengaturan MiniLauncher",button.getContentDescription());
                assertEquals(View.VISIBLE,button.getVisibility());
                assertTrue(button.isClickable());
                FrameLayout.LayoutParams bounds=(FrameLayout.LayoutParams)button.getLayoutParams();
                assertEquals(Math.round((84f+23*10.2f)*root.getWidth()/960f),bounds.leftMargin);
                assertEquals(Math.round(70.5f*root.getHeight()/600f),bounds.topMargin);
                long now=SystemClock.uptimeMillis();
                float x=bounds.leftMargin+bounds.width/2f,y=bounds.topMargin+bounds.height/2f;
                MotionEvent down=MotionEvent.obtain(now,now,MotionEvent.ACTION_DOWN,x,y,0);
                MotionEvent up=MotionEvent.obtain(now,now+20,MotionEvent.ACTION_UP,x,y,0);
                root.dispatchTouchEvent(down);root.dispatchTouchEvent(up);down.recycle();up.recycle();
            });
            UiAutomation ui=InstrumentationRegistry.getInstrumentation().getUiAutomation();
            ui.waitForIdle(200,10000);
            AccessibilityNodeInfo window=ui.getRootInActiveWindow();
            assertNotNull(window);
            assertFalse(window.findAccessibilityNodeInfosByText("Aplikasi layar utama").isEmpty());
            assertFalse(window.findAccessibilityNodeInfosByText("Tentang MiniLauncher").isEmpty());
            java.util.List<AccessibilityNodeInfo> notifications=window.findAccessibilityNodeInfosByText("Notifikasi");
            assertFalse(notifications.isEmpty());
            assertTrue(notifications.get(0).performAction(AccessibilityNodeInfo.ACTION_CLICK));
            ui.waitForIdle(200,10000);
            AccessibilityNodeInfo status=ui.getRootInActiveWindow();
            assertNotNull(status);
            assertFalse(status.findAccessibilityNodeInfosByText("Status notifikasi").isEmpty());
            ui.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK);
        }
    }
}
