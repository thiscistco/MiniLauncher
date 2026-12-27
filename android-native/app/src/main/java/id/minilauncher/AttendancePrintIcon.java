package id.minilauncher;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
/** Printer in the launcher's rounded, hand-inked 22-unit icon style. */
final class AttendancePrintIcon extends Drawable {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    AttendancePrintIcon(){paint.setColor(0xff1b1b1b);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.25f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
    private void line(Canvas c,float... xy){Path p=new Path();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);c.drawPath(p,paint);}
    @Override public void draw(Canvas c){android.graphics.Rect r=getBounds();c.save();c.translate(r.left,r.top);c.scale(r.width()/22f,r.height()/22f);line(c,6,7.1f,6,3.6f,16,3.6f,16,7.1f);Path body=new Path();body.moveTo(6,16.5f);body.lineTo(4.8f,16.5f);body.quadTo(3.7f,16.5f,3.8f,15.4f);body.lineTo(3.9f,8.2f);body.quadTo(3.9f,7.1f,5,7.1f);body.lineTo(17,7.2f);body.quadTo(18.1f,7.2f,18.1f,8.3f);body.lineTo(18,15.4f);body.quadTo(18,16.5f,16.9f,16.5f);body.lineTo(16,16.5f);c.drawPath(body,paint);line(c,6,12.8f,16,12.8f,15.9f,18.6f,6.1f,18.5f,6,12.8f);line(c,15.5f,9.7f,16.1f,9.7f);paint.setStrokeWidth(.8f);line(c,8.3f,15,8.5f,15.2f);line(c,11.3f,15,11.5f,15.2f);line(c,8.8f,16.4f,9.9f,17,11,16.4f);paint.setStrokeWidth(1.25f);c.restore();}
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    @Override public int getIntrinsicWidth(){return 20;}
    @Override public int getIntrinsicHeight(){return 20;}
}
