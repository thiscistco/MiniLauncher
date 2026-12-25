package id.minilauncher;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;
import org.json.JSONObject;
import org.json.JSONArray;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Page-two clock tools. Alarm and timer are one-shot and stored independently. */
final class ClockDialog {
    private static final Locale ID=new Locale("id","ID");
    static void show(MainActivity activity,int kind){
        DisplayMetrics m=activity.getResources().getDisplayMetrics();int row=Math.max(1,Math.round(m.heightPixels*19f/600f));
        LinearLayout root=new LinearLayout(activity);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(1,0,3,2);root.setBackground(new AgendaPanelBackground(activity.getResources(),row/m.density));
        LinearLayout header=new LinearLayout(activity);header.setGravity(Gravity.CENTER_VERTICAL);TextView title=label(activity,new String[]{"Alarm","Timer","Stopwatch"}[kind],row*.8f);title.setPadding(4,0,0,0);header.addView(title,new LinearLayout.LayoutParams(0,row,1));Button close=button(activity,"×",row);header.addView(close,new LinearLayout.LayoutParams(row,row));root.addView(header,new LinearLayout.LayoutParams(-1,row));
        TextView status=label(activity,"",row*.65f);status.setGravity(Gravity.CENTER);status.setSingleLine(false);root.addView(status,new LinearLayout.LayoutParams(-1,2*row));
        AlertDialog dialog=new AlertDialog.Builder(activity).create();
        SharedPreferences p=ClockAlarms.prefs(activity);
        if(kind==0 || kind==1){
            Calendar now=Calendar.getInstance();now.add(Calendar.MINUTE,1);
            int[] values=kind==0?new int[]{now.get(Calendar.HOUR_OF_DAY),now.get(Calendar.MINUTE)}:new int[]{0,5,0};
            String[] names=kind==0?new String[]{"Jam","Menit"}:new String[]{"Jam","Menit","Detik"};
            int[] limits=kind==0?new int[]{24,60}:new int[]{24,60,60};
            final int[] days={0};final TextView[] valueLabels=new TextView[values.length];
            ClockPresets presets=new ClockPresets(p,kind==0?"alarm_presets":"timer_presets");
            LinearLayout saved=new LinearLayout(activity);saved.setOrientation(LinearLayout.HORIZONTAL);
            HorizontalScrollView savedScroll=new HorizontalScrollView(activity);savedScroll.setFillViewport(false);savedScroll.addView(saved);root.addView(savedScroll,new LinearLayout.LayoutParams(-1,row));
            LinearLayout picker=new LinearLayout(activity);picker.setOrientation(LinearLayout.HORIZONTAL);
            for(int i=0;i<values.length;i++){final int index=i;LinearLayout col=new LinearLayout(activity);col.setOrientation(LinearLayout.VERTICAL);TextView name=label(activity,names[i],row*.6f);name.setGravity(Gravity.CENTER);col.addView(name,new LinearLayout.LayoutParams(-1,row));Button up=button(activity,"+",row);TextView val=label(activity,String.format(ID,"%02d",values[i]),row*.9f);val.setGravity(Gravity.CENTER);valueLabels[i]=val;Button down=button(activity,"−",row);col.addView(up,new LinearLayout.LayoutParams(-1,row));col.addView(val,new LinearLayout.LayoutParams(-1,row));col.addView(down,new LinearLayout.LayoutParams(-1,row));up.setOnClickListener(v->{values[index]=(values[index]+1)%limits[index];val.setText(String.format(ID,"%02d",values[index]));});down.setOnClickListener(v->{values[index]=(values[index]+limits[index]-1)%limits[index];val.setText(String.format(ID,"%02d",values[index]));});picker.addView(col,new LinearLayout.LayoutParams(0,4*row,1));}
            root.addView(picker);
            LinearLayout weekday=new LinearLayout(activity);String[] dayNames={"Mg","Sn","Sl","Rb","Km","Jm","Sb"};Button[] dayButtons=new Button[7];
            Runnable updateDays=()->{for(int i=0;i<7;i++)dayButtons[i].setAlpha((days[0]&(1<<i))!=0?1f:.4f);};
            if(kind==0){for(int i=0;i<7;i++){final int bit=1<<i;Button b=button(activity,dayNames[i],row);b.setContentDescription("Hari "+new String[]{"Minggu","Senin","Selasa","Rabu","Kamis","Jumat","Sabtu"}[i]);b.setOnClickListener(v->{days[0]^=bit;updateDays.run();});dayButtons[i]=b;weekday.addView(b,new LinearLayout.LayoutParams(0,row,1));}root.addView(weekday);updateDays.run();}
            final int[] chosen={-1};
            Runnable renderPresets=()->{saved.removeAllViews();for(int j=0;j<presets.size();j++){final int index=j;JSONObject o=presets.get(j);int h=o.optInt("h",0),min=o.optInt("m",0),sec=o.optInt("s",0),mask=o.optInt("days",0);Button b=button(activity,kind==0?String.format(ID,"%02d:%02d",h,min):String.format(ID,"%02d:%02d:%02d",h,min,sec),row);b.setOnClickListener(v->{chosen[0]=index;values[0]=h;values[1]=min;if(kind==1)values[2]=sec;for(int z=0;z<values.length;z++)valueLabels[z].setText(String.format(ID,"%02d",values[z]));if(kind==0){days[0]=mask;updateDays.run();}});saved.addView(b,new LinearLayout.LayoutParams(4*row,row));}};renderPresets.run();
            LinearLayout listActions=new LinearLayout(activity);Button add=button(activity,"Simpan pilihan",row),remove=button(activity,"Hapus pilihan",row);listActions.addView(add,new LinearLayout.LayoutParams(0,row,1));listActions.addView(remove,new LinearLayout.LayoutParams(0,row,1));root.addView(listActions);
            add.setOnClickListener(v->{try{JSONObject o=new JSONObject().put("h",values[0]).put("m",values[1]).put("s",kind==1?values[2]:0).put("days",days[0]);if(!presets.add(o))status.setText("Daftar tidak dapat dibaca; tidak ditimpa.");else renderPresets.run();}catch(org.json.JSONException ignored){status.setText("Pilihan gagal disimpan.");}});
            remove.setOnClickListener(v->{if(chosen[0]>=0 && presets.remove(chosen[0])){chosen[0]=-1;renderPresets.run();}});
            String key=kind==0?ClockAlarms.ALARM:ClockAlarms.TIMER;
            LinearLayout actions=new LinearLayout(activity);Button cancel=button(activity,"Batalkan",row),set=button(activity,kind==0?"Setel":"Mulai",row);actions.addView(cancel,new LinearLayout.LayoutParams(0,row,1));actions.addView(set,new LinearLayout.LayoutParams(0,row,1));root.addView(actions);
            final long[] feedbackUntil={0};
            Runnable refresh=()->{if(SystemClock.elapsedRealtime()<feedbackUntil[0])return;long when=p.getLong(key,0);if(when==0)status.setText(kind==0?"Belum ada alarm aktif.":"Timer belum berjalan.");else if(kind==0)status.setText("Alarm aktif: "+new SimpleDateFormat("EEE, d MMM HH:mm",ID).format(when));else {long elapsed=p.getLong("timer_elapsed",0),boot=p.getLong("timer_boot",0);long remaining=elapsed>0&&Math.abs((System.currentTimeMillis()-SystemClock.elapsedRealtime())-boot)<60000?elapsed-SystemClock.elapsedRealtime():when-System.currentTimeMillis();long seconds=Math.max(0,(remaining+999)/1000);status.setText(String.format(ID,"Sisa %02d:%02d:%02d",seconds/3600,(seconds/60)%60,seconds%60));}};refresh.run();
            Runnable tick=new Runnable(){public void run(){if(!dialog.isShowing())return;refresh.run();status.postDelayed(this,250);}};dialog.setOnShowListener(d->status.postDelayed(tick,250));dialog.setOnDismissListener(d->status.removeCallbacks(tick));
            cancel.setOnClickListener(v->{ClockAlarms.cancel(activity,key);feedbackUntil[0]=0;refresh.run();});
            set.setOnClickListener(v->{long when;if(kind==0){when=ClockTiming.nextAlarm(Calendar.getInstance(),values[0],values[1],days[0]);}else{long duration=ClockTiming.timerMillis(values[0],values[1],values[2]);if(duration<=0){status.setText("Pilih durasi lebih dari nol.");feedbackUntil[0]=SystemClock.elapsedRealtime()+5000;return;}when=System.currentTimeMillis()+duration;}
                if(!ClockAlarms.permissionReady(activity)){status.setText("Aktifkan izin alarm dan notifikasi, lalu tekan lagi.");feedbackUntil[0]=SystemClock.elapsedRealtime()+10000;return;}
                boolean scheduled=ClockAlarms.schedule(activity,key,when);if(scheduled && kind==0)p.edit().putInt("alarm_days",days[0]).putInt("alarm_hour",values[0]).putInt("alarm_minute",values[1]).apply();status.setText(scheduled?"Tersimpan. Suara mengikuti pengaturan notifikasi alarm.":"Gagal menyetel; periksa izin alarm.");feedbackUntil[0]=SystemClock.elapsedRealtime()+5000;});
        }else{
            TextView display=label(activity,"00:00:00.0",row*1.1f);display.setGravity(Gravity.CENTER);root.addView(display,new LinearLayout.LayoutParams(-1,2*row));
            LinearLayout actions=new LinearLayout(activity);Button toggle=button(activity,"Mulai",row),lap=button(activity,"Lap",row),reset=button(activity,"Reset",row);actions.addView(toggle,new LinearLayout.LayoutParams(0,row,1));actions.addView(lap,new LinearLayout.LayoutParams(0,row,1));actions.addView(reset,new LinearLayout.LayoutParams(0,row,1));root.addView(actions);
            LinearLayout lapList=new LinearLayout(activity);lapList.setOrientation(LinearLayout.VERTICAL);ScrollView lapScroll=new ScrollView(activity);lapScroll.addView(lapList);root.addView(lapScroll,new LinearLayout.LayoutParams(-1,4*row));
            ClockPresets laps=new ClockPresets(p,"stopwatch_laps");
            Runnable renderLaps=()->{lapList.removeAllViews();for(int i=laps.size()-1;i>=0;i--){JSONObject o=laps.get(i);long n=o.optLong("elapsed",0)/100;TextView l=label(activity,String.format(ID,"Lap %d   %02d:%02d:%02d.%d",i+1,n/36000,(n/600)%60,(n/10)%60,n%10),row*.7f);lapList.addView(l,new LinearLayout.LayoutParams(-1,row));}};renderLaps.run();
            lap.setOnClickListener(v->{long start=p.getLong("stopwatch_start",0);if(start==0)return;long elapsed=ClockTiming.stopwatch(p.getLong("stopwatch_base",0),start,SystemClock.elapsedRealtime());try{if(!laps.add(new JSONObject().put("elapsed",elapsed)))status.setText("Daftar lap tidak dapat dibaca.");else renderLaps.run();}catch(org.json.JSONException ignored){status.setText("Lap gagal disimpan.");}});
            long boot=System.currentTimeMillis()-SystemClock.elapsedRealtime(),storedBoot=p.getLong("stopwatch_boot",boot);if(Math.abs(storedBoot-boot)>60000)p.edit().remove("stopwatch_start").putLong("stopwatch_boot",boot).apply();
            Runnable update=()->{long base=p.getLong("stopwatch_base",0),start=p.getLong("stopwatch_start",0),elapsed=ClockTiming.stopwatch(base,start,SystemClock.elapsedRealtime());long tenth=elapsed/100;display.setText(String.format(ID,"%02d:%02d:%02d.%d",tenth/36000,(tenth/600)%60,(tenth/10)%60,tenth%10));toggle.setText(start>0?"Jeda":"Mulai");status.setText(start>0?"Stopwatch berjalan.":"Stopwatch dijeda.");};
            toggle.setOnClickListener(v->{long start=p.getLong("stopwatch_start",0);if(start==0)p.edit().putLong("stopwatch_start",Math.max(1,SystemClock.elapsedRealtime())).putLong("stopwatch_boot",System.currentTimeMillis()-SystemClock.elapsedRealtime()).apply();else p.edit().putLong("stopwatch_base",p.getLong("stopwatch_base",0)+Math.max(0,SystemClock.elapsedRealtime()-start)).remove("stopwatch_start").apply();update.run();});
            reset.setOnClickListener(v->{p.edit().remove("stopwatch_start").remove("stopwatch_base").apply();if(laps.readable()){while(laps.size()>0)laps.remove(laps.size()-1);renderLaps.run();}update.run();});
            Runnable tick=new Runnable(){public void run(){if(!dialog.isShowing())return;update.run();display.postDelayed(this,100);}};dialog.setOnShowListener(d->{update.run();display.postDelayed(tick,100);});dialog.setOnDismissListener(d->display.removeCallbacks(tick));
        }
        close.setOnClickListener(v->dialog.dismiss());dialog.setView(root,0,0,0,0);dialog.show();Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);w.setLayout(Math.round(m.widthPixels*.35f),WindowManager.LayoutParams.WRAP_CONTENT);WindowManager.LayoutParams params=w.getAttributes();params.x=Math.round(m.widthPixels*.11f);w.setAttributes(params);}
    }
    private static TextView label(Context c,String text,float px){TextView v=new TextView(c);v.setText(text);v.setTextColor(0xff1b1b1b);v.setTextSize(TypedValue.COMPLEX_UNIT_PX,px);v.setTypeface(LauncherFonts.load(c));return v;}
    private static Button button(Context c,String text,int row){Button v=new Button(c);v.setText(text);v.setAllCaps(false);v.setTextColor(0xff1b1b1b);v.setTypeface(LauncherFonts.load(c));v.setTextSize(TypedValue.COMPLEX_UNIT_PX,row*.7f);v.setPadding(0,0,0,0);v.setMinWidth(0);v.setMinimumWidth(0);v.setMinHeight(0);v.setMinimumHeight(0);GradientDrawable bg=new GradientDrawable();bg.setColor(Color.TRANSPARENT);bg.setStroke(1,0xff1b1b1b);v.setBackground(bg);return v;}
}
