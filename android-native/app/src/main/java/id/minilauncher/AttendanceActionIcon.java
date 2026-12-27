package id.minilauncher;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/** Monochrome line icons that match the launcher toolbar. */
final class AttendanceActionIcon extends Drawable {
    static final int CLASS=0,SHARE=1;
    private final int type;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    AttendanceActionIcon(int type){this.type=type;paint.setColor(0xff1b1b1b);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.5f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
    @Override public void draw(Canvas canvas){android.graphics.Rect b=getBounds();canvas.save();canvas.translate(b.left,b.top);canvas.scale(b.width()/24f,b.height()/24f);if(type==CLASS){canvas.drawCircle(10,8,3,paint);Path shoulders=new Path();shoulders.moveTo(4,19);shoulders.cubicTo(4,15,6,13,10,13);shoulders.cubicTo(14,13,16,15,16,19);canvas.drawPath(shoulders,paint);Path arrow=new Path();arrow.moveTo(17,16);arrow.lineTo(20,19);arrow.lineTo(23,16);canvas.drawPath(arrow,paint);}else{canvas.drawLine(7,12,17,6,paint);canvas.drawLine(7,12,17,18,paint);canvas.drawCircle(5,12,2,paint);canvas.drawCircle(19,5,2,paint);canvas.drawCircle(19,19,2,paint);}canvas.restore();}
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    @Override public int getIntrinsicWidth(){return 16;}
    @Override public int getIntrinsicHeight(){return 16;}
}
