package id.minilauncher;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
/** Sampled illustration only; it does not prove the complete feasible region. */
final class InequalityPlot extends View {
    private SchoolPlane.Inequality[] constraints;
    private final Paint paint=new Paint();
    InequalityPlot(Context c){super(c);}
    void setConstraints(SchoolPlane.Inequality[] value){constraints=value;invalidate();}
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);canvas.drawColor(0xffffffff);float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
        if(constraints!=null){paint.setColor(0xff86c99b);for(int y=0;y<60;y++)for(int x=0;x<60;x++){double xx=(x+.5)*20/60-10,yy=10-(y+.5)*20/60;if(SchoolPlane.contains(constraints,xx,yy))canvas.drawRect(x*w/60,y*h/60,(x+1)*w/60,(y+1)*h/60,paint);}}
        paint.setColor(0xff555555);paint.setStrokeWidth(1);canvas.drawLine(w/2,0,w/2,h,paint);canvas.drawLine(0,h/2,w,h/2,paint);
    }
}
