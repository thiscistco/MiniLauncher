package id.minilauncher;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/** Hand-inked 22-unit icons, sharing the launcher toolbar's stroke style. */
final class AttendanceActionIcon extends Drawable {
    static final int CLASS=0,SHARE=1,SAVE=2;
    private final int type;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    AttendanceActionIcon(int type){this.type=type;paint.setColor(0xff1b1b1b);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.25f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
    private void line(Canvas c,float... xy){Path p=new Path();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);c.drawPath(p,paint);}
    @Override public void draw(Canvas c){android.graphics.Rect b=getBounds();c.save();c.translate(b.left,b.top);c.scale(b.width()/22f,b.height()/22f);
        if(type==CLASS){Path page=new Path();page.moveTo(4,5.3f);page.quadTo(4,4.1f,5.2f,4.2f);page.lineTo(16.8f,4.1f);page.quadTo(18,4.1f,18,5.3f);page.lineTo(17.9f,16.8f);page.quadTo(17.9f,18,16.7f,18);page.lineTo(5.3f,17.9f);page.quadTo(4.1f,17.9f,4.1f,16.7f);page.close();c.drawPath(page,paint);line(c,6.3f,7.1f,12.5f,7.1f);line(c,6.3f,9.3f,11.9f,9.3f);line(c,6.3f,11.5f,10.7f,11.5f);line(c,13.8f,13.5f,15.8f,15.4f,17.7f,13.5f);paint.setStrokeWidth(.8f);line(c,7.4f,14.2f,7.6f,14.5f);line(c,9.1f,14.2f,9.3f,14.5f);line(c,7.9f,15.5f,8.4f,15.9f,8.9f,15.5f);}
        else if(type==SAVE){line(c,5,3.5f,16,3.5f,19,6.5f,19,19,5,19,5,3.5f);line(c,8,3.5f,8,9,15,9,15,3.5f);line(c,8,19,8,13,16,13,16,19);}
        else{line(c,7.3f,10.3f,14.8f,6.2f);line(c,7.3f,12,14.8f,16.1f);c.drawOval(3.8f,9.1f,7.7f,13.1f,paint);c.drawOval(14.8f,3.5f,18.7f,7.4f,paint);c.drawOval(14.8f,14.8f,18.6f,18.7f,paint);paint.setStrokeWidth(.8f);line(c,10,11,10.2f,11.2f);line(c,11.5f,11,11.7f,11.2f);line(c,10.3f,12.4f,10.9f,12.8f,11.5f,12.4f);}paint.setStrokeWidth(1.25f);c.restore();}
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    @Override public int getIntrinsicWidth(){return 20;}
    @Override public int getIntrinsicHeight(){return 20;}
}
