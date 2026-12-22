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
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;

/** Native binder activity; the user can choose it as the Android HOME app. */
public final class MainActivity extends Activity {
    private FrameLayout root;
    private BinderView binder;
    private EditText search;
    private Button settingsButton;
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
        search.setShowSoftInputOnFocus(false);
        search.setFocusable(false);
        search.setOnClickListener(v->HandwritingDialog.show(this,"Cari aplikasi",search.getText().toString(),value->{
            search.setText(value);
            if(!value.trim().isEmpty())showAppSearchResults();
        }));
        search.setBackgroundColor(Color.TRANSPARENT);
        search.setPadding(0,0,0,0);
        search.setTextColor(Color.rgb(27,27,27));
        search.setTypeface(Typeface.createFromAsset(getAssets(),"fonts/JustAnotherHand-Regular.ttf"));
        search.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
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
        // The cog is drawn on the page; this transparent control supplies
        // accessible button semantics and a stable touch target.
        settingsButton=new Button(this);
        settingsButton.setText("");settingsButton.setPadding(0,0,0,0);
        settingsButton.setMinWidth(0);settingsButton.setMinimumWidth(0);
        settingsButton.setMinHeight(0);settingsButton.setMinimumHeight(0);
        settingsButton.setBackgroundColor(Color.TRANSPARENT);
        settingsButton.setContentDescription("Pengaturan MiniLauncher");
        settingsButton.setOnClickListener(v->showLauncherSettings());
        root.addView(settingsButton,new FrameLayout.LayoutParams(1,1));
        setSearchVisible(binder.isHomePage());
        root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,oright,ob)->positionSearch());
        setContentView(root);
    }
    void showLauncherSettings() {
        String[] options={"Aplikasi layar utama", "Notifikasi", "Tentang MiniLauncher"};
        new AlertDialog.Builder(this).setTitle("Pengaturan MiniLauncher")
                .setItems(options,(dialog,which)->{
                    if(which==0) {
                        try { startActivity(new Intent(Settings.ACTION_HOME_SETTINGS)); }
                        catch(ActivityNotFoundException | SecurityException e) {
                            Toast.makeText(this,"Pilih aplikasi layar utama melalui pengaturan perangkat",Toast.LENGTH_LONG).show();
                        }
                    } else if(which==1) showNotificationStatus();
                    else new AlertDialog.Builder(this).setTitle("MiniLauncher")
                            .setMessage("Versi uji native. Beberapa fitur dan kesesuaian tampilan masih dalam pengembangan.")
                            .setPositiveButton("Tutup",null).show();
                }).setNegativeButton("Tutup",null).show();
    }
    void setSettingsVisible(boolean visible) {
        if(settingsButton!=null)settingsButton.setVisibility(visible?View.VISIBLE:View.INVISIBLE);
    }
    boolean hasNotificationAccess() {
        String enabled=Settings.Secure.getString(getContentResolver(),"enabled_notification_listeners");
        if(enabled==null)return false;
        ComponentName ours=new ComponentName(this,NotificationStatusService.class);
        for(String entry:enabled.split(":")) {
            ComponentName component=ComponentName.unflattenFromString(entry);
            if(ours.equals(component))return true;
        }
        return false;
    }
    void showNotificationStatus() {
        boolean access=hasNotificationAccess();
        int count=NotificationStatusService.activeCount();
        String message=!access
                ? "MiniLauncher memerlukan akses notifikasi untuk menampilkan jumlah notifikasi aktif. Akses ini memungkinkan aplikasi membaca semua notifikasi, termasuk isinya. MiniLauncher hanya menghitung dan tidak menyimpan isi notifikasi. Anda dapat mencabut akses kapan saja di pengaturan."
                : count<0 ? "Akses diberikan, tetapi layanan notifikasi belum terhubung. Coba buka kembali aplikasi."
                : "Notifikasi aktif: "+count+". Jumlah ini dapat mencakup notifikasi yang sedang berlangsung.";
        AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle("Status notifikasi").setMessage(message)
                .setNegativeButton("Tutup",null);
        dialog.setPositiveButton("Pengaturan",(d,w)->{
            try { startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)); }
            catch(ActivityNotFoundException | SecurityException e) {
                Toast.makeText(this,"Buka akses notifikasi melalui pengaturan perangkat",Toast.LENGTH_LONG).show();
            }
        }).show();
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
        // The form begins at grid column 2, row 43; reserve its first two cells for the icon.
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(Math.round(19*10.2f*sx),Math.round(2*9.5f*sy));
        p.leftMargin=Math.round((84f+3*10.2f)*sx);
        p.topMargin=Math.round((97.2f+42*9.5f)*sy);
        search.setLayoutParams(p);
        search.setTextSize(TypedValue.COMPLEX_UNIT_PX,15f*sy);
        FrameLayout.LayoutParams button=new FrameLayout.LayoutParams(Math.round(2*10.2f*sx),Math.round((2*9.5f+3f)*sy));
        button.leftMargin=Math.round((84f+33*10.2f)*sx);
        button.topMargin=Math.round(70.5f*sy);
        settingsButton.setLayoutParams(button);
    }
    void setSearchVisible(boolean visible) {
        if(search==null)return;
        if(!visible)search.clearFocus();
        search.setVisibility(visible?View.VISIBLE:View.INVISIBLE);
    }
}
