package id.minilauncher;

import android.app.AlertDialog;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.BatteryManager;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.LinearGradient;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.view.inputmethod.EditorInfo;

import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Native binder drawing. This is still a WIP and does not claim visual parity. */
final class BinderView extends View {
    private static final float W = 960f, H = 600f;
    private static final float CX = 10.2f, CY = 9.5f, GX = 84f, GY = 97.2f;
    private static final float RIGHT_GRID = 506.1f, HEADER_Y = 70.5f;
    private static final float PAPER_LEFT=49.8f, PAPER_RIGHT=909.3f, PAPER_TOP=49.2f, PAPER_BOTTOM=550.8f;
    private static final float PAPER_RADIUS=14f;
    private static final float TAB_LEFT=22.4f, TAB_RIGHT=909.3f, TAB_WIDTH=27.4f;
    private static final int INK = 0xff1b1b1b, RED = 0xffa04949, PAPER = 0xfff2f2f2;
    private static final Locale ID = new Locale("id", "ID");
    private static final String[] WEEK = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
    private static final String[] INITIAL_TABS = {"Absen", "Nilai", "Jurnal", "Materi", "Soal"};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Typeface hand;
    private final Typeface defaultHand;
    private int fontSelection;
    private final Calendar shown = Calendar.getInstance();
    private final List<String> tabLabels = new ArrayList<>();
    private final BinderStateStore stateStore;
    private final List<RectF> tabBounds = new ArrayList<>();
    private final List<RectF> deleteBounds = new ArrayList<>();
    private RectF addTabBounds;
    private int selectedTab = -1, customTabSequence;
    private PageInkStore pageInkStore;
    private PageObjectStore pageObjectStore;
    private List<PageObjectStore.PageObject> pageObjects=new ArrayList<>();
    private final List<String> customTabIds=new ArrayList<>();
    private final List<List<PageInkStore.Stroke>> spreadInk=new ArrayList<>();
    private final List<List<PageObjectStore.PageObject>> spreadObjects=new ArrayList<>();
    private final PageInkStore[] spreadInkStores=new PageInkStore[2];
    private final PageObjectStore[] spreadObjectStores=new PageObjectStore[2];
    private final boolean[] spreadInkReadable=new boolean[2],spreadObjectReadable=new boolean[2];
    private int spreadIndex,editingSide=1,loadedTab=-2,writingSide=1;
    private final float leftPageOffset=RIGHT_GRID-GX;
    private final java.util.Map<String,Bitmap> pageImages=new java.util.HashMap<>();
    private boolean pageObjectsLoaded=true;
    private List<PageInkStore.Stroke> pageInk=new ArrayList<>();
    private PageInkStore.Stroke currentInk;
    private boolean pageInkLoaded=true, toolsOpen, writingInk, inkSaveFailed;
    private boolean settingsPanelOpen,settingsPanelGesture,insertPanelOpen,insertPanelGesture;
    private boolean launcherDefault,notificationAccess;
    static final float SETTINGS_X=RIGHT_GRID+CX, SETTINGS_Y=GY+3*CY;
    static final float SETTINGS_WIDTH=33*CX, SETTINGS_ROW_HEIGHT=2*CY;
    private boolean rulerVisible, rulerTouch, rulerMoving, rulerInk,geometryExpanded;
    private float rulerX=690, rulerY=300, rulerAngle,rulerHalfLength=RulerGeometry.HALF_LENGTH;
    private float gestureMidX,gestureMidY,gestureAngle,gestureRulerX,gestureRulerY,gestureRulerAngle,gestureDistance,gestureRulerHalfLength;
    // 0 pencil, 1 pen, 2 marker, 3 whole-stroke eraser.
    private int drawingTool=0;
    private Integer selectedInkColor;
    private static final String INK_COLOR_KEY="selected_ink_color_v1";
    private static final float TOOL_X=506.1f, TOOL_Y=71.925f, TOOL_SIZE=22f;
    static final float GEOMETRY_X=RIGHT_GRID+36*CX+2f, GEOMETRY_Y=GY, GEOMETRY_W=2*CX, GEOMETRY_H=2*CY;
    static final float INSERT_X=TOOL_X+6*TOOL_SIZE, INSERT_Y=TOOL_Y+TOOL_SIZE;
    static final float INSERT_WIDTH=23*CX, INSERT_ROW=2*CY;

    private final AgendaStore agendaStore;
    private final ScheduleStore scheduleStore;
    private boolean scheduleEditing,scheduleGesture,edgeSwipe,clockGesture,bookClosed,coverGesture;
    private final int[] agendaOffset={0,0};
    private boolean agendaGesture;
    private int agendaGestureColumn;
    private float agendaDownY;
    private String popupText;
    private RectF popupBounds;
    private WeatherClient.Snapshot weatherData;
    private boolean weatherLoading, weatherError;
    private ExecutorService weatherExecutor;
    private Bitmap fromScene, toScene, stationaryScene;
    private PageTurnPlan turnPlan;
    // 0: all tabs, 1: stationary tabs, 2: moving tabs only.
    private int tabDrawingMode;
    private ValueAnimator settleAnimator;
    private int gestureTab=-1, turnDestination=-1, turnSide;
    private float startLocalX,startLocalY,pointerLocalX,pointerLocalY,downX,downY;
    private boolean dragging, turning,spreadTurning;
    private int turnSpreadDestination;
    private final JournalStore journalStore;private boolean journalGesture;
    private final Runnable clockTick=new Runnable() {
        @Override public void run(){invalidate();postDelayed(this,1000);}
    };

