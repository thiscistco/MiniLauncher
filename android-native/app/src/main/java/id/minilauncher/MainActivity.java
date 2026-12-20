package id.minilauncher;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

/** Native layout foundation only. Deliberately not registered as a HOME launcher yet. */
public final class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        setContentView(new BinderFoundation());
    }

    /** Draws the basic page and 36x40 grid natively; interactive widgets remain to be implemented. */
    private final class BinderFoundation extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Typeface handwriting;
        BinderFoundation() {
            super(MainActivity.this);
            handwriting = Typeface.createFromAsset(getAssets(), "fonts/JustAnotherHand-Regular.ttf");
            setContentDescription("Prototipe native belum selesai; bukan launcher siap pakai");
        }
        private void stroke(Canvas c, float x1, float y1, float x2, float y2, int color, float width) {
            paint.setColor(color); paint.setStrokeWidth(width); paint.setStyle(Paint.Style.STROKE);
            c.drawLine(x1, y1, x2, y2, paint);
        }
        private void text(Canvas c, String value, float x, float y, float size, int color) {
            paint.setStyle(Paint.Style.FILL); paint.setColor(color); paint.setTypeface(handwriting); paint.setTextSize(size);
            c.drawText(value, x, y, paint);
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            canvas.drawColor(Color.rgb(56, 86, 66));
            float margin = Math.min(w, h) * .035f;
            RectF paper = new RectF(margin, margin, w-margin, h-margin);
            paint.setColor(Color.rgb(242, 242, 242)); paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(paper, margin * .45f, margin * .45f, paint);
            float spine = w / 2f;
            float pageWidth = (paper.width() - margin * 3f) / 2f;
            float gridTop = paper.top + paper.height() * .16f;
            float cell = Math.min(pageWidth / 36f, paper.height() * .78f / 40f);
            for (int page = 0; page < 2; page++) {
                float left = page == 0 ? spine - margin - cell * 36f : spine + margin;
                for (int col = 0; col <= 36; col++)
                    stroke(canvas, left + col*cell, gridTop, left + col*cell, gridTop + 40*cell,
                            0x55808080, (col == 0 || col == 36) ? 1f : .5f);
                for (int row = 0; row <= 40; row++)
                    stroke(canvas, left, gridTop + row*cell, left + 36*cell, gridTop + row*cell,
                            0x55808080, (row == 0 || row == 40) ? 1f : .5f);
                text(canvas, page == 0 ? "01" : "02", page == 0 ? left : left+35*cell,
                        gridTop+41*cell, cell*.8f, Color.DKGRAY);
            }
            stroke(canvas, spine, paper.top, spine, paper.bottom, 0xffa4a4a4, 1f);
            for (int i=0; i<14; i++) {
                float y = paper.top + paper.height() * (.08f + .065f*i);
                stroke(canvas, spine-cell, y, spine+cell, y, 0xff5b6d60, Math.max(2f, cell*.22f));
                paint.setStyle(Paint.Style.FILL); paint.setColor(0xff3d5044);
                canvas.drawCircle(spine-cell, y, cell*.18f, paint);
                canvas.drawCircle(spine+cell, y, cell*.18f, paint);
            }
            text(canvas, "Beranda", spine - margin - cell*8, paper.top+cell*2, cell*2, 0xff1b1b1b);
            // This notice prevents mistaking the incomplete native foundation for the finished launcher.
            paint.setTypeface(Typeface.DEFAULT); paint.setTextSize(Math.max(14f, h*.025f));
            paint.setColor(0xff990000); paint.setStyle(Paint.Style.FILL);
            canvas.drawText("PROTOTIPE NATIVE — BELUM SELESAI", margin*2, paper.bottom-margin*.5f, paint);
        }
    }
}
