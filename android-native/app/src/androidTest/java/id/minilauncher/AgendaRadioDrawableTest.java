package id.minilauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class AgendaRadioDrawableTest {
    @Test public void checkedAndUncheckedHaveDifferentCenters() {
        Context context=ApplicationProvider.getApplicationContext();
        AgendaRadioDrawable radio=new AgendaRadioDrawable(context.getResources());
        assertTrue(radio.isStateful());
        Bitmap image=Bitmap.createBitmap(48,48,Bitmap.Config.ARGB_8888);radio.setBounds(0,0,48,48);
        image.eraseColor(Color.WHITE);radio.setState(new int[]{});radio.draw(new Canvas(image));int empty=image.getPixel(24,24);
        image.eraseColor(Color.WHITE);radio.setState(new int[]{android.R.attr.state_checked});radio.draw(new Canvas(image));int checked=image.getPixel(24,24);
        assertEquals(Color.WHITE,empty);assertTrue(Color.red(checked)<220);image.recycle();
    }
}
