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
import java.util.Calendar;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class HomePanelDesignTest {
    @Test public void headingIsInsideEachOutlinedPanel() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        BinderView view=new BinderView(context);
        Bitmap bitmap=Bitmap.createBitmap(960,600,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(bitmap);
        for(String name:new String[]{"clock","calendar","weather"}) {
            bitmap.eraseColor(Color.WHITE);
            Method method=name.equals("weather")?BinderView.class.getDeclaredMethod(name,Canvas.class):BinderView.class.getDeclaredMethod(name,Canvas.class,Calendar.class);
            method.setAccessible(true);
            if(name.equals("weather"))method.invoke(view,canvas);else method.invoke(view,canvas,Calendar.getInstance());
            int left=name.equals("weather")?319:94;
            int top=name.equals("calendar")?154:107;
            int width=name.equals("weather")?122:214;
            int gray=0;
            for(int y=top+2;y<top+17;y++)for(int x=left+2;x<left+width-2;x++) {
                int p=bitmap.getPixel(x,y);
                if(Color.red(p)>=190&&Color.red(p)<=228&&Color.red(p)==Color.green(p)&&Color.green(p)==Color.blue(p))gray++;
            }
            assertTrue(name+" needs a light gray title row",gray>width*7);
            int border=255;
            for(int y=top-1;y<=top+1;y++)border=Math.min(border,Color.red(bitmap.getPixel(left+width/2,y)));
            assertTrue(name+" needs a dark upper border",border<150);
        }
        bitmap.recycle();
    }
}
