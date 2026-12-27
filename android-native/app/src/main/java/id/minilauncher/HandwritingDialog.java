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
        showInternal(context,title,initial,accepted,null,0,false,null);
    }
    static void showWithin(Context context,String title,String initial,Consumer<AlertDialog> bound,Consumer<String> accepted){showInternal(context,title,initial,accepted,null,0,false,bound);}
    static void showAgenda(Context context,java.util.function.BiConsumer<Integer,String> accepted) {
        showInternal(context,"Tambah agenda / to do list","",null,accepted,0,true,null);
    }
    static void editAgenda(Context context,int category,String initial,java.util.function.BiConsumer<Integer,String> accepted) {
        showInternal(context,"Edit judul",initial,null,accepted,category,true,null);
    }
    static void showNote(Context context,String title,String body,int category,boolean editing,LinedAgendaDialog.Save save,Runnable delete) {
        try {LinedAgendaDialog.show(context,title,body,category,editing,new HandwritingRecognizer(),save,delete);}
        catch(Exception e){new AlertDialog.Builder(context).setMessage("Pengenalan tulisan tidak tersedia di perangkat ini.").setPositiveButton("Tutup",null).show();}
    }
    static void showSchedule(Context context,String location,String initial,Consumer<String> accepted) {
        showInternal(context,location,initial,accepted,null,0,true,null);
    }
    private static void showInternal(Context context,String title,String initial,Consumer<String> accepted,java.util.function.BiConsumer<Integer,String> agendaAccepted,int selectedCategory,boolean panelMode,Consumer<AlertDialog> bound) {
        final HandwritingRecognizer engine;
        try {engine=new HandwritingRecognizer();}
        catch(Exception e){AlertDialog problem=new AlertDialog.Builder(context).setMessage("Pengenalan tulisan tidak tersedia di perangkat ini.").setPositiveButton("Tutup",null).show();if(bound!=null)bound.accept(problem);return;}
        if(agendaAccepted!=null){LinedAgendaDialog.show(context,initial,"",selectedCategory,title.startsWith("Edit"),engine,(category,name,body)->agendaAccepted.accept(category,name),()->{});return;}
        LinearLayout layout=new LinearLayout(context);layout.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(12*context.getResources().getDisplayMetrics().density);
        layout.setPadding(pad,pad,pad,pad);
        android.widget.RadioGroup choices=new android.widget.RadioGroup(context);
        if(agendaAccepted!=null) {
            choices.setOrientation(android.widget.RadioGroup.VERTICAL);
            android.widget.RadioButton agenda=new android.widget.RadioButton(context);agenda.setText("Agenda");agenda.setTextColor(Color.BLACK);agenda.setButtonDrawable(new AgendaRadioDrawable(context.getResources()));agenda.setId(View.generateViewId());styleAgendaChoice(context,agenda);choices.addView(agenda);
            android.widget.RadioButton todo=new android.widget.RadioButton(context);todo.setText("To Do List");todo.setTextColor(Color.BLACK);todo.setButtonDrawable(new AgendaRadioDrawable(context.getResources()));todo.setId(View.generateViewId());styleAgendaChoice(context,todo);choices.addView(todo);
            choices.check(selectedCategory==1?todo.getId():agenda.getId());layout.addView(choices);
        }
        if(panelMode && agendaAccepted==null) {TextView location=new TextView(context);location.setText(title);location.setTextColor(Color.BLACK);location.setTypeface(LauncherFonts.load(context));location.setTextSize(17);layout.addView(location);}
        TextView status=new TextView(context);status.setTextColor(Color.BLACK);status.setText("Memeriksa model bahasa Indonesia…");layout.addView(status);
        TextView result=agendaAccepted!=null?new StrikeTextView(context):new TextView(context);result.setTextColor(Color.BLACK);result.setTextSize(20);result.setText(initial);layout.addView(result);
        InkPadView ink=new InkPadView(context);layout.addView(ink,new LinearLayout.LayoutParams(-1,(int)(120*context.getResources().getDisplayMetrics().density)));
        android.widget.HorizontalScrollView controlsScroll=new android.widget.HorizontalScrollView(context);layout.addView(controlsScroll);
        LinearLayout controls=new LinearLayout(context);controlsScroll.addView(controls);
        Button download=new Button(context);download.setText("Unduh model");controls.addView(download);
        Button undo=new Button(context);undo.setText("Urungkan");controls.addView(undo);
        Button clear=new Button(context);clear.setText("Hapus");controls.addView(clear);
        Button convert=new Button(context);convert.setText("Ubah ke teks");controls.addView(convert);
        final boolean[] ready={false},busy={false},closed={false};
        final String[] base={initial};final int[] recognizedRevision={ink.revision()};
        final Runnable[] recognizeLive={null},scheduleLive={null};
        if(agendaAccepted!=null) {
            convert.setText("Coba lagi");convert.setVisibility(View.GONE);
            recognizeLive[0]=()->{
                if(closed[0] || !ready[0] || busy[0] || ink.isDrawing() || !ink.hasInk())return;
                int requested=ink.revision();busy[0]=true;status.setText("Mengenali tulisan…");
                engine.recognize(ink.ink()).addOnSuccessListener(recognition->{
                    if(closed[0])return;busy[0]=false;
                    if(requested!=ink.revision() || ink.isDrawing()){scheduleLive[0].run();return;}
                    if(recognition.getCandidates().isEmpty()){convert.setVisibility(View.VISIBLE);status.setText("Tulisan belum dikenali; goresan tetap ada. Coba lagi.");return;}
                    String next=recognition.getCandidates().get(0).getText().trim();
                    result.setText(base[0].isEmpty()?next:next.isEmpty()?base[0]:base[0]+" "+next);
                    base[0]=result.getText().toString();ink.clearInk();recognizedRevision[0]=ink.revision();convert.setVisibility(View.GONE);
                    status.setText("Lanjutkan menulis, atau garis huruf pada teks untuk menghapus.");
                }).addOnFailureListener(e->{
                    if(closed[0])return;busy[0]=false;
                    if(requested!=ink.revision()){scheduleLive[0].run();return;}
                    convert.setVisibility(View.VISIBLE);status.setText("Pengenalan gagal; goresan tetap ada. Coba lagi.");
                });
            };
            scheduleLive[0]=()->{
                ink.removeCallbacks(recognizeLive[0]);
                if(closed[0])return;
                if(!ink.isDrawing() && !ink.hasInk()){result.setText(base[0]);recognizedRevision[0]=ink.revision();return;}
                if(ready[0] && !ink.isDrawing())ink.postDelayed(recognizeLive[0],700);
            };
            ink.setOnInkChangedListener(()->scheduleLive[0].run());
            ((StrikeTextView)result).onStrike(()->!busy[0]&&!ink.isDrawing()&&recognizedRevision[0]==ink.revision(),value->{
                base[0]=value;result.setText(value);ink.clearInk();recognizedRevision[0]=ink.revision();
                status.setText("Huruf yang digaris dihapus. Lanjutkan menulis.");
            });
        }
        final Button panelUse;
        AlertDialog dialog;
        if(!panelMode) {
            panelUse=null;
            View content=layout;if(bound!=null){android.widget.ScrollView scroller=new android.widget.ScrollView(context);scroller.addView(layout);content=scroller;}
            dialog=new AlertDialog.Builder(context).setTitle(title).setView(content)
                    .setNegativeButton("Batal",null).setPositiveButton("Gunakan",null).create();
        } else {
            float density=context.getResources().getDisplayMetrics().density;
            int row=(int)(32*density), inset=(int)(4*density);
            LinearLayout panel=new LinearLayout(context);panel.setOrientation(LinearLayout.VERTICAL);
            panel.setPadding(0,0,inset,inset);panel.setBackground(new AgendaPanelBackground(context.getResources(),32));
            LinearLayout heading=new LinearLayout(context);heading.setGravity(android.view.Gravity.CENTER_VERTICAL);
            TextView label=new TextView(context);label.setText(agendaAccepted==null?"EDIT JADWAL":title.startsWith("Edit")?"EDIT AGENDA":"TAMBAH AGENDA");label.setTextColor(0xff1b1b1b);
            label.setTypeface(LauncherFonts.load(context));label.setTextSize(22);label.setPadding(inset,0,0,0);
            heading.addView(label,new LinearLayout.LayoutParams(0,row,1));
            Button close=new Button(context);stylePanelButton(context,close,"×");heading.addView(close,new LinearLayout.LayoutParams(row,row));
            panel.addView(heading,new LinearLayout.LayoutParams(-1,row));
            android.widget.ScrollView scroll=new android.widget.ScrollView(context);scroll.setFillViewport(false);
            status.setTypeface(LauncherFonts.load(context));result.setTypeface(LauncherFonts.load(context));
            layout.setPadding(inset,inset,inset,inset);scroll.addView(layout);panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
            LinearLayout actions=new LinearLayout(context);actions.setOrientation(LinearLayout.HORIZONTAL);
            Button cancel=new Button(context);stylePanelButton(context,cancel,"Batal");actions.addView(cancel,new LinearLayout.LayoutParams(0,row,1));
            panelUse=new Button(context);stylePanelButton(context,panelUse,"Gunakan");actions.addView(panelUse,new LinearLayout.LayoutParams(0,row,1));
            panel.addView(actions,new LinearLayout.LayoutParams(-1,row));
            ink.setBackground(new AgendaPanelBackground(context.getResources(),0));
            for(Button button:new Button[]{download,undo,clear,convert})stylePanelButton(context,button,button.getText().toString());
            dialog=new AlertDialog.Builder(context).create();dialog.setView(panel,0,0,0,0);
            close.setOnClickListener(v->dialog.dismiss());cancel.setOnClickListener(v->dialog.dismiss());
        }
        dialog.setOnDismissListener(d->{closed[0]=true;if(recognizeLive[0]!=null)ink.removeCallbacks(recognizeLive[0]);engine.close();});
        dialog.setOnShowListener(d->{
            Button use=panelUse!=null?panelUse:dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            use.setOnClickListener(v->{if(busy[0]||ink.isDrawing()){status.setText("Tunggu hingga tulisan selesai dikenali.");return;}if(agendaAccepted!=null && ink.hasInk() && recognizedRevision[0]!=ink.revision()){status.setText("Tulisan belum dikenali; coba lagi atau unduh model.");return;}if(agendaAccepted==null && ink.hasInk()){status.setText("Ubah tulisan ke teks atau hapus goresan sebelum menggunakan hasil.");return;}String value=result.getText().toString().trim();if(agendaAccepted!=null && value.isEmpty()){status.setText("Judul belum diisi.");return;}if(agendaAccepted!=null)agendaAccepted.accept(choices.indexOfChild(choices.findViewById(choices.getCheckedRadioButtonId())),value);else accepted.accept(value);dialog.dismiss();});
        });
        Runnable check=()->engine.isDownloaded().addOnSuccessListener(available->{if(closed[0])return;ready[0]=available;download.setVisibility(available?View.GONE:View.VISIBLE);status.setText(available?(agendaAccepted!=null?"Tulis dengan M-Pen; teks muncul otomatis.":"Tulis dengan M-Pen, lalu pilih Ubah ke teks."):"Unduh model bahasa Indonesia sekali (sekitar 20 MB). Pengenalan selanjutnya offline.");if(available && agendaAccepted!=null)scheduleLive[0].run();})
                .addOnFailureListener(e->{if(!closed[0])status.setText("Status model tidak tersedia. Coba unduh kembali.");});
        download.setOnClickListener(v->{if(busy[0])return;busy[0]=true;status.setText("Mengunduh model…");download.setEnabled(false);
            engine.download().addOnSuccessListener(unused->{if(closed[0])return;busy[0]=false;download.setEnabled(true);check.run();})
                    .addOnFailureListener(e->{if(closed[0])return;busy[0]=false;download.setEnabled(true);status.setText("Unduhan gagal. Periksa koneksi atau dukungan perangkat, lalu coba lagi.");});});
        undo.setOnClickListener(v->{if(!busy[0])ink.undo();});
        clear.setOnClickListener(v->{if(!busy[0]){if(agendaAccepted!=null)base[0]="";ink.clearInk();result.setText("");}});
        convert.setOnClickListener(v->{
            if(agendaAccepted!=null){if(!busy[0]&&ready[0])recognizeLive[0].run();return;}
            if(busy[0])return;if(!ready[0]){status.setText("Model belum tersedia; unduh dahulu.");return;}
            if(!ink.hasInk()){status.setText("Belum ada tulisan M-Pen.");return;}
            busy[0]=true;status.setText("Mengenali tulisan…");
            engine.recognize(ink.ink()).addOnSuccessListener(recognition->{if(closed[0])return;busy[0]=false;
                if(recognition.getCandidates().isEmpty()){status.setText("Tulisan belum dikenali; goresan tetap ada. Coba lagi.");return;}
                result.setText(recognition.getCandidates().get(0).getText());ink.clearInk();status.setText("Periksa hasil. Tulis ulang jika perlu, lalu pilih Gunakan.");
            }).addOnFailureListener(e->{if(closed[0])return;busy[0]=false;status.setText("Pengenalan gagal; goresan tetap ada. Coba lagi.");});
        });
        dialog.show();
        if(bound!=null)bound.accept(dialog);
        if(panelMode && dialog.getWindow()!=null) {
            android.view.Window window=dialog.getWindow();
            window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setGravity(android.view.Gravity.RIGHT | android.view.Gravity.CENTER_VERTICAL);
            android.util.DisplayMetrics metrics=context.getResources().getDisplayMetrics();
            window.setLayout((int)(metrics.widthPixels*.35f),(int)(metrics.heightPixels*.65f));
            android.view.WindowManager.LayoutParams params=window.getAttributes();params.x=(int)(metrics.widthPixels*.11f);window.setAttributes(params);
        }
        check.run();
    }
    private static void stylePanelButton(Context context,Button button,String label) {
        button.setText(label);button.setAllCaps(false);button.setTextColor(0xff1b1b1b);button.setTypeface(LauncherFonts.load(context));
        button.setTextSize(16);button.setPadding(3,0,3,0);button.setMinWidth(0);button.setMinimumWidth(0);button.setMinHeight(0);button.setMinimumHeight(0);
        android.graphics.drawable.GradientDrawable shape=new android.graphics.drawable.GradientDrawable();shape.setColor(Color.TRANSPARENT);shape.setStroke(Math.max(1,(int)context.getResources().getDisplayMetrics().density),0xff1b1b1b);button.setBackground(shape);
    }
    private static void styleAgendaChoice(Context context,android.widget.RadioButton choice) {
        choice.setTextColor(0xff1b1b1b);choice.setTypeface(LauncherFonts.load(context));choice.setTextSize(17);
        choice.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);choice.setTextDirection(View.TEXT_DIRECTION_LTR);
        choice.setGravity(android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.LEFT);
        choice.setMinHeight((int)(32*context.getResources().getDisplayMetrics().density));
        android.graphics.drawable.GradientDrawable shape=new android.graphics.drawable.GradientDrawable();shape.setColor(Color.TRANSPARENT);shape.setStroke(Math.max(1,(int)context.getResources().getDisplayMetrics().density),0xff1b1b1b);choice.setBackground(shape);
    }
}
