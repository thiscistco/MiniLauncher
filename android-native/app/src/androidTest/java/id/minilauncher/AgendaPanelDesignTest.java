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
public final class AgendaPanelDesignTest {
    @Test public void panelHasGrayTitleGridAndPencilBorder() {
        Context context=ApplicationProvider.getApplicationContext();float d=context.getResources().getDisplayMetrics().density;
        AgendaPanelBackground bg=new AgendaPanelBackground(context.getResources(),32);Bitmap image=Bitmap.createBitmap(400,300,Bitmap.Config.ARGB_8888);
        image.eraseColor(Color.WHITE);bg.setBounds(0,0,400,300);bg.draw(new Canvas(image));
        int header=Color.red(image.getPixel(13,Math.round(12*d))), body=Color.red(image.getPixel(13,Math.round(45*d)));
        assertTrue("gray heading",header>=180&&header<235);assertTrue("paper body",body>header);
        assertTrue("dark panel border",Color.red(image.getPixel(0,Math.round(40*d)))<180);
        image.recycle();
    }
    @Test public void applicationProvidesLogoForLauncher() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        android.content.pm.ApplicationInfo info=context.getPackageManager().getApplicationInfo(context.getPackageName(),0);
        assertEquals(R.drawable.ic_minilauncher,info.icon);
        assertNotNull(context.getDrawable(info.icon));
    }
}
