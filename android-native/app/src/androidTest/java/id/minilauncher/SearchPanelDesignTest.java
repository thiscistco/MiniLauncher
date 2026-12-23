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
public final class SearchPanelDesignTest {
    @Test public void searchHasHeadingAndKeepsItsOriginalInputRow() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        BinderView view=new BinderView(context);
        Bitmap image=Bitmap.createBitmap(960,600,Bitmap.Config.ARGB_8888);
        image.eraseColor(Color.WHITE);
        Method calendar=BinderView.class.getDeclaredMethod("calendar",Canvas.class,Calendar.class);calendar.setAccessible(true);
        calendar.invoke(view,new Canvas(image),Calendar.getInstance());
        float left=84f+10.2f, inputTop=97.2f+42*9.5f;
        int titleInk=0;
        for(int y=Math.round(inputTop-18);y<Math.round(inputTop-1);y++)
            for(int x=Math.round(left+2);x<Math.round(left+34);x++)if(Color.red(image.getPixel(x,y))<120)titleInk++;
        assertTrue("CARI title should be visible",titleInk>8);
        int gray=Color.red(image.getPixel(Math.round(left+150),Math.round(inputTop-12)));
        assertTrue("Header uses a light gray paper background",gray>=190&&gray<=228);
        int line=255;for(int dy=-1;dy<=1;dy++)line=Math.min(line,Color.red(image.getPixel(Math.round(left+150),Math.round(inputTop)+dy)));
        assertTrue("Input is separated from the heading",line<170);
        image.recycle();
    }
}
