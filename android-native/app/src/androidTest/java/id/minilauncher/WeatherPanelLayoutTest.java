package id.minilauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class WeatherPanelLayoutTest {
    @Test public void threeHourlyRowsAndTwoDailyRowsHaveDividers() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        BinderView view=new BinderView(context);
        Bitmap bitmap=Bitmap.createBitmap(960,600,Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(Color.WHITE);
        Method weather=BinderView.class.getDeclaredMethod("weather",Canvas.class);weather.setAccessible(true);
        weather.invoke(view,new Canvas(bitmap));
        float x=84+23*10.2f,y=97.2f+3*9.5f;
        for(int r=1;r<3;r++)assertDarkLine(bitmap,Math.round(x+8.5f*10.2f),Math.round(y+r*19f));
        for(int r=0;r<2;r++)assertDarkLine(bitmap,Math.round(x+1*10.2f),Math.round(y+6*9.5f+r*19f));
        bitmap.recycle();
    }
    private static void assertDarkLine(Bitmap bitmap,int x,int y) {
        int darkest=255;
        for(int dy=-1;dy<=1;dy++)darkest=Math.min(darkest,Color.red(bitmap.getPixel(x,y+dy)));
        assertTrue("Forecast row divider must be visible",darkest<170);
    }
}
