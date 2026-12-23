package id.minilauncher;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.Consumer;

/** Explicit model setup and confirmation; never relies on a soft keyboard. */
final class HandwritingDialog {
    static void show(Context context,String title,String initial,Consumer<String> accepted) {
        showInternal(context,title,initial,accepted,null,0);
    }
    static void showAgenda(Context context,java.util.function.BiConsumer<Integer,String> accepted) {
        showInternal(context,"Tambah agenda / to do list","",null,accepted,0);
    }
    static void editAgenda(Context context,int category,String initial,java.util.function.BiConsumer<Integer,String> accepted) {
        showInternal(context,"Edit judul",initial,null,accepted,category);
    }
    private static void showInternal(Context context,String title,String initial,Consumer<String> accepted,java.util.function.BiConsumer<Integer,String> agendaAccepted,int selectedCategory) {
        final HandwritingRecognizer engine;
        try {engine=new HandwritingRecognizer();}
        catch(Exception e){new AlertDialog.Builder(context).setMessage("Pengenalan tulisan tidak tersedia di perangkat ini.").setPositiveButton("Tutup",null).show();return;}
        LinearLayout layout=new LinearLayout(context);layout.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(12*context.getResources().getDisplayMetrics().density);
        layout.setPadding(pad,pad,pad,pad);
        android.widget.RadioGroup choices=new android.widget.RadioGroup(context);
        if(agendaAccepted!=null) {
            choices.setOrientation(android.widget.RadioGroup.HORIZONTAL);
            android.widget.RadioButton agenda=new android.widget.RadioButton(context);agenda.setText("Agenda");agenda.setTextColor(Color.BLACK);agenda.setButtonDrawable(new AgendaRadioDrawable(context.getResources()));agenda.setId(View.generateViewId());choices.addView(agenda);
            android.widget.RadioButton todo=new android.widget.RadioButton(context);todo.setText("To Do List");todo.setTextColor(Color.BLACK);todo.setButtonDrawable(new AgendaRadioDrawable(context.getResources()));todo.setId(View.generateViewId());choices.addView(todo);
            choices.check(selectedCategory==1?todo.getId():agenda.getId());layout.addView(choices);
        }
        TextView status=new TextView(context);status.setTextColor(Color.BLACK);status.setText("Memeriksa model bahasa Indonesia…");layout.addView(status);
        TextView result=new TextView(context);result.setTextColor(Color.BLACK);result.setTextSize(20);result.setText(initial);layout.addView(result);
        InkPadView ink=new InkPadView(context);layout.addView(ink,new LinearLayout.LayoutParams(-1,(int)(120*context.getResources().getDisplayMetrics().density)));
        android.widget.HorizontalScrollView controlsScroll=new android.widget.HorizontalScrollView(context);layout.addView(controlsScroll);
        LinearLayout controls=new LinearLayout(context);controlsScroll.addView(controls);
        Button download=new Button(context);download.setText("Unduh model");controls.addView(download);
        Button undo=new Button(context);undo.setText("Urungkan");controls.addView(undo);
        Button clear=new Button(context);clear.setText("Hapus");controls.addView(clear);
        Button convert=new Button(context);convert.setText("Ubah ke teks");controls.addView(convert);
        final boolean[] ready={false},busy={false},closed={false};
        AlertDialog dialog=new AlertDialog.Builder(context).setTitle(title).setView(layout)
                .setNegativeButton("Batal",null).setPositiveButton("Gunakan",null).create();
        dialog.setOnDismissListener(d->{closed[0]=true;engine.close();});
        dialog.setOnShowListener(d->{
            Button use=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            use.setOnClickListener(v->{if(busy[0])return;if(ink.hasInk()){status.setText("Ubah tulisan ke teks atau hapus goresan sebelum menggunakan hasil.");return;}String value=result.getText().toString().trim();if(agendaAccepted!=null && value.isEmpty()){status.setText("Judul belum diisi.");return;}if(agendaAccepted!=null)agendaAccepted.accept(choices.indexOfChild(choices.findViewById(choices.getCheckedRadioButtonId())),value);else accepted.accept(value);dialog.dismiss();});
        });
        Runnable check=()->engine.isDownloaded().addOnSuccessListener(available->{if(closed[0])return;ready[0]=available;download.setVisibility(available?View.GONE:View.VISIBLE);status.setText(available?"Tulis dengan M-Pen, lalu pilih Ubah ke teks.":"Unduh model bahasa Indonesia sekali (sekitar 20 MB). Pengenalan selanjutnya offline.");})
                .addOnFailureListener(e->{if(!closed[0])status.setText("Status model tidak tersedia. Coba unduh kembali.");});
        download.setOnClickListener(v->{if(busy[0])return;busy[0]=true;status.setText("Mengunduh model…");download.setEnabled(false);
            engine.download().addOnSuccessListener(unused->{if(closed[0])return;busy[0]=false;download.setEnabled(true);check.run();})
                    .addOnFailureListener(e->{if(closed[0])return;busy[0]=false;download.setEnabled(true);status.setText("Unduhan gagal. Periksa koneksi atau dukungan perangkat, lalu coba lagi.");});});
        undo.setOnClickListener(v->{if(!busy[0])ink.undo();});
        clear.setOnClickListener(v->{if(!busy[0]){ink.clearInk();result.setText("");}});
        convert.setOnClickListener(v->{
            if(busy[0])return;if(!ready[0]){status.setText("Model belum tersedia; unduh dahulu.");return;}
            if(!ink.hasInk()){status.setText("Belum ada tulisan M-Pen.");return;}
            busy[0]=true;status.setText("Mengenali tulisan…");
            engine.recognize(ink.ink()).addOnSuccessListener(recognition->{if(closed[0])return;busy[0]=false;
                if(recognition.getCandidates().isEmpty()){status.setText("Tulisan belum dikenali; goresan tetap ada. Coba lagi.");return;}
                result.setText(recognition.getCandidates().get(0).getText());ink.clearInk();status.setText("Periksa hasil. Tulis ulang jika perlu, lalu pilih Gunakan.");
            }).addOnFailureListener(e->{if(closed[0])return;busy[0]=false;status.setText("Pengenalan gagal; goresan tetap ada. Coba lagi.");});
        });
        dialog.show();
        if(agendaAccepted!=null && dialog.getWindow()!=null) {
            android.view.Window window=dialog.getWindow();
            window.setGravity(android.view.Gravity.RIGHT | android.view.Gravity.CENTER_VERTICAL);
            android.util.DisplayMetrics metrics=context.getResources().getDisplayMetrics();
            window.setLayout((int)(metrics.widthPixels*.42f),android.view.WindowManager.LayoutParams.WRAP_CONTENT);
            android.view.WindowManager.LayoutParams params=window.getAttributes();params.x=(int)(metrics.widthPixels*.055f);window.setAttributes(params);
        }
        check.run();
    }
}
