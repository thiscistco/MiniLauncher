package id.minilauncher;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class NotificationServiceTest {
    @Test public void serviceRequiresSystemNotificationListenerBindingPermission() throws Exception {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        ServiceInfo info=context.getPackageManager().getServiceInfo(
                new ComponentName(context,NotificationStatusService.class),PackageManager.GET_META_DATA);
        assertTrue(info.exported);
        assertEquals("android.permission.BIND_NOTIFICATION_LISTENER_SERVICE",info.permission);
    }
}
