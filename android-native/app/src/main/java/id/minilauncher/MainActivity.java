package id.minilauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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

/** Native binder activity; the user can choose it as the Android HOME app. */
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
                showAppSearchResults();
                return true;
            }
            return false;
        });
        root.addView(search,new FrameLayout.LayoutParams(1,1));
        setSearchVisible(binder.isHomePage());
        root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,oright,ob)->positionSearch());
        setContentView(root);
    }
    private void showAppSearchResults() {
        String query=search.getText().toString().trim();
        if(query.isEmpty()) {
            Toast.makeText(this,"Ketik nama aplikasi",Toast.LENGTH_SHORT).show();
            return;
        }
        PackageManager pm=getPackageManager();
        Intent intent=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> results=new ArrayList<>();
        for(ResolveInfo info:pm.queryIntentActivities(intent,0)) {
            if(info.activityInfo==null || getPackageName().equals(info.activityInfo.packageName))continue;
            String label=info.loadLabel(pm).toString();
            if(AppSearch.matches(query,label,info.activityInfo.packageName))results.add(info);
        }
        Collections.sort(results,new ResolveInfo.DisplayNameComparator(pm));
        if(results.isEmpty()) {
            Toast.makeText(this,"Aplikasi tidak ditemukan",Toast.LENGTH_SHORT).show();
            return;
        }
        CharSequence[] labels=new CharSequence[results.size()];
        for(int i=0;i<results.size();i++)labels[i]=results.get(i).loadLabel(pm);
        new AlertDialog.Builder(this).setTitle("Aplikasi")
                .setItems(labels,(dialog,which)->{
                    ResolveInfo result=results.get(which);
                    Intent launch=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                            .setComponent(new ComponentName(result.activityInfo.packageName,result.activityInfo.name))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    try { startActivity(launch); }
                    catch(ActivityNotFoundException | SecurityException e) {
                        Toast.makeText(this,"Aplikasi tidak dapat dibuka",Toast.LENGTH_SHORT).show();
                    }
                }).setNegativeButton("Batal",null).show();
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
