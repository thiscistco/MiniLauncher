package id.minilauncher;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
/** Small monochrome printer, matching the launcher's hand-drawn line icons. */
final class AttendancePrintIcon extends Drawable {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    AttendancePrintIcon(){paint.setColor(0xff1b1b1b);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.25f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
    @Override public void draw(Canvas c){android.graphics.Rect r=getBounds();c.save();c.translate(r.left,r.top);c.scale(r.width()/24f,r.height()/24f);c.drawRect(6,3,18,9,paint);c.drawRect(3,9,21,18,paint);c.drawRect(6,14,18,21,paint);c.drawPoint(17,11,paint);c.restore();}
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    @Override public int getIntrinsicWidth(){return 16;}
    @Override public int getIntrinsicHeight(){return 16;}
}
