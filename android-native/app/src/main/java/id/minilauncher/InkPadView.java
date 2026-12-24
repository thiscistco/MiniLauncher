package id.minilauncher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;
import com.google.mlkit.vision.digitalink.recognition.Ink;
import java.util.ArrayList;
import java.util.List;

/** A stylus-only ink surface. Ink is retained until explicitly cleared or accepted. */
final class InkPadView extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Ink.Stroke> strokes=new ArrayList<>();
    private final List<Path> paths=new ArrayList<>();
    private Ink.Stroke.Builder current;
    private Path currentPath;
    private int pointer=-1;
    private boolean firstPoint;
    private int hiddenPaths,revision;
    private Runnable inkChanged;
    void setOnInkChangedListener(Runnable listener){inkChanged=listener;}
    int revision(){return revision;}
    boolean isDrawing(){return pointer!=-1;}
    void hideRecognizedInk(){hiddenPaths=paths.size();invalidate();}
    private void changed(){revision++;if(inkChanged!=null)inkChanged.run();}

    InkPadView(Context context) {
        super(context); setBackgroundColor(Color.WHITE);
        setContentDescription("Area tulisan tangan M-Pen");
        paint.setColor(Color.rgb(27,27,27));paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for(int i=hiddenPaths;i<paths.size();i++)canvas.drawPath(paths.get(i),paint);
        if(currentPath!=null)canvas.drawPath(currentPath,paint);
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN) {
            if(event.getToolType(0)!=MotionEvent.TOOL_TYPE_STYLUS && event.getToolType(0)!=MotionEvent.TOOL_TYPE_ERASER)return false;
            if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
            pointer=event.getPointerId(0);current=Ink.Stroke.builder();currentPath=new Path();firstPoint=true;
            changed();add(event,0);return true;
        }
        if(pointer==-1)return false;
        int index=event.findPointerIndex(pointer);
        if(action==MotionEvent.ACTION_CANCEL) {if(current!=null){strokes.add(current.build());paths.add(currentPath);}current=null;currentPath=null;pointer=-1;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);invalidate();changed();return true;}
        if(index<0)return true;
        if(action==MotionEvent.ACTION_MOVE) {
            for(int h=0;h<event.getHistorySize();h++) {
                point(event.getHistoricalX(index,h),event.getHistoricalY(index,h),event.getHistoricalEventTime(h));
            }
            add(event,index);return true;
        }
        if(action==MotionEvent.ACTION_UP || (action==MotionEvent.ACTION_POINTER_UP && event.getActionIndex()==index)) {
            add(event,index);strokes.add(current.build());paths.add(currentPath);
            current=null;currentPath=null;pointer=-1;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);invalidate();changed();performClick();return true;
        }
        return true;
    }
    private void add(MotionEvent e,int index) {point(e.getX(index),e.getY(index),e.getEventTime());}
    private void point(float x,float y,long time) {
        current.addPoint(Ink.Point.create(x,y,time));
        if(firstPoint){currentPath.moveTo(x,y);firstPoint=false;}else currentPath.lineTo(x,y);
        invalidate();
    }
    @Override public boolean performClick(){super.performClick();return true;}
    boolean hasInk(){return !strokes.isEmpty();}
    Ink ink() {Ink.Builder b=Ink.builder();for(Ink.Stroke s:strokes)b.addStroke(s);return b.build();}
    void clearInk(){strokes.clear();paths.clear();hiddenPaths=0;current=null;currentPath=null;pointer=-1;invalidate();changed();}
    void undo(){if(!strokes.isEmpty()){strokes.remove(strokes.size()-1);paths.remove(paths.size()-1);hiddenPaths=Math.min(hiddenPaths,paths.size());invalidate();changed();}}
}
