package id.minilauncher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import java.util.Locale;

final class InkColorSwatch extends View {
    private final int color;
    private final boolean selected;
    InkColorSwatch(Context context,int color,boolean selected) {
        super(context);this.color=color;this.selected=selected;setClickable(true);setFocusable(true);
        setContentDescription(String.format(Locale.ROOT,"Warna #%06X%s",color & 0xffffff,selected?", terpilih":""));
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);canvas.drawColor(color);
        if(selected) {
            Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(Math.max(1f,Math.min(getWidth(),getHeight())*.14f));
            double brightness=.2126*Color.red(color)+.7152*Color.green(color)+.0722*Color.blue(color);
            paint.setColor(brightness>145?Color.BLACK:Color.WHITE);
            Path tick=new Path();tick.moveTo(getWidth()*.23f,getHeight()*.52f);
            tick.lineTo(getWidth()*.43f,getHeight()*.73f);tick.lineTo(getWidth()*.78f,getHeight()*.28f);
            canvas.drawPath(tick,paint);
        }
    }
}
