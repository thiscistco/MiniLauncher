package id.minilauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class LauncherFontsTest {
    @Test public void fontChoicesPersistAndChangeBinderInk() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        try {
            LauncherFonts.save(context,0);
            try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
                ViewTestUtils.awaitBinderLayout(scenario);
                scenario.onActivity(activity->{
                    FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                    BinderView binder=(BinderView)root.getChildAt(0);
                    binder.setSettingsPanelOpen(true);
                    View choice=root.getChildAt(root.getChildCount()-1);
                    assertEquals("Pilih font",choice.getContentDescription());
                    assertEquals(View.VISIBLE,choice.getVisibility());
                    FrameLayout.LayoutParams pos=(FrameLayout.LayoutParams)choice.getLayoutParams();
                    assertEquals(Math.round((BinderView.SETTINGS_Y+3*BinderView.SETTINGS_ROW_HEIGHT)*root.getHeight()/600f),pos.topMargin);
                    Bitmap first=Bitmap.createBitmap(binder.getWidth(),binder.getHeight(),Bitmap.Config.ARGB_8888);
                    Bitmap next=Bitmap.createBitmap(binder.getWidth(),binder.getHeight(),Bitmap.Config.ARGB_8888);
                    binder.draw(new Canvas(first));
                    for(int font=1;font<LauncherFonts.NAMES.length;font++) {
                        LauncherFonts.save(activity,font);binder.refreshFont();binder.draw(new Canvas(next));
                        assertEquals(font,LauncherFonts.selected(activity));
                        assertNotNull(LauncherFonts.load(activity));
                        int difference=0;
                        for(int y=0;y<first.getHeight();y+=3)for(int x=0;x<first.getWidth();x+=3)
                            if(first.getPixel(x,y)!=next.getPixel(x,y))difference++;
                        assertTrue("Font should change rendered binder text",difference>20);
                    }
                    first.recycle();next.recycle();
                });
                scenario.recreate();
                scenario.onActivity(activity->assertEquals("Schoolbell",LauncherFonts.name(activity)));
            }
        } finally {LauncherFonts.save(context,0);}
    }
}
