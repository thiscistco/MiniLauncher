package id.minilauncher;

import android.content.Context;
import android.graphics.RectF;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class TabStackLayoutTest {
    @Test public void addStaysAtBottomAndOverlapHitFollowsVisibleStack() throws Exception {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).edit().clear().commit();
        BinderView view=new BinderView(context);
        Field labelsField=BinderView.class.getDeclaredField("tabLabels");labelsField.setAccessible(true);
        Field boundsField=BinderView.class.getDeclaredField("tabBounds");boundsField.setAccessible(true);
        Field addField=BinderView.class.getDeclaredField("addTabBounds");addField.setAccessible(true);
        Field selected=BinderView.class.getDeclaredField("selectedTab");selected.setAccessible(true);
        Method layout=BinderView.class.getDeclaredMethod("layoutTabBounds");layout.setAccessible(true);
        Method hit=BinderView.class.getDeclaredMethod("hitTab",float.class,float.class);hit.setAccessible(true);
        @SuppressWarnings("unchecked") List<String> labels=(List<String>)labelsField.get(view);
        for(int count=6;count<=9;count++) {
            while(labels.size()<count)labels.add("Tab");
            selected.setInt(view,-1);layout.invoke(view);
            @SuppressWarnings("unchecked") List<RectF> right=(List<RectF>)boundsField.get(view);
            RectF add=(RectF)addField.get(view);
            assertEquals(524.3f,add.top,.01f);assertEquals(550.7f,add.bottom,.01f);
            assertEquals(add.top,right.get(count-1).bottom,.01f);
            for(RectF r:right)assertEquals(right.get(0).height(),r.height(),.01f);
            float y=(right.get(0).bottom+right.get(1).top)/2;
            assertEquals(0,((Integer)hit.invoke(view,922f,y)).intValue());
            selected.setInt(view,3);layout.invoke(view);
            @SuppressWarnings("unchecked") List<RectF> left=(List<RectF>)boundsField.get(view);
            y=(left.get(0).bottom+left.get(1).top)/2;
            assertEquals(1,((Integer)hit.invoke(view,35f,y)).intValue());
        }
    }
}
