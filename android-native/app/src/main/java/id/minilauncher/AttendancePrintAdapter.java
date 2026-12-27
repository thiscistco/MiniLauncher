package id.minilauncher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.pdf.PrintedPdfDocument;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Two-page numerical attendance printout; printer/system controls actual paper and PDF output. */
final class AttendancePrintAdapter extends PrintDocumentAdapter {
    private final Context context;private final AttendancePrintPlan plan;private PrintAttributes attributes;
    AttendancePrintAdapter(Context context,AttendancePrintPlan plan){this.context=context;this.plan=plan;}
    @Override public void onLayout(PrintAttributes oldAttrs,PrintAttributes newAttrs,CancellationSignal cancel,LayoutResultCallback callback,Bundle extras){if(cancel.isCanceled()){callback.onLayoutCancelled();return;}attributes=newAttrs;callback.onLayoutFinished(new PrintDocumentInfo.Builder("daftar-hadir.pdf").setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(2).build(),!newAttrs.equals(oldAttrs));}
    private static boolean requested(int page,PageRange[] ranges){for(PageRange r:ranges)if(page>=r.getStart()&&page<=r.getEnd())return true;return false;}
    @Override public void onWrite(PageRange[] ranges,ParcelFileDescriptor destination,CancellationSignal cancel,WriteResultCallback callback){
        if(attributes==null){callback.onWriteFailed("Pengaturan cetak belum tersedia.");return;}PrintedPdfDocument document=new PrintedPdfDocument(context,attributes);List<PageRange> written=new ArrayList<>();
        try{for(int page=0;page<2;page++){if(cancel.isCanceled()){callback.onWriteCancelled();return;}if(!requested(page,ranges))continue;PdfDocument.Page sheet=document.startPage(page);draw(sheet.getCanvas(),sheet.getInfo().getContentRect(),page,cancel);document.finishPage(sheet);written.add(new PageRange(page,page));}
            if(cancel.isCanceled()){callback.onWriteCancelled();return;}try(FileOutputStream out=new FileOutputStream(destination.getFileDescriptor())){document.writeTo(out);}if(cancel.isCanceled())callback.onWriteCancelled();else callback.onWriteFinished(written.toArray(new PageRange[0]));
        }catch(IOException|RuntimeException e){if(cancel.isCanceled())callback.onWriteCancelled();else callback.onWriteFailed("Dokumen absen tidak dapat dibuat.");}finally{document.close();try{destination.close();}catch(IOException ignored){}}
    }
    private static void fit(Canvas c,Paint paint,String text,float left,float top,float width,float height,boolean center){
        if(text==null||text.isEmpty()||width<=2||height<=2)return;String safe=text.replace('\n',' ').replace('\r',' ');paint.setTextSize(Math.min(8f,height*.55f));paint.setTextScaleX(1f);float actual=paint.measureText(safe);if(actual>width-4)paint.setTextScaleX(Math.max(.001f,(width-4)/actual));float x=center?left+(width-paint.measureText(safe))/2:left+2;float y=top+(height-(paint.ascent()+paint.descent()))/2;c.save();c.clipRect(left,top,left+width,top+height);c.drawText(safe,x,y,paint);c.restore();paint.setTextScaleX(1f);
    }
    void draw(Canvas canvas,Rect box,int page,CancellationSignal cancel){
        float x=box.left,y=box.top,w=box.width(),h=box.height();Paint line=new Paint(Paint.ANTI_ALIAS_FLAG),text=new Paint(Paint.ANTI_ALIAS_FLAG);line.setColor(Color.DKGRAY);line.setStrokeWidth(.4f);text.setColor(Color.BLACK);
        fit(canvas,text,"Daftar hadir — "+plan.className+" — "+plan.periodName,x,y,w,15,false);fit(canvas,text,"Halaman "+(page+1)+"/2 · H hadir · I izin · S sakit · A alfa · kosong belum dicatat",x,y+15,w,12,false);
        float tableTop=y+29,tableHeight=Math.max(1,h-31),rowHeight=tableHeight/(Math.max(36,plan.students.size())+1),number=w*.04f,nisn=w*.13f,name=w*.24f,sex=w*.04f,base=page==0?number+nisn+name+sex:0;int start=plan.first(page),end=plan.last(page),columns=end-start+1;float meetingWidth=(w-base)/columns;
        canvas.drawRect(x,tableTop,x+w,tableTop+tableHeight,line);line.setColor(Color.WHITE);canvas.drawRect(x+.5f,tableTop+.5f,x+w-.5f,tableTop+tableHeight-.5f,line);line.setColor(Color.DKGRAY);
        float[] borders=page==0?new float[]{x,x+number,x+number+nisn,x+number+nisn+name,x+base}:new float[]{x};for(float border:borders)canvas.drawLine(border,tableTop,border,tableTop+tableHeight,line);for(int n=1;n<=columns;n++){float xx=x+base+meetingWidth*n;canvas.drawLine(xx,tableTop,xx,tableTop+tableHeight,line);}for(int n=0;n<=Math.max(36,plan.students.size())+1;n++){float yy=tableTop+rowHeight*n;canvas.drawLine(x,yy,x+w,yy,line);}
        if(page==0){fit(canvas,text,"No",x,tableTop,number,rowHeight,true);fit(canvas,text,"NISN",x+number,tableTop,nisn,rowHeight,true);fit(canvas,text,"Nama",x+number+nisn,tableTop,name,rowHeight,true);fit(canvas,text,"L/P",x+number+nisn+name,tableTop,sex,rowHeight,true);}for(int n=start;n<=end;n++)fit(canvas,text,Integer.toString(n),x+base+(n-start)*meetingWidth,tableTop,meetingWidth,rowHeight,true);
        for(int i=0;i<plan.students.size();i++){if(cancel.isCanceled())return;AttendancePrintPlan.Student s=plan.students.get(i);float yy=tableTop+(i+1)*rowHeight;if(page==0){fit(canvas,text,s.number,x,yy,number,rowHeight,true);fit(canvas,text,s.nisn,x+number,yy,nisn,rowHeight,false);fit(canvas,text,s.name,x+number+nisn,yy,name,rowHeight,false);fit(canvas,text,s.sex,x+number+nisn+name,yy,sex,rowHeight,true);}for(int n=start;n<=end;n++)fit(canvas,text,s.marks.get(n-1),x+base+(n-start)*meetingWidth,yy,meetingWidth,rowHeight,true);}
    }
}
