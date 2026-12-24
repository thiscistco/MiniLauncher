package id.minilauncher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Layout;
import android.view.MotionEvent;
import android.widget.TextView;
import java.text.BreakIterator;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Strike through converted text with a stylus to remove only crossed characters. */
final class StrikeTextView extends TextView {
    private float startX,startY,endX,endY;
    private boolean tracking;
    private BooleanSupplier canDelete=()->true;
    private Consumer<String> onDelete=value->{};
    private final Paint line=new Paint(Paint.ANTI_ALIAS_FLAG);
    StrikeTextView(Context context){super(context);line.setColor(0xff1b1b1b);line.setStrokeWidth(2*getResources().getDisplayMetrics().density);setContentDescription("Teks hasil. Garis huruf dengan M-Pen untuk menghapus.");setMinHeight((int)(32*getResources().getDisplayMetrics().density));}
    void onStrike(BooleanSupplier permitted,Consumer<String> listener){canDelete=permitted;onDelete=listener;}
    @Override protected void onDraw(Canvas c){super.onDraw(c);if(tracking)c.drawLine(startX,startY,endX,endY,line);}
    @Override public boolean onTouchEvent(MotionEvent e){
        if(e.getActionMasked()==MotionEvent.ACTION_DOWN){
            if(e.getToolType(0)!=MotionEvent.TOOL_TYPE_STYLUS)return false;
            if(!canDelete.getAsBoolean()){announceForAccessibility("Tunggu hingga tulisan selesai dikenali.");return false;}
            tracking=true;startX=endX=e.getX();startY=endY=e.getY();invalidate();return true;
        }
        if(!tracking)return false;
        if(e.getActionMasked()==MotionEvent.ACTION_MOVE){endX=e.getX();endY=e.getY();invalidate();return true;}
        if(e.getActionMasked()==MotionEvent.ACTION_UP){
            endX=e.getX();endY=e.getY();tracking=false;invalidate();
            float dx=endX-startX,dy=endY-startY;
            if(Math.abs(dx)>=3*getResources().getDisplayMetrics().density && Math.abs(dx)>2*Math.abs(dy) && canDelete.getAsBoolean()){
                String old=getText().toString(),updated=removeCrossed(old,getLayout(),startX-getTotalPaddingLeft()+getScrollX(),startY-getTotalPaddingTop()+getScrollY(),endX-getTotalPaddingLeft()+getScrollX(),endY-getTotalPaddingTop()+getScrollY());
                if(!updated.equals(old)){onDelete.accept(updated);performClick();}
            }
            return true;
        }
        if(e.getActionMasked()==MotionEvent.ACTION_CANCEL){tracking=false;invalidate();return true;}return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
    static String removeCrossed(String text,Layout layout,float x0,float y0,float x1,float y1){
        if(layout==null || text.isEmpty() || x0==x1)return text;
        BreakIterator breaks=BreakIterator.getCharacterInstance(Locale.ROOT);breaks.setText(text);
        StringBuilder out=new StringBuilder();int start=breaks.first();
        for(int end=breaks.next();end!=BreakIterator.DONE;start=end,end=breaks.next()){
            int row=layout.getLineForOffset(start);float a=layout.getPrimaryHorizontal(start),b=layout.getLineForOffset(end)==row?layout.getPrimaryHorizontal(end):layout.getLineRight(row);
            float left=Math.min(a,b),right=Math.max(a,b),overlapLeft=Math.max(left,Math.min(x0,x1)),overlapRight=Math.min(right,Math.max(x0,x1));
            boolean hit=false;
            if(overlapRight>overlapLeft && text.charAt(start)!='\n'){
                float atX=(overlapLeft+overlapRight)/2,atY=y0+(y1-y0)*(atX-x0)/(x1-x0);
                hit=atY>=layout.getLineTop(row) && atY<layout.getLineBottom(row);
            }
            if(!hit)out.append(text,start,end);
        }
        return out.toString();
    }
}
