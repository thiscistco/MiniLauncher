package id.minilauncher;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** Ink-like circular radio indicator, matching the neo-skeuo reference. */
final class AgendaRadioDrawable extends Drawable {
    private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int size;
    private boolean checked;
    AgendaRadioDrawable(Resources resources){size=Math.round(24*resources.getDisplayMetrics().density);}
    @Override public boolean isStateful(){return true;}
    @Override protected boolean onStateChange(int[] state){boolean next=false;for(int s:state)if(s==android.R.attr.state_checked)next=true;if(next!=checked){checked=next;invalidateSelf();return true;}return false;}
    @Override public void draw(Canvas canvas){Rect r=getBounds();float cx=r.exactCenterX(),cy=r.exactCenterY(),scale=Math.min(r.width(),r.height())/24f;
        ink.setColor(Color.rgb(27,27,27));ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(1.5f*scale);canvas.drawCircle(cx,cy,8.5f*scale,ink);
        if(checked){ink.setColor(Color.rgb(177,177,177));ink.setStyle(Paint.Style.FILL);canvas.drawCircle(cx,cy,5.1f*scale,ink);ink.setColor(Color.rgb(27,27,27));ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(1.2f*scale);canvas.drawCircle(cx,cy,5.1f*scale,ink);canvas.drawCircle(cx,cy,2.3f*scale,ink);}
    }
    @Override public int getIntrinsicWidth(){return size;} @Override public int getIntrinsicHeight(){return size;}
    @Override public void setAlpha(int alpha){ink.setAlpha(alpha);invalidateSelf();} @Override public void setColorFilter(android.graphics.ColorFilter filter){ink.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
