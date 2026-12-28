package id.minilauncher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import com.google.mlkit.vision.digitalink.recognition.Ink;
import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** A ruled writing surface. Strokes are recognized and committed per ruled line. */
final class LinedAgendaView extends View {
    interface Recognizer {void recognize(Ink ink,Consumer<String> success,Consumer<Exception> failure);}
    private static final class Row {
        String text="";final List<Ink.Stroke> strokes=new ArrayList<>();final List<Path> paths=new ArrayList<>();int revision;
    }
    private final List<Row> rows=new ArrayList<>();
    private final List<List<String>> history=new ArrayList<>();
    private final boolean titleField;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float cell, columnWidth, rowHeight;
    private Recognizer recognizer;
    private Consumer<String> status=s->{};
    private boolean ready,busy,closed,drawing,failed,bullets,selectionActive;
    private int selectedLine;private Runnable changeListener=()->{};
    private int activeRow=-1,requestRow=-1,requestRevision;
    private Ink.Stroke.Builder stroke;private Path path;
    private float startX,startY,lastX,lastY,minY,maxY;
    private int stylusId=-1;
    private final Runnable runPending=this::recognizeNext;
    LinedAgendaView(Context context,String initial){
        this(context,initial,2);
    }
    LinedAgendaView(Context context,String initial,int cells){this(context,initial,cells,10.2f*context.getResources().getDisplayMetrics().widthPixels/960f,9.5f*context.getResources().getDisplayMetrics().heightPixels/600f);}
    LinedAgendaView(Context context,String initial,int cells,float columnWidth,float cell){this(context,initial,cells,columnWidth,cell,cells==3);}
    LinedAgendaView(Context context,String initial,int cells,float columnWidth,float cell,boolean isTitle){
        super(context);titleField=isTitle;
        this.cell=Math.max(1,cell);this.columnWidth=Math.max(1,columnWidth);rowHeight=cells*this.cell;setLayerType(View.LAYER_TYPE_SOFTWARE,null);
        for(String line:initial.split("\\n",-1)){Row row=new Row();row.text=line;rows.add(row);}
        setContentDescription("Area tulisan agenda bergaris. Tulis pada baris; garis huruf untuk menghapus.");setFocusable(true);
    }
    void setChangeListener(Runnable listener){changeListener=listener==null?()->{}:listener;}
    void setSelectionActive(boolean active){selectionActive=active;invalidate();}
    int selectedLine(){return selectedLine;}
    String selectedText(){return row(selectedLine).text;}
    boolean setSelectedText(String value){if(!canSave())return false;Row current=row(selectedLine);String next=value==null?"":value.replace('\n',' ');if(next.equals(current.text))return true;remember();current.text=next;current.revision++;invalidate();changeListener.run();return true;}
    boolean selectNextLine(){int max=Math.max(0,(int)Math.ceil(getHeight()/rowHeight)-1);if(selectedLine>=max)return false;selectedLine++;row(selectedLine);invalidate();changeListener.run();return true;}
    void selectFirstLine(){selectedLine=0;row(0);invalidate();changeListener.run();}
    private void selectLine(float y){int max=Math.max(0,(int)Math.ceil(getHeight()/rowHeight)-1);selectedLine=Math.min(max,Math.max(0,(int)(Math.max(0,y)/rowHeight)));row(selectedLine);invalidate();changeListener.run();}
    void setBullets(boolean value){bullets=value;invalidate();}
    void configure(Recognizer recognizer,Consumer<String> status){this.recognizer=recognizer;this.status=status;}
    void setModelReady(boolean ready){this.ready=ready;if(ready)schedule();changeListener.run();}
    private Row row(int i){while(rows.size()<=i)rows.add(new Row());return rows.get(i);}
    boolean canSave(){if(drawing||busy||failed)return false;for(Row r:rows)if(!r.strokes.isEmpty())return false;return true;}
    String text(){int last=rows.size()-1;while(last>=0&&rows.get(last).text.isEmpty())last--;StringBuilder b=new StringBuilder();for(int i=0;i<=last;i++){if(i>0)b.append('\n');b.append(rows.get(i).text);}return b.toString();}
    void close(){closed=true;removeCallbacks(runPending);}
    void retry(){failed=false;schedule();}
    private void remember(){List<String> snapshot=new ArrayList<>();for(Row r:rows)snapshot.add(r.text);history.add(snapshot);if(history.size()>100)history.remove(0);}
    void undoPending(){if(busy||drawing)return;for(int i=rows.size()-1;i>=0;i--){Row r=rows.get(i);if(!r.strokes.isEmpty()){r.strokes.remove(r.strokes.size()-1);r.paths.remove(r.paths.size()-1);r.revision++;failed=false;invalidate();changeListener.run();schedule();return;}}if(!history.isEmpty()){List<String> previous=history.remove(history.size()-1);for(int i=0;i<rows.size();i++){rows.get(i).text=i<previous.size()?previous.get(i):"";rows.get(i).revision++;}invalidate();changeListener.run();}}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);float width=getWidth(),height=getHeight();paint.setStyle(Paint.Style.FILL);paint.setColor(0xfff2f2f2);c.drawRect(0,0,width,height,paint);
        if(selectionActive){paint.setColor(0x33cccccc);c.drawRect(0,selectedLine*rowHeight,width,(selectedLine+1)*rowHeight,paint);}
        paint.setColor(0x40808080);paint.setStrokeWidth(.5f*columnWidth/10.2f);
        for(float x=0;x<width;x+=columnWidth)c.drawLine(x,0,x,height,paint);
        paint.setStrokeWidth(.5f*cell/9.5f);for(float y=0;y<height;y+=cell)c.drawLine(0,y,width,y,paint);
        paint.setColor(0xff1b1b1b);paint.setStrokeWidth(Math.max(.5f,cell*.07f));
        for(float y=rowHeight;y<height;y+=rowHeight)c.drawLine(0,y,width,y,paint);
        paint.setTypeface(LauncherFonts.load(getContext()));paint.setTextSize(rowHeight*.88f);paint.setStyle(Paint.Style.FILL);
        if(titleField && text().isEmpty() && canSave()){paint.setColor(0xff888888);c.drawText("Judul catatan",cell*.35f,rowHeight*.7f,paint);paint.setColor(0xff1b1b1b);}
        for(int i=0;i<rows.size()&&i*rowHeight<height;i++){
            Row r=rows.get(i);float baseline=(i+1)*rowHeight-rowHeight*.16f;
            c.save();c.clipRect(2,i*rowHeight,width-2,(i+1)*rowHeight);if(bullets && !r.text.trim().isEmpty())c.drawText("•",cell*.35f,baseline,paint);c.drawText(r.text,cell*.35f+(bullets?columnWidth*1.5f:0),baseline,paint);c.restore();
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1,rowHeight*.09f));paint.setStrokeCap(Paint.Cap.ROUND);for(Path pending:r.paths)c.drawPath(pending,paint);paint.setStyle(Paint.Style.FILL);
        }
        if(drawing&&path!=null){paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1,rowHeight*.09f));paint.setStrokeCap(Paint.Cap.ROUND);c.drawPath(path,paint);paint.setStyle(Paint.Style.FILL);}
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        int action=e.getActionMasked(), index=e.getActionIndex();
        if(action==MotionEvent.ACTION_DOWN && e.getToolType(index)!=MotionEvent.TOOL_TYPE_STYLUS && e.getToolType(index)!=MotionEvent.TOOL_TYPE_ERASER){selectLine(e.getY(index));return true;}
        if(!drawing && (action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL)){performClick();return true;}
        if((action==MotionEvent.ACTION_DOWN || action==MotionEvent.ACTION_POINTER_DOWN) && !drawing){
            if(e.getToolType(index)!=MotionEvent.TOOL_TYPE_STYLUS && e.getToolType(index)!=MotionEvent.TOOL_TYPE_ERASER)return false;
            selectLine(e.getY(index));
            stylusId=e.getPointerId(index);drawing=true;startX=lastX=e.getX(index);startY=lastY=e.getY(index);minY=maxY=startY;
            stroke=Ink.Stroke.builder();path=new Path();path.moveTo(startX,startY);
            stroke.addPoint(Ink.Point.create(startX,startY,e.getEventTime()));removeCallbacks(runPending);invalidate();changeListener.run();return true;
        }
        if(!drawing)return false;
        int pointer=e.findPointerIndex(stylusId);
        if(action==MotionEvent.ACTION_MOVE && pointer>=0){
            for(int h=0;h<e.getHistorySize();h++)point(e.getHistoricalX(pointer,h),e.getHistoricalY(pointer,h),e.getHistoricalEventTime(h));
            point(e.getX(pointer),e.getY(pointer),e.getEventTime());return true;
        }
        if(action==MotionEvent.ACTION_CANCEL || ((action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_POINTER_UP) && e.getPointerId(index)==stylusId)){
            if(action!=MotionEvent.ACTION_CANCEL)point(e.getX(index),e.getY(index),e.getEventTime());
            finishStroke();return true;
        }
        return true;
    }
    private void finishStroke(){
        drawing=false;stylusId=-1;
        // A pen often starts on the guide above a line; assign the stroke by its
        // vertical centre rather than the down event. The last pixel of a guide
        // belongs to the line above it, so writing on a baseline is stable.
        activeRow=Math.max(0,(int)(Math.max(0,(minY+maxY)*.5f-.5f)/rowHeight));selectedLine=activeRow;
        Row r=row(activeRow);r.revision++;
        float dx=lastX-startX,dy=lastY-startY;
        if(Math.abs(dx)>=Math.max(1.5f*columnWidth,3*getResources().getDisplayMetrics().density) && Math.abs(dx)>2*Math.abs(dy) && !r.text.isEmpty() && !(busy&&requestRow==activeRow) && r.strokes.isEmpty()){
            String changed=removeCrossed(r.text,activeRow,startX,startY,lastX,lastY);
            if(!changed.equals(r.text)){remember();r.text=changed;stroke=null;path=null;failed=false;invalidate();changeListener.run();performClick();schedule();return;}
        }
        r.strokes.add(stroke.build());r.paths.add(path);stroke=null;path=null;failed=false;invalidate();if(!ready)status.accept("Goresan belum diproses. Unduh model atau urungkan untuk mengetik.");changeListener.run();performClick();schedule();
    }
    private void point(float x,float y,long t){lastX=x;lastY=y;minY=Math.min(minY,y);maxY=Math.max(maxY,y);path.lineTo(x,y);stroke.addPoint(Ink.Point.create(x,y,t));invalidate();}
    private String removeCrossed(String text,int line,float x0,float y0,float x1,float y1){
        if(x0==x1)return text;paint.setTypeface(LauncherFonts.load(getContext()));paint.setTextSize(rowHeight*.88f);
        BreakIterator it=BreakIterator.getCharacterInstance(Locale.ROOT);it.setText(text);int from=it.first();StringBuilder out=new StringBuilder();float base=cell*.35f+(bullets?columnWidth*1.5f:0);
        for(int to=it.next();to!=BreakIterator.DONE;from=to,to=it.next()){
            float left=base+paint.measureText(text,0,from),right=base+paint.measureText(text,0,to);
            float overlapLeft=Math.max(left,Math.min(x0,x1)),overlapRight=Math.min(right,Math.max(x0,x1));boolean hit=false;
            if(overlapRight>overlapLeft){float x=(overlapLeft+overlapRight)/2,y=y0+(y1-y0)*(x-x0)/(x1-x0);hit=y>=line*rowHeight&&y<(line+1)*rowHeight;}
            if(!hit)out.append(text,from,to);
        }return out.toString();
    }
    private void schedule(){removeCallbacks(runPending);if(!closed&&ready&&!busy&&!drawing&&!failed)postDelayed(runPending,1600);}
    private void recognizeNext(){
        if(closed||busy||drawing||!ready||recognizer==null)return;
        int index=-1;for(int i=0;i<rows.size();i++)if(!rows.get(i).strokes.isEmpty()){index=i;break;}if(index<0)return;
        final int selected=index;Row r=rows.get(selected);Ink.Builder builder=Ink.builder();for(Ink.Stroke s:r.strokes)builder.addStroke(s);
        busy=true;changeListener.run();requestRow=selected;requestRevision=r.revision;final int revision=requestRevision;status.accept("Mengenali baris "+(selected+1)+"…");
        recognizer.recognize(builder.build(),value->{
            if(closed)return;busy=false;Row current=rows.get(selected);
            if(revision!=current.revision||drawing){changeListener.run();schedule();return;}
            if(value==null||value.trim().isEmpty()){failed=true;status.accept("Tulisan belum dikenali; goresan tetap ada. Tambahkan goresan atau ketuk undo lalu tulis ulang.");changeListener.run();return;}
            remember();String next=value.trim();current.text=current.text.isEmpty()?next:current.text+" "+next;current.strokes.clear();current.paths.clear();failed=false;
            status.accept("Tulis pada baris, atau garis huruf untuk menghapus.");invalidate();changeListener.run();schedule();
        },error->{if(closed)return;busy=false;if(revision!=rows.get(selected).revision){changeListener.run();schedule();return;}failed=true;status.accept("Pengenalan gagal; goresan tetap ada. Tambahkan goresan atau ketuk undo lalu tulis ulang.");changeListener.run();});
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
