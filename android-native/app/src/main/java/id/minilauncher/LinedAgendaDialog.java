package id.minilauncher;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Note editor with an independent title and a ruled handwriting surface. */
final class LinedAgendaDialog {
    interface Save {void accept(int category,String title,String body);}
    static void show(Context context,String initialTitle,String initialBody,int selected,boolean editing,HandwritingRecognizer engine,Save accepted,Runnable deleted){
        DisplayMetrics m=context.getResources().getDisplayMetrics();int cell=Math.max(1,Math.round(m.heightPixels*9.5f/600f)),row=2*cell;
        LinearLayout root=new LinearLayout(context);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(1,0,3,2);
        root.setBackground(new AgendaPanelBackground(context.getResources(),row/m.density));
        GradientDrawable border=new GradientDrawable();border.setColor(Color.TRANSPARENT);border.setStroke(Math.max(1,Math.round(m.density)),0xff1b1b1b);root.setForeground(border);
        LinearLayout heading=new LinearLayout(context);heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView headingText=label(context,"Catatan",row*.8f);headingText.setPadding(4,0,0,0);heading.addView(headingText,new LinearLayout.LayoutParams(0,row,1));
        NoteIconButton note=new NoteIconButton(context,"note","Catatan"),todo=new NoteIconButton(context,"todo","To Do List");heading.addView(note,new LinearLayout.LayoutParams(row,row));heading.addView(todo,new LinearLayout.LayoutParams(row,row));
        Button close=button(context,"×",row);heading.addView(close,new LinearLayout.LayoutParams(row,row));root.addView(heading,new LinearLayout.LayoutParams(-1,row));
        LinedAgendaView title=new LinedAgendaView(context,initialTitle,3);title.setContentDescription("Judul catatan. Tulis dengan M-Pen.");root.addView(title,new LinearLayout.LayoutParams(-1,3*cell));
        TextView status=label(context,"Memeriksa model bahasa Indonesia…",row*.6f);status.setPadding(4,0,0,0);status.setGravity(Gravity.CENTER_VERTICAL);root.addView(status,new LinearLayout.LayoutParams(-1,row));
        LinedAgendaView body=new LinedAgendaView(context,initialBody);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout controls=new LinearLayout(context);Button download=button(context,"Unduh model",row);controls.addView(download,new LinearLayout.LayoutParams(0,row,1));
        NoteIconButton undo=new NoteIconButton(context,"undo","Urungkan goresan"),trash=new NoteIconButton(context,"trash","Hapus catatan"),save=new NoteIconButton(context,"save","Simpan catatan");
        for(NoteIconButton b:new NoteIconButton[]{undo,trash,save})controls.addView(b,new LinearLayout.LayoutParams(0,row,1));root.addView(controls,new LinearLayout.LayoutParams(-1,row));
        AlertDialog dialog=new AlertDialog.Builder(context).create();dialog.setView(root,0,0,0,0);
        final int[] category={selected};final boolean[] closed={false},downloading={false};final LinedAgendaView[] last={body};
        Runnable update=()->{note.setSelectedIcon(category[0]==0);todo.setSelectedIcon(category[0]==1);body.setBullets(category[0]==1);};update.run();
        note.setOnClickListener(v->{category[0]=0;update.run();});todo.setOnClickListener(v->{category[0]=1;update.run();});
        title.setOnTouchListener((v,e)->{last[0]=title;return false;});body.setOnTouchListener((v,e)->{last[0]=body;return false;});
        LinedAgendaView.Recognizer recognition=(ink,success,failure)->engine.recognize(ink).addOnSuccessListener(result->{if(result.getCandidates().isEmpty())success.accept("");else success.accept(result.getCandidates().get(0).getText());}).addOnFailureListener(failure::accept);
        title.configure(recognition,status::setText);body.configure(recognition,status::setText);
        Runnable check=()->engine.isDownloaded().addOnSuccessListener(available->{if(closed[0])return;download.setVisibility(available?View.GONE:View.VISIBLE);title.setModelReady(available);body.setModelReady(available);status.setText(available?"Tulis judul dan isi dengan M-Pen.":"Unduh model Indonesia sekali (sekitar 20 MB).");}).addOnFailureListener(e->{if(!closed[0])status.setText("Status model tidak tersedia. Coba unduh kembali.");});
        download.setOnClickListener(v->{if(downloading[0])return;downloading[0]=true;download.setEnabled(false);status.setText("Mengunduh model…");engine.download().addOnSuccessListener(unused->{if(closed[0])return;downloading[0]=false;download.setEnabled(true);check.run();}).addOnFailureListener(e->{if(closed[0])return;downloading[0]=false;download.setEnabled(true);status.setText("Unduhan gagal. Periksa koneksi, lalu coba lagi.");});});
        close.setOnClickListener(v->dialog.dismiss());undo.setOnClickListener(v->last[0].undoPending());
        trash.setOnClickListener(v->confirmDelete(context,editing,()->{if(editing)deleted.run();dialog.dismiss();}));
        save.setOnClickListener(v->{if(!title.canSave()||!body.canSave()){status.setText("Tunggu pengenalan. Goresan belum disimpan.");return;}String name=title.text().replace('\n',' ').trim();if(name.isEmpty()){status.setText("Judul catatan belum diisi.");return;}accepted.accept(category[0],name,body.text());dialog.dismiss();});
        dialog.setOnDismissListener(d->{closed[0]=true;title.close();body.close();engine.close();});dialog.show();
        Window window=dialog.getWindow();if(window!=null){window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);window.setLayout(Math.round(m.widthPixels*346.8f/960f),Math.round(m.heightPixels*408.5f/600f));WindowManager.LayoutParams params=window.getAttributes();params.x=Math.round(m.widthPixels*(960f-873.3f+10.2f)/960f);params.y=Math.round(m.heightPixels*10.95f/600f);window.setAttributes(params);}
        check.run();
    }
    private static void confirmDelete(Context c,boolean existing,Runnable action){
        float density=c.getResources().getDisplayMetrics().density;int row=(int)(36*density);
        LinearLayout panel=new LinearLayout(c);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(2,0,3,3);panel.setBackground(new AgendaPanelBackground(c.getResources(),36));
        TextView heading=label(c,"Hapus catatan?",row*.65f);heading.setPadding(6,0,0,0);heading.setGravity(Gravity.CENTER_VERTICAL);panel.addView(heading,new LinearLayout.LayoutParams(-1,row));
        TextView message=label(c,existing?"Catatan ini akan dihapus.":"Buang catatan yang belum disimpan?",row*.5f);message.setPadding(6,0,0,0);message.setGravity(Gravity.CENTER_VERTICAL);panel.addView(message,new LinearLayout.LayoutParams(-1,row));
        LinearLayout actions=new LinearLayout(c);Button cancel=button(c,"Batal",row),remove=button(c,"Hapus",row);actions.addView(cancel,new LinearLayout.LayoutParams(0,row,1));actions.addView(remove,new LinearLayout.LayoutParams(0,row,1));panel.addView(actions);
        AlertDialog confirm=new AlertDialog.Builder(c).create();confirm.setView(panel,0,0,0,0);cancel.setOnClickListener(v->confirm.dismiss());remove.setOnClickListener(v->{confirm.dismiss();action.run();});confirm.show();if(confirm.getWindow()!=null)confirm.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
    }
    private static TextView label(Context c,String text,float px){TextView v=new TextView(c);v.setText(text);v.setTextColor(0xff1b1b1b);v.setTextSize(TypedValue.COMPLEX_UNIT_PX,px);v.setTypeface(LauncherFonts.load(c));v.setSingleLine(true);return v;}
    private static Button button(Context c,String text,int row){Button v=new Button(c);v.setText(text);v.setAllCaps(false);v.setTextColor(0xff1b1b1b);v.setTypeface(LauncherFonts.load(c));v.setTextSize(TypedValue.COMPLEX_UNIT_PX,row*.65f);v.setPadding(0,0,0,0);v.setMinWidth(0);v.setMinimumWidth(0);v.setMinHeight(0);v.setMinimumHeight(0);GradientDrawable bg=new GradientDrawable();bg.setColor(Color.TRANSPARENT);bg.setStroke(1,0xff1b1b1b);v.setBackground(bg);return v;}
}
