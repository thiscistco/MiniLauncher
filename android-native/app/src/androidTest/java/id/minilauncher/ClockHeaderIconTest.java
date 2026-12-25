package id.minilauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class ClockHeaderIconTest {
    @Test public void onlyActiveAlarmUsesIconIndicator() throws Exception {
        Context c=ApplicationProvider.getApplicationContext();SharedPreferences p=ClockAlarms.prefs(c);p.edit().remove("timer").remove("stopwatch_start").remove("stopwatch_base").putLong("alarm",System.currentTimeMillis()+3600000).commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);scenario.onActivity(a->{try{
                FrameLayout root=(FrameLayout)((FrameLayout)a.findViewById(android.R.id.content)).getChildAt(0);
                BinderView binder=(BinderView)root.getChildAt(0);java.lang.reflect.Method m=BinderView.class.getDeclaredMethod("clockHeaderStatus");m.setAccessible(true);
                assertEquals("alarm-icon",m.invoke(binder));p.edit().remove("alarm").commit();assertNull(m.invoke(binder));
            }catch(Exception e){throw new AssertionError(e);}});
        }finally{p.edit().remove("alarm").commit();}
    }
}
