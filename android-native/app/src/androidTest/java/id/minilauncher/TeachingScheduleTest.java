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
public final class TeachingScheduleTest {
    @Test public void tableHasSevenRowsAndTwelveEmptySlotsPerRow() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        BinderView view=new BinderView(context);
        Bitmap bitmap=Bitmap.createBitmap(960,600,Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(Color.WHITE);
        Method m=BinderView.class.getDeclaredMethod("teachingSchedule",Canvas.class);m.setAccessible(true);
        m.invoke(view,new Canvas(bitmap));
        float left=84f+10.2f,top=97.2f+25*9.5f, col=30*10.2f/12f;
        int headingPixel=Color.red(bitmap.getPixel(Math.round(left+100),Math.round(top-9.5f)));
        assertTrue("Title background stays light gray",headingPixel>=190 && headingPixel<=228);
        int titleInk=0;
        for(int y=Math.round(top-18);y<Math.round(top-1);y++)for(int x=Math.round(left+2);x<Math.round(left+40);x++)
            if(Color.red(bitmap.getPixel(x,y))<120)titleInk++;
        assertTrue("Title must be visible in the heading",titleInk>10);
        for(int row=0;row<7;row++) for(int slot=0;slot<12;slot++) {
            int x=Math.round(left+4*10.2f+(slot+.5f)*col),y=Math.round(top+(row+.5f)*19f);
            assertTrue("Each time/day slot contains no dark content",Color.red(bitmap.getPixel(x,y))>185);
        }
        for(int row=1;row<7;row++) {
            int x=Math.round(left+4*10.2f+col/2),y=Math.round(top+row*19f);
            int darkest=255;for(int dy=-1;dy<=1;dy++)darkest=Math.min(darkest,Color.red(bitmap.getPixel(x,y+dy)));
            assertTrue("Row divider should be dark",darkest<170);
        }
        for(int column=0;column<12;column++) {
            int x=Math.round(left+4*10.2f+column*col),y=Math.round(top+9.5f);
            int darkest=255;for(int dx=-1;dx<=1;dx++)darkest=Math.min(darkest,Color.red(bitmap.getPixel(x+dx,y)));
            assertTrue("Column divider should be dark",darkest<170);
        }
        bitmap.recycle();
    }
}
