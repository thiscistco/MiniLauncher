package id.minilauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class AttendanceTurnSnapshotTest {
    @Test public void detachedSnapshotsKeepBothAttendancePagesWithoutReplacingLiveViews() throws Exception {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).edit().clear().commit();
        context.getSharedPreferences("attendance_v1",Context.MODE_PRIVATE).edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{try{
                Field dialogField=MainActivity.class.getDeclaredField("attendanceDialog");dialogField.setAccessible(true);AttendanceDialog dialog=(AttendanceDialog)dialogField.get(activity);
                Field paperField=AttendanceDialog.class.getDeclaredField("paper");paperField.setAccessible(true);View[] paper=(View[])paperField.get(dialog);View left=paper[0],right=paper[1];
                Field spreadField=AttendanceDialog.class.getDeclaredField("spread");spreadField.setAccessible(true);int spread=spreadField.getInt(dialog);
                Bitmap bitmap=Bitmap.createBitmap(960,600,Bitmap.Config.ARGB_8888);bitmap.eraseColor(Color.TRANSPARENT);dialog.drawPageSnapshot(new Canvas(bitmap),0);
                int l=0,r=0;for(int y=95;y<525;y+=2)for(int x=90;x<870;x+=2)if(Color.alpha(bitmap.getPixel(x,y))>0){if(x<480)l++;else r++;}
                assertTrue("left table visible in snapshot",l>100);assertTrue("right table visible in snapshot",r>100);
                dialog.drawPageSnapshot(new Canvas(bitmap),1);assertSame(left,paper[0]);assertSame(right,paper[1]);assertEquals(spread,spreadField.getInt(dialog));bitmap.recycle();
            }catch(Exception e){throw new AssertionError(e);}});
        }
    }
}
