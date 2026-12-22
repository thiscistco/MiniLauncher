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
        final HandwritingRecognizer engine;
        try {engine=new HandwritingRecognizer();}
        catch(Exception e){new AlertDialog.Builder(context).setMessage("Pengenalan tulisan tidak tersedia di perangkat ini.").setPositiveButton("Tutup",null).show();return;}
        LinearLayout layout=new LinearLayout(context);layout.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(12*context.getResources().getDisplayMetrics().density);
        layout.setPadding(pad,pad,pad,pad);
        TextView status=new TextView(context);status.setTextColor(Color.BLACK);status.setText("Memeriksa model bahasa Indonesia…");layout.addView(status);
        TextView result=new TextView(context);result.setTextColor(Color.BLACK);result.setTextSize(20);result.setText(initial);layout.addView(result);
        InkPadView ink=new InkPadView(context);layout.addView(ink,new LinearLayout.LayoutParams(-1,(int)(120*context.getResources().getDisplayMetrics().density)));
        LinearLayout controls=new LinearLayout(context);layout.addView(controls);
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
            use.setOnClickListener(v->{if(busy[0])return;if(ink.hasInk()){status.setText("Ubah tulisan ke teks atau hapus goresan sebelum menggunakan hasil.");return;}accepted.accept(result.getText().toString());dialog.dismiss();});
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
        dialog.show();check.run();
    }
}
