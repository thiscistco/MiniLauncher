package id.minilauncher;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public final class MediaWidgetTest {
    private static Object field(Object object,String name) throws Exception {Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);}
    @Test public void cardFitsGridAndPopupStaysOnRightPage() throws Exception {try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ViewTestUtils.awaitBinderLayout(scenario);scenario.onActivity(activity->{try{MediaWidget widget=(MediaWidget)field(activity,"homeMedia");LinearLayout card=(LinearLayout)field(widget,"card");FrameLayout root=activity.attendanceRoot();FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)card.getLayoutParams();float sx=root.getWidth()/960f,sy=root.getHeight()/600f;assertTrue(Math.abs(p.width-12*10.2f*sx)<=1.1);assertTrue(Math.abs(p.height-4*9.5f*sy)<=1.1);assertTrue(Math.abs(p.leftMargin-(84f+23*10.2f)*sx)<=1.1);assertTrue(Math.abs(p.topMargin-(97.2f+40*9.5f)*sy)<=1.1);card.getChildAt(0).performClick();AttendanceWindow window=(AttendanceWindow)field(widget,"window");assertNotNull(window);assertTrue(window.isShowing());FrameLayout.LayoutParams w=(FrameLayout.LayoutParams)window.getLayoutParams();assertTrue(w.leftMargin>=506.1f*sx-1);assertTrue(w.topMargin>=97.2f*sy-1);assertTrue(w.leftMargin+w.width<=(506.1f+36*10.2f)*sx+1);assertTrue(w.topMargin+w.height<=(97.2f+45*9.5f)*sy+1);widget.setHomeVisible(false);assertFalse(window.isShowing());widget.setHomeVisible(true);assertEquals(View.VISIBLE,((View)field(widget,"chip")).getVisibility());widget.close();}catch(Exception e){throw new AssertionError(e);}});}}
}
