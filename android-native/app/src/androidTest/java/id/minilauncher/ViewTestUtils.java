package id.minilauncher;

import android.view.View;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.assertTrue;

final class ViewTestUtils {
    private ViewTestUtils() {}
    static void awaitBinderLayout(ActivityScenario<MainActivity> scenario) throws InterruptedException {
        CountDownLatch ready=new CountDownLatch(1);
        scenario.onActivity(activity->{
            FrameLayout content=activity.findViewById(android.R.id.content);
            FrameLayout root=(FrameLayout)content.getChildAt(0);
            View view=root.getChildAt(0);
            if(view.getWidth()>0 && view.getHeight()>0) {ready.countDown();return;}
            view.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int oright,int ob) {
                    if(r>l && b>t){v.removeOnLayoutChangeListener(this);ready.countDown();}
                }
            });
        });
        assertTrue("Binder did not receive a nonzero layout",ready.await(15,TimeUnit.SECONDS));
    }
}