    BinderView(Context context) {
        super(context);
        agendaStore=new AgendaStore(context.getSharedPreferences("agenda_v1",Context.MODE_PRIVATE));
        scheduleStore=new ScheduleStore(context.getSharedPreferences("teaching_schedule",Context.MODE_PRIVATE));
        journalStore=new JournalStore(context.getSharedPreferences("teaching_schedule",Context.MODE_PRIVATE));
        defaultHand = Typeface.createFromAsset(context.getAssets(), "fonts/JustAnotherHand-Regular.ttf");
        fontSelection=LauncherFonts.selected(context);
        hand = LauncherFonts.load(context);
        shown.set(Calendar.DAY_OF_MONTH, 1);
        Collections.addAll(tabLabels, INITIAL_TABS);
        stateStore=new BinderStateStore(context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE));
        BinderStateStore.State saved=stateStore.load(INITIAL_TABS.length);
        tabLabels.addAll(saved.customTabs);customTabIds.addAll(saved.customIds); selectedTab=saved.selected; customTabSequence=saved.sequence;
        android.content.SharedPreferences inkPrefs=context.getSharedPreferences("home_page_ink",Context.MODE_PRIVATE);
        pageInkStore=new PageInkStore(inkPrefs);
        try {if(inkPrefs.contains(INK_COLOR_KEY))selectedInkColor=inkPrefs.getInt(INK_COLOR_KEY,INK)|0xff000000;}
        catch(ClassCastException ignored) {selectedInkColor=null;}
        pageObjectStore=new PageObjectStore(context.getSharedPreferences("home_page_objects",Context.MODE_PRIVATE));
        try {pageObjects.addAll(pageObjectStore.load());}
        catch(org.json.JSONException | ClassCastException e) {pageObjectsLoaded=false;}
        try {pageInk.addAll(pageInkStore.load());}
        catch(org.json.JSONException | ClassCastException e) {pageInkLoaded=false;}
        loadSpread();if(!saved.customTabs.isEmpty())saveState();
        setContentDescription("Pratinjau native binder dalam pengembangan");
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    boolean isHomePage() { return selectedTab<0; }
    int attendanceSpread(){return spreadIndex;}
    boolean isAttendancePage() { return !bookClosed && !turning && selectedTab==0; }
    boolean isJournalPage(){return !bookClosed&&!turning&&selectedTab==2;}
    int journalSpreadCount(){return tabSpreadCount(2);}
    int currentSpread(){return spreadIndex;}
    void refreshFont(){fontSelection=LauncherFonts.selected(getContext());hand=LauncherFonts.load(getContext());invalidate();}
    boolean isSettingsPanelOpen(){return settingsPanelOpen;}
    void setSettingsSwitchStates(boolean home,boolean notifications){
        if(launcherDefault!=home || notificationAccess!=notifications){launcherDefault=home;notificationAccess=notifications;invalidate();}
    }
    void setSettingsPanelOpen(boolean open){
        settingsPanelOpen=open;
        if(open && insertPanelOpen)setInsertPanelOpen(false);
        ((MainActivity)getContext()).setSettingsPanelButtonsVisible(open);
        invalidate();
    }
    boolean isInsertPanelOpen(){return insertPanelOpen;}
    void setInsertPanelOpen(boolean open){
        insertPanelOpen=open;
        ((MainActivity)getContext()).setInsertPanelButtonsVisible(open);
        invalidate();
    }
    private void saveState() { stateStore.save(tabLabels,customTabIds,INITIAL_TABS.length,selectedTab,customTabSequence); }
    private String tabId(int tab) {return tab<INITIAL_TABS.length?"builtin-"+(tab==1?2:tab==2?1:tab):customTabIds.get(tab-INITIAL_TABS.length);}
    private int tabSpreadCount(int tab){
        if(tab<0)return 0;
        if(tab==0)return ((MainActivity)getContext()).attendanceSpreadCount();
        try {android.content.SharedPreferences counts=getContext().getSharedPreferences("tab_page_counts",Context.MODE_PRIVATE);int min=tab==2?1:5;String key="spreads:"+tabId(tab);int n=counts.contains(key)?counts.getInt(key,min):(tab==2?existingJournalSpreads():min);return n>=min&&n<=500?n:-1;}
        catch(ClassCastException e){return -1;}
    }
    // Legacy versions had five spreads even without a stored count. Keep every page with data reachable.
    private int existingJournalSpreads(){int highest=2;String[][] sources={{"teaching_schedule","journal_page_v1:"},{"home_page_ink","tab_page_v1:builtin-1:"},{"home_page_objects","tab_page_v1:builtin-1:"}};for(String[] source:sources)for(String key:getContext().getSharedPreferences(source[0],Context.MODE_PRIVATE).getAll().keySet())if(key.startsWith(source[1])){String rest=key.substring(source[1].length());int end=rest.indexOf(':');if(end>=0)rest=rest.substring(0,end);try{highest=Math.max(highest,Math.min(1000,Integer.parseInt(rest)));}catch(NumberFormatException ignored){}}return (highest+1)/2;}
    private void updateAddPageButton(){int count=tabSpreadCount(selectedTab);boolean canAdd=selectedTab==0?((MainActivity)getContext()).attendanceCanAddPages():count>=(selectedTab==2?1:5)&&count<500;((MainActivity)getContext()).setAddPageButtonVisible(!bookClosed&&!turning&&canAdd&&count>0&&spreadIndex==count-1);((MainActivity)getContext()).setAttendanceButtonVisible(isAttendancePage());((MainActivity)getContext()).setJournalVisible(isJournalPage());}
    void attendancePaginationChanged(){if(selectedTab!=0)return;int count=tabSpreadCount(selectedTab);if(spreadIndex>=count&&!turning){spreadIndex=count-1;editingSide=1;loadSpread();}updateAddPageButton();invalidate();}
    void addTwoPages(){
        int count=tabSpreadCount(selectedTab);
        if(turning||bookClosed||count<1||spreadIndex!=count-1||!retryPendingInk())return;
        if(selectedTab==0){((MainActivity)getContext()).addAttendancePages();return;}
        if(count<(selectedTab==2?1:5)||count>=500)return;
        if(!getContext().getSharedPreferences("tab_page_counts",Context.MODE_PRIVATE).edit().putInt("spreads:"+tabId(selectedTab),count+1).commit()){
            android.widget.Toast.makeText(getContext(),"Halaman baru tidak dapat disimpan.",android.widget.Toast.LENGTH_LONG).show();return;
        }
        beginSpreadTurn(count,PAPER_BOTTOM);settleTurn(true);
    }
    String currentPageToken(){return selectedTab<0?"home":tabId(selectedTab)+":"+spreadIndex+":"+editingSide;}
    private void loadSpread(){
        loadedTab=selectedTab;spreadInk.clear();spreadObjects.clear();
        android.content.SharedPreferences inks=getContext().getSharedPreferences("home_page_ink",Context.MODE_PRIVATE);
        android.content.SharedPreferences objects=getContext().getSharedPreferences("home_page_objects",Context.MODE_PRIVATE);
        for(int side=0;side<2;side++){
            String key=selectedTab<0?null:"tab_page_v1:"+tabId(selectedTab)+":"+(spreadIndex*2+side+1);
            spreadInkStores[side]=key==null?new PageInkStore(inks):new PageInkStore(inks,key);
            spreadObjectStores[side]=key==null?new PageObjectStore(objects):new PageObjectStore(objects,key);
            List<PageInkStore.Stroke> ink=new ArrayList<>();List<PageObjectStore.PageObject> obj=new ArrayList<>();
            spreadInkReadable[side]=true;spreadObjectReadable[side]=true;
            // Home has only its existing right-page editor.
            if(selectedTab>=0 || side==1){
                try{ink.addAll(spreadInkStores[side].load());}catch(org.json.JSONException | ClassCastException e){spreadInkReadable[side]=false;}
                try{obj.addAll(spreadObjectStores[side].load());}catch(org.json.JSONException | ClassCastException e){spreadObjectReadable[side]=false;}
            }
            spreadInk.add(ink);spreadObjects.add(obj);
        }
        activatePage(selectedTab<0?1:editingSide);
    }
    private void activatePage(int side){
        editingSide=side;pageInk=spreadInk.get(side);pageObjects=spreadObjects.get(side);
        pageInkStore=spreadInkStores[side];pageObjectStore=spreadObjectStores[side];
        pageInkLoaded=spreadInkReadable[side];pageObjectsLoaded=spreadObjectReadable[side];
    }
    private void drawEditablePages(Canvas c){
        if(loadedTab!=selectedTab)return; // Turn snapshots must never show a different tab's data.
        int active=editingSide;
        for(int side=selectedTab<0?1:0;side<2;side++){
            activatePage(side);c.save();if(side==0)c.translate(-leftPageOffset,0);
            drawPageObjects(c);drawPageInk(c);if(rulerVisible && side==1)drawRuler(c);c.restore();
        }
        activatePage(active);drawInkToolbar(c);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        weatherExecutor=Executors.newSingleThreadExecutor();
        refreshWeather();
        post(clockTick);
    }
    @Override protected void onDetachedFromWindow() {
        removeCallbacks(clockTick);
        if(settleAnimator!=null) { settleAnimator.removeAllListeners(); settleAnimator.cancel(); settleAnimator=null; }
        disposeScenes(); turning=false;
        if(weatherExecutor!=null)weatherExecutor.shutdownNow();
        weatherExecutor=null;
        for(Bitmap bitmap:pageImages.values())if(bitmap!=null&&!bitmap.isRecycled())bitmap.recycle();
        pageImages.clear();
        super.onDetachedFromWindow();
    }
    private void refreshWeather() {
        if(weatherLoading || weatherExecutor==null)return;
        weatherLoading=true; weatherError=false; invalidate();
        weatherExecutor.execute(() -> {
            try {
                WeatherClient.Snapshot result=WeatherClient.load();
                post(() -> { if(!isAttachedToWindow())return; weatherData=result;weatherLoading=false;weatherError=false;invalidate(); });
            } catch (Exception error) {
                post(() -> { if(!isAttachedToWindow())return;weatherData=null;weatherLoading=false;weatherError=true;invalidate(); });
            }
        });
    }
    private void fill(Canvas c, float l, float t, float r, float b, int color) {
        paint.setStyle(Paint.Style.FILL); paint.setColor(color); c.drawRect(l, t, r, b, paint);
    }
    private void line(Canvas c, float x1, float y1, float x2, float y2, int color, float width) {
        paint.setStyle(Paint.Style.STROKE); paint.setColor(color); paint.setStrokeWidth(width);
        c.drawLine(x1, y1, x2, y2, paint);
    }
    private void border(Canvas c, float l, float t, float r, float b, int color, float width) {
        paint.setStyle(Paint.Style.STROKE); paint.setColor(color); paint.setStrokeWidth(width);
        c.drawRect(l, t, r, b, paint);
    }
    private void text(Canvas c, String value, float x, float midY, float size, int color,
                      boolean bold, Paint.Align align) {
        paint.setStyle(Paint.Style.FILL); paint.setColor(color); paint.setTypeface(hand);
        paint.setFakeBoldText(bold); paint.setTextSize(size); paint.setTextAlign(align);
        fitHandwriting(value, size, bold);
        // Center the visible glyph ink, not just the font's line-height box.
        Rect ink=new Rect();
        paint.getTextBounds(value,0,value.length(),ink);
        c.drawText(value, x, midY - (ink.top + ink.bottom)/2f, paint);
        paint.setFakeBoldText(false); paint.setTextAlign(Paint.Align.LEFT);paint.setTextScaleX(1f);
    }
    // Keep wider handwriting within the same cells as the original font.
    private void fitHandwriting(String value,float size,boolean bold) {
        paint.setTextScaleX(1f);
        if(fontSelection==0 || value.isEmpty())return;
        paint.setTextSize(size*.8f);
        float width=paint.measureText(value);
        Paint reference=new Paint(paint);reference.setTypeface(defaultHand);reference.setTextSize(size);reference.setFakeBoldText(bold);
        if(width>0)paint.setTextScaleX(Math.min(1f,reference.measureText(value)/width));
    }
    // Just Another Hand ships one weight; a small stroke approximates semibold.
    private void panelTitle(Canvas c,String value,float x,float midY) {
        paint.setStyle(Paint.Style.FILL_AND_STROKE);paint.setStrokeWidth(.18f);paint.setColor(INK);
        paint.setTypeface(hand);paint.setFakeBoldText(false);paint.setTextSize(18);paint.setTextAlign(Paint.Align.LEFT);
        fitHandwriting(value,18,false);
        Rect bounds=new Rect();paint.getTextBounds(value,0,value.length(),bounds);
        c.drawText(value,x,midY-(bounds.top+bounds.bottom)/2f,paint);
        paint.setStyle(Paint.Style.FILL);paint.setTextScaleX(1f);
    }
    private void grid(Canvas c, float left) {
        for (int i=0; i<=36; i++) line(c, left+i*CX, GY, left+i*CX, GY+45*CY,
                0x40808080, i==0 || i==36 ? 1f : .5f);
        for (int i=0; i<=45; i++) line(c, left, GY+i*CY, left+36*CX, GY+i*CY,
                0x40808080, i==0 || i==45 ? 1f : .5f);
    }
    // Redraw the same paper grid over the opaque panel fill, clipped to the panel.
    private void panelGrid(Canvas c,float left,float top,float right,float bottom,float gridOrigin) {
        c.save();c.clipRect(left,top,right,bottom);
        for(int i=0;i<=36;i++)line(c,gridOrigin+i*CX,top,gridOrigin+i*CX,bottom,0x40808080,.5f);
        for(int i=0;i<=45;i++)line(c,left,GY+i*CY,right,GY+i*CY,0x40808080,.5f);
        c.restore();
    }
    private void raised(Canvas c, float l, float t, float r, float b) {
        float d=1.5f;
        c.save();
        Path strip=new Path(); strip.moveTo(r,t); strip.lineTo(r+d,t+d);
        strip.lineTo(r+d,b+d); strip.lineTo(l+d,b+d); strip.lineTo(l,b);
        strip.lineTo(r,b); strip.close(); c.clipPath(strip);
        for (float x=l-(b-t); x<r+d; x+=1.42f)
            line(c,x,b+d,x+(b-t)+d,t,INK,.5f);
        c.restore();
        line(c,r,t,r+d,t+d,INK,.5f); line(c,r+d,t+d,r+d,b+d,INK,.5f);
        line(c,r+d,b+d,l+d,b+d,INK,.5f); line(c,l+d,b+d,l,b,INK,.5f);
        border(c,l,t,r,b,INK,1f);
    }
    private void header(Canvas c, Calendar now) {
        float x=GX, y=HEADER_Y;
        float firstRule=y+CY-1.5f, secondRule=y+2*CY+3f;
        float firstY=(y+firstRule)/2-2.5f, secondY=(firstRule+secondRule)/2;
        fill(c,x,y,x+CX,y+2*CY+3f,INK);
        text(c,"Waktu",x+1.5f*CX,firstY,11,INK,false,Paint.Align.LEFT);
        text(c,":",x+6*CX,firstY,11,INK,true,Paint.Align.CENTER);
        text(c,new SimpleDateFormat("HH.mm",ID).format(now.getTime()),x+7*CX,firstY,13,INK,true,Paint.Align.LEFT);
        if(selectedTab>=0){String clockStatus=clockHeaderStatus();if(clockStatus!=null){c.save();c.clipRect(x+12*CX,y-3,x+22*CX,firstRule);if("alarm-icon".equals(clockStatus)){c.save();c.translate(x+12*CX,firstY);c.scale(.5f,.5f);drawClockTool(c,8,0,false);c.restore();}else text(c,clockStatus,x+12*CX,firstY,10,INK,false,Paint.Align.LEFT);c.restore();}}
        line(c,x+CX,y+CY-1.5f,x+22*CX,y+CY-1.5f,INK,.8f);
        text(c,"Hari/Tanggal",x+1.5f*CX,secondY,11,INK,false,Paint.Align.LEFT);
        text(c,":",x+6*CX,secondY,11,INK,true,Paint.Align.CENTER);
        text(c,new SimpleDateFormat("EEEE, d MMMM",ID).format(now.getTime()),x+7*CX,secondY,13,INK,true,Paint.Align.LEFT);
        line(c,x+CX,y+2*CY+3f,x+22*CX,y+2*CY+3f,INK,.8f);
        float box=x+23*CX;
        text(c,"HALAMAN",box,y-3,8,INK,false,Paint.Align.LEFT);
        border(c,box,y+CY*.15f,x+35*CX,y+2*CY+3f,INK,1f);
        float noteCenterY=(y+CY*.15f+secondRule)/2;
        drawSettingsIcon(c,x+34*CX,noteCenterY);
        c.save();c.clipRect(box,y+CY*.15f,x+33*CX,y+2*CY+3f);
        text(c,selectedTab<0 ? "Beranda" : tabLabels.get(selectedTab),(box+x+35*CX)/2,noteCenterY,12,INK,false,Paint.Align.CENTER);
        c.restore();
        // Columns 27 through 35 of the right-hand grid, inclusive.
        float statusLeft=RIGHT_GRID+27*CX, statusRight=RIGHT_GRID+36*CX, statusTop=y+CY*.15f, statusBottom=y+2*CY+3f;
        text(c,"STATUS",statusRight,y-3,8,INK,false,Paint.Align.RIGHT);
        border(c,statusLeft,statusTop,statusRight,statusBottom,INK,1f);
        drawStatus(c,statusLeft,statusTop,statusRight,statusBottom);
    }
    private void drawSettingsIcon(Canvas c,float cx,float cy) {
        // Deliberately uneven hand-drawn cog, matching the preview SVG.
        final float[] v={10,2.5f,14,2.6f,14.5f,5,16.4f,5.8f,18.4f,4.8f,21,7.5f,
                19.6f,9.3f,20.3f,11,22.4f,11.5f,22.2f,14.1f,20,14.7f,19.3f,16.4f,
                20.4f,18.3f,17.9f,20.7f,16,19.4f,14.3f,20.1f,13.8f,22.3f,
                10.5f,22.2f,9.8f,20,8,19.3f,6.2f,20.4f,3.7f,17.9f,4.9f,16,
                4.2f,14.2f,2,13.7f,2.2f,10.4f,4.3f,9.8f,5,8.1f,3.9f,6.2f,
                6.4f,3.8f,8.3f,5,10,4.3f};
        c.save();c.translate(cx-7.5f,cy-7.5f);c.scale(15f/24f,15f/24f);
        paint.setColor(INK);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.8f);
        paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
        Path cog=new Path();cog.moveTo(v[0],v[1]);
        for(int i=2;i<v.length;i+=2)cog.lineTo(v[i],v[i+1]);
        cog.close();c.drawPath(cog,paint);c.drawCircle(12.1f,12.2f,3.4f,paint);
        paint.setStrokeCap(Paint.Cap.BUTT);c.restore();
    }
    private void drawStatus(Canvas c,float l,float t,float r,float b) {
        float cy=(t+b)/2f, available=r-l;
        c.save();
        float cell=(available-4f)/4f;
        c.translate(l+2,cy-5);
        c.save();c.translate((cell-10)/2,0);
        ConnectivityManager manager=(ConnectivityManager)getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        Network n=manager==null?null:manager.getActiveNetwork();
        NetworkCapabilities caps=n==null?null:manager.getNetworkCapabilities(n);
        paint.setColor(INK);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(.85f);
        if(caps!=null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            c.drawArc(new RectF(0,1,10,10),220,100,false,paint);
            c.drawArc(new RectF(2,4,8,10),220,100,false,paint);
            paint.setStyle(Paint.Style.FILL); c.drawCircle(5,8.3f,.7f,paint);
        } else if(caps!=null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)||caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))) {
            for(int i=0;i<4;i++)fill(c,i*2.4f,8-i*1.8f,i*2.4f+1.4f,9,INK);
        } else {
            line(c,1,1,9,9,INK,.9f);line(c,9,1,1,9,INK,.9f);
        }
        c.restore();
        c.save();c.translate(cell+(cell-8)/2-13,0);
        // The bell stays visually close to the preview; a dot indicates active notifications.
        paint.setColor(INK);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(.85f);
        Path bell=new Path();bell.moveTo(13,8);bell.lineTo(14,6);bell.lineTo(14,4);
        bell.cubicTo(14,0,20,0,20,4);bell.lineTo(20,6);bell.lineTo(21,8);bell.close();c.drawPath(bell,paint);
        c.drawLine(16,9,18,9,paint);
        if(((MainActivity)getContext()).hasNotificationAccess() && NotificationStatusService.activeCount()>0) {
            paint.setColor(RED);paint.setStyle(Paint.Style.FILL);c.drawCircle(21,1.5f,1.5f,paint);
            paint.setColor(INK);paint.setStyle(Paint.Style.STROKE);
        }
        c.restore();
        c.save();c.translate(2*cell+(cell-12)/2-23,0);
        paint.setColor(INK);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(.85f);
        c.drawRoundRect(new RectF(23,2,33,8),1,1,paint);c.drawLine(34,4,34,6,paint);
        Intent battery=getContext().registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level=battery==null?-1:battery.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);
        int scale=battery==null?-1:battery.getIntExtra(BatteryManager.EXTRA_SCALE,-1);
        int percent=(level>=0&&scale>0)?Math.round(level*100f/scale):-1;
        if(percent>=0)fill(c,24,3,24+8*Math.max(0,Math.min(100,percent))/100f,7,INK);
        c.restore();
        text(c,percent<0?"—":percent+"%",3.5f*cell,5,9,INK,false,Paint.Align.CENTER);
        c.restore();
    }
    private void rings(Canvas c) {
        for (int i=0;i<14;i++) {
            float y=80.8f+i*33.55f;
            paint.setColor(0xff3d5044); paint.setStyle(Paint.Style.FILL);
            c.drawCircle(466,y,3.3f,paint); c.drawCircle(494,y,3.3f,paint);
            line(c,466,y,494,y,0xff536d5b,3.4f);
            line(c,468,y-.8f,492,y-.8f,0xffb0c1b3,.7f);
        }
    }
    private void layoutTabBounds() {
        float top=75.6f, overlap=CY/2; int count=tabLabels.size();
        float h=(448.7f+(count-1)*overlap)/count;
        tabBounds.clear(); deleteBounds.clear();
        for(int i=0;i<count;i++) {
            float y=top+i*(h-overlap), x=i<=selectedTab?TAB_LEFT:TAB_RIGHT;
            tabBounds.add(new RectF(x,y,x+TAB_WIDTH,y+h));
            deleteBounds.add(i>=INITIAL_TABS.length ? new RectF(x+7,y+6,x+23,y+22) : null);
        }
        float y=top+448.7f;
        addTabBounds=new RectF(TAB_RIGHT-7.6f,y,TAB_RIGHT+TAB_WIDTH,y+26.4f);
    }
    private void tabs(Canvas c) {
        layoutTabBounds();
        int count=tabLabels.size();
        // Each tab is attached to its own punched divider sheet. The page
        // drawn afterwards covers the bodies while their tabs remain visible.
        c.save();clipPunches(c);
        // Upper tab is in front on the right, lower tab in front on the left.
        for(int i=count-1;i>selectedTab;i--)if(drawTab(i))tab(c,i,false);
        for(int i=0;i<=selectedTab;i++)if(drawTab(i))tab(c,i,true);
        float y=addTabBounds.top;
        if(tabDrawingMode!=2) {
            dividerTabShape(c,addTabBounds,false,false);
            text(c,"+",TAB_RIGHT+TAB_WIDTH/2,y+13.2f,17,INK,false,Paint.Align.CENTER);
        }
        c.restore();
    }
    private boolean drawTab(int index) {
        return tabDrawingMode==0 || turnPlan==null || (tabDrawingMode==2)==turnPlan.includes(index);
    }
    private void dividerTabShape(Canvas c,RectF r,boolean left,boolean includeSheet) {
        paint.setColor(PAPER);paint.setStyle(Paint.Style.FILL);
        if(includeSheet) {
            // Full divider behind its page; snapshots retain this shape so
            // the same tab and sheet travel together through the page curl.
            Path sheet=new Path();float rOuter=PAPER_RADIUS;float[] corners=left?new float[]{rOuter,rOuter,0,0,0,0,rOuter,rOuter}:new float[]{0,0,rOuter,rOuter,rOuter,rOuter,0,0};sheet.addRoundRect(new RectF(left?PAPER_LEFT:480,PAPER_TOP,left?480:PAPER_RIGHT,PAPER_BOTTOM),corners,Path.Direction.CW);c.drawPath(sheet,paint);
        }
        float radius=Math.min(6,(r.bottom-r.top)/2);
        float outer=left?r.left:r.right, inner=left?r.right+8:r.left-8;
        float sign=left?1:-1;
        Path shape=new Path();shape.moveTo(inner,r.top);shape.lineTo(outer+sign*radius,r.top);
        shape.quadTo(outer,r.top,outer,r.top+radius);shape.lineTo(outer,r.bottom-radius);
        shape.quadTo(outer,r.bottom,outer+sign*radius,r.bottom);shape.lineTo(inner,r.bottom);shape.close();
        c.drawPath(shape,paint);
        // Draw both ends and the outer edge. Neighbouring tabs and the page
        // naturally cover only the portions that are physically underneath.
        Path edge=new Path();
        edge.moveTo(inner,r.top);edge.lineTo(outer+sign*radius,r.top);
        edge.quadTo(outer,r.top,outer,r.top+radius);edge.lineTo(outer,r.bottom-radius);
        edge.quadTo(outer,r.bottom,outer+sign*radius,r.bottom);edge.lineTo(inner,r.bottom);
        paint.setColor(0xff777777);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(.8f);
        c.drawPath(edge,paint);
    }
    private void tab(Canvas c,int i,boolean left) {
        RectF r=tabBounds.get(i);
        dividerTabShape(c,r,left,true);
        RectF del=deleteBounds.get(i);
        if(del!=null)text(c,"×",del.centerX(),del.centerY(),15,INK,false,Paint.Align.CENTER);
        float hiddenTop=!left && i>selectedTab+1 ? CY/2 : 0;
        float hiddenBottom=left && i<selectedTab ? CY/2 : 0;
        float cy=r.centerY()+(hiddenTop-hiddenBottom)/2+(del!=null?8:0);
        c.save(); c.rotate(left ? -90 : 90,r.centerX(),cy);
        text(c,tabLabels.get(i),r.centerX(),cy,13,INK,false,Paint.Align.CENTER); c.restore();
    }
    private void editSelectedTab() {
        if(selectedTab<INITIAL_TABS.length)return;
        final int index=selectedTab;
        HandwritingDialog.show(getContext(),"Nama tab",tabLabels.get(index),value->{
            String name=value.trim().replaceAll("\\s+"," ");
            if(name.length()>24)name=name.substring(0,24);
            if(!name.isEmpty() && index<tabLabels.size()) {tabLabels.set(index,name);saveState();}
            invalidate();
        });
    }
    private void deleteTab(int index) {
        if(!retryPendingInk())return;
        if(index<INITIAL_TABS.length||index>=tabLabels.size())return;
        new AlertDialog.Builder(getContext()).setMessage("Hapus tab \""+tabLabels.get(index)+"\"?")
                .setNegativeButton("Batal",null).setPositiveButton("Hapus",(dialog,which)->{
                    tabLabels.remove(index);customTabIds.remove(index-INITIAL_TABS.length);
                    if(selectedTab>=index)selectedTab--;
                    spreadIndex=0;editingSide=1;loadSpread();saveState();
                    ((MainActivity)getContext()).setSearchVisible(selectedTab<0);
                    popupText=null;invalidate();
                }).show();
    }
    // Five teaching days and two independent rows of 12 time slots.
    private void teachingSchedule(Canvas c) {
        float left=GX+CX, top=GY+25*CY, width=34*CX, height=14*CY;
        float labels=4*CX, column=30*CX/12f, row=2*CY;
        fill(c,left,top-2*CY,left+width,top+height,PAPER);
        fill(c,left,top-2*CY,left+width,top,0xffe4e4e4);
        panelGrid(c,left,top-2*CY,left+width,top+height,GX);
        raised(c,left,top-2*CY,left+width,top+height);
        line(c,left,top,left+width,top,INK,1);
        panelTitle(c,"Jadwal",left+3,top-CY);
        if(scheduleEditing)fill(c,left+width-2*CX+1,top-2*CY+1,left+width-1,top-1,0xffd8d8d8);
        c.save();c.translate(left+width-2*CX,top-2*CY);c.scale(2*CX/22f,2*CY/22f);drawToolIcon(c,0,0,0);c.restore();
        for(int i=0;i<12;i++)line(c,left+labels+i*column,top,left+labels+i*column,top+height,INK,1);
        for(int i=1;i<7;i++)line(c,left,top+i*row,left+width,top+i*row,INK,1);
        String[] days={"Senin","Selasa","Rabu","Kamis","Jumat"};
        for(int i=0;i<days.length;i++)text(c,days[i],left+labels/2,top+(i+1.5f)*row,12,INK,false,Paint.Align.CENTER);
        text(c,"Waktu",left+labels/2,top+.5f*row,12,INK,false,Paint.Align.CENTER);
        text(c,"Waktu",left+labels/2,top+6.5f*row,12,INK,false,Paint.Align.CENTER);
        if(scheduleStore.readable())for(int r=0;r<7;r++)for(int i=0;i<12;i++) {
            String value=scheduleStore.get(r,i);if(value.isEmpty())continue;
            float cellLeft=left+labels+i*column,cellTop=top+r*row;
            c.save();c.clipRect(cellLeft+1,cellTop+1,cellLeft+column-1,cellTop+row-1);
            text(c,value,cellLeft+column/2,cellTop+row/2,10,INK,false,Paint.Align.CENTER);c.restore();
        }
    }
    private String clockHeaderStatus(){
        android.content.SharedPreferences p=ClockAlarms.prefs(getContext());java.util.ArrayList<String> items=new java.util.ArrayList<>();long wall=System.currentTimeMillis(),elapsed=android.os.SystemClock.elapsedRealtime();
        long alarm=p.getLong("alarm",0),timer=p.getLong("timer",0),start=p.getLong("stopwatch_start",0),base=p.getLong("stopwatch_base",0);
        if(alarm>wall)items.add("alarm-icon");
        if(timer>0){long end=p.getLong("timer_elapsed",0),boot=p.getLong("timer_boot",0);long remaining=end>0&&Math.abs((wall-elapsed)-boot)<60000?end-elapsed:timer-wall;long sec=Math.max(0,(remaining+999)/1000);items.add(String.format(ID,"Timer %02d:%02d:%02d",sec/3600,(sec/60)%60,sec%60));}
        if(start>0 && Math.abs((wall-elapsed)-p.getLong("stopwatch_boot",wall-elapsed))>60000)start=0;
        if(start>0 || base>0){long sec=ClockTiming.stopwatch(base,start,elapsed)/1000;items.add(String.format(ID,"Stopwatch %02d:%02d:%02d",sec/3600,(sec/60)%60,sec%60));}
        return items.isEmpty()?null:items.get((int)((elapsed/4000)%items.size()));
    }
    private void clock(Canvas c,Calendar now) {
        float x=GX+CX,y=GY+3*CY,w=21*CX,h=2*CY;
        fill(c,x,y-2*CY,x+w,y+h,PAPER);
        fill(c,x,y-2*CY,x+w,y,0xffe4e4e4);
        panelGrid(c,x,y-2*CY,x+w,y+h,GX);
        raised(c,x,y-2*CY,x+w,y+h);line(c,x,y,x+w,y,INK,1);
        panelTitle(c,"Jam",x+3,y-CY);
        for(int i=1;i<7;i++) line(c,x+i*3*CX,y,x+i*3*CX,y+h,INK,1);
        String[] v={String.format(ID,"%02d",now.get(Calendar.HOUR_OF_DAY)),String.format(ID,"%02d",now.get(Calendar.MINUTE)),String.format(ID,"%02d",now.get(Calendar.SECOND)),"","","",""};
        for(int i=0;i<3;i++) clockNumber(c,v[i],x+(i*3+1.5f)*CX,y+CY);
        drawClockTool(c,x+13.5f*CX,y+CY,false);
        drawTimer(c,x+16.5f*CX,y+CY);
        drawClockTool(c,x+19.5f*CX,y+CY,true);
    }
    private void clockNumber(Canvas c,String value,float x,float y){
        paint.setStyle(Paint.Style.FILL_AND_STROKE);paint.setStrokeWidth(.18f);paint.setColor(INK);paint.setTypeface(hand);paint.setTextSize(15);paint.setFakeBoldText(false);paint.setTextAlign(Paint.Align.CENTER);fitHandwriting(value,15,false);Rect bounds=new Rect();paint.getTextBounds(value,0,value.length(),bounds);c.drawText(value,x,y-(bounds.top+bounds.bottom)/2f,paint);paint.setTextScaleX(1);paint.setStyle(Paint.Style.FILL);paint.setTextAlign(Paint.Align.LEFT);
    }
    private void drawClockTool(Canvas c,float cx,float cy,boolean stopwatch) {
        c.save();c.translate(cx-8,cy-8);c.scale(16f/24f,16f/24f);
        paint.setColor(INK);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.8f);
        paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
        Path p=new Path();
        if(stopwatch) {
            p.moveTo(12,6);p.cubicTo(15.9f,5.9f,19,9,19,12.9f);p.cubicTo(19,16.7f,15.9f,19.8f,12,19.8f);
            p.cubicTo(8.2f,19.8f,5,16.8f,5,12.9f);p.cubicTo(5,9,8.2f,6,12,6);p.close();
            p.moveTo(10,3.1f);p.lineTo(14,3.2f);p.moveTo(12,3.3f);p.lineTo(12,6);
            p.moveTo(17.1f,6.5f);p.lineTo(18.8f,4.9f);p.moveTo(12,9);p.lineTo(12,13);p.lineTo(14.7f,14.6f);
        } else {
            p.moveTo(12,5.5f);p.cubicTo(16,5.4f,19,8.4f,19,12.3f);p.cubicTo(19.1f,16.2f,16,19.1f,12.1f,19.2f);
            p.cubicTo(8.2f,19.2f,5.1f,16.2f,5.1f,12.3f);p.cubicTo(5.1f,8.5f,8.1f,5.5f,12,5.5f);p.close();
            p.moveTo(12,8.5f);p.lineTo(11.9f,12.5f);p.lineTo(14.8f,14.2f);
            p.moveTo(6.9f,3.8f);p.lineTo(4,6.5f);p.moveTo(17,3.8f);p.lineTo(20,6.4f);
            p.moveTo(7.6f,18.7f);p.lineTo(6,21);p.moveTo(16.5f,18.8f);p.lineTo(18.1f,20.9f);
        }
        c.drawPath(p,paint);paint.setStrokeCap(Paint.Cap.BUTT);c.restore();
    }
    private void drawTimer(Canvas c,float cx,float cy) {
        c.save();c.translate(cx-8,cy-8);c.scale(16f/24f,16f/24f);
        paint.setColor(INK);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.8f);
        paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
        Path p=new Path();p.moveTo(7,3.4f);p.lineTo(17,3.5f);p.moveTo(7,20.6f);p.lineTo(17,20.5f);
        p.moveTo(8,4);p.cubicTo(7.9f,7.7f,8.5f,9.2f,12,11.8f);p.cubicTo(8.5f,14.2f,7.9f,15.9f,8,19.9f);
        p.moveTo(16,4);p.cubicTo(16.2f,7.7f,15.5f,9.2f,12,11.8f);p.cubicTo(15.5f,14.2f,16.1f,15.9f,16,19.9f);
        p.moveTo(10.4f,17.5f);p.quadTo(12,16.7f,13.7f,17.5f);c.drawPath(p,paint);
        paint.setStrokeCap(Paint.Cap.BUTT);c.restore();
    }
    private String holiday(Calendar d) {
        int m=d.get(Calendar.MONTH)+1, day=d.get(Calendar.DAY_OF_MONTH);
        if(m==1&&day==1)return "Tahun Baru";
        if(m==5&&day==1)return "Hari Buruh";
        if(m==6&&day==1)return "Hari Lahir Pancasila";
        if(m==8&&day==17)return "Hari Kemerdekaan";
        if(m==12&&day==25)return "Hari Raya Natal";
        return null;
    }
    private Calendar firstCalendarDate() {
        Calendar first=(Calendar)shown.clone(); first.set(Calendar.DAY_OF_MONTH,1);
        int offset=(first.get(Calendar.DAY_OF_WEEK)+5)%7; first.add(Calendar.DAY_OF_MONTH,-offset); return first;
    }
    private void calendar(Canvas c, Calendar now) {
        float x=GX+CX, head=GY+6*CY, y=GY+8*CY, w=21*CX, row=2*CY;
        fill(c,x,head,x+w,y+7*row,PAPER);
        fill(c,x,head,x+w,y,0xffe4e4e4);
        panelGrid(c,x,head,x+w,y+7*row,GX);
        raised(c,x,head,x+w,y+7*row);line(c,x,y,x+w,y,INK,1);
        panelTitle(c,"Kalender",x+3,head+CY);
        text(c,"‹",x+6*CX,head+CY,20,INK,true,Paint.Align.CENTER);
        text(c,"•",x+8*CX,head+CY,14,INK,true,Paint.Align.CENTER);
        text(c,"›",x+10*CX,head+CY,20,INK,true,Paint.Align.CENTER);
        String month=new DateFormatSymbols(ID).getMonths()[shown.get(Calendar.MONTH)];
        if(!month.isEmpty()) month=month.substring(0,1).toUpperCase(ID)+month.substring(1);
        text(c,month+" "+shown.get(Calendar.YEAR),x+w-3,head+CY,17,INK,true,Paint.Align.RIGHT);
        for(int i=1;i<7;i++)line(c,x+i*3*CX,y,x+i*3*CX,y+7*row,INK,1);
        for(int i=1;i<7;i++)line(c,x,y+i*row,x+w,y+i*row,INK,1);
        for(int i=0;i<7;i++) text(c,WEEK[i],x+(i*3+1.5f)*CX,y+CY,15,i>=5?RED:INK,true,Paint.Align.CENTER);
        Calendar d=firstCalendarDate();
        for(int i=0;i<42;i++) {
            int col=i%7, rowIndex=i/7;
            float lx=x+col*3*CX,ty=y+(rowIndex+1)*row;
            boolean outside=d.get(Calendar.MONTH)!=shown.get(Calendar.MONTH), isHoliday=holiday(d)!=null;
            int color=outside?0x661b1b1b:(col>=5 || isHoliday ? RED : INK);
            int marker=calendarDayMarker(d,now);
            if(marker!=0){drawCalendarHatch(c,lx,ty,3*CX,row,marker==1);panelGrid(c,lx,ty,lx+3*CX,ty+row,GX);}
            if(isHoliday) {
                text(c,Integer.toString(d.get(Calendar.DAY_OF_MONTH)),lx+.5f*CX,ty+.5f*CY,9,color,true,Paint.Align.CENTER);
                text(c,"✝",lx+1.5f*CX,ty+CY,15,color,true,Paint.Align.CENTER);
            } else text(c,Integer.toString(d.get(Calendar.DAY_OF_MONTH)),lx+1.5f*CX,ty+CY,12,color,false,Paint.Align.CENTER);
            d.add(Calendar.DAY_OF_MONTH,1);
        }
        float sy=GY+42*CY;float mediaLeft=GX+CX,mediaRight=mediaLeft+21*CX;
        fill(c,mediaLeft,sy-2*CY,mediaRight,sy+2*CY,PAPER);fill(c,mediaLeft,sy-2*CY,mediaRight,sy,0xffe4e4e4);
        panelGrid(c,mediaLeft,sy-2*CY,mediaRight,sy+2*CY,GX);raised(c,mediaLeft,sy-2*CY,mediaRight,sy+2*CY);
        line(c,mediaLeft,sy,mediaRight,sy,INK,1);line(c,mediaLeft+14*CX,sy,mediaLeft+14*CX,sy+2*CY,INK,1);panelTitle(c,"Media",mediaLeft+3,sy-CY);
        x=GX+23*CX;w=12*CX;
        fill(c,x,sy-2*CY,x+w,sy+2*CY,PAPER);
        fill(c,x,sy-2*CY,x+w,sy,0xffe4e4e4);
        panelGrid(c,x,sy-2*CY,x+w,sy+2*CY,GX);
        raised(c,x,sy-2*CY,x+w,sy+2*CY);line(c,x,sy,x+w,sy,INK,1);
        panelTitle(c,"Cari",x+3,sy-CY);
        paint.setColor(INK);paint.setStrokeWidth(1.2f);paint.setStyle(Paint.Style.STROKE);
        c.drawCircle(x+CX,sy+CY-1,4,paint);c.drawLine(x+CX+3,sy+CY+2,x+CX+6,sy+CY+5,paint);
        if(popupText!=null && popupBounds!=null) {
            fill(c,popupBounds.left,popupBounds.top,popupBounds.right,popupBounds.bottom,PAPER);
            border(c,popupBounds.left,popupBounds.top,popupBounds.right,popupBounds.bottom,INK,1);
            text(c,popupText,popupBounds.left+4,popupBounds.centerY(),12,RED,false,Paint.Align.LEFT);
            text(c,"×",popupBounds.right-5,popupBounds.centerY(),14,RED,false,Paint.Align.CENTER);
        }
    }
    private void weatherIcon(Canvas c,float centerX,float centerY,float size,int code,boolean night) {
        if(code<0){text(c,"—",centerX,centerY,size,INK,false,Paint.Align.CENTER);return;}
        c.save();c.translate(centerX-size/2,centerY-size/2);c.scale(size/48f,size/48f);
        paint.setStyle(Paint.Style.STROKE);paint.setColor(INK);paint.setStrokeWidth(2);
        paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
        if(code==0&&!night) {
            c.drawCircle(24,24,10,paint);
            for(int i=0;i<8;i++){double a=i*Math.PI/4;c.drawLine(24+(float)Math.cos(a)*15,24+(float)Math.sin(a)*15,24+(float)Math.cos(a)*20,24+(float)Math.sin(a)*20,paint);}
        } else if(code==0) {
            Path moon=new Path();moon.moveTo(30,8);moon.cubicTo(19,12,18,29,28,33);moon.cubicTo(32,35,36,34,40,32);moon.cubicTo(36,42,21,44,13,34);moon.cubicTo(5,23,14,9,30,8);c.drawPath(moon,paint);
        } else {
            Path cloud=new Path();cloud.moveTo(11,32);cloud.cubicTo(6,30,9,21,16,23);cloud.cubicTo(18,15,29,14,32,22);cloud.cubicTo(36,18,42,22,41,27);cloud.cubicTo(41,31,38,33,34,33);cloud.close();c.drawPath(cloud,paint);
            if((code>=51&&code<=67)||(code>=80&&code<=82)){for(int i=0;i<3;i++)c.drawLine(17+i*9,36,15+i*9,41,paint);}
            else if(code>=95){Path bolt=new Path();bolt.moveTo(25,34);bolt.lineTo(21,39);bolt.lineTo(25,39);bolt.lineTo(23,44);bolt.lineTo(30,37);c.drawPath(bolt,paint);}
        }
        paint.setStrokeCap(Paint.Cap.BUTT);c.restore();
    }
    private void weather(Canvas c) {
        float x=GX+23*CX,y=GY+3*CY,w=12*CX,row=2*CY;
        float main=6*CY,end=y+main+4*CY;
        fill(c,x,y-2*CY,x+w,end,PAPER);
        fill(c,x,y-2*CY,x+w,y,0xffe4e4e4);
        panelGrid(c,x,y-2*CY,x+w,end,GX);
        raised(c,x,y-2*CY,x+w,end);line(c,x,y,x+w,y,INK,1);
        panelTitle(c,"Cuaca",x+3,y-CY);
        text(c,"↻",x+w-CX,y-CY,15,INK,false,Paint.Align.CENTER);
        WeatherClient.Snapshot data=weatherData;
        weatherIcon(c,x+4*CX,y+1.2f*CY,2.4f*CY,data==null?-1:data.code,false);
        String temp=data==null?"—":Math.round(data.temperature)+"°C";
        String condition=weatherLoading?"Memuat…":data==null?"Cuaca tidak tersedia":WeatherClient.describe(data.code);
        text(c,temp,x+4*CX,y+2.6f*CY,15,INK,true,Paint.Align.CENTER);
        text(c,condition,x+4*CX,y+3.7f*CY,9,INK,false,Paint.Align.CENTER);
        text(c,"Rembang - Jawa Tengah",x+4*CX,y+5*CY,9,INK,false,Paint.Align.CENTER);
        if(weatherError)text(c,"Periksa jaringan",x+4*CX,y+5.8f*CY,7,INK,false,Paint.Align.CENTER);
        List<WeatherClient.Hour> upcoming=data==null?java.util.Collections.emptyList():WeatherClient.nextThreeHours(data.hours,System.currentTimeMillis());
        SimpleDateFormat time=new SimpleDateFormat("HH.mm",ID);time.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
        line(c,x+8*CX,y,x+8*CX,y+6*CY,INK,1);
        for(int r=0;r<3;r++) {
            float yy=y+r*row;
            if(r>0)line(c,x+8*CX,yy,x+w,yy,INK,1);
            WeatherClient.Hour h=r<upcoming.size()?upcoming.get(r):null;
            text(c,h==null?"--.--":time.format(new java.util.Date(h.seconds*1000L)),x+9*CX,yy+CY,11,INK,false,Paint.Align.CENTER);
            weatherIcon(c,x+11*CX,yy+CY,1.7f*CY,h==null?-1:h.code,h!=null&&h.day==0);
        }
        String[] labels={"Besok","Lusa"};
        for(int r=0;r<2;r++) {
            float yy=y+main+r*row;line(c,x,yy,x+w,yy,INK,1);
            WeatherClient.Day found=data==null?null:WeatherClient.dayAfter(data.days,System.currentTimeMillis(),r+1);
            text(c,labels[r],x+2*CX,yy+CY,12,INK,false,Paint.Align.CENTER);
            weatherIcon(c,x+6*CX,yy+CY,1.7f*CY,found==null?-1:found.code,false);
            String range=found==null||Double.isNaN(found.min)||Double.isNaN(found.max)?"—":Math.round(found.min)+"° - "+Math.round(found.max)+"°C";
            text(c,range,x+10*CX,yy+CY,12,INK,false,Paint.Align.CENTER);
        }
    }
    private void agenda(Canvas c) {
        float x=GX+23*CX, top=GY+14*CY, w=12*CX, split=x+6*CX, row=2*CY;
        fill(c,x,top,x+w,top+8*CY,PAPER);fill(c,x,top,x+w,top+row,0xffe4e4e4);
        panelGrid(c,x,top,x+w,top+8*CY,GX);raised(c,x,top,x+w,top+8*CY);
        line(c,x,top+row,x+w,top+row,INK,1);line(c,split,top+row,split,top+8*CY,INK,1);
        panelTitle(c,"Catatan",x+3,top+CY);text(c,"+",x+w-CX,top+CY,20,INK,false,Paint.Align.CENTER);
        for(int col=0;col<2;col++) {
            float left=x+col*6*CX;
            List<String> list=agendaStore.list(col);
            for(int r=0;r<3;r++) {
                int index=agendaOffset[col]+r;if(index>=list.size())break;
                c.save();c.clipRect(left+2,top+(2+r*2)*CY,left+6*CX-2,top+(4+r*2)*CY);
                text(c,list.get(index).replace('\n',' '),left+3,top+(3+r*2)*CY,11,INK,false,Paint.Align.LEFT);c.restore();
            }
        }
    }
    private void clipPunches(Canvas canvas) {
        Path holes=new Path();
        for(int i=0;i<14;i++) {
            float y=80.8f+i*33.55f;
            holes.addCircle(466,y,3.6f,Path.Direction.CW);
            holes.addCircle(494,y,3.6f,Path.Direction.CW);
        }
        canvas.clipOutPath(holes);
    }
    // A bounded visual approximation of the remaining leaves in all tabs.
    static float paperBlockDepth(int tab,int tabCount,int spread,boolean left) {
        int count=Math.max(1,tabCount);
        int index=Math.min(tab,count-1);
        int total=Math.max(1,count*5-(index<0?0:1));
        int before=index<0?0:index*5+Math.max(0,Math.min(4,spread));
        float share=Math.max(0f,Math.min(1f,before/(float)total));
        return 2f+4f*(left?share:1f-share);
    }
    private void drawPaperBlock(Canvas c,boolean left,float depth) {
        float outside=left?PAPER_LEFT:PAPER_RIGHT;
        paint.setStyle(Paint.Style.FILL);paint.setColor(0x30222c24);
        RectF shadow=left?new RectF(outside-depth-1,PAPER_TOP+2,480,PAPER_BOTTOM+depth+3)
                :new RectF(480,PAPER_TOP+2,outside+depth+1,PAPER_BOTTOM+depth+3);
        float r=PAPER_RADIUS;float[] corners=left?new float[]{r,r,0,0,0,0,r,r}:new float[]{0,0,r,r,r,r,0,0};Path block=new Path();block.addRoundRect(shadow,corners,Path.Direction.CW);c.drawPath(block,paint);
        for(int layer=6;layer>=1;layer--) {
            float offset=depth*layer/6f;
            paint.setColor((layer&1)==0?0xffadada9:0xffefefed);
            RectF sheet=left?new RectF(outside-offset,PAPER_TOP,480,PAPER_BOTTOM+offset)
                    :new RectF(480,PAPER_TOP,outside+offset,PAPER_BOTTOM+offset);
            Path layerPath=new Path();layerPath.addRoundRect(sheet,corners,Path.Direction.CW);c.drawPath(layerPath,paint);
        }
    }
    private void drawScene(Canvas canvas,boolean showRings) {
        paint.setStyle(Paint.Style.FILL);
        if(tabDrawingMode!=2) {
        paint.setShader(new RadialGradient(230,48,850,0xfffcf8f0,0xffece3d3,Shader.TileMode.CLAMP));
        canvas.drawRect(0,0,W,H,paint);paint.setShader(null);
        // The cover sits within the screen background, behind paper and dividers.
        paint.setShader(new LinearGradient(27,28,932,572,0xff52705a,0xff243a2d,Shader.TileMode.CLAMP));
        canvas.drawRoundRect(new RectF(27,28,932,572),17,17,paint);paint.setShader(null);
        }
        // Individual sheets and a soft undershadow form a shallow paper block.
        // As a tab's spreads advance, more sheets sit on the left than the right.
        float leftDepth=paperBlockDepth(selectedTab,tabLabels.size(),spreadIndex,true);
        float rightDepth=paperBlockDepth(selectedTab,tabLabels.size(),spreadIndex,false);
        canvas.save();clipPunches(canvas);
        drawPaperBlock(canvas,true,leftDepth);
        drawPaperBlock(canvas,false,rightDepth);
        canvas.restore();
        tabs(canvas);
        // Punched holes belong to each sheet and remain transparent on a turning face.
        canvas.save();clipPunches(canvas);
        paint.setColor(PAPER);paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(new RectF(PAPER_LEFT,PAPER_TOP,PAPER_RIGHT,PAPER_BOTTOM),PAPER_RADIUS,PAPER_RADIUS,paint);
        // The right edge separates the loose first page from the index tabs;
        // no corresponding paper boundary is drawn across the left tabs.
        paint.setColor(0xff888888);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(.8f);Path paperEdge=new Path();paperEdge.moveTo(PAPER_RIGHT-PAPER_RADIUS,PAPER_TOP);paperEdge.quadTo(PAPER_RIGHT,PAPER_TOP,PAPER_RIGHT,PAPER_TOP+PAPER_RADIUS);paperEdge.lineTo(PAPER_RIGHT,PAPER_BOTTOM-PAPER_RADIUS);paperEdge.quadTo(PAPER_RIGHT,PAPER_BOTTOM,PAPER_RIGHT-PAPER_RADIUS,PAPER_BOTTOM);canvas.drawPath(paperEdge,paint);paint.setStyle(Paint.Style.FILL);
        line(canvas,480,PAPER_TOP,480,PAPER_BOTTOM,0xffcccccc,1);
        grid(canvas,GX); grid(canvas,RIGHT_GRID);
        Calendar now=Calendar.getInstance(); header(canvas,now);
        if(selectedTab<0) {clock(canvas,now);weather(canvas);calendar(canvas,now);agenda(canvas);teachingSchedule(canvas);}
        if(selectedTab==2){drawJournal(canvas,0);drawJournal(canvas,1);}
        drawEditablePages(canvas);
        if(settingsPanelOpen)drawSettingsPanel(canvas);
        if(insertPanelOpen)drawInsertPanel(canvas);
        text(canvas,String.format(Locale.US,"%02d",selectedTab<0?1:spreadIndex*2+1),GX,542,9,INK,false,Paint.Align.LEFT);
        text(canvas,String.format(Locale.US,"%02d",selectedTab<0?2:spreadIndex*2+2),RIGHT_GRID+36*CX,542,9,INK,false,Paint.Align.RIGHT);
        canvas.restore();
        if(showRings)rings(canvas);
    }
    // Each journal page has a date above a 34-column table, starting at grid column 2.
    private void drawJournal(Canvas c,int side){
        for(int slot=0;slot<journalSlots(side);slot++)drawJournalTable(c,side,slot);
    }
    private void drawJournalTable(Canvas c,int side,int slot){
        int rows=journalRows(side,slot);float origin=side==0?GX:RIGHT_GRID,x=origin+CX,dateY=GY+(1+slot*14)*CY,top=dateY+2*CY,right=x+34*CX,bottom=top+(2+rows)*CY;
        JournalStore.Page page=journalStore.load(spreadIndex*2+side+1,slot);
        fill(c,x,dateY,right,dateY+2*CY,PAPER);panelGrid(c,x,dateY,right,dateY+2*CY,origin);border(c,x,dateY,right,dateY+2*CY,INK,1);
        text(c,"Tanggal: "+(page.readable?page.date:"Data tidak terbaca"),x+3,dateY+CY,14,INK,false,Paint.Align.LEFT);
        fill(c,x,top,right,bottom,PAPER);fill(c,x,top,right,top+2*CY,0xffe4e4e4);panelGrid(c,x,top,right,bottom,origin);raised(c,x,top,right,bottom);
        int[] edges={0,2,10,26,34};String[] names={"No","Mata Pelajaran","Materi","Keterangan"};
        for(int i=1;i<4;i++)line(c,x+edges[i]*CX,top,x+edges[i]*CX,bottom,INK,1);
        for(int i=0;i<rows;i++)line(c,x,top+(2+i)*CY,right,top+(2+i)*CY,INK,1);
        for(int i=0;i<4;i++){c.save();c.clipRect(x+edges[i]*CX+1,top,x+edges[i+1]*CX-1,top+2*CY);text(c,names[i],x+(edges[i]+edges[i+1])*CX/2,top+CY,i==1?13:15,INK,true,Paint.Align.CENTER);c.restore();}
        for(int r=0;r<rows;r++){float mid=top+(2.5f+r)*CY;text(c,Integer.toString(r+1),x+CX,mid,8,INK,false,Paint.Align.CENTER);if(page.readable)for(int col=0;col<3;col++){if(((MainActivity)getContext()).journalCellSelected(spreadIndex*2+side+1,slot,r,col))fill(c,x+edges[col+1]*CX+1,top+(2+r)*CY+1,x+edges[col+2]*CX-1,top+(3+r)*CY-1,0x55a9c4b1);c.save();c.clipRect(x+edges[col+1]*CX+2,top+(2+r)*CY,x+edges[col+2]*CX-2,top+(3+r)*CY);text(c,page.cells[r][col],x+edges[col+1]*CX+3,mid,8.5f,INK,false,Paint.Align.LEFT);c.restore();}}
    }
    private boolean journalHit(float x,float y){if(selectedTab!=2)return false;for(int side=0;side<2;side++){float origin=side==0?GX:RIGHT_GRID,bottom=side==0?43:28;if(x>=origin+CX&&x<origin+35*CX&&y>=GY+CY&&y<GY+bottom*CY)return true;}return false;}
    static int journalSlots(int side){return side==0?3:2;}
    static int journalRows(int side,int slot){return side==1&&slot==1?9:10;}
    static int journalSlotAt(int side,float y){float offset=y-GY-CY;if(offset<0)return -1;int slot=(int)(offset/(14*CY));if(slot>=journalSlots(side))return -1;float within=offset-slot*14*CY;return within<(4+journalRows(side,slot))*CY?slot:-1;}
    static int journalRowAt(float y,float top){float offset=y-top-2*CY;if(offset<0||offset>=10*CY)return -1;return (int)(offset/CY);}
    private void editJournal(float x,float y){
        int side=x<480?0:1,number=spreadIndex*2+side+1,slot=journalSlotAt(side,y);if(slot<0)return;int rows=journalRows(side,slot);float origin=side==0?GX:RIGHT_GRID,left=origin+CX,top=GY+(3+slot*14)*CY;JournalStore.Page page=journalStore.load(number,slot);
        if(!page.readable){android.widget.Toast.makeText(getContext(),"Data jurnal tidak dapat dibaca; perubahan dinonaktifkan.",android.widget.Toast.LENGTH_LONG).show();return;}
        if(y<top && x<left+34*CX){Calendar d=Calendar.getInstance();try{java.text.SimpleDateFormat f=new java.text.SimpleDateFormat("dd/MM/yyyy",Locale.US);f.setLenient(false);if(!page.date.isEmpty())d.setTime(f.parse(page.date));}catch(Exception ignored){}android.app.DatePickerDialog picker=new android.app.DatePickerDialog(getContext(),(v,year,month,day)->{page.date=String.format(Locale.US,"%02d/%02d/%04d",day,month+1,year);if(!journalStore.save(number,slot,page))android.widget.Toast.makeText(getContext(),"Tanggal gagal disimpan.",android.widget.Toast.LENGTH_LONG).show();invalidate();},d.get(Calendar.YEAR),d.get(Calendar.MONTH),d.get(Calendar.DAY_OF_MONTH));picker.setButton(android.content.DialogInterface.BUTTON_NEUTRAL,"Kosongkan",(dialog,which)->{page.date="";if(!journalStore.save(number,slot,page))android.widget.Toast.makeText(getContext(),"Tanggal gagal disimpan.",android.widget.Toast.LENGTH_LONG).show();invalidate();});picker.show();return;}
        int row=journalRowAt(y,top);if(row<0||row>=rows)return;float column=(x-left)/CX;int col=column<2?-1:column<10?0:column<26?1:2;if(col<0)return;
        if(((MainActivity)getContext()).selectJournalCell(number,slot,row,col))invalidate();
    }
    // Compare local calendar dates, not times of day or elapsed milliseconds.
    static int calendarDayMarker(Calendar date,Calendar today) {
        int year=Integer.compare(date.get(Calendar.YEAR),today.get(Calendar.YEAR));
        int day=year==0?Integer.compare(date.get(Calendar.DAY_OF_YEAR),today.get(Calendar.DAY_OF_YEAR)):year;
        return day<0?2:day==0?1:0; // past, today, future
    }
    private void drawCalendarHatch(Canvas c,float left,float top,float width,float height,boolean today) {
        c.save();c.clipRect(left+.6f,top+.6f,left+width-.6f,top+height-.6f);
        fill(c,left,top,left+width,top+height,today?0xffeeeeee:0xffdedede);
        int graphite=today?0xffc4c4c4:0xffa2a2a2;
        int grain=today?0xffd9d9d9:0xffc5c5c5;
        int index=0;
        for(float x=left-height;x<left+width;x+=1.9f,index++) {
            line(c,x,top+height,x+height,top,graphite,.4f);
            // Short, faint second traces make the line read like pencil grain.
            float start=2f+(index%4)*3.2f, length=2f+(index%3);
            line(c,x+start+.35f,top+height-start,x+start+length+.35f,top+height-start-length,grain,.35f);
        }
        c.restore();
    }
    private void drawInsertPanel(Canvas c) {
        float right=INSERT_X+INSERT_WIDTH, rowsTop=INSERT_Y+INSERT_ROW, bottom=rowsTop+6*INSERT_ROW;
        fill(c,INSERT_X,INSERT_Y,right,rowsTop,PAPER);
        text(c,"Sisipkan",INSERT_X+3,INSERT_Y+INSERT_ROW/2,18,INK,true,Paint.Align.LEFT);
        text(c,"×",right-CX,INSERT_Y+INSERT_ROW/2,17,INK,false,Paint.Align.CENTER);
        fill(c,INSERT_X,rowsTop,right,bottom,PAPER);raised(c,INSERT_X,rowsTop,right,bottom);
        String[] options={"Ubah seluruh tulisan menjadi teks","Tabel","Grafik koordinat Kartesius","Gambar","Halaman PDF","Hapus objek terakhir"};
        for(int i=0;i<options.length;i++) {
            if(i>0)line(c,INSERT_X,rowsTop+i*INSERT_ROW,right,rowsTop+i*INSERT_ROW,INK,1);
            text(c,options[i],INSERT_X+5,rowsTop+(i+.5f)*INSERT_ROW,14,INK,false,Paint.Align.LEFT);
        }
    }
    private int insertPanelHit(float x,float y) {
        if(!insertPanelOpen || x<INSERT_X || x>INSERT_X+INSERT_WIDTH)return -1;
        if(y>=INSERT_Y && y<INSERT_Y+INSERT_ROW && x>=INSERT_X+INSERT_WIDTH-2*CX)return 6;
        if(y>=INSERT_Y+INSERT_ROW && y<INSERT_Y+7*INSERT_ROW)return (int)((y-INSERT_Y-INSERT_ROW)/INSERT_ROW);
        return -1;
    }
    private void drawSettingsPanel(Canvas c) {
        float left=SETTINGS_X,top=SETTINGS_Y,right=left+SETTINGS_WIDTH,bottom=top+6*SETTINGS_ROW_HEIGHT;
        fill(c,left,top-2*CY,right,bottom,PAPER);
        fill(c,left,top-2*CY,right,top,0xffe4e4e4);
        panelGrid(c,left,top-2*CY,right,bottom,RIGHT_GRID);
        raised(c,left,top-2*CY,right,bottom);line(c,left,top,right,top,INK,1);
        panelTitle(c,"Pengaturan",left+3,top-CY);
        text(c,"×",right-CX,top-CY,17,INK,false,Paint.Align.CENTER);
        String[] labels={"Aplikasi layar utama","Notifikasi","Tentang MiniLauncher","Font: "+LauncherFonts.name(getContext()),"Cadangkan data","Pulihkan cadangan"};
        for(int i=0;i<labels.length;i++) {
            if(i>0)line(c,left,top+i*SETTINGS_ROW_HEIGHT,right,top+i*SETTINGS_ROW_HEIGHT,INK,1);
            float mid=top+(i+.5f)*SETTINGS_ROW_HEIGHT;
            text(c,labels[i],left+5,mid,14,INK,false,Paint.Align.LEFT);
            if(i<2)drawSettingsSwitch(c,right-3.4f*CX,mid-6.5f,2.6f*CX,13f,i==0?launcherDefault:notificationAccess);
        }
    }
    private void drawSettingsSwitch(Canvas c,float left,float top,float width,float height,boolean checked) {
        c.save();c.translate(left,top);c.scale(width/32f,height/16f);
        Path track=new Path();track.moveTo(8,2.4f);track.cubicTo(4.5f,2.3f,2.2f,4.8f,2.2f,8);
        track.cubicTo(2.2f,11.2f,4.5f,13.7f,8,13.6f);track.lineTo(24,13.5f);
        track.cubicTo(27.5f,13.5f,29.8f,11.1f,29.8f,8);track.cubicTo(29.8f,4.9f,27.6f,2.4f,24,2.4f);track.close();
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(PAPER);p.setStyle(Paint.Style.FILL);c.drawPath(track,p);
        if(checked) {
            c.save();c.clipPath(track);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.55f);p.setColor(INK);
            for(float x=-12;x<42;x+=3)c.drawLine(x,15,x+13,1,p);c.restore();
        }
        p.setColor(INK);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.2f);p.setStrokeCap(Paint.Cap.ROUND);c.drawPath(track,p);
        float knob=checked?23.5f:8.5f;
        p.setStyle(Paint.Style.FILL);p.setColor(PAPER);c.drawCircle(knob,8,5.2f,p);
        p.setStyle(Paint.Style.STROKE);p.setColor(INK);p.setStrokeWidth(1.2f);c.drawCircle(knob,8,5.2f,p);
        c.restore();
    }
    private int settingsPanelHit(float x,float y){
        if(!settingsPanelOpen)return -1;
        if(x>=SETTINGS_X+SETTINGS_WIDTH-2*CX && x<=SETTINGS_X+SETTINGS_WIDTH && y>=SETTINGS_Y-2*CY && y<SETTINGS_Y)return 3;
        if(x>=SETTINGS_X&&x<=SETTINGS_X+SETTINGS_WIDTH&&y>=SETTINGS_Y&&y<SETTINGS_Y+6*SETTINGS_ROW_HEIGHT) {
            int row=(int)((y-SETTINGS_Y)/SETTINGS_ROW_HEIGHT);
            return row==3?4:row>=4?row+1:row;
        }
        return -1;
    }
    private void drawPageObjects(Canvas c) {
        c.save();c.clipRect(RIGHT_GRID,GY,RIGHT_GRID+36*CX,GY+45*CY);
        for(PageObjectStore.PageObject object:pageObjects) {
            float left=RIGHT_GRID+3*CX, top=GY+2*CY+object.slot*21*CY;
            float right=left+30*CX, bottom=top+18*CY;
            if(object.type==PageObjectStore.IMAGE || object.type==PageObjectStore.PDF) {
                Bitmap bitmap=pageImages.get(object.text);
                if(bitmap==null) {
                    bitmap=android.graphics.BitmapFactory.decodeFile(new java.io.File(getContext().getFilesDir(),object.text).getAbsolutePath());
                    if(bitmap!=null)pageImages.put(object.text,bitmap);
                }
                if(bitmap==null)text(c,"Gambar tidak tersedia",left+4,top+12,12,INK,false,Paint.Align.LEFT);
                else {
                    float scale=Math.min((right-left)/bitmap.getWidth(),(bottom-top)/bitmap.getHeight());
                    float width=bitmap.getWidth()*scale,height=bitmap.getHeight()*scale;
                    RectF dest=new RectF(left+(right-left-width)/2,top+(bottom-top-height)/2,left+(right-left+width)/2,top+(bottom-top+height)/2);
                    Paint imagePaint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);c.drawBitmap(bitmap,null,dest,imagePaint);
                }
            } else if(object.type==PageObjectStore.TEXT) {
                fill(c,left,top,right,bottom,PAPER);
                android.text.TextPaint tp=pageTextPaint();
                android.text.StaticLayout layout=android.text.StaticLayout.Builder.obtain(object.text,0,object.text.length(),tp,(int)(right-left-8)).setIncludePad(false).build();
                c.save();c.clipRect(left,top,right,bottom);c.translate(left+4,top+4);layout.draw(c);c.restore();
            } else if(object.type==PageObjectStore.TABLE) {
                border(c,left,top,right,bottom,INK,1f);
                for(int col=1;col<object.columns;col++)line(c,left+(right-left)*col/object.columns,top,left+(right-left)*col/object.columns,bottom,INK,.8f);
                for(int row=1;row<object.rows;row++)line(c,left,top+(bottom-top)*row/object.rows,right,top+(bottom-top)*row/object.rows,INK,.8f);
            } else if(object.type==PageObjectStore.GRAPH) {
                for(int i=0;i<=12;i++)line(c,left+(right-left)*i/12,top,left+(right-left)*i/12,bottom,0xffb0b0b0,.5f);
                for(int i=0;i<=8;i++)line(c,left,top+(bottom-top)*i/8,right,top+(bottom-top)*i/8,0xffb0b0b0,.5f);
                float mx=(left+right)/2,my=(top+bottom)/2;
                line(c,left,my,right,my,INK,1.1f);line(c,mx,bottom,mx,top,INK,1.1f);
                line(c,right,my,right-5,my-3,INK,1);line(c,right,my,right-5,my+3,INK,1);
                line(c,mx,top,mx-3,top+5,INK,1);line(c,mx,top,mx+3,top+5,INK,1);
                text(c,"x",right-3,my-8,10,INK,false,Paint.Align.RIGHT);
                text(c,"y",mx+6,top+6,10,INK,false,Paint.Align.LEFT);
                text(c,"0",mx-4,my+7,9,INK,false,Paint.Align.RIGHT);
            }
        }
        c.restore();
    }
    private void showInsertMenu() {
        if(!pageObjectsLoaded){android.widget.Toast.makeText(getContext(),"Data objek halaman tidak dapat dibaca; perubahan dinonaktifkan.",android.widget.Toast.LENGTH_LONG).show();return;}
        if(settingsPanelOpen)setSettingsPanelOpen(false);
        setInsertPanelOpen(!insertPanelOpen);
    }
    void performInsertAction(int which) {
        setInsertPanelOpen(false);
        if(which==6)return;
        if(which==0)recognizePageInk();
        else if(which==1)showTableSize();
        else if(which==2)insertObject(PageObjectStore.GRAPH,4,4);
        else if(which==3 || which==4) {
            if(pageObjects.size()>=PageObjectStore.MAX_OBJECTS)android.widget.Toast.makeText(getContext(),"Dua tempat objek sudah terisi.",android.widget.Toast.LENGTH_LONG).show();
            else ((MainActivity)getContext()).pickPageMedia(which==4);
        } else if(which==5 && !pageObjects.isEmpty())new AlertDialog.Builder(getContext())
                .setMessage("Hapus objek terakhir? Goresan pada halaman tidak akan dihapus.")
                .setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->removeLastObject()).show();
        else if(which==5)android.widget.Toast.makeText(getContext(),"Tidak ada objek untuk dihapus.",android.widget.Toast.LENGTH_SHORT).show();
    }
    private void showTableSize() {
        String[] sizes={"3 × 3", "4 × 4", "5 × 5"};
        new AlertDialog.Builder(getContext()).setTitle("Ukuran tabel (baris × kolom)")
                .setItems(sizes,(dialog,index)->insertObject(PageObjectStore.TABLE,index+3,index+3))
                .setNegativeButton("Batal",null).show();
    }
    private void insertObject(int type,int rows,int cols) {insertObject(type,rows,cols,"");}
    private void insertObject(int type,int rows,int cols,String content) {
        if(!pageObjectsLoaded){android.widget.Toast.makeText(getContext(),"Data objek tidak dapat dibaca; perubahan dinonaktifkan.",android.widget.Toast.LENGTH_LONG).show();return;}
        if(type==PageObjectStore.TEXT && !pageTextFits(content)) {
            android.widget.Toast.makeText(getContext(),"Teks terlalu panjang untuk satu tempat; salin hasil atau gunakan teks lebih pendek.",android.widget.Toast.LENGTH_LONG).show();return;
        }
        if(pageObjects.size()>=PageObjectStore.MAX_OBJECTS){android.widget.Toast.makeText(getContext(),"Dua tempat objek sudah terisi; hapus objek terakhir sebelum menambah.",android.widget.Toast.LENGTH_LONG).show();return;}
        boolean[] used=new boolean[PageObjectStore.MAX_OBJECTS];for(PageObjectStore.PageObject o:pageObjects)used[o.slot]=true;
        int slot=0;while(used[slot])slot++;
        pageObjects.add(new PageObjectStore.PageObject(type,rows,cols,slot,content));
        if(!pageObjectStore.save(pageObjects)) {
            pageObjects.remove(pageObjects.size()-1);
            android.widget.Toast.makeText(getContext(),"Objek gagal disimpan.",android.widget.Toast.LENGTH_LONG).show();
        }
        invalidate();
    }
    void insertImportedMedia(int type,String file) {
        int before=pageObjects.size();
        if(pageObjectsLoaded && before<PageObjectStore.MAX_OBJECTS)insertObject(type,1,1,file);
        if(pageObjects.size()==before) {
            new java.io.File(getContext().getFilesDir(),file).delete();
            android.widget.Toast.makeText(getContext(),"Objek tidak dapat disisipkan; tempat mungkin sudah penuh.",android.widget.Toast.LENGTH_LONG).show();
        }
    }
    private void removeLastObject() {
        PageObjectStore.PageObject last=pageObjects.remove(pageObjects.size()-1);
        if(!pageObjectStore.save(pageObjects)){pageObjects.add(last);android.widget.Toast.makeText(getContext(),"Objek gagal dihapus dari penyimpanan.",android.widget.Toast.LENGTH_LONG).show();}
        else if(last.type==PageObjectStore.IMAGE || last.type==PageObjectStore.PDF) {
            Bitmap bitmap=pageImages.remove(last.text);if(bitmap!=null)bitmap.recycle();
            new java.io.File(getContext().getFilesDir(),last.text).delete();
        }
        invalidate();
    }
    private android.text.TextPaint pageTextPaint() {
        android.text.TextPaint p=new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(INK);p.setTextSize(13);p.setTypeface(Typeface.DEFAULT);return p;
    }
    private boolean pageTextFits(String value) {
        if(value==null || value.trim().isEmpty() || value.length()>5000)return false;
        android.text.StaticLayout l=android.text.StaticLayout.Builder.obtain(value,0,value.length(),pageTextPaint(),(int)(30*CX-8)).setIncludePad(false).build();
        return l.getHeight()<=18*CY-8;
    }
    private void recognizePageInk() {
        if(pageInk.isEmpty()){android.widget.Toast.makeText(getContext(),"Tidak ada tulisan pada halaman.",android.widget.Toast.LENGTH_SHORT).show();return;}
        final String sourcePage=currentPageToken();
        final HandwritingRecognizer recognizer;
        try {recognizer=new HandwritingRecognizer();}
        catch(Exception e){android.widget.Toast.makeText(getContext(),"Pengenalan tulisan tidak tersedia di perangkat ini.",android.widget.Toast.LENGTH_LONG).show();return;}
        com.google.mlkit.vision.digitalink.recognition.Ink.Builder builder=com.google.mlkit.vision.digitalink.recognition.Ink.builder();
        long time=0;
        for(PageInkStore.Stroke stroke:pageInk) {
            com.google.mlkit.vision.digitalink.recognition.Ink.Stroke.Builder sb=com.google.mlkit.vision.digitalink.recognition.Ink.Stroke.builder();
            for(PageInkStore.Point point:stroke.points){sb.addPoint(com.google.mlkit.vision.digitalink.recognition.Ink.Point.create(point.x,point.y,time));time+=10;}
            builder.addStroke(sb.build());time+=50;
        }
        final com.google.mlkit.vision.digitalink.recognition.Ink ink=builder.build();
        final boolean[] closed={false},ready={false},busy={false};
        AlertDialog dialog=new AlertDialog.Builder(getContext()).setTitle("Ubah tulisan halaman")
                .setMessage("Semua goresan halaman akan dikenali sebagai tulisan. Hasil bisa keliru; goresan asli tidak dihapus.")
                .setNegativeButton("Tutup",null).setNeutralButton("Unduh model",null).setPositiveButton("Kenali",null).create();
        dialog.setOnDismissListener(d->{closed[0]=true;recognizer.close();});
        dialog.setOnShowListener(d->{
            android.widget.Button download=dialog.getButton(AlertDialog.BUTTON_NEUTRAL),run=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            run.setEnabled(false);
            recognizer.isDownloaded().addOnSuccessListener(exists->{if(closed[0])return;ready[0]=exists;run.setEnabled(exists);download.setEnabled(!exists);})
                    .addOnFailureListener(e->{if(!closed[0])dialog.setMessage("Status model tidak tersedia. Periksa dukungan perangkat.");});
            download.setOnClickListener(v->{if(busy[0])return;busy[0]=true;download.setEnabled(false);dialog.setMessage("Mengunduh model bahasa Indonesia (sekitar 20 MB)…");
                recognizer.download().addOnSuccessListener(unused->{if(closed[0])return;busy[0]=false;ready[0]=true;run.setEnabled(true);dialog.setMessage("Model siap. Pengenalan berjalan di perangkat.");})
                    .addOnFailureListener(e->{if(closed[0])return;busy[0]=false;download.setEnabled(true);dialog.setMessage("Unduhan gagal. Periksa koneksi dan dukungan perangkat.");});
            });
            run.setOnClickListener(v->{if(!ready[0]||busy[0])return;busy[0]=true;run.setEnabled(false);dialog.setMessage("Mengenali seluruh goresan…");
                recognizer.recognize(ink).addOnSuccessListener(result->{if(closed[0])return;busy[0]=false;run.setEnabled(true);
                    if(result.getCandidates().isEmpty()){dialog.setMessage("Tulisan belum dikenali. Goresan asli tetap ada.");return;}
                    String value=result.getCandidates().get(0).getText();dialog.dismiss();if(sourcePage.equals(currentPageToken()))showRecognizedText(value);else android.widget.Toast.makeText(getContext(),"Halaman berubah; hasil pengenalan dibatalkan.",android.widget.Toast.LENGTH_LONG).show();
                }).addOnFailureListener(e->{if(closed[0])return;busy[0]=false;run.setEnabled(true);dialog.setMessage("Pengenalan gagal. Goresan asli tetap ada.");});
            });
        });
        dialog.show();
    }
    private void showRecognizedText(String value) {
        new AlertDialog.Builder(getContext()).setTitle("Periksa hasil pengenalan").setMessage(value)
                .setNegativeButton("Batal",null)
                .setNeutralButton("Salin",(d,w)->{
                    android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Tulisan halaman",value));
                })
                .setPositiveButton("Sisipkan",(d,w)->insertObject(PageObjectStore.TEXT,1,1,value)).show();
    }
    private void drawPageInk(Canvas c) {
        c.save();c.clipRect(RIGHT_GRID,GY,RIGHT_GRID+36*CX,GY+45*CY);
        for(PageInkStore.Stroke stroke:pageInk)drawInkStroke(c,stroke);
        if(currentInk!=null && editingSide==writingSide)drawInkStroke(c,currentInk);
        c.restore();
    }
    private void drawInkStroke(Canvas c,PageInkStore.Stroke stroke) {
        if(stroke.points.isEmpty())return;
        Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);pen.setStyle(Paint.Style.STROKE);
        pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);
        pen.setColor(stroke.tool==2?(stroke.color & 0x00ffffff)|0x66000000:stroke.color);
        pen.setStrokeWidth(stroke.tool==2?7:stroke.tool==0?1.2f:2f);
        Path path=new Path();PageInkStore.Point first=stroke.points.get(0);path.moveTo(first.x,first.y);
        if(stroke.points.size()==1)path.lineTo(first.x+.01f,first.y+.01f);
        for(int i=1;i<stroke.points.size();i++){PageInkStore.Point point=stroke.points.get(i);path.lineTo(point.x,point.y);}
        c.drawPath(path,pen);
    }
    boolean isGeometryExpanded(){return geometryExpanded;}
    void toggleGeometryToolbar(){
        geometryExpanded=!geometryExpanded;
        if(!geometryExpanded && insertPanelOpen)setInsertPanelOpen(false);
        ((MainActivity)getContext()).setInkColorButtonVisible(!bookClosed && !turning && geometryExpanded);
        ((MainActivity)getContext()).setCalculatorControlsVisible(!bookClosed && !turning);
        announceForAccessibility(geometryExpanded?"Alat geometri dibuka":"Alat geometri ditutup");invalidate();
    }
    private void drawInkToolbar(Canvas c) {
        int count=toolsOpen?5:1;
        for(int i=0;i<count;i++) {
            float x=TOOL_X+i*TOOL_SIZE;
            boolean active=i>0 && drawingTool==i-1;
            fill(c,x,TOOL_Y,x+TOOL_SIZE,TOOL_Y+TOOL_SIZE,active?0xffdddddd:PAPER);
            border(c,x,TOOL_Y,x+TOOL_SIZE,TOOL_Y+TOOL_SIZE,INK,1);
            drawToolIcon(c,x,TOOL_Y,i);
        }
        float toggleY=GEOMETRY_Y;
        fill(c,GEOMETRY_X,toggleY,GEOMETRY_X+GEOMETRY_W,toggleY+GEOMETRY_H,geometryExpanded?0xffdddddd:PAPER);
        border(c,GEOMETRY_X,toggleY,GEOMETRY_X+GEOMETRY_W,toggleY+GEOMETRY_H,INK,1);
        c.save();c.translate(GEOMETRY_X,toggleY);c.scale(GEOMETRY_W/22f,GEOMETRY_H/22f);
        Paint icon=new Paint(Paint.ANTI_ALIAS_FLAG);icon.setColor(INK);icon.setStyle(Paint.Style.STROKE);icon.setStrokeWidth(1.4f);icon.setStrokeCap(Paint.Cap.ROUND);icon.setStrokeJoin(Paint.Join.ROUND);
        Path tools=new Path();tools.moveTo(14,3);tools.cubicTo(10,2,8,5,9,9);tools.lineTo(3,15);tools.quadTo(2,17,4,19);tools.quadTo(6,20,7,18);tools.lineTo(13,12);tools.cubicTo(17,13,20,10,19,7);tools.lineTo(16,9);tools.lineTo(13,6);tools.close();
        tools.moveTo(4,4);tools.lineTo(7,5);tools.lineTo(9,7);tools.lineTo(7,9);tools.lineTo(5,7);tools.close();tools.moveTo(9,9);tools.lineTo(19,19);c.drawPath(tools,icon);c.restore();
        if(!geometryExpanded)return;
        for(int i=0;i<2;i++) {
            float y=GEOMETRY_Y+(i+1)*GEOMETRY_H;
            fill(c,GEOMETRY_X,y,GEOMETRY_X+GEOMETRY_W,y+GEOMETRY_H,i==0&&rulerVisible?0xffdddddd:PAPER);
            border(c,GEOMETRY_X,y,GEOMETRY_X+GEOMETRY_W,y+GEOMETRY_H,INK,1);
            c.save();c.translate(GEOMETRY_X,y);c.scale(GEOMETRY_W/22f,GEOMETRY_H/22f);drawToolIcon(c,0,0,i+5);c.restore();
        }
        float y=GEOMETRY_Y+3*GEOMETRY_H;
        fill(c,GEOMETRY_X,y,GEOMETRY_X+GEOMETRY_W,y+GEOMETRY_H,PAPER);
        border(c,GEOMETRY_X,y,GEOMETRY_X+GEOMETRY_W,y+GEOMETRY_H,INK,1);
        Paint swatch=new Paint(Paint.ANTI_ALIAS_FLAG);swatch.setColor(getEffectiveInkColor());
        c.drawCircle(GEOMETRY_X+GEOMETRY_W/2,y+GEOMETRY_H/2,4.7f,swatch);
        swatch.setStyle(Paint.Style.STROKE);swatch.setStrokeWidth(1.1f);swatch.setColor(INK);
        c.drawCircle(GEOMETRY_X+GEOMETRY_W/2,y+GEOMETRY_H/2,4.7f,swatch);
    }
    Integer getSelectedInkColor(){return selectedInkColor;}
    int getEffectiveInkColor(){return selectedInkColor!=null?selectedInkColor:new PageInkStore.Stroke(drawingTool<=2?drawingTool:1).color;}
    void setSelectedInkColor(int color) {
        int opaque=color|0xff000000;
        if(!getContext().getSharedPreferences("home_page_ink",Context.MODE_PRIVATE).edit().putInt(INK_COLOR_KEY,opaque).commit()) {
            android.widget.Toast.makeText(getContext(),"Pilihan warna tidak dapat disimpan.",android.widget.Toast.LENGTH_LONG).show();return;
        }
        selectedInkColor=opaque;invalidate();
    }
    private void drawToolIcon(Canvas c,float x,float y,int tool) {
        // Each icon shares a 22-by-22 cell, with rounded, slightly irregular ink strokes.
        c.save();c.translate(x,y);
        Paint icon=new Paint(Paint.ANTI_ALIAS_FLAG);
        icon.setColor(INK);icon.setStyle(Paint.Style.STROKE);icon.setStrokeWidth(1.25f);
        icon.setStrokeCap(Paint.Cap.ROUND);icon.setStrokeJoin(Paint.Join.ROUND);
        if(tool==0) {
            // Open-corner note with a diagonal pencil, hand-inked like the reference.
            Path outline=new Path();outline.moveTo(10.4f,4.5f);outline.lineTo(5.3f,4.6f);
            outline.quadTo(4.1f,4.6f,4.2f,5.8f);outline.lineTo(4.3f,16.6f);
            outline.quadTo(4.3f,17.8f,5.5f,17.9f);outline.lineTo(16.7f,17.8f);
            outline.quadTo(17.9f,17.8f,17.8f,16.6f);outline.lineTo(17.8f,12.3f);c.drawPath(outline,icon);
            Path pencil=new Path();pencil.moveTo(7.2f,15.7f);pencil.lineTo(7.2f,13.1f);
            pencil.quadTo(7.2f,12.5f,7.7f,12f);pencil.lineTo(14.1f,5.5f);
            pencil.quadTo(15f,4.5f,16f,5.5f);pencil.lineTo(17f,6.5f);
            pencil.quadTo(18f,7.5f,17f,8.5f);pencil.lineTo(10.5f,15.2f);
            pencil.quadTo(10f,15.8f,9.4f,15.8f);pencil.close();c.drawPath(pencil,icon);
            iconPath(c,icon,13.1f,6.7f,16f,9.6f);
        } else if(tool==1) { // Short, rounded pencil with a tiny doodle face.
            Path body=new Path();body.moveTo(4,18);body.lineTo(5.3f,13);body.lineTo(13.5f,4.8f);
            body.quadTo(14.8f,3.5f,16.2f,4.8f);body.lineTo(17.4f,6);body.quadTo(18.7f,7.3f,17.3f,8.7f);
            body.lineTo(8.8f,17);body.close();c.drawPath(body,icon);
            iconPath(c,icon,5.3f,13,8.8f,17);iconPath(c,icon,4.5f,16,6.1f,17.5f);
            doodleFace(c,icon,11,10.4f);
        } else if(tool==2) { // Slim capped ballpoint.
            Path body=new Path();body.moveTo(4,18);body.lineTo(5,14.5f);body.lineTo(14.2f,5.3f);
            body.quadTo(15,4.5f,15.8f,5.3f);body.lineTo(17.5f,7);body.quadTo(18.2f,7.8f,17.5f,8.5f);
            body.lineTo(8.2f,17.5f);body.close();c.drawPath(body,icon);
            iconPath(c,icon,5.8f,13.7f,8.4f,16.3f);iconPath(c,icon,11.8f,7.8f,15,10.8f);
            iconPath(c,icon,14.5f,5,18.7f,8.7f,17.5f,10);doodleFace(c,icon,10.2f,11.8f);
        } else if(tool==3) { // Chisel-tip marker.
            Path body=new Path();body.moveTo(7.1f,14);body.lineTo(13.4f,7.2f);body.quadTo(14.1f,6.5f,14.8f,7.2f);
            body.lineTo(17.2f,9.4f);body.quadTo(17.9f,10.1f,17.2f,10.8f);body.lineTo(10.4f,17);
            body.quadTo(9.7f,17.6f,9,17);body.lineTo(7.1f,15.2f);body.close();c.drawPath(body,icon);
            iconPath(c,icon,7.1f,14,4.4f,16.3f,4,18.1f,6,18.5f,8.6f,16.4f);
            iconPath(c,icon,12.1f,8.6f,15.5f,12);doodleFace(c,icon,11.3f,12.2f);
        } else if(tool==4) { // Rounded eraser, divided into two halves.
            Path body=new Path();body.moveTo(4,13);body.lineTo(12,5);body.quadTo(13.1f,4,14.1f,4.9f);
            body.lineTo(18.2f,9);body.quadTo(19,10,18,11);body.lineTo(10,18.4f);
            body.quadTo(9,19.2f,8,18.5f);body.lineTo(4,14.7f);body.quadTo(3.2f,13.9f,4,13);body.close();c.drawPath(body,icon);
            iconPath(c,icon,7.2f,9.8f,13.5f,16.1f);doodleFace(c,icon,8.5f,14.3f);
        } else if(tool==5) { // Angled ruler and irregular small ticks.
            iconPath(c,icon,3.5f,9,16.3f,5.5f,18.6f,13.1f,5.7f,16.6f,3.5f,9);
            iconPath(c,icon,6.8f,8.1f,7.5f,10.4f);iconPath(c,icon,9.6f,7.3f,10.1f,8.8f);
            iconPath(c,icon,12.4f,6.6f,13.1f,8.8f);iconPath(c,icon,15.1f,5.9f,15.6f,7.4f);
            doodleFace(c,icon,11.8f,12.1f);
        } else if(tool==6) { // Doodle page and plus sign for insert.
            Path page=new Path();page.moveTo(5,5.2f);page.quadTo(5,4,6.2f,4);page.lineTo(14,4);
            page.lineTo(18,8);page.lineTo(18,17);page.quadTo(18,18,17,18);page.lineTo(6.2f,18);
            page.quadTo(5,18,5,16.8f);page.close();c.drawPath(page,icon);
            iconPath(c,icon,14,4,14,8,18,8);iconPath(c,icon,9,12.4f,15,12.4f);iconPath(c,icon,12,9.5f,12,15.3f);
            iconPath(c,icon,7,6.5f,7.4f,7.2f);iconPath(c,icon,8.4f,6.4f,8.8f,7.1f);
        }
        c.restore();
    }
    private void doodleFace(Canvas c,Paint p,float x,float y) {
        float width=p.getStrokeWidth();p.setStrokeWidth(.8f);
        iconPath(c,p,x-1.1f,y-.4f,x-.9f,y-.1f);iconPath(c,p,x+.6f,y+.9f,x+.8f,y+1.2f);
        iconPath(c,p,x-.5f,y+1.1f,x,y+1.6f,x+.5f,y+1.4f);p.setStrokeWidth(width);
    }
    private void iconPath(Canvas c,Paint p,float... points) {
        Path path=new Path();path.moveTo(points[0],points[1]);
        for(int i=2;i<points.length;i+=2)path.lineTo(points[i],points[i+1]);
        c.drawPath(path,p);
    }
    private RulerGeometry ruler(){return new RulerGeometry(rulerX,rulerY,rulerAngle,rulerHalfLength);}
    private void drawRuler(Canvas c) {
        c.save();c.clipRect(RIGHT_GRID,GY,RIGHT_GRID+36*CX,GY+45*CY);
        c.translate(rulerX,rulerY);c.rotate((float)Math.toDegrees(rulerAngle));
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(0x99ede5cb);p.setStyle(Paint.Style.FILL);
        c.drawRect(-rulerHalfLength,-RulerGeometry.HALF_WIDTH,rulerHalfLength,RulerGeometry.HALF_WIDTH,p);
        p.setColor(0xff555555);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.8f);
        c.drawRect(-rulerHalfLength,-RulerGeometry.HALF_WIDTH,rulerHalfLength,RulerGeometry.HALF_WIDTH,p);
        p.setTextSize(6f);p.setTypeface(Typeface.DEFAULT);p.setTextAlign(Paint.Align.CENTER);
        int ticks=(int)Math.floor(2*rulerHalfLength/CX);
        for(int i=0;i<=ticks;i++) {
            float x=-rulerHalfLength+i*CX;c.drawLine(x,-12,x,i%5==0?-4:-7,p);
            p.setStyle(Paint.Style.FILL);c.drawText(Integer.toString(i),x,5,p);p.setStyle(Paint.Style.STROKE);
        }
        float angle=(float)((Math.toDegrees(rulerAngle)%360+360)%360);
        p.setStyle(Paint.Style.FILL);p.setTextSize(8f);c.drawText(String.format(Locale.US,"%.0f°",angle),0,-15,p);
        c.restore();
    }
    private void beginRulerGesture(MotionEvent e) {
        float x1=e.getX(0)*W/getWidth(),y1=e.getY(0)*H/getHeight();
        float x2=e.getX(1)*W/getWidth(),y2=e.getY(1)*H/getHeight();
        gestureMidX=(x1+x2)/2;gestureMidY=(y1+y2)/2;
        gestureAngle=(float)Math.atan2(y2-y1,x2-x1);
        gestureRulerX=rulerX;gestureRulerY=rulerY;gestureRulerAngle=rulerAngle;
        gestureDistance=Math.max(1f,(float)Math.hypot(x2-x1,y2-y1));gestureRulerHalfLength=rulerHalfLength;rulerMoving=true;
    }
    private void moveRuler(MotionEvent e) {
        float x1=e.getX(0)*W/getWidth(),y1=e.getY(0)*H/getHeight();
        float x2=e.getX(1)*W/getWidth(),y2=e.getY(1)*H/getHeight();
        rulerX=Math.max(RIGHT_GRID,Math.min(RIGHT_GRID+36*CX,gestureRulerX+(x1+x2)/2-gestureMidX));
        rulerY=Math.max(GY,Math.min(GY+45*CY,gestureRulerY+(y1+y2)/2-gestureMidY));
        float distance=(float)Math.hypot(x2-x1,y2-y1);
        if(distance>4){rulerAngle=gestureRulerAngle+(float)Math.atan2(y2-y1,x2-x1)-gestureAngle;rulerHalfLength=Math.max(50f,Math.min(175f,gestureRulerHalfLength*distance/gestureDistance));}
        invalidate();
    }
    private boolean pageArea(float x,float y) {return x>=RIGHT_GRID && x<=RIGHT_GRID+36*CX && y>=GY && y<=GY+45*CY;}
    private void persistPageInk(){
        inkSaveFailed=!pageInkLoaded||!pageInkStore.save(pageInk);
        if(inkSaveFailed)android.widget.Toast.makeText(getContext(),"Gagal menyimpan goresan. Jangan tutup aplikasi.",android.widget.Toast.LENGTH_LONG).show();
    }
    private boolean retryPendingInk(){
        if(selectedTab==2&&!((MainActivity)getContext()).journalCanLeave())return false;
        if(inkSaveFailed)persistPageInk();
        return !inkSaveFailed;
    }
    private void eraseAt(float x,float y) {
        List<PageInkStore.Stroke> remaining=InkEraser.erase(pageInk,x,y,4f);
        pageInk.clear();pageInk.addAll(remaining);
    }
    private boolean eraserPositionValid;
    private float eraserX,eraserY;
    private void inkPoint(float x,float y){
        x=Math.max(RIGHT_GRID,Math.min(RIGHT_GRID+36*CX,x));y=Math.max(GY,Math.min(GY+45*CY,y));
        if(drawingTool==3) {
            if(eraserPositionValid) {
                float distance=(float)Math.hypot(x-eraserX,y-eraserY);
                int steps=Math.max(1,(int)Math.ceil(distance/3f));
                for(int i=1;i<=steps;i++)eraseAt(eraserX+(x-eraserX)*i/steps,eraserY+(y-eraserY)*i/steps);
            } else eraseAt(x,y);
            eraserX=x;eraserY=y;eraserPositionValid=true;
        } else if(currentInk!=null) {
            if(rulerInk) {
                float[] projected=ruler().project(x,y,RIGHT_GRID,GY,RIGHT_GRID+36*CX,GY+45*CY);
                if(projected==null)return;
                if(currentInk.points.size()>1)currentInk.points.remove(currentInk.points.size()-1);
                currentInk.points.add(new PageInkStore.Point(projected[0],projected[1]));
            } else currentInk.points.add(new PageInkStore.Point(x,y));
        }
        invalidate();
    }
    private void drawClosedBook(Canvas c){
        Paint paper=new Paint(Paint.ANTI_ALIAS_FLAG);paper.setShader(new RadialGradient(230,48,850,0xfffcf8f0,0xffece3d3,Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,paper);
        paper.setColor(PAPER);int oldSelection=selectedTab;selectedTab=-1;layoutTabBounds();for(int i=tabBounds.size()-1;i>=0;i--)tab(c,i,false);selectedTab=oldSelection;paper.setShader(new LinearGradient(480,28,920,572,0xff52705a,0xff243a2d,Shader.TileMode.CLAMP));Path cover=new Path();cover.addRoundRect(new RectF(480,28,920,572),new float[]{0,0,17,17,17,17,0,0},Path.Direction.CW);c.drawPath(cover,paper);paper.setShader(null);paper.setColor(0x66213328);c.drawRect(484,34,488,566,paper);
    }
    private void setBookClosed(boolean closed){bookClosed=closed;if(settingsPanelOpen)setSettingsPanelOpen(false);if(insertPanelOpen)setInsertPanelOpen(false);((MainActivity)getContext()).setSearchVisible(!closed && selectedTab<0);((MainActivity)getContext()).setSettingsVisible(!closed);((MainActivity)getContext()).setInkColorButtonVisible(!closed && geometryExpanded);((MainActivity)getContext()).setCalculatorControlsVisible(!closed);updateAddPageButton();announceForAccessibility(closed?"Buku tertutup. Geser cover ke kiri untuk membuka.":"Buku terbuka.");invalidate();}
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);canvas.save();canvas.scale(getWidth()/W,getHeight()/H);
        if(bookClosed)drawClosedBook(canvas);
        else if(turning&&fromScene!=null&&toScene!=null)drawTurn(canvas);
        else drawScene(canvas,true);
        canvas.restore();
    }
    private Bitmap snapshot(int tab,int mode) {return snapshot(tab,mode,spreadIndex);}
    private Bitmap snapshot(int tab,int mode,int targetSpread) {
        int saved=selectedTab,oldMode=tabDrawingMode,oldSpread=spreadIndex,oldSide=editingSide,oldLoaded=loadedTab;
        List<List<PageInkStore.Stroke>> oldInk=new ArrayList<>(spreadInk);
        List<List<PageObjectStore.PageObject>> oldObjects=new ArrayList<>(spreadObjects);
        PageInkStore[] inkStores=spreadInkStores.clone();PageObjectStore[] objectStores=spreadObjectStores.clone();
        boolean[] inkReadable=spreadInkReadable.clone(),objectReadable=spreadObjectReadable.clone();
        selectedTab=tab;tabDrawingMode=mode;
        if(tab!=oldLoaded || targetSpread!=oldSpread){spreadIndex=targetSpread;editingSide=1;loadSpread();}
        try {
            Bitmap image=Bitmap.createBitmap((int)W,(int)H,Bitmap.Config.ARGB_8888);
            Canvas snapshotCanvas=new Canvas(image);drawScene(snapshotCanvas,false);if(tab==0)((MainActivity)getContext()).drawAttendanceSnapshot(snapshotCanvas,targetSpread);if(tab==2&&saved==2&&targetSpread==oldSpread)((MainActivity)getContext()).drawJournalEditorSnapshot(snapshotCanvas);return image;
        } finally {
            selectedTab=saved;tabDrawingMode=oldMode;spreadIndex=oldSpread;loadedTab=oldLoaded;
            spreadInk.clear();spreadInk.addAll(oldInk);spreadObjects.clear();spreadObjects.addAll(oldObjects);
            for(int side=0;side<2;side++){spreadInkStores[side]=inkStores[side];spreadObjectStores[side]=objectStores[side];spreadInkReadable[side]=inkReadable[side];spreadObjectReadable[side]=objectReadable[side];}
            activatePage(oldSide);
        }
    }
    private void disposeScenes() {
        if(fromScene!=null){fromScene.recycle();fromScene=null;}
        if(toScene!=null){toScene.recycle();toScene=null;}
        if(stationaryScene!=null){stationaryScene.recycle();stationaryScene=null;}
    }
    private void beginTurn(int index,float x,float y) {
        if(!retryPendingInk())return;
        if(turning || index<0 || index>=tabLabels.size())return;
        if(settingsPanelOpen)setSettingsPanelOpen(false);
        if(insertPanelOpen)setInsertPanelOpen(false);
        ((MainActivity)getContext()).setInkColorButtonVisible(false);
        ((MainActivity)getContext()).setCalculatorControlsVisible(false);
        ((MainActivity)getContext()).setAddPageButtonVisible(false);
        ((MainActivity)getContext()).setAttendanceButtonVisible(false);((MainActivity)getContext()).setJournalVisible(false);
        spreadTurning=false;
        turnPlan=new PageTurnPlan(selectedTab,index,tabLabels.size());
        turnDestination=turnPlan.destination;
        turnSide=turnPlan.side;
        startLocalX=Math.max(1,Math.min(480,turnSide*(x-480)));
        startLocalY=Math.max(0,Math.min(PAPER_BOTTOM-PAPER_TOP,y-PAPER_TOP));
        pointerLocalX=startLocalX;pointerLocalY=startLocalY;
        popupText=null;disposeScenes();
        fromScene=snapshot(selectedTab,2);toScene=snapshot(turnDestination,2,0);
        stationaryScene=snapshot(selectedTab,1,spreadIndex);
        turning=true;
        ((MainActivity)getContext()).setSearchVisible(false);
        ((MainActivity)getContext()).setSettingsVisible(false);
        invalidate();
    }
    private void beginSpreadTurn(int destination,float y) {
        if(!retryPendingInk() || turning || selectedTab<0 || destination<0 || destination>=tabSpreadCount(selectedTab))return;
        if(settingsPanelOpen)setSettingsPanelOpen(false);
        if(insertPanelOpen)setInsertPanelOpen(false);
        ((MainActivity)getContext()).setInkColorButtonVisible(false);
        ((MainActivity)getContext()).setCalculatorControlsVisible(false);
        ((MainActivity)getContext()).setAddPageButtonVisible(false);
        ((MainActivity)getContext()).setAttendanceButtonVisible(false);((MainActivity)getContext()).setJournalVisible(false);
        spreadTurning=true;turnSpreadDestination=destination;
        turnSide=destination>spreadIndex?1:-1;
        startLocalX=turnSide==1?PAPER_RIGHT-480:480-PAPER_LEFT;
        startLocalY=Math.max(0,Math.min(PAPER_BOTTOM-PAPER_TOP,y-PAPER_TOP));
        pointerLocalX=startLocalX;pointerLocalY=startLocalY;
        popupText=null;disposeScenes();
        fromScene=snapshot(selectedTab,0,spreadIndex);
        toScene=snapshot(selectedTab,0,destination);
        turning=true;
        ((MainActivity)getContext()).setSearchVisible(false);
        ((MainActivity)getContext()).setSettingsVisible(false);
        invalidate();
    }
    private Path polygon(List<PageCurl.Point> points) {
        Path path=new Path();if(points.size()<3)return path;
        path.moveTo(points.get(0).x,points.get(0).y);
        for(int i=1;i<points.size();i++)path.lineTo(points.get(i).x,points.get(i).y);
        path.close();return path;
    }
    private void drawPageHalf(Canvas c,Bitmap scene,boolean rightSide) {
        Rect src=rightSide?new Rect(480,49,960,551):new Rect(0,49,480,551);
        RectF dst=new RectF(0,0,480,PAPER_BOTTOM-PAPER_TOP);
        // On the left the near edge is at the right side of the bitmap.
        c.save();
        if(!rightSide){c.translate(480,0);c.scale(-1,1);}
        paint.setStyle(Paint.Style.FILL);paint.setAlpha(255);c.drawBitmap(scene,src,dst,paint);
        c.restore();
    }
    private void creaseLight(Canvas canvas,PageCurl curl,float lift,boolean back) {
        if(curl.back.size()<3 || lift<=0)return;
        float width=4+10*lift, nx=curl.nx,ny=curl.ny,d=curl.distance;
        canvas.save();
        Path holes=new Path();
        for(int i=0;i<14;i++)holes.addCircle(14,80.8f+i*33.55f-PAPER_TOP,3.6f,Path.Direction.CW);
        canvas.clipOutPath(holes);
        int shadow=back?0x2a211a16:0x20211a16;
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient((d-width)*nx,(d-width)*ny,(d+width)*nx,(d+width)*ny,
                new int[]{0x00211a16,shadow,0x2cffffff,0x00ffffff},new float[]{0f,.48f,.56f,1f},Shader.TileMode.CLAMP));
        canvas.drawRect(0,0,480,PAPER_BOTTOM-PAPER_TOP,paint);
        paint.setShader(null);canvas.restore();
    }
    private void drawTurn(Canvas c) {
        // Draw stationary parts at device resolution, not as a scaled screenshot.
        if(spreadTurning){
            paint.setShader(null);paint.setStyle(Paint.Style.FILL);paint.setAlpha(255);
            // The sheet beneath the moving face is the destination, while
            // the opposite stationary page remains on its original spread.
            c.save();c.clipRect(0,0,480,H);c.drawBitmap(turnSide==1?fromScene:toScene,0,0,paint);c.restore();
            c.save();c.clipRect(480,0,W,H);c.drawBitmap(turnSide==1?toScene:fromScene,0,0,paint);c.restore();
        } else {
            // Keep the stationary sheet intact and reveal the destination beneath
            // the moving sheet, just as for an ordinary spread turn.
            paint.setShader(null);paint.setStyle(Paint.Style.FILL);paint.setAlpha(255);c.drawBitmap(stationaryScene,0,0,paint);
            c.save();c.clipRect(turnSide==1?480:PAPER_LEFT,PAPER_TOP,turnSide==1?PAPER_RIGHT:480,PAPER_BOTTOM);c.drawBitmap(toScene,0,0,paint);c.restore();
        }
        // Draw the ring first. The moving sheet covers it; its punched
        // holes remain transparent and reveal only the metal beneath them.
        rings(c);
        PageCurl curl=new PageCurl(480,PAPER_BOTTOM-PAPER_TOP,startLocalX,startLocalY,pointerLocalX,pointerLocalY,18);
        c.save();c.translate(480,PAPER_TOP);c.scale(turnSide,1);
        float progress=Math.max(0,Math.min(1,(startLocalX-pointerLocalX)/(2*startLocalX)));
        float lift=(float)Math.sin(Math.PI*progress);
        c.save();c.clipPath(polygon(curl.front));drawPageHalf(c,fromScene,turnSide==1);
        creaseLight(c,curl,lift,false);c.restore();
        if(curl.back.size()>=3) {
            float nx=curl.nx,ny=curl.ny,d=curl.distance;
            Matrix reflected=new Matrix();reflected.setValues(new float[]{
                    1-2*nx*nx,-2*nx*ny,2*d*nx,
                    -2*nx*ny,1-2*ny*ny,2*d*ny,0,0,1});
            c.save();c.concat(reflected);
            // Shadow and a narrow shaded edge are both limited to the
            // moving face; the pinned punch strip stays clear of the fold.
            if(lift>0.01f) {
                paint.setColor(0x18000000);paint.setStyle(Paint.Style.FILL);
                paint.setShadowLayer(2+4*lift,1,2*lift,0x44000000);
                c.drawPath(polygon(curl.back),paint);paint.clearShadowLayer();
            }
            c.clipPath(polygon(curl.back));
            drawPageHalf(c,toScene,turnSide!=1);creaseLight(c,curl,lift,true);c.restore();
        }
        c.restore();
    }
    private void settleTurn(boolean commit) {
        if(!turning)return;
        final float x0=pointerLocalX,y0=pointerLocalY;
        final float x1=commit?-startLocalX:startLocalX,y1=startLocalY;
        settleAnimator=ValueAnimator.ofFloat(0f,1f);settleAnimator.setDuration(260);
        settleAnimator.setInterpolator(new android.view.animation.DecelerateInterpolator(2));
        settleAnimator.addUpdateListener(a->{float p=(float)a.getAnimatedValue();pointerLocalX=x0+(x1-x0)*p;pointerLocalY=y0+(y1-y0)*p;invalidate();});
        settleAnimator.addListener(new android.animation.AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(android.animation.Animator a) {
                if(commit){
                    if(spreadTurning){spreadIndex=turnSpreadDestination;loadSpread();announceForAccessibility("Halaman "+(spreadIndex*2+1)+" dan "+(spreadIndex*2+2));}
                    else {selectedTab=turnDestination;spreadIndex=0;editingSide=1;loadSpread();saveState();}
                }
                turning=false;spreadTurning=false;dragging=false;gestureTab=-1;settleAnimator=null;disposeScenes();turnPlan=null;
                ((MainActivity)getContext()).setSearchVisible(selectedTab<0);
                ((MainActivity)getContext()).setSettingsVisible(true);
                ((MainActivity)getContext()).setInkColorButtonVisible(geometryExpanded);
                ((MainActivity)getContext()).setCalculatorControlsVisible(true);updateAddPageButton();invalidate();
            }
        });
        settleAnimator.start();
    }
    private int hitTab(float x,float y) {
        // Only the exposed part outside the paper can receive a page turn.
        if(x>PAPER_LEFT && x<PAPER_RIGHT)return -1;
        for(int i=selectedTab;i>=0;i--)if(i<tabBounds.size()&&tabBounds.get(i).contains(x,y))return i;
        for(int i=selectedTab+1;i<tabBounds.size();i++)if(tabBounds.get(i).contains(x,y))return i;
        return -1;
    }
    private boolean hitsDelete(float x,float y) {
        if(x>PAPER_LEFT && x<PAPER_RIGHT)return false;
        int front=hitTab(x,y);
        return front>=0 && front<deleteBounds.size() && deleteBounds.get(front)!=null && deleteBounds.get(front).contains(x,y);
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        float x=event.getX()*W/getWidth(), y=event.getY()*H/getHeight();
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){
            if(turning)return true;
            if(bookClosed){coverGesture=x>=480 && x<=932 && y>=28 && y<=572;downX=x;downY=y;return true;}
            layoutTabBounds();
            boolean exposedCover=x>=27 && x<480 && y>=28 && y<=572 && (x<PAPER_LEFT || y<PAPER_TOP || y>PAPER_BOTTOM) && hitTab(x,y)<0;
            if(exposedCover){coverGesture=true;downX=x;downY=y;return true;}
            if(event.getToolType(0)==MotionEvent.TOOL_TYPE_FINGER && journalHit(x,y)){journalGesture=true;downX=x;downY=y;return true;}
            float clockX=GX+CX,clockY=GY+3*CY;
            if(selectedTab<0 && x>=clockX+12*CX && x<clockX+21*CX && y>=clockY && y<clockY+2*CY){clockGesture=true;downX=x;downY=y;return true;}
            float sx=GX+CX,st=GY+25*CY,sw=34*CX;
            if(selectedTab<0 && ((x>=sx+sw-2*CX && x<sx+sw && y>=st-2*CY && y<st)
                    || (scheduleEditing && x>=sx+4*CX && x<sx+sw && y>=st && y<st+14*CY))) {
                scheduleGesture=true;downX=x;downY=y;return true;
            }
            float ax=GX+23*CX, ay=GY+14*CY;
            if(selectedTab<0 && x>=ax && x<ax+12*CX && y>=ay && y<ay+8*CY) {
                agendaGesture=true;agendaGestureColumn=x<ax+6*CX?0:1;agendaDownY=y;return true;
            }
            if(insertPanelHit(x,y)>=0){insertPanelGesture=true;return true;}
            if(insertPanelOpen && !(x>=INSERT_X && x<INSERT_X+TOOL_SIZE && y>=TOOL_Y && y<INSERT_Y))setInsertPanelOpen(false);
            if(settingsPanelHit(x,y)>=0){settingsPanelGesture=true;return true;}
            if(rulerVisible && event.getToolType(0)==MotionEvent.TOOL_TYPE_FINGER && ruler().hit(x,y,12)) {
                rulerTouch=true;rulerMoving=false;return true;
            }
            boolean leftPage=selectedTab>=0 && x>=GX && x<=GX+36*CX && y>=GY && y<=GY+45*CY;
            if((pageArea(x,y)||leftPage) && (event.getToolType(0)==MotionEvent.TOOL_TYPE_STYLUS || event.getToolType(0)==MotionEvent.TOOL_TYPE_ERASER)) {
                if((leftPage?0:1)!=editingSide && !retryPendingInk())return true;
                activatePage(leftPage?0:1);writingSide=editingSide;
                if(!pageInkLoaded){android.widget.Toast.makeText(getContext(),"Data halaman tidak dapat dibaca; pengeditan dinonaktifkan.",android.widget.Toast.LENGTH_LONG).show();return true;}
                if(leftPage)x+=leftPageOffset;
                writingInk=true;eraserPositionValid=false;
                rulerInk=writingSide==1 && rulerVisible && drawingTool!=3 && ruler().hit(x,y,16) && ruler().project(x,y,RIGHT_GRID,GY,RIGHT_GRID+36*CX,GY+45*CY)!=null;
                if(drawingTool!=3)currentInk=selectedInkColor==null?new PageInkStore.Stroke(drawingTool):new PageInkStore.Stroke(drawingTool,selectedInkColor);
                inkPoint(x,y);return true;
            }
            layoutTabBounds();
            downX=x;downY=y;dragging=false;
            gestureTab=hitsDelete(x,y)?-1:hitTab(x,y);
            boolean inPaper=x>=PAPER_LEFT && x<=PAPER_RIGHT && y>=PAPER_TOP && y<=PAPER_BOTTOM;
            boolean inGridY=y>=GY && y<=GY+45*CY;
            boolean inGridX=(x>=GX && x<=GX+36*CX)||(x>=RIGHT_GRID && x<=RIGHT_GRID+36*CX);
            edgeSwipe=gestureTab<0 && inPaper && !(inGridX && inGridY)
                    && event.getToolType(0)==MotionEvent.TOOL_TYPE_FINGER;
            return true;
        }
        if(coverGesture){
            if(action==MotionEvent.ACTION_UP){float dx=x-downX,dy=y-downY;coverGesture=false;if(Math.abs(dx)>=4*CX && Math.abs(dx)>Math.abs(dy)*1.2f && (bookClosed?dx<0:dx>0))setBookClosed(!bookClosed);}
            else if(action==MotionEvent.ACTION_CANCEL)coverGesture=false;
            return true;
        }
        if(bookClosed)return true;
        if(journalGesture){if(action==MotionEvent.ACTION_UP){journalGesture=false;if(Math.abs(x-downX)<CX&&Math.abs(y-downY)<CY&&journalHit(x,y)){editJournal(x,y);performClick();}}else if(action==MotionEvent.ACTION_CANCEL)journalGesture=false;return true;}
        if(clockGesture){
            if(action==MotionEvent.ACTION_UP){clockGesture=false;float clockX=GX+CX,clockY=GY+3*CY;if(Math.abs(x-downX)<CX && Math.abs(y-downY)<CY && x>=clockX+12*CX && x<clockX+21*CX && y>=clockY && y<clockY+2*CY){int kind=(int)((x-clockX-12*CX)/(3*CX));ClockDialog.show((MainActivity)getContext(),kind);performClick();}}
            else if(action==MotionEvent.ACTION_CANCEL)clockGesture=false;
            return true;
        }
        if(scheduleGesture) {
            if(action==MotionEvent.ACTION_UP) {
                scheduleGesture=false;
                float left=GX+CX,top=GY+25*CY,width=34*CX,col=30*CX/12f;
                if(Math.abs(x-downX)<CX && Math.abs(y-downY)<CY) {
                    if(x>=left+width-2*CX && x<left+width && y>=top-2*CY && y<top) {
                        if(!scheduleStore.readable())android.widget.Toast.makeText(getContext(),"Data jadwal tidak dapat dibaca; pengeditan dinonaktifkan.",android.widget.Toast.LENGTH_LONG).show();
                        else {scheduleEditing=!scheduleEditing;announceForAccessibility(scheduleEditing?"Edit jadwal aktif":"Edit jadwal selesai");invalidate();}
                    } else if(scheduleEditing && x>=left+4*CX && x<left+width && y>=top && y<top+14*CY) {
                        int row=(int)((y-top)/(2*CY)),slot=(int)((x-left-4*CX)/col);
                        String[] names={"Waktu atas","Senin","Selasa","Rabu","Kamis","Jumat","Waktu bawah"};
                        HandwritingDialog.showSchedule(getContext(),names[row]+" · slot "+(slot+1),scheduleStore.get(row,slot),value->{
                            if(!scheduleStore.set(row,slot,value))android.widget.Toast.makeText(getContext(),"Jadwal gagal disimpan.",android.widget.Toast.LENGTH_LONG).show();invalidate();
                        });
                    }
                }
                performClick();
            } else if(action==MotionEvent.ACTION_CANCEL)scheduleGesture=false;
            return true;
        }
        if(agendaGesture) {
            if(action==MotionEvent.ACTION_UP) {
                agendaGesture=false;float ax=GX+23*CX,ay=GY+14*CY;int col=agendaGestureColumn;
                if(Math.abs(y-agendaDownY)>CY) {
                    int max=Math.max(0,agendaStore.list(col).size()-3);
                    agendaOffset[col]=Math.max(0,Math.min(max,agendaOffset[col]+(y<agendaDownY?3:-3)));invalidate();
                } else if(y>=ay && y<ay+2*CY && x>=ax+10*CX && x<ax+12*CX) {
                    if(!agendaStore.readable())android.widget.Toast.makeText(getContext(),"Data agenda tidak dapat dibaca; perubahan dinonaktifkan.",android.widget.Toast.LENGTH_LONG).show();
                    else HandwritingDialog.showNote(getContext(),"","","",0,false,(category,title,body,audio)->{if(agendaStore.add(category,title,body,audio)){agendaOffset[category]=Math.max(0,agendaStore.list(category).size()-3);invalidate();return true;}return false;},()->{});
                } else if(y>=ay+2*CY && y<ay+8*CY && x>=ax+col*6*CX && x<ax+(col+1)*6*CX) {
                    int index=agendaOffset[col]+(int)((y-ay-2*CY)/(2*CY));
                    if(index<agendaStore.list(col).size() && agendaStore.readable())HandwritingDialog.showNote(getContext(),agendaStore.list(col).get(index),agendaStore.body(col,index),agendaStore.audio(col,index),col,true,(target,title,body,audio)->{
                        String oldAudio=agendaStore.audio(col,index);if(agendaStore.edit(col,index,target,title,body,audio)) {
                            if(!oldAudio.equals(audio))NoteVoice.delete(getContext(),oldAudio);
                            agendaOffset[col]=Math.min(agendaOffset[col],Math.max(0,agendaStore.list(col).size()-3));
                            if(target!=col)agendaOffset[target]=Math.max(0,agendaStore.list(target).size()-3);
                            invalidate();return true;
                        }return false;
                    },()->{String oldAudio=agendaStore.audio(col,index);if(agendaStore.remove(col,index)){NoteVoice.delete(getContext(),oldAudio);agendaOffset[col]=Math.min(agendaOffset[col],Math.max(0,agendaStore.list(col).size()-3));invalidate();}});
                }
                performClick();
            } else if(action==MotionEvent.ACTION_CANCEL)agendaGesture=false;
            return true;
        }
        if(insertPanelGesture) {
            if(action==MotionEvent.ACTION_UP){insertPanelGesture=false;int hit=insertPanelHit(x,y);if(hit>=0)performInsertAction(hit);performClick();}
            else if(action==MotionEvent.ACTION_CANCEL)insertPanelGesture=false;
            return true;
        }
        if(settingsPanelGesture) {
            if(action==MotionEvent.ACTION_UP) {settingsPanelGesture=false;int hit=settingsPanelHit(x,y);if(hit>=0)((MainActivity)getContext()).performSettingsAction(hit);performClick();}
            else if(action==MotionEvent.ACTION_CANCEL)settingsPanelGesture=false;
            return true;
        }
        if(rulerTouch) {
            if(action==MotionEvent.ACTION_POINTER_DOWN && event.getPointerCount()==2 && event.getToolType(0)==MotionEvent.TOOL_TYPE_FINGER && event.getToolType(1)==MotionEvent.TOOL_TYPE_FINGER) {
                float x2=event.getX(1)*W/getWidth(),y2=event.getY(1)*H/getHeight();
                if(ruler().hit(x2,y2,20))beginRulerGesture(event);
            } else if(action==MotionEvent.ACTION_MOVE && rulerMoving && event.getPointerCount()==2)moveRuler(event);
            else if(action==MotionEvent.ACTION_POINTER_UP)rulerMoving=false;
            else if(action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL){rulerTouch=false;rulerMoving=false;}
            return true;
        }
        if(writingInk) {
            if(action==MotionEvent.ACTION_MOVE || action==MotionEvent.ACTION_UP) {
                for(int i=0;i<event.getHistorySize();i++)inkPoint(event.getHistoricalX(i)*W/getWidth()+(writingSide==0?leftPageOffset:0),event.getHistoricalY(i)*H/getHeight());
                inkPoint(x+(writingSide==0?leftPageOffset:0),y);
                if(action==MotionEvent.ACTION_UP){if(currentInk!=null){pageInk.add(currentInk);currentInk=null;}writingInk=false;eraserPositionValid=false;persistPageInk();}
            } else if(action==MotionEvent.ACTION_CANCEL){currentInk=null;writingInk=false;eraserPositionValid=false;if(drawingTool==3)persistPageInk();invalidate();}
            return true;
        }
        if(edgeSwipe && action==MotionEvent.ACTION_MOVE && settleAnimator==null){
            float dx=x-downX;
            if(!turning && Math.abs(dx)>4 && Math.abs(dx)>Math.abs(y-downY)){
                if(selectedTab>=0 && ((dx<0 && spreadIndex<Math.max(1,tabSpreadCount(selectedTab))-1)||(dx>0 && spreadIndex>0))){
                    beginSpreadTurn(spreadIndex+(dx<0?1:-1),downY);dragging=true;
                } else {
                    int target=dx<0?selectedTab+1:selectedTab;
                    if(target>=0 && target<tabLabels.size()){
                        float anchor=dx<0?PAPER_RIGHT:PAPER_LEFT;
                        beginTurn(target,anchor,downY);dragging=true;
                    }
                }
            }
            if(turning){pointerLocalX=Math.max(-480,Math.min(480,startLocalX+turnSide*dx));pointerLocalY=Math.max(0,Math.min(PAPER_BOTTOM-PAPER_TOP,y-PAPER_TOP));invalidate();}
            return true;
        }
        if(edgeSwipe && (action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL)){
            edgeSwipe=false;
            if(turning){if(settleAnimator==null)settleTurn(action==MotionEvent.ACTION_UP && startLocalX-pointerLocalX>=4*CX);return true;}
        }
        if(action==MotionEvent.ACTION_MOVE && gestureTab>=0 && settleAnimator==null){
            int side=gestureTab<=selectedTab?-1:1;
            if(!turning && side*(downX-x)>4){beginTurn(gestureTab,downX,downY);dragging=true;}
            if(turning){pointerLocalX=Math.max(-480,Math.min(480,turnSide*(x-480)));pointerLocalY=Math.max(0,Math.min(PAPER_BOTTOM-PAPER_TOP,y-PAPER_TOP));invalidate();}
            return true;
        }
        if(action==MotionEvent.ACTION_CANCEL){if(turning&&settleAnimator==null)settleTurn(false);gestureTab=-1;return true;}
        if(action!=MotionEvent.ACTION_UP)return true;
        if(turning){if(settleAnimator==null)settleTurn(dragging && startLocalX-pointerLocalX>=160);return true;}
        if(gestureTab>=0 && hitTab(x,y)==gestureTab){beginTurn(gestureTab,downX,downY);settleTurn(true);performClick();return true;}
        gestureTab=-1;
        if(x>=PAPER_RIGHT && addTabBounds!=null&&addTabBounds.contains(x,y)&&tabLabels.size()<INITIAL_TABS.length+3){
            tabLabels.add("Tab "+(++customTabSequence));customTabIds.add(java.util.UUID.randomUUID().toString());saveState();invalidate();performClick();return true;
        }
        // Delete controls have priority over the tab they sit on.
        if(hitsDelete(x,y)) {
            deleteTab(hitTab(x,y));performClick();return true;
        }
        // A tap chooses which of the two sheets receives inserted objects.
        if(selectedTab>=0 && y>=GY && y<=GY+45*CY && ((x>=GX && x<=GX+36*CX)||(x>=RIGHT_GRID && x<=RIGHT_GRID+36*CX))){if((x<480?0:1)==editingSide || retryPendingInk()){activatePage(x<480?0:1);invalidate();}}
        if(geometryExpanded && x>=GEOMETRY_X && x<=GEOMETRY_X+GEOMETRY_W && y>=GEOMETRY_Y+GEOMETRY_H && y<GEOMETRY_Y+3*GEOMETRY_H){
            if(y<GEOMETRY_Y+2*GEOMETRY_H)rulerVisible=!rulerVisible;else showInsertMenu();
            announceForAccessibility(y<GEOMETRY_Y+2*GEOMETRY_H?(rulerVisible?"Penggaris ditampilkan":"Penggaris disembunyikan"):"Sisipkan objek");invalidate();performClick();return true;
        }
        if(x>=TOOL_X && x<TOOL_X+(toolsOpen?5:1)*TOOL_SIZE && y>=TOOL_Y && y<=TOOL_Y+TOOL_SIZE) {
            int item=(int)((x-TOOL_X)/TOOL_SIZE);
            if(item==0)toolsOpen=!toolsOpen;else drawingTool=item-1;
            String[] labels={toolsOpen?"Alat tulis dibuka":"Alat tulis ditutup","Pensil dipilih","Pulpen dipilih","Marker dipilih","Penghapus dipilih"};
            announceForAccessibility(labels[item]);
            if(!pageInkLoaded)android.widget.Toast.makeText(getContext(),"Data halaman tidak dapat dibaca; pengeditan dinonaktifkan agar data tidak tertimpa.",android.widget.Toast.LENGTH_LONG).show();
            invalidate();performClick();return true;
        }
        if(x>=RIGHT_GRID+27*CX && x<=RIGHT_GRID+36*CX && y>=HEADER_Y && y<=HEADER_Y+2*CY+3f){
            ((MainActivity)getContext()).showNotificationStatus();performClick();return true;
        }
        if(x>=GX+33*CX && x<=GX+35*CX && y>=HEADER_Y && y<=HEADER_Y+2*CY+3f){
            ((MainActivity)getContext()).showLauncherSettings();performClick();return true;
        }
        if(selectedTab>=INITIAL_TABS.length && x>=GX+23*CX&&x<GX+33*CX&&y>=HEADER_Y&&y<=HEADER_Y+2*CY+3f){editSelectedTab();performClick();return true;}
        if(selectedTab<0) {
            float weatherX=GX+23*CX, weatherY=GY+3*CY;
            if(x>=weatherX+10*CX&&x<=weatherX+12*CX&&y>=weatherY-2*CY&&y<=weatherY){refreshWeather();performClick();return true;}
            float left=GX+CX, head=GY+6*CY, top=GY+8*CY;
            if(popupBounds!=null && popupText!=null && popupBounds.contains(x,y)) {popupText=null;invalidate();return true;}
            if(y>=head&&y<head+2*CY && x>=left+5*CX&&x<left+11*CX) {
                if(x<left+7*CX)shown.add(Calendar.MONTH,-1);
                else if(x<left+9*CX){shown.setTimeInMillis(System.currentTimeMillis());shown.set(Calendar.DAY_OF_MONTH,1);}
                else shown.add(Calendar.MONTH,1);
                popupText=null; invalidate();performClick();return true;
            }
            if(x>=left&&x<left+21*CX&&y>=top+2*CY&&y<top+14*CY) {
                int col=(int)((x-left)/(3*CX)), row=(int)((y-top-2*CY)/(2*CY));
                Calendar d=firstCalendarDate();d.add(Calendar.DAY_OF_MONTH,row*7+col);
                String name=holiday(d);
                if(name!=null){float px=col<4?left+col*3*CX:left+(col-3)*3*CX;float py=top+(row+1)*2*CY;popupBounds=new RectF(px,py,px+12*CX,py+2*CY);popupText=d.get(Calendar.DAY_OF_MONTH)+". "+name;}else popupText=null;
                invalidate(); performClick(); return true;
            }
        }
        performClick();return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
