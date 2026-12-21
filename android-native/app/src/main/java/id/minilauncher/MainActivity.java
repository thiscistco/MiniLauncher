package id.minilauncher;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

/** Native work in progress. This activity deliberately is not registered as HOME. */
public final class MainActivity extends Activity {
    private FrameLayout root;
    private BinderView binder;
    private EditText search;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        root=new FrameLayout(this);
        binder=new BinderView(this);
        root.addView(binder,new FrameLayout.LayoutParams(-1,-1));
        search=new EditText(this);
        search.setSingleLine(true);
        search.setBackgroundColor(Color.TRANSPARENT);
        search.setPadding(0,0,0,0);
        search.setTextColor(Color.rgb(27,27,27));
        search.setTypeface(Typeface.createFromAsset(getAssets(),"fonts/JustAnotherHand-Regular.ttf"));
        search.setGravity(Gravity.CENTER);
        search.setContentDescription("Cari aplikasi");
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        search.setOnEditorActionListener((v,action,event)->{
            if(action==EditorInfo.IME_ACTION_SEARCH){
                Toast.makeText(this,"Pencarian aplikasi belum tersedia",Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
        root.addView(search,new FrameLayout.LayoutParams(1,1));
        root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,oright,ob)->positionSearch());
        setContentView(root);
    }
    private void positionSearch() {
        if(root.getWidth()==0||root.getHeight()==0)return;
        float sx=root.getWidth()/960f, sy=root.getHeight()/600f;
        // The form begins at grid column 2, row 38; reserve its first two cells for the icon.
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(Math.round(19*11.55f*sx),Math.round(2*11.05f*sy));
        p.leftMargin=Math.round((42f+3*11.55f)*sx);
        p.topMargin=Math.round((95f+37*11.05f)*sy);
        search.setLayoutParams(p);
        search.setTextSize(TypedValue.COMPLEX_UNIT_PX,15f*sy);
    }
    void setSearchVisible(boolean visible) {
        if(search==null)return;
        if(!visible)search.clearFocus();
        search.setVisibility(visible?View.VISIBLE:View.INVISIBLE);
    }
}
