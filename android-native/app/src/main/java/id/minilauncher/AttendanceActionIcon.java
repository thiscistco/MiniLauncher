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
    AttendanceActionIcon(int type){this.type=type;paint.setColor(0xff1b1b1b);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.25f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
    @Override public void draw(Canvas canvas){android.graphics.Rect b=getBounds();canvas.save();canvas.translate(b.left,b.top);canvas.scale(b.width()/24f,b.height()/24f);if(type==CLASS){Path board=new Path();board.moveTo(4.2f,6);board.quadTo(4.1f,5,5.2f,5);board.lineTo(18.5f,5.1f);board.quadTo(19.6f,5.1f,19.6f,6.2f);board.lineTo(19.5f,18);board.lineTo(4.3f,18);board.close();canvas.drawPath(board,paint);canvas.drawLine(7,9,14,9,paint);canvas.drawLine(7,12,14,12,paint);canvas.drawLine(7,15,12,15,paint);Path arrow=new Path();arrow.moveTo(16,14);arrow.lineTo(18,16);arrow.lineTo(20,14);canvas.drawPath(arrow,paint);}else{canvas.drawLine(7,12,17,6,paint);canvas.drawLine(7,12,17,18,paint);canvas.drawCircle(5,12,2,paint);canvas.drawCircle(19,5,2,paint);canvas.drawCircle(19,19,2,paint);}canvas.restore();}
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    @Override public int getIntrinsicWidth(){return 16;}
    @Override public int getIntrinsicHeight(){return 16;}
}
