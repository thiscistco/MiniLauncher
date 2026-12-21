package id.minilauncher;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import android.widget.FrameLayout;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class BinderGeometryTest {
    private static boolean darkNear(Bitmap image,int x,int y) {
        for(int dx=-2;dx<=2;dx++)if(Color.red(image.getPixel(x+dx,y))<200)return true;
        return false;
    }
    @Test public void backgroundSurroundsCoverAndStatusSpansRequestedGridColumns() throws Exception {
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                BinderView binder=(BinderView)root.getChildAt(0);
                Bitmap bitmap=Bitmap.createBitmap(binder.getWidth(),binder.getHeight(),Bitmap.Config.ARGB_8888);
                binder.draw(new Canvas(bitmap));
                int background=bitmap.getPixel(Math.round(10*binder.getWidth()/960f),Math.round(40*binder.getHeight()/600f));
                int cover=bitmap.getPixel(Math.round(35*binder.getWidth()/960f),Math.round(40*binder.getHeight()/600f));
                assertTrue("Background should be light",Color.red(background)>200 && Color.green(background)>200);
                assertTrue("Cover should be green",Color.green(cover)>Color.red(cover));
                int y=Math.round(81.5f*binder.getHeight()/600f);
                int left=Math.round((506.1f+26*10.2f)*binder.getWidth()/960f);
                int right=Math.round((506.1f+35*10.2f)*binder.getWidth()/960f);
                assertTrue("status has left border",darkNear(bitmap,left,y));
                assertTrue("status has right border",darkNear(bitmap,right,y));
                bitmap.recycle();
            });
        }
    }
    @Test public void fortyFiveRowsFitAndRightPaperEdgeIsVisible() throws Exception {
        android.content.Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        android.content.SharedPreferences prefs=context.getSharedPreferences(BinderStateStore.PREFERENCES,android.content.Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                BinderView view=(BinderView)root.getChildAt(0);
                Bitmap image=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
                view.draw(new Canvas(image));
                float sx=view.getWidth()/960f,sy=view.getHeight()/600f;
                int x=Math.round(140*sx), boundary=Math.round((97.2f+45*9.5f)*sy);
                int border=255;
                for(int dy=-2;dy<=2;dy++)border=Math.min(border,Color.red(image.getPixel(x,boundary+dy)));
                int below=Color.red(image.getPixel(x,Math.round(539*sy)));
                assertTrue("45th grid boundary must be visible above the footer",border+5<below);
                int minEdge=255;
                for(int dx=-2;dx<=2;dx++)minEdge=Math.min(minEdge,Color.red(image.getPixel(Math.round(909.3f*sx)+dx,Math.round(110*sy))));
                assertTrue("right paper edge must separate the sheet from the tab",minEdge<220);
                int expectedTop=Math.round((97.2f+42*9.5f)*sy);
                FrameLayout.LayoutParams search=(FrameLayout.LayoutParams)root.getChildAt(1).getLayoutParams();
                assertEquals("search input must start on row 43",expectedTop,search.topMargin);
                int expectedLeft=Math.round((84f+3*10.2f)*sx);
                assertEquals("input begins at the search box third grid",expectedLeft,search.leftMargin);
                android.widget.EditText entry=(android.widget.EditText)root.getChildAt(1);
                assertEquals(android.view.Gravity.START,entry.getGravity() & android.view.Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK);
                assertEquals(android.view.Gravity.CENTER_VERTICAL,entry.getGravity() & android.view.Gravity.VERTICAL_GRAVITY_MASK);
                image.recycle();
            });
        } finally {prefs.edit().clear().commit();}
    }
}
