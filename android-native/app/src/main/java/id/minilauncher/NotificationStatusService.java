package id.minilauncher;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/** Counts notifications; media sessions are queried separately only when the user requests them. */
public final class NotificationStatusService extends NotificationListenerService {
    // -1 means the listener has not connected (or has been disconnected).
    private static volatile int activeCount = -1;
    static int activeCount() { return activeCount; }
    @Override public void onListenerConnected() { super.onListenerConnected(); updateCount(); }
    @Override public void onListenerDisconnected() { activeCount=-1; super.onListenerDisconnected(); }
    @Override public void onNotificationPosted(StatusBarNotification notification) { updateCount(); }
    @Override public void onNotificationRemoved(StatusBarNotification notification) { updateCount(); }
    @Override public void onDestroy() { activeCount=-1; super.onDestroy(); }
    private void updateCount() {
        try {
            StatusBarNotification[] active=getActiveNotifications();
            activeCount=active==null?-1:active.length;
        } catch (SecurityException | IllegalStateException e) { activeCount=-1; }
    }
}
