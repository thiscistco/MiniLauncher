package id.minilauncher;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import java.util.function.BiConsumer;

/** Full work-area agenda editor with per-line offline handwriting recognition. */
final class LinedAgendaDialog {
    static void show(Context context,String title,String initial,int selected,HandwritingRecognizer engine,BiConsumer<Integer,String> accepted){
        DisplayMetrics metrics=context.getResources().getDisplayMetrics();int row=Math.max(1,Math.round(metrics.heightPixels*19f/600f));
        LinearLayout root=new LinearLayout(context);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(1,0,3,2);
        root.setBackground(new AgendaPanelBackground(context.getResources(),row/metrics.density));
        LinearLayout heading=new LinearLayout(context);heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView headingText=label(context,title.startsWith("Edit")?"EDIT AGENDA":"TAMBAH AGENDA",row*.8f);
        headingText.setPadding(4,0,0,0);heading.addView(headingText,new LinearLayout.LayoutParams(0,row,1));
        Button close=button(context,"×",row);heading.addView(close,new LinearLayout.LayoutParams(row,row));root.addView(heading,new LinearLayout.LayoutParams(-1,row));
        RadioGroup choices=new RadioGroup(context);choices.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton agenda=choice(context,"Agenda",row),todo=choice(context,"To Do List",row);choices.addView(agenda,new RadioGroup.LayoutParams(0,row,1));choices.addView(todo,new RadioGroup.LayoutParams(0,row,1));choices.check(selected==1?todo.getId():agenda.getId());root.addView(choices,new LinearLayout.LayoutParams(-1,row));
        TextView status=label(context,"Memeriksa model bahasa Indonesia…",row*.6f);status.setPadding(4,0,0,0);status.setGravity(Gravity.CENTER_VERTICAL);root.addView(status,new LinearLayout.LayoutParams(-1,row));
        LinedAgendaView editor=new LinedAgendaView(context,initial);root.addView(editor,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout controls=new LinearLayout(context);Button download=button(context,"Unduh model",row),undo=button(context,"Urungkan",row),retry=button(context,"Coba lagi",row),use=button(context,"Gunakan",row);
        for(Button b:new Button[]{download,undo,retry,use})controls.addView(b,new LinearLayout.LayoutParams(0,row,1));root.addView(controls,new LinearLayout.LayoutParams(-1,row));
        AlertDialog dialog=new AlertDialog.Builder(context).create();dialog.setView(root,0,0,0,0);
        final boolean[] closed={false},downloading={false};
        editor.configure((ink,success,failure)->engine.recognize(ink).addOnSuccessListener(result->{
            if(result.getCandidates().isEmpty())success.accept("");else success.accept(result.getCandidates().get(0).getText());
        }).addOnFailureListener(failure::accept),status::setText);
        Runnable check=()->engine.isDownloaded().addOnSuccessListener(available->{if(closed[0])return;download.setVisibility(available?View.GONE:View.VISIBLE);editor.setModelReady(available);status.setText(available?"Tulis pada baris; garis huruf untuk menghapus.":"Unduh model Indonesia sekali (sekitar 20 MB).");}).addOnFailureListener(e->{if(!closed[0])status.setText("Status model tidak tersedia. Coba unduh kembali.");});
        download.setOnClickListener(v->{if(downloading[0])return;downloading[0]=true;download.setEnabled(false);status.setText("Mengunduh model…");engine.download().addOnSuccessListener(unused->{if(closed[0])return;downloading[0]=false;download.setEnabled(true);check.run();}).addOnFailureListener(e->{if(closed[0])return;downloading[0]=false;download.setEnabled(true);status.setText("Unduhan gagal. Periksa koneksi, lalu coba lagi.");});});
        close.setOnClickListener(v->dialog.dismiss());undo.setOnClickListener(v->editor.undoPending());retry.setOnClickListener(v->editor.retry());
        use.setOnClickListener(v->{if(!editor.canSave()){status.setText("Tunggu pengenalan, atau pilih Coba lagi. Goresan belum disimpan.");return;}String result=editor.text();if(result.trim().isEmpty()){status.setText("Judul belum diisi.");return;}accepted.accept(choices.getCheckedRadioButtonId()==todo.getId()?1:0,result);dialog.dismiss();});
        dialog.setOnDismissListener(d->{closed[0]=true;editor.close();engine.close();});dialog.show();
        Window window=dialog.getWindow();if(window!=null){window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
            window.setLayout(Math.round(metrics.widthPixels*346.8f/960f),Math.round(metrics.heightPixels*408.5f/600f));
            WindowManager.LayoutParams params=window.getAttributes();params.x=Math.round(metrics.widthPixels*(960f-873.3f+10.2f)/960f);params.y=Math.round(metrics.heightPixels*10.95f/600f);window.setAttributes(params);}
        check.run();
    }
    private static TextView label(Context context,String text,float px){TextView v=new TextView(context);v.setText(text);v.setTextColor(0xff1b1b1b);v.setTextSize(TypedValue.COMPLEX_UNIT_PX,px);v.setTypeface(LauncherFonts.load(context));v.setSingleLine(true);return v;}
    private static Button button(Context context,String text,int row){Button v=new Button(context);v.setText(text);v.setAllCaps(false);v.setTextColor(0xff1b1b1b);v.setTypeface(LauncherFonts.load(context));v.setTextSize(TypedValue.COMPLEX_UNIT_PX,row*.65f);v.setPadding(0,0,0,0);v.setMinWidth(0);v.setMinimumWidth(0);v.setMinHeight(0);v.setMinimumHeight(0);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(Color.TRANSPARENT);bg.setStroke(1,0xff1b1b1b);v.setBackground(bg);return v;}
    private static RadioButton choice(Context context,String text,int row){RadioButton v=new RadioButton(context);v.setId(View.generateViewId());v.setText(text);v.setTextColor(0xff1b1b1b);v.setTypeface(LauncherFonts.load(context));v.setTextSize(TypedValue.COMPLEX_UNIT_PX,row*.7f);v.setButtonDrawable(new AgendaRadioDrawable(context.getResources()));v.setMinHeight(0);v.setMinimumHeight(0);v.setPadding(4,0,0,0);return v;}
}
