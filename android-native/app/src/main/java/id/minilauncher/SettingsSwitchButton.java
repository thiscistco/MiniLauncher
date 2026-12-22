package id.minilauncher;

import android.content.Context;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;

/** The switch artwork is drawn by BinderView; this hit target exposes its actual state. */
final class SettingsSwitchButton extends Button {
    private boolean checked;
    SettingsSwitchButton(Context context){super(context);}
    void setActualChecked(boolean value){
        if(checked==value)return;
        checked=value;sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
    }
    @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.Switch");info.setCheckable(true);info.setChecked(checked);
    }
}
