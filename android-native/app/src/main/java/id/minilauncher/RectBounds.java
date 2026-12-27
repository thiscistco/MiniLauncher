package id.minilauncher;
import android.app.AlertDialog;
import android.graphics.Rect;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
/** Keeps attendance-owned subdialogs inside the current attendance window. */
final class RectBounds {
    static void apply(AlertDialog dialog,Rect bounds){Window window=dialog.getWindow();if(window==null||bounds.width()<=0||bounds.height()<=0)return;window.setBackgroundDrawable(new ColorDrawable(Color.rgb(246,246,244)));window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setGravity(Gravity.TOP|Gravity.LEFT);window.setLayout(bounds.width(),bounds.height());WindowManager.LayoutParams p=window.getAttributes();p.x=bounds.left;p.y=bounds.top;window.setAttributes(p);styleButtons(window.getDecorView());}
    private static void styleButtons(android.view.View view){if(view instanceof android.widget.TextView){android.widget.TextView t=(android.widget.TextView)view;t.setTypeface(LauncherFonts.load(view.getContext()));if(t instanceof android.widget.Button)((android.widget.Button)t).setAllCaps(false);}if(view instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)view;for(int i=0;i<group.getChildCount();i++)styleButtons(group.getChildAt(i));}}
    static final class Builder extends AlertDialog.Builder {private final Rect bounds;Builder(android.content.Context context,Rect bounds){super(context);this.bounds=bounds;}@Override public AlertDialog show(){AlertDialog dialog=super.show();if(bounds!=null)apply(dialog,bounds);return dialog;}}
    private RectBounds(){}
}
