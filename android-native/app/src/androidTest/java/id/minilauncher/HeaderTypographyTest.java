package id.minilauncher;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class HeaderTypographyTest {
    @Test public void timeLabelClearsDividerAndCalendarTitleClearsNavigation() {
        Context context=ApplicationProvider.getApplicationContext();
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(Typeface.createFromAsset(context.getAssets(),"fonts/JustAnotherHand-Regular.ttf"));
        p.setTextSize(11);Rect bounds=new Rect();p.getTextBounds("Waktu",0,5,bounds);
        float firstRule=70.5f+9.5f-1.5f;
        float mid=(70.5f+firstRule)/2-2.5f;
        float glyphBottom=mid+(bounds.bottom-bounds.top)/2f;
        assertTrue("Waktu must not touch the divider",glyphBottom<firstRule-.5f);
        p.setTextSize(18);
        assertTrue("Calendar heading must leave space for navigation",3+p.measureText("KALENDER")+.18f<6*10.2f-5f);
    }
}
