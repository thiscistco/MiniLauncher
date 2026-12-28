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
import android.widget.TextView;
import android.widget.FrameLayout;
import android.widget.Toast;

/** Native binder activity; the user can choose it as the Android HOME app. */
public final class MainActivity extends Activity {
    private FrameLayout root;
    private BinderView binder;
    private EditText search;
    private Button settingsButton;
    private Button inkColorButton,calculatorDock,calculatorMinimized,addPageButton,geometryToggle,attendanceButton,attendanceMinimized;
    private CalculatorWindow calculatorWindow;
    private AttendanceDialog attendanceDialog;
    private MediaWidget homeMedia;
    private android.widget.Spinner attendanceClasses;
    private android.widget.ImageView attendanceClassIcon;
    private Button attendancePrint,attendanceShare,attendanceSave;
    private NoteIconButton journalSave,journalShare,journalPrint;private JournalEditor journalEditor;
    private boolean updatingAttendanceClasses, attendanceIsMinimized;
    private final java.util.ArrayList<String> attendanceClassIds=new java.util.ArrayList<>();
    private boolean calculatorOpen,calculatorIsMinimized,calculatorControlsVisible=true;
    private android.widget.PopupWindow inkPalettePopup;
    private final Button[] settingsPanelButtons=new Button[7];
    private final Button[] insertPanelButtons=new Button[7];
    private static final int PICK_IMAGE=701, PICK_PDF=702;
    static final int ATTENDANCE_BACKUP_OUT=711, ATTENDANCE_BACKUP_IN=712, ATTENDANCE_CSV_IN=713, ATTENDANCE_CSV_OUT=714, ATTENDANCE_XLSX_IN=715, ATTENDANCE_XLSX_OUT=716;
    private int pendingAttendanceAction, pendingAttendanceSide=1;
    private String pendingAttendanceClass,pendingAttendancePeriod;
    private String pendingMediaPage;
    private final java.util.concurrent.ExecutorService mediaExecutor=java.util.concurrent.Executors.newSingleThreadExecutor();
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if(state!=null){pendingMediaPage=state.getString("pendingMediaPage");pendingAttendanceAction=state.getInt("attendanceAction",0);pendingAttendanceSide=state.getInt("attendanceSide",1);pendingAttendanceClass=state.getString("attendanceClass");pendingAttendancePeriod=state.getString("attendancePeriod");}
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
        search.setTypeface(LauncherFonts.load(this));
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
        String[] settingsLabels={"Aplikasi layar utama","Notifikasi","Tentang MiniLauncher","Tutup pengaturan","Pilih font","Cadangkan data","Pulihkan cadangan"};
        for(int i=0;i<settingsPanelButtons.length;i++) {
            final int action=i;
            Button button=i<2?new SettingsSwitchButton(this):new Button(this);
            button.setText("");button.setPadding(0,0,0,0);
            button.setMinWidth(0);button.setMinimumWidth(0);button.setMinHeight(0);button.setMinimumHeight(0);
            button.setBackgroundColor(Color.TRANSPARENT);button.setContentDescription(settingsLabels[i]);
            button.setOnClickListener(v->performSettingsAction(action));button.setVisibility(View.INVISIBLE);
            settingsPanelButtons[i]=button;if(i!=4)root.addView(button,new FrameLayout.LayoutParams(1,1));
        }
        inkColorButton=new Button(this);inkColorButton.setText("");inkColorButton.setPadding(0,0,0,0);
        inkColorButton.setMinWidth(0);inkColorButton.setMinimumWidth(0);inkColorButton.setMinHeight(0);inkColorButton.setMinimumHeight(0);
        inkColorButton.setBackgroundColor(Color.TRANSPARENT);inkColorButton.setContentDescription("Pilih warna tinta");
        inkColorButton.setOnClickListener(v->showInkColorPicker());inkColorButton.setVisibility(View.INVISIBLE);
        root.addView(inkColorButton,new FrameLayout.LayoutParams(1,1));
        String[] insertLabels={"Ubah seluruh tulisan menjadi teks","Tabel","Grafik koordinat Kartesius","Gambar","Halaman PDF","Hapus objek terakhir","Tutup sisipkan"};
        for(int i=0;i<insertPanelButtons.length;i++) {
            final int action=i;Button button=new Button(this);button.setText("");button.setPadding(0,0,0,0);
            button.setMinWidth(0);button.setMinimumWidth(0);button.setMinHeight(0);button.setMinimumHeight(0);
            button.setBackgroundColor(Color.TRANSPARENT);button.setContentDescription(insertLabels[i]);
            button.setOnClickListener(v->binder.performInsertAction(action));button.setVisibility(View.INVISIBLE);
            insertPanelButtons[i]=button;root.addView(button,new FrameLayout.LayoutParams(1,1));
        }
        root.addView(settingsPanelButtons[4],new FrameLayout.LayoutParams(1,1));
        calculatorDock=new Button(this);calculatorDock.setText("∑");calculatorDock.setTextColor(Color.rgb(27,27,27));
        calculatorDock.setPadding(0,0,0,0);calculatorDock.setMinWidth(0);calculatorDock.setMinimumWidth(0);calculatorDock.setMinHeight(0);calculatorDock.setMinimumHeight(0);
        android.graphics.drawable.GradientDrawable calcBorder=new android.graphics.drawable.GradientDrawable();calcBorder.setColor(0xfff2f2f2);calcBorder.setStroke(1,0xff1b1b1b);calculatorDock.setBackground(calcBorder);
        calculatorDock.setContentDescription("Kalkulator scientific");calculatorDock.setOnClickListener(v->showCalculator());root.addView(calculatorDock,new FrameLayout.LayoutParams(1,1));
        calculatorMinimized=new Button(this);calculatorMinimized.setText("Kalkulator");calculatorMinimized.setTextColor(Color.rgb(27,27,27));calculatorMinimized.setAllCaps(false);calculatorMinimized.setPadding(0,0,0,0);
        calculatorMinimized.setMinWidth(0);calculatorMinimized.setMinimumWidth(0);calculatorMinimized.setMinHeight(0);calculatorMinimized.setMinimumHeight(0);calculatorMinimized.setBackground(calcBorder.getConstantState().newDrawable().mutate());
        calculatorMinimized.setContentDescription("Pulihkan kalkulator");calculatorMinimized.setOnClickListener(v->showCalculator());calculatorMinimized.setVisibility(View.INVISIBLE);root.addView(calculatorMinimized,new FrameLayout.LayoutParams(1,1));
        addPageButton=new Button(this);addPageButton.setText("");addPageButton.setTextColor(Color.rgb(27,27,27));addPageButton.setPadding(0,0,0,0);addPageButton.setMinWidth(0);addPageButton.setMinimumWidth(0);addPageButton.setMinHeight(0);addPageButton.setMinimumHeight(0);addPageButton.setBackground(calcBorder.getConstantState().newDrawable().mutate());
        addPageButton.setContentDescription("Tambah dua halaman");addPageButton.setOnClickListener(v->binder.addTwoPages());addPageButton.setVisibility(View.INVISIBLE);root.addView(addPageButton,new FrameLayout.LayoutParams(1,1));
        geometryToggle=new Button(this);geometryToggle.setPadding(0,0,0,0);geometryToggle.setMinWidth(0);geometryToggle.setMinimumWidth(0);geometryToggle.setMinHeight(0);geometryToggle.setMinimumHeight(0);geometryToggle.setBackgroundColor(Color.TRANSPARENT);
        geometryToggle.setContentDescription("Buka alat geometri");geometryToggle.setOnClickListener(v->{binder.toggleGeometryToolbar();geometryToggle.setContentDescription(binder.isGeometryExpanded()?"Tutup alat geometri":"Buka alat geometri");positionGeometryToggle();});root.addView(geometryToggle,new FrameLayout.LayoutParams(1,1));
        attendanceButton=new Button(this);attendanceButton.setText("+");attendanceButton.setTypeface(LauncherFonts.load(this));attendanceButton.setAllCaps(false);attendanceButton.setPadding(0,0,0,0);attendanceButton.setMinWidth(0);attendanceButton.setMinimumWidth(0);attendanceButton.setMinHeight(0);attendanceButton.setMinimumHeight(0);attendanceButton.setTextColor(Color.rgb(27,27,27));attendanceButton.setBackground(calcBorder.getConstantState().newDrawable().mutate());attendanceButton.setContentDescription("Buka buku absen");attendanceButton.setOnClickListener(v->{if(attendanceDialog!=null){attendanceDialog.restore();setAttendanceMinimized(false);}});root.addView(attendanceButton,new FrameLayout.LayoutParams(1,1));setAttendanceButtonVisible(binder.isAttendancePage());
        attendanceMinimized=new Button(this);attendanceMinimized.setText("Absen");attendanceMinimized.setAllCaps(false);attendanceMinimized.setPadding(0,0,0,0);attendanceMinimized.setMinWidth(0);attendanceMinimized.setMinimumWidth(0);attendanceMinimized.setMinHeight(0);attendanceMinimized.setMinimumHeight(0);attendanceMinimized.setBackground(calcBorder.getConstantState().newDrawable().mutate());attendanceMinimized.setContentDescription("Pulihkan absen");attendanceMinimized.setVisibility(View.INVISIBLE);attendanceMinimized.setOnClickListener(v->{if(attendanceDialog!=null){attendanceDialog.restore();setAttendanceMinimized(false);}});root.addView(attendanceMinimized,new FrameLayout.LayoutParams(1,1));
        attendanceClassIcon=new android.widget.ImageView(this);attendanceClassIcon.setImageDrawable(new AttendanceActionIcon(AttendanceActionIcon.CLASS));attendanceClassIcon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);attendanceClassIcon.setBackground(calcBorder.getConstantState().newDrawable().mutate());attendanceClassIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);root.addView(attendanceClassIcon,new FrameLayout.LayoutParams(1,1));
        attendanceClasses=new android.widget.Spinner(this);attendanceClasses.setContentDescription("Pilih kelas absen");attendanceClasses.setBackgroundColor(Color.TRANSPARENT);attendanceClasses.setAlpha(.01f);attendanceClasses.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> parent){}public void onItemSelected(android.widget.AdapterView<?> parent,View view,int position,long id){if(!updatingAttendanceClasses&&attendanceDialog!=null&&position<attendanceClassIds.size())attendanceDialog.selectClass(attendanceClassIds.get(position));}});root.addView(attendanceClasses,new FrameLayout.LayoutParams(1,1));
        attendancePrint=new Button(this);attendancePrint.setText("");attendancePrint.setCompoundDrawablesWithIntrinsicBounds(null,new AttendancePrintIcon(),null,null);attendancePrint.setGravity(android.view.Gravity.CENTER);attendancePrint.setTypeface(LauncherFonts.load(this));attendancePrint.setAllCaps(false);attendancePrint.setPadding(0,0,0,0);attendancePrint.setMinWidth(0);attendancePrint.setMinimumWidth(0);attendancePrint.setMinHeight(0);attendancePrint.setMinimumHeight(0);attendancePrint.setBackground(calcBorder.getConstantState().newDrawable().mutate());attendancePrint.setContentDescription("Cetak absen");attendancePrint.setOnClickListener(v->{if(attendanceDialog!=null)attendanceDialog.printFromPage();});root.addView(attendancePrint,new FrameLayout.LayoutParams(1,1));
        attendanceShare=new Button(this);attendanceShare.setCompoundDrawablesWithIntrinsicBounds(null,new AttendanceActionIcon(AttendanceActionIcon.SHARE),null,null);attendanceShare.setGravity(android.view.Gravity.CENTER);attendanceShare.setPadding(0,0,0,0);attendanceShare.setMinWidth(0);attendanceShare.setMinimumWidth(0);attendanceShare.setMinHeight(0);attendanceShare.setMinimumHeight(0);attendanceShare.setBackground(calcBorder.getConstantState().newDrawable().mutate());attendanceShare.setContentDescription("Bagikan absen");attendanceShare.setOnClickListener(v->{if(attendanceDialog!=null)attendanceDialog.shareFromPage();});root.addView(attendanceShare,new FrameLayout.LayoutParams(1,1));
        attendanceSave=new Button(this);attendanceSave.setPadding(0,0,0,0);attendanceSave.setMinWidth(0);attendanceSave.setMinimumWidth(0);attendanceSave.setMinHeight(0);attendanceSave.setMinimumHeight(0);attendanceSave.setGravity(android.view.Gravity.CENTER);attendanceSave.setBackground(calcBorder.getConstantState().newDrawable().mutate());attendanceSave.setContentDescription("Simpan absen");attendanceSave.setOnClickListener(v->{if(attendanceDialog!=null)attendanceDialog.saveFromPage();});root.addView(attendanceSave,new FrameLayout.LayoutParams(1,1));
        journalSave=new NoteIconButton(this,"save","Simpan jurnal");journalShare=new NoteIconButton(this,"share","Bagikan jurnal");journalPrint=new NoteIconButton(this,"print","Cetak jurnal");for(NoteIconButton b:new NoteIconButton[]{journalSave,journalShare,journalPrint}){b.setBackground(calcBorder.getConstantState().newDrawable().mutate());b.setIconScale(.8f);root.addView(b,new FrameLayout.LayoutParams(1,1));}journalSave.setOnClickListener(v->saveJournal());journalShare.setOnClickListener(v->journalShareMenu());journalPrint.setOnClickListener(v->prepareJournalDocument(-1));journalEditor=new JournalEditor(this);root.addView(journalEditor,new FrameLayout.LayoutParams(1,1));
        attendanceDialog=AttendanceDialog.create(this);setAttendanceButtonVisible(binder.isAttendancePage());setJournalVisible(binder.isJournalPage());
        setInkColorButtonVisible(false);setCalculatorControlsVisible(true);
        homeMedia=new MediaWidget(this,root);
        setSearchVisible(binder.isHomePage());
        root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,oright,ob)->{positionSearch();if(calculatorWindow!=null&&!calculatorWindow.isUserPositioned())placeCalculatorInitially();});
        setContentView(root);
    }
    private void positionGeometryToggle(){
        if(geometryToggle==null || root.getWidth()==0 || root.getHeight()==0)return;
        float sx=root.getWidth()/960f,sy=root.getHeight()/600f;
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(Math.max(1,Math.round(BinderView.GEOMETRY_W*sx)),Math.max(1,Math.round(BinderView.GEOMETRY_H*sy)));
        p.leftMargin=Math.round(BinderView.GEOMETRY_X*sx);p.topMargin=Math.round(BinderView.GEOMETRY_Y*sy);geometryToggle.setLayoutParams(p);
    }
    FrameLayout attendanceRoot(){return root;}
    int attendanceSpread(){return binder.attendanceSpread();}
    void drawAttendanceSnapshot(android.graphics.Canvas canvas,int spread){if(attendanceDialog!=null)attendanceDialog.drawPageSnapshot(canvas,spread);}
    int attendanceSpreadCount(){return attendanceDialog==null?1:attendanceDialog.spreadCount();}
    boolean attendanceCanAddPages(){return attendanceDialog==null||attendanceDialog.canAddPages();}
    boolean addAttendancePages(){return attendanceDialog!=null&&attendanceDialog.addPages();}
    void attendancePaginationChanged(){if(binder!=null&&attendanceDialog!=null)binder.attendancePaginationChanged();}
    void setAttendanceMinimized(boolean visible){attendanceIsMinimized=visible;if(attendanceMinimized!=null)attendanceMinimized.setVisibility(visible&&binder.isAttendancePage()?View.VISIBLE:View.INVISIBLE);}
    void attendanceClosed(AttendanceDialog closed){setAttendanceMinimized(false);}
    void setAttendanceButtonVisible(boolean visible) {if(attendanceButton!=null)attendanceButton.setVisibility(visible?View.VISIBLE:View.INVISIBLE);if(attendanceClasses!=null)attendanceClasses.setVisibility(visible?View.VISIBLE:View.INVISIBLE);if(attendanceClassIcon!=null)attendanceClassIcon.setVisibility(visible?View.VISIBLE:View.INVISIBLE);if(attendancePrint!=null)attendancePrint.setVisibility(visible?View.VISIBLE:View.INVISIBLE);if(attendanceShare!=null)attendanceShare.setVisibility(visible?View.VISIBLE:View.INVISIBLE);if(attendanceSave!=null)attendanceSave.setVisibility(visible?View.VISIBLE:View.INVISIBLE);if(attendanceDialog!=null)attendanceDialog.setPageVisible(visible);if(attendanceMinimized!=null)attendanceMinimized.setVisibility(visible&&attendanceIsMinimized?View.VISIBLE:View.INVISIBLE);}
    void setJournalVisible(boolean visible){if(visible&&journalEditor!=null&&binder!=null)journalEditor.showSpread(binder.currentSpread());for(View v:new View[]{journalSave,journalShare,journalPrint,journalEditor})if(v!=null)v.setVisibility(visible?View.VISIBLE:View.INVISIBLE);}
    boolean journalCanLeave(){return journalEditor==null||journalEditor.canLeave();}
    boolean selectJournalCell(int page,int slot,int row,int col){return journalEditor!=null&&journalEditor.select(page,slot,row,col);}
    boolean journalCellSelected(int page,int slot,int row,int col){return journalEditor!=null&&journalEditor.matches(page,slot,row,col);}
    void invalidateBinder(){if(binder!=null)binder.invalidate();}
    void drawJournalEditorSnapshot(android.graphics.Canvas canvas){if(journalEditor==null||root==null||journalEditor.getWidth()==0||root.getWidth()==0)return;android.widget.FrameLayout.LayoutParams p=(android.widget.FrameLayout.LayoutParams)journalEditor.getLayoutParams();canvas.save();canvas.scale(960f/root.getWidth(),600f/root.getHeight());canvas.translate(p.leftMargin,p.topMargin);journalEditor.draw(canvas);canvas.restore();}
    private void saveJournal(){if(journalEditor!=null&&!journalEditor.saveIfNeeded())return;try{JournalDocuments.snapshot(this,binder.journalSpreadCount());Toast.makeText(this,"Jurnal tersimpan di perangkat.",Toast.LENGTH_SHORT).show();}catch(java.io.IOException e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}}
    private void journalShareMenu(){if(journalEditor!=null&&!journalEditor.saveIfNeeded())return;new AlertDialog.Builder(this).setTitle("Bagikan seluruh jurnal").setItems(new String[]{"Spreadsheet XLSX","PDF"},(d,which)->prepareJournalDocument(which)).setNegativeButton("Batal",null).show();}
    private void prepareJournalDocument(int format){if(journalEditor!=null&&!journalEditor.saveIfNeeded())return;final int spreads=binder.journalSpreadCount();if(spreads<1){Toast.makeText(this,"Jumlah halaman jurnal tidak dapat dibaca.",Toast.LENGTH_LONG).show();return;}AlertDialog progress=new AlertDialog.Builder(this).setMessage("Menyiapkan seluruh jurnal…").setCancelable(false).show();mediaExecutor.execute(()->{java.util.List<JournalDocuments.Table> tables=null;java.io.File file=null;String error=null;try{tables=JournalDocuments.snapshot(this,spreads);if(format>=0){java.io.File dir=new java.io.File(getCacheDir(),"attendance-share");if(!dir.isDirectory()&&!dir.mkdirs())throw new java.io.IOException();java.io.File[] old=dir.listFiles();if(old!=null)for(java.io.File f:old)if(f.isFile()&&System.currentTimeMillis()-f.lastModified()>AttendanceShareProvider.MAX_AGE_MS)f.delete();file=new java.io.File(dir,"jurnal-"+java.util.UUID.randomUUID()+ (format==0?".xlsx":".pdf"));try(java.io.FileOutputStream out=new java.io.FileOutputStream(file)){if(format==0)out.write(JournalDocuments.xlsx(tables));else{android.graphics.pdf.PdfDocument pdf=new android.graphics.pdf.PdfDocument();try{for(int i=0;i<spreads*2;i++){android.graphics.pdf.PdfDocument.Page sheet=pdf.startPage(new android.graphics.pdf.PdfDocument.PageInfo.Builder(595,842,i+1).create());JournalDocuments.draw(sheet.getCanvas(),new android.graphics.Rect(24,24,571,818),i+1,tables);pdf.finishPage(sheet);}pdf.writeTo(out);}finally{pdf.close();}}}}}catch(Exception e){if(file!=null)file.delete();file=null;error="Jurnal tidak dapat disiapkan. Periksa data dan ruang penyimpanan.";}final java.util.List<JournalDocuments.Table> result=tables;final java.io.File ready=file;final String failure=error;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;progress.dismiss();if(failure!=null||result==null){Toast.makeText(this,failure,Toast.LENGTH_LONG).show();return;}if(format<0){try{android.print.PrintManager manager=(android.print.PrintManager)getSystemService(android.content.Context.PRINT_SERVICE);if(manager==null)throw new IllegalStateException();manager.print("Jurnal mengajar",new JournalDocuments.Adapter(this,result,spreads),new android.print.PrintAttributes.Builder().setMediaSize(android.print.PrintAttributes.MediaSize.ISO_A4).build());}catch(RuntimeException e){Toast.makeText(this,"Layanan cetak tidak tersedia.",Toast.LENGTH_LONG).show();}return;}if(ready==null)return;android.net.Uri uri=new android.net.Uri.Builder().scheme("content").authority(getPackageName()+".attendance-share").appendPath(ready.getName()).build();try{Intent send=new Intent(Intent.ACTION_SEND).setType(format==0?AttendanceShareProvider.XLSX:"application/pdf").putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);android.content.ClipData clip=android.content.ClipData.newRawUri("Jurnal",uri);send.setClipData(clip);Intent chooser=Intent.createChooser(send,"Bagikan jurnal");chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);chooser.setClipData(clip);startActivity(chooser);}catch(ActivityNotFoundException|SecurityException e){ready.delete();Toast.makeText(this,"Tidak ada aplikasi penerima berkas.",Toast.LENGTH_LONG).show();}});});}
    void updateAttendanceClasses(AttendanceStore store,String selected){if(attendanceClasses==null)return;java.util.ArrayList<String> labels=new java.util.ArrayList<>(),ids=new java.util.ArrayList<>();labels.add("Kelas");ids.add("");try{org.json.JSONArray classes=store.snapshot().getJSONArray("classes");for(int i=0;i<classes.length();i++){org.json.JSONObject c=classes.getJSONObject(i);labels.add(c.getString("name"));ids.add(c.getString("id"));}}catch(org.json.JSONException ignored){}if(ids.equals(attendanceClassIds)&&attendanceClasses.getSelectedItemPosition()==Math.max(0,ids.indexOf(selected)))return;updatingAttendanceClasses=true;attendanceClassIds.clear();attendanceClassIds.addAll(ids);android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,labels){@Override public View getView(int pos,View convert,android.view.ViewGroup parent){android.widget.ImageView icon=new android.widget.ImageView(MainActivity.this);icon.setImageDrawable(new AttendanceActionIcon(AttendanceActionIcon.CLASS));icon.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);icon.setContentDescription(null);return icon;}@Override public View getDropDownView(int pos,View convert,android.view.ViewGroup parent){TextView text=(TextView)super.getDropDownView(pos,convert,parent);text.setTypeface(LauncherFonts.load(MainActivity.this));return text;}};adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);attendanceClasses.setAdapter(adapter);int chosen=Math.max(0,ids.indexOf(selected));attendanceClasses.setSelection(chosen,false);attendanceClasses.setContentDescription("Pilih kelas absen: "+labels.get(chosen));updatingAttendanceClasses=false;}

    void setAddPageButtonVisible(boolean visible) {if(addPageButton!=null)addPageButton.setVisibility(visible?View.VISIBLE:View.INVISIBLE);}
    void setCalculatorControlsVisible(boolean visible) {
        calculatorControlsVisible=visible;
        if(geometryToggle!=null)geometryToggle.setVisibility(visible?View.VISIBLE:View.INVISIBLE);
        if(calculatorDock!=null)calculatorDock.setVisibility(visible && binder.isGeometryExpanded()?View.VISIBLE:View.INVISIBLE);
        if(calculatorWindow!=null)calculatorWindow.setVisibility(visible && calculatorOpen && !calculatorIsMinimized?View.VISIBLE:View.INVISIBLE);
        if(calculatorMinimized!=null)calculatorMinimized.setVisibility(visible && calculatorOpen && calculatorIsMinimized?View.VISIBLE:View.INVISIBLE);
    }
    private void showCalculator() {
        if(calculatorWindow==null){
            calculatorWindow=new CalculatorWindow(this,root,()->{calculatorIsMinimized=true;setCalculatorControlsVisible(calculatorControlsVisible);},()->{calculatorOpen=false;calculatorIsMinimized=false;setCalculatorControlsVisible(calculatorControlsVisible);});
            root.addView(calculatorWindow,new FrameLayout.LayoutParams(1,1));placeCalculatorInitially();
        }
        calculatorOpen=true;calculatorIsMinimized=false;calculatorWindow.bringToFront();setCalculatorControlsVisible(calculatorControlsVisible);
    }
    private void placeCalculatorInitially(){
        if(calculatorWindow==null||root.getWidth()==0||root.getHeight()==0)return;
        float sx=root.getWidth()/960f,sy=root.getHeight()/600f,workLeft=506.1f*sx,workTop=97.2f*sy,workWidth=36*10.2f*sx,workHeight=45*9.5f*sy;
        int height=Math.max(1,(int)Math.floor(Math.min(workHeight*.91f,workWidth*.91f/.52f))),width=Math.max(1,(int)Math.floor(height*.52f));
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(width,height);
        p.leftMargin=Math.round(workLeft+(workWidth-width)/2);p.topMargin=Math.round(workTop+(workHeight-height)/2);calculatorWindow.setLayoutParams(p);
    }
    void setInkColorButtonVisible(boolean visible) {
        if(inkColorButton!=null)inkColorButton.setVisibility(visible?View.VISIBLE:View.INVISIBLE);
        if(!visible && inkPalettePopup!=null){inkPalettePopup.dismiss();inkPalettePopup=null;}
    }
    void showInkColorPicker() {
        if(binder.isInsertPanelOpen())binder.setInsertPanelOpen(false);
        if(inkColorButton==null || inkColorButton.getVisibility()!=View.VISIBLE || inkColorButton.getWindowToken()==null)return;
        if(inkPalettePopup!=null && inkPalettePopup.isShowing()){inkPalettePopup.dismiss();inkPalettePopup=null;return;}
        int cellWidth=Math.max(1,Math.round(10.2f*root.getWidth()/960f));
        int cellHeight=Math.max(1,Math.round(9.5f*root.getHeight()/600f));
        android.widget.GridLayout grid=new android.widget.GridLayout(this);
        grid.setColumnCount(InkColorPalette.COLUMNS);grid.setRowCount(InkColorPalette.ROWS);
        Integer current=binder.getSelectedInkColor();
        for(int row=0;row<InkColorPalette.ROWS;row++)for(int col=0;col<InkColorPalette.COLUMNS;col++) {
            final int color=InkColorPalette.colorAt(row,col);
            InkColorSwatch swatch=new InkColorSwatch(this,color,current!=null && current==color);
            android.widget.GridLayout.LayoutParams params=new android.widget.GridLayout.LayoutParams(
                    android.widget.GridLayout.spec(row),android.widget.GridLayout.spec(col));
            params.width=cellWidth;params.height=cellHeight;
            swatch.setOnClickListener(v->{binder.setSelectedInkColor(color);if(inkPalettePopup!=null)inkPalettePopup.dismiss();});
            grid.addView(swatch,params);
        }
        FrameLayout frame=new FrameLayout(this);frame.setPadding(1,1,1,1);
        android.graphics.drawable.GradientDrawable border=new android.graphics.drawable.GradientDrawable();
        border.setColor(0xfff2f2f2);border.setStroke(1,0xff1b1b1b);frame.setBackground(border);
        frame.addView(grid,new FrameLayout.LayoutParams(-2,-2));
        int width=InkColorPalette.COLUMNS*cellWidth+2,height=InkColorPalette.ROWS*cellHeight+2;
        inkPalettePopup=new android.widget.PopupWindow(frame,width,height,true);
        inkPalettePopup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        inkPalettePopup.setOutsideTouchable(true);inkPalettePopup.setElevation(2*getResources().getDisplayMetrics().density);
        inkColorButton.announceForAccessibility("Pilih warna tinta");
        int offset=cellWidth-width;
        inkPalettePopup.showAsDropDown(inkColorButton,offset,0);
    }
    @Override protected void onPause() {
        if(inkPalettePopup!=null){inkPalettePopup.dismiss();inkPalettePopup=null;}
        if(activeNoteVoice!=null&&activeNoteVoice.isRecording())activeNoteVoice.stopRecording();
        if(homeMedia!=null)homeMedia.pauseActivity();
        super.onPause();
    }
    @Override protected void onSaveInstanceState(Bundle out){out.putString("pendingMediaPage",pendingMediaPage);out.putInt("attendanceAction",pendingAttendanceAction);out.putInt("attendanceSide",pendingAttendanceSide);out.putString("attendanceClass",pendingAttendanceClass);out.putString("attendancePeriod",pendingAttendancePeriod);super.onSaveInstanceState(out);}
    void pickPageMedia(boolean pdf) {
        pendingMediaPage=binder.currentPageToken();
        Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType(pdf?"application/pdf":"image/*");
        try {startActivityForResult(intent,pdf?PICK_PDF:PICK_IMAGE);}
        catch(ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this,"Pemilih berkas tidak tersedia pada perangkat ini.",Toast.LENGTH_LONG).show();
        }
    }
    boolean pickAttendanceFile(int operation,String classId,String periodId,boolean right){
        boolean write=operation==ATTENDANCE_BACKUP_OUT||operation==ATTENDANCE_CSV_OUT||operation==ATTENDANCE_XLSX_OUT;boolean csv=operation==ATTENDANCE_CSV_IN||operation==ATTENDANCE_CSV_OUT;boolean xlsx=operation==ATTENDANCE_XLSX_IN||operation==ATTENDANCE_XLSX_OUT;
        Intent intent=new Intent(write?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(csv?"text/csv":xlsx?"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet":"application/json");
        if(write)intent.putExtra(Intent.EXTRA_TITLE,csv?"absen.csv":xlsx?"absen.xlsx":"cadangan-absen.json");
        pendingAttendanceAction=operation;pendingAttendanceClass=classId;pendingAttendancePeriod=periodId;pendingAttendanceSide=right?1:0;
        try{startActivityForResult(intent,operation);return true;}catch(ActivityNotFoundException|SecurityException e){pendingAttendanceAction=0;pendingAttendanceClass=null;pendingAttendancePeriod=null;Toast.makeText(this,"Pemilih berkas tidak tersedia.",Toast.LENGTH_LONG).show();return false;}
    }
    void shareAttendance(org.json.JSONObject data,String classId,String periodId,int format){
        final AttendancePrintPlan plan;try{plan=AttendancePrintPlan.create(data,classId,periodId);}catch(org.json.JSONException e){Toast.makeText(this,"Data absen tidak dapat dibagikan.",Toast.LENGTH_LONG).show();return;}
        final String extension=format==0?"xlsx":format==1?"pdf":"csv",mime=format==0?AttendanceShareProvider.XLSX:format==1?"application/pdf":"text/csv";
        AlertDialog progress=new AlertDialog.Builder(this).setMessage("Menyiapkan berkas absen…").setCancelable(false).create();progress.show();android.graphics.Rect bounds=attendanceWorkBounds(1);if(bounds!=null)RectBounds.apply(progress,bounds);
        mediaExecutor.execute(()->{java.io.File file=null;String error=null;try{java.io.File dir=new java.io.File(getCacheDir(),"attendance-share");if(!dir.isDirectory()&&!dir.mkdirs())throw new java.io.IOException("Ruang berbagi tidak tersedia.");java.io.File[] old=dir.listFiles();if(old!=null)for(java.io.File f:old)if(f.isFile()&&System.currentTimeMillis()-f.lastModified()>AttendanceShareProvider.MAX_AGE_MS)f.delete();file=new java.io.File(dir,java.util.UUID.randomUUID().toString()+"."+extension);try(java.io.FileOutputStream out=new java.io.FileOutputStream(file)){if(format==0)out.write(AttendanceXlsx.export(data,classId,periodId));else if(format==2)out.write(AttendanceFiles.csv(data,classId,periodId).getBytes(java.nio.charset.StandardCharsets.UTF_8));else{android.graphics.pdf.PdfDocument pdf=new android.graphics.pdf.PdfDocument();try{AttendancePrintAdapter renderer=new AttendancePrintAdapter(this,plan);for(int i=0;i<2;i++){android.graphics.pdf.PdfDocument.Page sheet=pdf.startPage(new android.graphics.pdf.PdfDocument.PageInfo.Builder(842,595,i+1).create());renderer.draw(sheet.getCanvas(),new android.graphics.Rect(24,24,818,571),i,new android.os.CancellationSignal());pdf.finishPage(sheet);}pdf.writeTo(out);}finally{pdf.close();}}out.flush();}}catch(Exception e){if(file!=null)file.delete();file=null;error="Berkas absen tidak dapat disiapkan.";}
            final java.io.File ready=file;final String failure=error;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;progress.dismiss();if(failure!=null||ready==null){Toast.makeText(this,failure==null?"Berkas tidak tersedia.":failure,Toast.LENGTH_LONG).show();return;}android.net.Uri uri=new android.net.Uri.Builder().scheme("content").authority(getPackageName()+".attendance-share").appendPath(ready.getName()).build();try{Intent send=new Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);android.content.ClipData clip=android.content.ClipData.newRawUri("Daftar hadir",uri);send.setClipData(clip);Intent chooser=Intent.createChooser(send,"Bagikan absen");chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);chooser.setClipData(clip);startActivity(chooser);}catch(ActivityNotFoundException|SecurityException e){ready.delete();Toast.makeText(this,"Tidak ada aplikasi yang dapat menerima berkas ini.",Toast.LENGTH_LONG).show();}});
        });
    }
    private static byte[] readAttendanceBytes(java.io.InputStream input,int limit) throws java.io.IOException {
        if(input==null)throw new java.io.IOException("Tidak dapat membuka berkas.");java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] buffer=new byte[8192];int n,total=0;while((n=input.read(buffer))!=-1){total+=n;if(total>limit)throw new java.io.IOException("Berkas terlalu besar.");out.write(buffer,0,n);}return out.toByteArray();
    }
    private static String decodeAttendanceText(byte[] bytes) throws java.io.IOException {try{return java.nio.charset.StandardCharsets.UTF_8.newDecoder().onMalformedInput(java.nio.charset.CodingErrorAction.REPORT).onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT).decode(java.nio.ByteBuffer.wrap(bytes)).toString();}catch(java.nio.charset.CharacterCodingException e){throw new java.io.IOException("Berkas harus menggunakan UTF-8.");}
    }
    android.graphics.Rect attendanceWorkBounds(int side){if(root==null||root.getWidth()==0||root.getHeight()==0)return null;int[] loc=new int[2];root.getLocationOnScreen(loc);float sx=root.getWidth()/960f,sy=root.getHeight()/600f;int x=loc[0]+Math.round((side==0?84f:506.1f)*sx),y=loc[1]+Math.round(97.2f*sy);return new android.graphics.Rect(x,y,x+Math.max(1,(int)Math.floor(36*10.2f*sx)),y+Math.max(1,(int)Math.floor(45*9.5f*sy)));}
    private void attendanceFileResult(int operation,int resultCode,Intent result){
        final String classId=pendingAttendanceClass,periodId=pendingAttendancePeriod;final android.graphics.Rect workBounds=attendanceWorkBounds(pendingAttendanceSide);boolean matches=pendingAttendanceAction==operation;pendingAttendanceAction=0;pendingAttendanceClass=null;pendingAttendancePeriod=null;
        if(resultCode!=RESULT_OK)return;if(!matches||result==null||result.getData()==null){Toast.makeText(this,"Tujuan berkas tidak tersedia; ulangi pilihan.",Toast.LENGTH_LONG).show();return;}
        final android.net.Uri uri=result.getData();final boolean write=operation==ATTENDANCE_BACKUP_OUT||operation==ATTENDANCE_CSV_OUT||operation==ATTENDANCE_XLSX_OUT;
        AlertDialog progress=new AlertDialog.Builder(this).setMessage("Memproses berkas absen…").setCancelable(false).create();progress.show();if(workBounds!=null)RectBounds.apply(progress,workBounds);
        mediaExecutor.execute(()->{Object parsed=null;String error=null;try{
            if(write){AttendanceStore store=new AttendanceStore(getSharedPreferences("attendance_v1",MODE_PRIVATE));if(!store.readable())throw new org.json.JSONException("Data absen tidak terbaca.");org.json.JSONObject snapshot=store.snapshot();byte[] bytes;if(operation==ATTENDANCE_XLSX_OUT)bytes=AttendanceXlsx.export(snapshot,classId,periodId);else{String content=operation==ATTENDANCE_BACKUP_OUT?AttendanceFiles.backup(snapshot):AttendanceFiles.csv(snapshot,classId,periodId);bytes=content.getBytes(java.nio.charset.StandardCharsets.UTF_8);}if(operation==ATTENDANCE_BACKUP_OUT&&bytes.length>5*1024*1024)throw new java.io.IOException("Cadangan melebihi batas 5 MB; tidak dapat dibuat.");try(java.io.OutputStream stream=getContentResolver().openOutputStream(uri,"wt")){if(stream==null)throw new java.io.IOException("Tidak dapat membuka tujuan.");stream.write(bytes);stream.flush();}}
            else{byte[] input;try(java.io.InputStream stream=getContentResolver().openInputStream(uri)){input=readAttendanceBytes(stream,operation==ATTENDANCE_CSV_IN?200000:5*1024*1024);}if(operation==ATTENDANCE_XLSX_IN)parsed=AttendanceXlsx.parseStudents(input);else{String content=decodeAttendanceText(input);parsed=operation==ATTENDANCE_CSV_IN?AttendanceFiles.parseStudents(content):AttendanceFiles.parseBackup(content);}}
        }catch(Exception e){error=e.getMessage()==null?"Berkas tidak dapat diproses.":e.getMessage();}
        final Object value=parsed;final String failure=error;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;progress.dismiss();if(failure!=null){Toast.makeText(this,"Gagal: "+failure+(write?" Berkas tujuan mungkin tidak lengkap.":""),Toast.LENGTH_LONG).show();return;}if(write){if(operation==ATTENDANCE_CSV_OUT||operation==ATTENDANCE_XLSX_OUT){final String mime=operation==ATTENDANCE_CSV_OUT?"text/csv":"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";new RectBounds.Builder(this,workBounds).setTitle("Spreadsheet disimpan").setMessage("Berkas berisi NISN dan kehadiran. Bagikan hanya kepada penerima yang berwenang.").setNegativeButton("Tutup",null).setPositiveButton("Bagikan",(d,w)->{try{Intent send=new Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);android.content.ClipData clip=android.content.ClipData.newRawUri("Daftar hadir",uri);send.setClipData(clip);Intent chooser=Intent.createChooser(send,"Bagikan daftar hadir");chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);chooser.setClipData(clip);startActivity(chooser);}catch(ActivityNotFoundException|SecurityException e){Toast.makeText(this,"Tidak dapat berbagi. Gunakan pengelola berkas.",Toast.LENGTH_LONG).show();}}).show();}else Toast.makeText(this,"Berkas absen disimpan.",Toast.LENGTH_LONG).show();return;}
            if(operation==ATTENDANCE_BACKUP_IN){org.json.JSONObject restored=(org.json.JSONObject)value;new RectBounds.Builder(this,workBounds).setTitle("Pulihkan cadangan?").setMessage("Semua kelas dan kehadiran absen pada perangkat ini akan diganti. Pastikan cadangan terkini sudah disimpan.").setNegativeButton("Batal",null).setPositiveButton("Pulihkan",(d,w)->{try{AttendanceStore store=new AttendanceStore(getSharedPreferences("attendance_v1",MODE_PRIVATE));if(!store.restore(restored)){Toast.makeText(this,"Penyimpanan gagal; status data tidak pasti.",Toast.LENGTH_LONG).show();return;}if(attendanceDialog!=null)attendanceDialog.reloadFromDisk(true);Toast.makeText(this,"Cadangan dipulihkan.",Toast.LENGTH_LONG).show();}catch(org.json.JSONException e){Toast.makeText(this,"Cadangan tidak valid.",Toast.LENGTH_LONG).show();}}).show();}
            else{ @SuppressWarnings("unchecked") java.util.List<String[]> students=(java.util.List<String[]>)value;new RectBounds.Builder(this,workBounds).setTitle("Impor "+students.size()+" siswa?").setMessage("Siswa akan ditambahkan pada kelas tujuan, tidak mengganti siswa yang ada. Maksimal 36 siswa. Periksa NISN: nol awal yang sudah hilang dari spreadsheet tidak dapat dipulihkan.").setNegativeButton("Batal",null).setPositiveButton("Impor",(d,w)->{try{AttendanceStore store=new AttendanceStore(getSharedPreferences("attendance_v1",MODE_PRIVATE));if(!store.change(next->AttendanceFiles.appendStudents(next,classId,students))){Toast.makeText(this,"Penyimpanan gagal atau data tidak terbaca.",Toast.LENGTH_LONG).show();return;}if(attendanceDialog!=null)attendanceDialog.reloadFromDisk(false);Toast.makeText(this,"Daftar siswa diimpor.",Toast.LENGTH_LONG).show();}catch(org.json.JSONException e){Toast.makeText(this,e.getMessage()==null?"Impor tidak valid.":e.getMessage(),Toast.LENGTH_LONG).show();}}).show();}
        });});
    }
    private static final int BACKUP_OUT=731,BACKUP_IN=732;
    private void pickLauncherBackup(boolean write){
        if(write){new AlertDialog.Builder(this).setTitle("Cadangkan data").setMessage("Cadangan tidak dienkripsi dan dapat berisi data siswa, catatan, tulisan, gambar, serta rekaman suara. Simpan di tempat yang aman.").setNegativeButton("Batal",null).setPositiveButton("Pilih lokasi",(d,w)->launchLauncherBackup(true)).show();}
        else launchLauncherBackup(false);
    }
    private void launchLauncherBackup(boolean write){Intent i=new Intent(write?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json");if(write)i.putExtra(Intent.EXTRA_TITLE,"MiniLauncher-cadangan.json");try{startActivityForResult(i,write?BACKUP_OUT:BACKUP_IN);}catch(ActivityNotFoundException|SecurityException e){Toast.makeText(this,"Pemilih berkas tidak tersedia.",Toast.LENGTH_LONG).show();}}
    private void launcherBackupResult(boolean write,android.net.Uri uri){AlertDialog progress=new AlertDialog.Builder(this).setMessage(write?"Menyiapkan cadangan…":"Memeriksa cadangan…").setCancelable(false).create();progress.show();mediaExecutor.execute(()->{LauncherBackup.Data parsed=null;String error=null;try{if(write){byte[] bytes=LauncherBackup.exportData(this);try(java.io.OutputStream out=getContentResolver().openOutputStream(uri,"wt")){if(out==null)throw new java.io.IOException("Tujuan tidak dapat dibuka.");out.write(bytes);out.flush();}}else parsed=LauncherBackup.parse(getContentResolver().openInputStream(uri));}catch(Exception e){error=e.getMessage()==null?"Berkas tidak dapat diproses.":e.getMessage();}final LauncherBackup.Data data=parsed;final String failure=error;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;progress.dismiss();if(failure!=null){Toast.makeText(this,"Gagal: "+failure,Toast.LENGTH_LONG).show();return;}if(write){Toast.makeText(this,"Cadangan tersimpan. Simpan berkas di tempat aman.",Toast.LENGTH_LONG).show();return;}new AlertDialog.Builder(this).setTitle("Pulihkan cadangan?").setMessage("Data aplikasi saat ini akan diganti, termasuk absen, catatan, halaman dan pengaturan. Alarm dalam cadangan dapat aktif kembali. Buat cadangan data saat ini terlebih dahulu.").setNegativeButton("Batal",null).setPositiveButton("Pulihkan",(d,w)->applyLauncherBackup(data)).show();});});}
    private void applyLauncherBackup(LauncherBackup.Data data){AlertDialog progress=new AlertDialog.Builder(this).setMessage("Memulihkan cadangan…").setCancelable(false).create();progress.show();mediaExecutor.execute(()->{String error=null;try{LauncherBackup.restore(this,data);ClockAlarms.cancelScheduledOnly(this);ClockAlarms.restore(this);}catch(Exception e){error=e.getMessage()==null?"Restore gagal.":e.getMessage();}final String failure=error;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;progress.dismiss();if(failure!=null){new AlertDialog.Builder(this).setTitle("Pemulihan gagal").setMessage(failure).setPositiveButton("Tutup",null).show();}else{Toast.makeText(this,"Cadangan dipulihkan.",Toast.LENGTH_LONG).show();recreate();}});});}
    private NoteVoice activeNoteVoice;
    void setActiveNoteVoice(NoteVoice voice){activeNoteVoice=voice;}
    private java.util.function.Consumer<Boolean> noteMicrophonePermission;
    void requestNoteMicrophone(java.util.function.Consumer<Boolean> callback){if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED){callback.accept(true);return;}noteMicrophonePermission=callback;requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},730);}
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grants){super.onRequestPermissionsResult(requestCode,permissions,grants);if(requestCode==730){java.util.function.Consumer<Boolean> c=noteMicrophonePermission;noteMicrophonePermission=null;if(c!=null)c.accept(grants.length>0&&grants[0]==PackageManager.PERMISSION_GRANTED);}}
    private java.util.function.BiConsumer<Integer,Intent> noteVoiceResult;
    void launchNoteVoice(Intent intent,java.util.function.BiConsumer<Integer,Intent> callback){noteVoiceResult=callback;try{startActivityForResult(intent, 729);}catch(android.content.ActivityNotFoundException | SecurityException e){noteVoiceResult=null;callback.accept(RESULT_CANCELED,null);Toast.makeText(this,"Aplikasi suara tidak tersedia di perangkat ini.",Toast.LENGTH_LONG).show();}}
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==BACKUP_OUT||requestCode==BACKUP_IN){if(resultCode==RESULT_OK&&data!=null&&data.getData()!=null)launcherBackupResult(requestCode==BACKUP_OUT,data.getData());return;}
        if(requestCode==729){java.util.function.BiConsumer<Integer,Intent> callback=noteVoiceResult;noteVoiceResult=null;if(callback!=null)callback.accept(resultCode,data);return;}
        if(requestCode==MediaWidget.PICK_AUDIO||requestCode==MediaWidget.PICK_VIDEO){if(homeMedia!=null)homeMedia.fileResult(requestCode,resultCode,data);return;}
        if(requestCode>=ATTENDANCE_BACKUP_OUT && requestCode<=ATTENDANCE_XLSX_OUT){attendanceFileResult(requestCode,resultCode,data);return;}
        if((requestCode!=PICK_IMAGE && requestCode!=PICK_PDF)||resultCode!=RESULT_OK||data==null||data.getData()==null)return;
        final boolean pdf=requestCode==PICK_PDF;
        final String sourcePage=pendingMediaPage;pendingMediaPage=null;
        if(sourcePage==null){Toast.makeText(this,"Tujuan impor tidak tersedia; pilih berkas lagi.",Toast.LENGTH_LONG).show();return;}
        android.net.Uri uri=data.getData();
        Toast.makeText(this,"Menyiapkan berkas secara lokal…",Toast.LENGTH_SHORT).show();
        mediaExecutor.execute(()->{
            java.io.File source=null;
            try {
                source=PageMediaImporter.copySource(getApplicationContext(),uri);
                if(pdf) {
                    int count=PageMediaImporter.pageCount(source);
                    java.io.File file=source;source=null;
                    runOnUiThread(()->{if(isFinishing()||isDestroyed()){file.delete();return;}choosePdfPage(file,count,sourcePage);});
                } else {
                    String filename=PageMediaImporter.image(getApplicationContext(),source);
                    runOnUiThread(()->finishImport(PageObjectStore.IMAGE,filename,sourcePage));
                }
            } catch(Exception | OutOfMemoryError e) {
                runOnUiThread(()->showImportError());
            } finally {if(source!=null)source.delete();}
        });
    }
    private void choosePdfPage(java.io.File file,int count,String sourcePage) {
        android.widget.NumberPicker picker=new android.widget.NumberPicker(this);
        picker.setMinValue(1);picker.setMaxValue(count);picker.setValue(1);
        picker.setDescendantFocusability(android.view.ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        final boolean[] started={false};
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Pilih halaman PDF ("+count+" halaman)")
                .setView(picker).setNegativeButton("Batal",null).setPositiveButton("Sisipkan",(d,w)->{
                    started[0]=true;int page=picker.getValue()-1;
                    Toast.makeText(this,"Menyiapkan halaman PDF secara lokal…",Toast.LENGTH_SHORT).show();
                    mediaExecutor.execute(()->{
                        try {String filename=PageMediaImporter.pdfPage(getApplicationContext(),file,page);runOnUiThread(()->finishImport(PageObjectStore.PDF,filename,sourcePage));}
                        catch(Exception | OutOfMemoryError e){runOnUiThread(this::showImportError);}
                        finally {file.delete();}
                    });
                }).create();
        dialog.setOnDismissListener(d->{if(!started[0])file.delete();});dialog.show();
    }
    private void finishImport(int type,String filename,String sourcePage) {
        if(isFinishing()||isDestroyed()){new java.io.File(getFilesDir(),filename).delete();return;}
        if(!sourcePage.equals(binder.currentPageToken())){new java.io.File(getFilesDir(),filename).delete();Toast.makeText(this,"Halaman berubah; impor dibatalkan agar tidak masuk ke halaman yang salah.",Toast.LENGTH_LONG).show();return;}
        binder.insertImportedMedia(type,filename);
    }
    private void showImportError(){if(!isFinishing()&&!isDestroyed())Toast.makeText(this,"Berkas tidak dapat diproses. Pastikan format didukung dan ukurannya paling banyak 25 MB.",Toast.LENGTH_LONG).show();}
    @Override protected void onDestroy(){if(journalEditor!=null)journalEditor.close();if(homeMedia!=null)homeMedia.close();if(attendanceDialog!=null)attendanceDialog.close();mediaExecutor.shutdown();super.onDestroy();}
    @Override protected void onResume() {super.onResume();refreshSettingsSwitches();if(homeMedia!=null)homeMedia.resumeActivity();}
    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);if(hasFocus)refreshSettingsSwitches();
    }
    private void refreshSettingsSwitches() {
        if(binder==null || settingsPanelButtons[0]==null || settingsPanelButtons[1]==null)return;
        boolean home=isLauncherDefault(),notifications=hasNotificationAccess();
        ((SettingsSwitchButton)settingsPanelButtons[0]).setActualChecked(home);
        ((SettingsSwitchButton)settingsPanelButtons[1]).setActualChecked(notifications);
        binder.setSettingsSwitchStates(home,notifications);
    }
    boolean isLauncherDefault() {
        if(android.os.Build.VERSION.SDK_INT>=29) {
            try {
                android.app.role.RoleManager roles=(android.app.role.RoleManager)getSystemService(ROLE_SERVICE);
                if(roles!=null && roles.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME))
                    return roles.isRoleHeld(android.app.role.RoleManager.ROLE_HOME);
            } catch(RuntimeException ignored) { /* Fall back for compatibility layers without role support. */ }
        }
        Intent home=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addCategory(Intent.CATEGORY_DEFAULT);
        ResolveInfo resolved=getPackageManager().resolveActivity(home,PackageManager.MATCH_DEFAULT_ONLY);
        return resolved!=null && resolved.activityInfo!=null && getPackageName().equals(resolved.activityInfo.packageName);
    }
    void showLauncherSettings() {
        refreshSettingsSwitches();binder.setSettingsPanelOpen(!binder.isSettingsPanelOpen());
    }
    void setInsertPanelButtonsVisible(boolean visible) {
        for(Button button:insertPanelButtons)if(button!=null)button.setVisibility(visible?View.VISIBLE:View.INVISIBLE);
    }
    void setSettingsPanelButtonsVisible(boolean visible) {
        for(Button button:settingsPanelButtons)if(button!=null)button.setVisibility(visible?View.VISIBLE:View.INVISIBLE);
    }
    void performSettingsAction(int which) {
        if(which==3){binder.setSettingsPanelOpen(false);return;}
        if(which==0) {
            if(isLauncherDefault())Toast.makeText(this,"Untuk menonaktifkan, pilih launcher lain di pengaturan perangkat.",Toast.LENGTH_LONG).show();
            try { startActivity(new Intent(Settings.ACTION_HOME_SETTINGS)); }
            catch(ActivityNotFoundException | SecurityException e) {
                Toast.makeText(this,"Pilih aplikasi layar utama melalui pengaturan perangkat",Toast.LENGTH_LONG).show();
            }
        } else if(which==1) showNotificationStatus();
        else if(which==4) showFontChooser();
        else if(which==5) pickLauncherBackup(true);
        else if(which==6) pickLauncherBackup(false);
        else if(which==2) new AlertDialog.Builder(this).setTitle("MiniLauncher")
                .setMessage("Versi uji native. Beberapa fitur dan kesesuaian tampilan masih dalam pengembangan.")
                .setPositiveButton("Tutup",null).show();
    }
    private void showFontChooser() {
        int current=LauncherFonts.selected(this);
        new AlertDialog.Builder(this).setTitle("Pilih font")
                .setSingleChoiceItems(LauncherFonts.NAMES,current,(dialog,choice)->{
                    LauncherFonts.save(this,choice);binder.refreshFont();
                    search.setTypeface(LauncherFonts.load(this));dialog.dismiss();
                }).setNegativeButton("Batal",null).show();
    }
    @Override public void onBackPressed() {
        if(binder!=null && binder.isInsertPanelOpen()){binder.setInsertPanelOpen(false);return;}
        if(binder!=null && binder.isSettingsPanelOpen()){binder.setSettingsPanelOpen(false);return;}
        super.onBackPressed();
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
                ? "MiniLauncher memerlukan akses notifikasi untuk menampilkan jumlah notifikasi aktif. Akses ini memungkinkan aplikasi membaca semua notifikasi, termasuk isinya. MiniLauncher menghitung notifikasi dan, bila Anda memilih aplikasi media, membaca judul serta mengendalikan sesi media. Isi notifikasi tidak disimpan. Anda dapat mencabut akses kapan saja di pengaturan."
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
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(Math.round(10*10.2f*sx),Math.round(2*9.5f*sy));
        p.leftMargin=Math.round((84f+25*10.2f)*sx);
        p.topMargin=Math.round((97.2f+42*9.5f)*sy);
        search.setLayoutParams(p);if(homeMedia!=null)homeMedia.layout();
        search.setTextSize(TypedValue.COMPLEX_UNIT_PX,15f*sy);
        FrameLayout.LayoutParams button=new FrameLayout.LayoutParams(Math.round(2*10.2f*sx),Math.round((2*9.5f+3f)*sy));
        button.leftMargin=Math.round((84f+33*10.2f)*sx);
        button.topMargin=Math.round(70.5f*sy);
        settingsButton.setLayoutParams(button);
        FrameLayout.LayoutParams colorButton=new FrameLayout.LayoutParams(Math.max(1,Math.round(BinderView.GEOMETRY_W*sx)),Math.max(1,Math.round(BinderView.GEOMETRY_H*sy)));
        colorButton.leftMargin=Math.round(BinderView.GEOMETRY_X*sx);
        colorButton.topMargin=Math.round((BinderView.GEOMETRY_Y+3*BinderView.GEOMETRY_H)*sy);inkColorButton.setLayoutParams(colorButton);
        positionGeometryToggle();
        FrameLayout.LayoutParams attendance=new FrameLayout.LayoutParams(Math.max(1,Math.round(18*sx)),Math.max(1,Math.round(18*sy)));attendance.leftMargin=Math.round((84f-20)*sx);attendance.topMargin=Math.round(97.2f*sy);attendanceButton.setTextSize(TypedValue.COMPLEX_UNIT_PX,17f*sy);attendanceButton.setLayoutParams(attendance);
        FrameLayout.LayoutParams attendanceChip=new FrameLayout.LayoutParams(Math.max(1,Math.round(7*10.2f*sx)),Math.max(1,Math.round(2*9.5f*sy)));attendanceChip.leftMargin=Math.round((506.1f+19*10.2f)*sx);attendanceChip.topMargin=Math.round((97.2f+45*9.5f+2)*sy);attendanceMinimized.setTypeface(LauncherFonts.load(this));attendanceMinimized.setTextSize(TypedValue.COMPLEX_UNIT_PX,13f*sy);attendanceMinimized.setLayoutParams(attendanceChip);
        FrameLayout.LayoutParams classDock=new FrameLayout.LayoutParams(Math.max(1,Math.round(18*sx)),Math.max(1,Math.round(18*sy)));classDock.leftMargin=Math.round((84f-20)*sx);classDock.topMargin=Math.round((97.2f+20)*sy);attendanceClassIcon.setLayoutParams(new FrameLayout.LayoutParams(classDock));attendanceClasses.setLayoutParams(classDock);FrameLayout.LayoutParams printDock=new FrameLayout.LayoutParams(Math.max(1,Math.round(18*sx)),Math.max(1,Math.round(18*sy)));printDock.leftMargin=classDock.leftMargin;printDock.topMargin=Math.round((97.2f+80)*sy);attendancePrint.setTextSize(TypedValue.COMPLEX_UNIT_PX,10f*sy);attendancePrint.setLayoutParams(printDock);
        FrameLayout.LayoutParams shareDock=new FrameLayout.LayoutParams(Math.max(1,Math.round(18*sx)),Math.max(1,Math.round(18*sy)));shareDock.leftMargin=classDock.leftMargin;shareDock.topMargin=Math.round((97.2f+60)*sy);attendanceShare.setLayoutParams(shareDock);
        FrameLayout.LayoutParams saveDock=new FrameLayout.LayoutParams(classDock);saveDock.topMargin=Math.round((97.2f+40)*sy);attendanceSave.setLayoutParams(saveDock);android.graphics.drawable.Drawable saveIcon=new AttendanceActionIcon(AttendanceActionIcon.SAVE);saveIcon.setBounds(0,0,Math.max(1,Math.round(18*sx)),Math.max(1,Math.round(18*sy)));attendanceSave.setCompoundDrawables(null,saveIcon,null,null);
        NoteIconButton[] journalButtons={journalSave,journalShare,journalPrint};for(int i=0;i<journalButtons.length;i++){FrameLayout.LayoutParams j=new FrameLayout.LayoutParams(classDock);j.topMargin=Math.round((97.2f+i*20)*sy);journalButtons[i].setLayoutParams(j);}FrameLayout.LayoutParams editor=new FrameLayout.LayoutParams(Math.max(1,Math.round(34*10.2f*sx)),Math.max(1,Math.round(4*9.5f*sy)));editor.leftMargin=Math.round((506.1f+10.2f)*sx);editor.topMargin=Math.round((97.2f+29*9.5f)*sy);journalEditor.setLayoutParams(editor);journalEditor.sizeTools(Math.max(1,Math.round(2*10.2f*sx)));
        android.graphics.drawable.Drawable printIcon=new AttendancePrintIcon(),shareIcon=new AttendanceActionIcon(AttendanceActionIcon.SHARE);int iconW=Math.max(1,Math.round(18*sx)),iconH=Math.max(1,Math.round(18*sy));printIcon.setBounds(0,0,iconW,iconH);shareIcon.setBounds(0,0,iconW,iconH);attendancePrint.setCompoundDrawables(null,printIcon,null,null);attendanceShare.setCompoundDrawables(null,shareIcon,null,null);
        if(attendanceDialog!=null)attendanceDialog.fit();
        FrameLayout.LayoutParams calculator=new FrameLayout.LayoutParams(Math.max(1,Math.round(BinderView.GEOMETRY_W*sx)),Math.max(1,Math.round(BinderView.GEOMETRY_H*sy)));
        calculator.leftMargin=Math.round(BinderView.GEOMETRY_X*sx);calculator.topMargin=Math.round((BinderView.GEOMETRY_Y+4*BinderView.GEOMETRY_H)*sy);
        calculatorDock.setTextSize(TypedValue.COMPLEX_UNIT_PX,15f*sy);calculatorDock.setLayoutParams(calculator);
        FrameLayout.LayoutParams minimized=new FrameLayout.LayoutParams(Math.round(8*10.2f*sx),Math.round(2*9.5f*sy));
        minimized.leftMargin=Math.round((506.1f+27*10.2f)*sx);minimized.topMargin=Math.round((97.2f+43*9.5f)*sy);
        calculatorMinimized.setTextSize(TypedValue.COMPLEX_UNIT_PX,13f*sy);calculatorMinimized.setLayoutParams(minimized);
        FrameLayout.LayoutParams addPage=new FrameLayout.LayoutParams(Math.max(1,Math.round(20.4f*sx)),Math.max(1,Math.round(19f*sy)));addPage.leftMargin=Math.round(BinderView.GEOMETRY_X*sx);addPage.topMargin=Math.round((97.2f+43*9.5f)*sy);android.graphics.drawable.Drawable plusIcon=new AddPagesIcon();plusIcon.setBounds(0,0,addPage.width,addPage.height);addPageButton.setGravity(android.view.Gravity.CENTER);addPageButton.setCompoundDrawables(null,plusIcon,null,null);
        addPageButton.setTextSize(TypedValue.COMPLEX_UNIT_PX,17*sy);addPageButton.setLayoutParams(addPage);
        float panelX=506.1f+10.2f, panelY=97.2f+3*9.5f;
        for(int i=0;i<settingsPanelButtons.length;i++) {
            FrameLayout.LayoutParams row;
            if(i!=3) {
                row=new FrameLayout.LayoutParams(Math.round(33*10.2f*sx),Math.round(2*9.5f*sy));
                row.leftMargin=Math.round(panelX*sx);row.topMargin=Math.round((panelY+(i==4?3:i>=5?i-1:i)*2*9.5f)*sy);
            } else {
                row=new FrameLayout.LayoutParams(Math.round(2*10.2f*sx),Math.round(2*9.5f*sy));
                row.leftMargin=Math.round((panelX+31*10.2f)*sx);row.topMargin=Math.round((panelY-2*9.5f)*sy);
            }
            settingsPanelButtons[i].setLayoutParams(row);
        }
        for(int i=0;i<insertPanelButtons.length;i++) {
            FrameLayout.LayoutParams row;
            if(i<6) {
                row=new FrameLayout.LayoutParams(Math.round(BinderView.INSERT_WIDTH*sx),Math.round(BinderView.INSERT_ROW*sy));
                row.leftMargin=Math.round(BinderView.INSERT_X*sx);row.topMargin=Math.round((BinderView.INSERT_Y+(i+1)*BinderView.INSERT_ROW)*sy);
            } else {
                row=new FrameLayout.LayoutParams(Math.round(2*10.2f*sx),Math.round(BinderView.INSERT_ROW*sy));
                row.leftMargin=Math.round((BinderView.INSERT_X+BinderView.INSERT_WIDTH-2*10.2f)*sx);row.topMargin=Math.round(BinderView.INSERT_Y*sy);
            }
            insertPanelButtons[i].setLayoutParams(row);
        }
    }
    void setSearchVisible(boolean visible) {
        if(search==null)return;
        if(!visible)search.clearFocus();
        search.setVisibility(visible?View.VISIBLE:View.INVISIBLE);
        if(homeMedia!=null)homeMedia.setHomeVisible(visible);
    }
}
