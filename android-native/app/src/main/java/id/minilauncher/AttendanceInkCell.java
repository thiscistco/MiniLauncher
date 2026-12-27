package id.minilauncher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.widget.Button;
import com.google.mlkit.vision.digitalink.recognition.Ink;
import java.util.ArrayList;
import java.util.List;

/** A normal, tappable cell that also collects multiple stylus strokes for recognition. */
final class AttendanceInkCell extends Button {
    interface Listener {void recognize(AttendanceInkCell cell,Ink ink,int revision);}
    private static final int MAX_STROKES=32,MAX_POINTS=2048;
    private final Listener listener;
    private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Ink.Stroke> strokes=new ArrayList<>();
    private final List<Path> paths=new ArrayList<>();
    private Ink.Stroke.Builder stroke;
    private Path path;
    private int pointer=-1,revision,pointCount;
    private float startX,startY,lastX,lastY,distance;
    private boolean busy;
    private final Runnable submit=this::submit;
    AttendanceInkCell(Context context,Listener listener){super(context);this.listener=listener;pen.setColor(0xff1b1b1b);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(Math.max(1,getResources().getDisplayMetrics().density));pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);}
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);for(Path p:paths)canvas.drawPath(p,pen);if(path!=null)canvas.drawPath(path,pen);}
    @Override public boolean onTouchEvent(MotionEvent e){int action=e.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){if(e.getToolType(0)!=MotionEvent.TOOL_TYPE_STYLUS){clearInk();return super.onTouchEvent(e);}removeCallbacks(submit);if(strokes.size()>=MAX_STROKES||pointCount>=MAX_POINTS)clearInk();pointer=e.getPointerId(0);stroke=Ink.Stroke.builder();path=new Path();startX=lastX=e.getX();startY=lastY=e.getY();distance=0;revision++;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);add(startX,startY,e.getEventTime(),true);return true;}
        if(pointer<0)return super.onTouchEvent(e);int index=e.findPointerIndex(pointer);
        if(action==MotionEvent.ACTION_CANCEL||index<0){stroke=null;path=null;pointer=-1;revision++;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);invalidate();schedule();return true;}
        if(action==MotionEvent.ACTION_MOVE){for(int i=0;i<e.getHistorySize();i++)add(e.getHistoricalX(index,i),e.getHistoricalY(index,i),e.getHistoricalEventTime(i),false);add(e.getX(index),e.getY(index),e.getEventTime(),false);return true;}
        if(action==MotionEvent.ACTION_UP||(action==MotionEvent.ACTION_POINTER_UP&&e.getActionIndex()==index)){add(e.getX(index),e.getY(index),e.getEventTime(),false);boolean tap=distance<2*getResources().getDisplayMetrics().density;pointer=-1;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);if(tap){stroke=null;path=null;clearInk();performClick();}else{strokes.add(stroke.build());paths.add(path);stroke=null;path=null;revision++;invalidate();schedule();}return true;}return true;
    }
    private void add(float x,float y,long time,boolean first){if(pointCount>=MAX_POINTS)return;distance+=(float)Math.hypot(x-lastX,y-lastY);lastX=x;lastY=y;float nx=x*100f/Math.max(1,getWidth()),ny=y*100f/Math.max(1,getHeight());stroke.addPoint(Ink.Point.create(nx,ny,time));pointCount++;if(first)path.moveTo(x,y);else path.lineTo(x,y);invalidate();}
    private void schedule(){removeCallbacks(submit);if(isAttachedToWindow()&&pointer<0&&!strokes.isEmpty())postDelayed(submit,900);}
    private void submit(){if(pointer>=0||strokes.isEmpty())return;if(busy){schedule();return;}Ink.Builder ink=Ink.builder();for(Ink.Stroke item:strokes)ink.addStroke(item);busy=true;listener.recognize(this,ink.build(),revision);}
    /** Return false for results belonging to an older stroke or a detached view. */
    boolean finish(int requested){busy=false;if(requested!=revision||pointer>=0||!isAttachedToWindow()){schedule();return false;}return true;}
    void clearInk(){removeCallbacks(submit);strokes.clear();paths.clear();stroke=null;path=null;pointCount=0;revision++;invalidate();}
    @Override protected void onDetachedFromWindow(){removeCallbacks(submit);clearInk();super.onDetachedFromWindow();}
    @Override public boolean performClick(){return super.performClick();}
}
