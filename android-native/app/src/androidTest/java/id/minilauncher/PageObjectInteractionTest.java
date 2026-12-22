package id.minilauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Method;
import java.util.List;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class PageObjectInteractionTest {
    @Test public void tableAndGraphPersistAndDoNotAlterInk() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        SharedPreferences prefs=context.getSharedPreferences("home_page_objects",Context.MODE_PRIVATE);
        SharedPreferences ink=context.getSharedPreferences("home_page_ink",Context.MODE_PRIVATE);
        SharedPreferences state=context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE);
        prefs.edit().clear().commit();ink.edit().clear().commit();state.edit().clear().commit();
        PageInkStore inkStore=new PageInkStore(ink);PageInkStore.Stroke stroke=new PageInkStore.Stroke(0);
        stroke.points.add(new PageInkStore.Point(550,200));
        assertTrue(inkStore.save(java.util.Collections.singletonList(stroke)));
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            ViewTestUtils.awaitBinderLayout(scenario);
            scenario.onActivity(activity->{
                try {
                    FrameLayout root=(FrameLayout)((FrameLayout)activity.findViewById(android.R.id.content)).getChildAt(0);
                    BinderView view=(BinderView)root.getChildAt(0);
                    Method insert=BinderView.class.getDeclaredMethod("insertObject",int.class,int.class,int.class);insert.setAccessible(true);
                    insert.invoke(view,PageObjectStore.TABLE,3,3);insert.invoke(view,PageObjectStore.GRAPH,4,4);
                    Bitmap image=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);
                    view.draw(new Canvas(image));image.recycle();
                } catch(Exception e){throw new AssertionError(e);}
            });
            List<PageObjectStore.PageObject> objects=new PageObjectStore(prefs).load();
            assertEquals(2,objects.size());assertEquals(PageObjectStore.TABLE,objects.get(0).type);
            assertEquals(PageObjectStore.GRAPH,objects.get(1).type);assertEquals(0,objects.get(0).slot);assertEquals(1,objects.get(1).slot);
            assertEquals(1,inkStore.load().size());
            scenario.recreate();ViewTestUtils.awaitBinderLayout(scenario);
            assertEquals(2,new PageObjectStore(prefs).load().size());
        } finally {prefs.edit().clear().commit();ink.edit().clear().commit();state.edit().clear().commit();}
    }
    @Test public void textAndMediaObjectMetadataRoundTrip() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        SharedPreferences prefs=context.getSharedPreferences("home_page_objects_test",Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        try {
            PageObjectStore store=new PageObjectStore(prefs);
            String name="page-12345678-1234-1234-1234-123456789abc.png";
            java.util.List<PageObjectStore.PageObject> objects=new java.util.ArrayList<>();
            objects.add(new PageObjectStore.PageObject(PageObjectStore.TEXT,1,1,0,"Satu\nDua"));
            objects.add(new PageObjectStore.PageObject(PageObjectStore.PDF,1,1,1,name));
            assertTrue(store.save(objects));java.util.List<PageObjectStore.PageObject> loaded=store.load();
            assertEquals("Satu\nDua",loaded.get(0).text);assertEquals(name,loaded.get(1).text);
            assertEquals(PageObjectStore.PDF,loaded.get(1).type);
        } finally {prefs.edit().clear().commit();}
    }
    @Test public void invalidStoredObjectIsNotSilentlyDiscarded() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();
        SharedPreferences prefs=context.getSharedPreferences("home_page_objects_test",Context.MODE_PRIVATE);
        String invalid="{\"version\":99,\"objects\":[]}";prefs.edit().putString("home_right_objects_v1",invalid).commit();
        try {new PageObjectStore(prefs).load();fail("Unsupported data must be reported");}
        catch(org.json.JSONException expected){assertEquals(invalid,prefs.getString("home_right_objects_v1",null));}
        finally {prefs.edit().clear().commit();}
    }
}
