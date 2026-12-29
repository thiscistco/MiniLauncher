package id.minilauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class TabPagesInteractionTest {
    private static BinderView binder(MainActivity a){return (BinderView)((FrameLayout)((FrameLayout)a.findViewById(android.R.id.content)).getChildAt(0)).getChildAt(0);}
    private static void event(BinderView v,int action,int tool,float x,float y,long t){
        MotionEvent.PointerProperties p=new MotionEvent.PointerProperties();p.id=0;p.toolType=tool;
        MotionEvent.PointerCoords c=new MotionEvent.PointerCoords();c.x=x*v.getWidth()/960f;c.y=y*v.getHeight()/600f;c.pressure=1;c.size=1;
        MotionEvent e=MotionEvent.obtain(t,t,action,1,new MotionEvent.PointerProperties[]{p},new MotionEvent.PointerCoords[]{c},0,0,1,1,0,0,tool==MotionEvent.TOOL_TYPE_STYLUS?InputDevice.SOURCE_STYLUS:InputDevice.SOURCE_TOUCHSCREEN,0);
        v.dispatchTouchEvent(e);e.recycle();
    }
    private static void tap(BinderView v,float x,float y){long t=SystemClock.uptimeMillis();event(v,MotionEvent.ACTION_DOWN,MotionEvent.TOOL_TYPE_FINGER,x,y,t);event(v,MotionEvent.ACTION_UP,MotionEvent.TOOL_TYPE_FINGER,x,y,t+20);}
    private static void nextSpread(BinderView v){long t=SystemClock.uptimeMillis();event(v,MotionEvent.ACTION_DOWN,MotionEvent.TOOL_TYPE_FINGER,800,60,t);event(v,MotionEvent.ACTION_MOVE,MotionEvent.TOOL_TYPE_FINGER,700,60,t+20);event(v,MotionEvent.ACTION_UP,MotionEvent.TOOL_TYPE_FINGER,700,60,t+40);}
    private static void ink(BinderView v,float x){long t=SystemClock.uptimeMillis();event(v,MotionEvent.ACTION_DOWN,MotionEvent.TOOL_TYPE_STYLUS,x,250,t);event(v,MotionEvent.ACTION_UP,MotionEvent.TOOL_TYPE_STYLUS,x+35,260,t+20);}
    @Test public void tenPagesRemainIndependentAndHomeIsPreserved() throws Exception {
        Context ctx=ApplicationProvider.getApplicationContext();
        SharedPreferences state=ctx.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE), inks=ctx.getSharedPreferences("home_page_ink",Context.MODE_PRIVATE);
        state.edit().clear().commit();inks.edit().clear().commit();ctx.getSharedPreferences("tab_page_counts",Context.MODE_PRIVATE).edit().putInt("spreads:builtin-1",5).commit();
        new BinderStateStore(state).save(java.util.Arrays.asList("Absen","Nilai","Jurnal","Materi","Soal"),5,2,0);
        PageInkStore home=new PageInkStore(inks);PageInkStore.Stroke original=new PageInkStore.Stroke(0);original.points.add(new PageInkStore.Point(600,200));assertTrue(home.save(java.util.Collections.singletonList(original)));
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);

            for(int spread=0;spread<5;spread++){
                scenario.onActivity(a->{BinderView v=binder(a);ink(v,140);ink(v,550);});
                if(spread<4){scenario.onActivity(a->nextSpread(binder(a)));SystemClock.sleep(500);}
            }
            for(int n=1;n<=10;n++)assertEquals("page "+n,1,new PageInkStore(inks,"tab_page_v1:builtin-1:"+n).load().size());
            assertEquals(1,home.load().size());assertEquals(600,home.load().get(0).points.get(0).x,.1f);
            scenario.recreate();ViewTestUtils.awaitBinderLayout(scenario);
            for(int n=1;n<=10;n++)assertEquals(1,new PageInkStore(inks,"tab_page_v1:builtin-1:"+n).load().size());
        } finally {state.edit().clear().commit();inks.edit().clear().commit();ctx.getSharedPreferences("tab_page_counts",Context.MODE_PRIVATE).edit().remove("spreads:builtin-1").commit();}
    }
    @Test public void spreadSwipeAnimatesAndCancelledTurnDoesNotChangePage() throws Exception {
        Context ctx=ApplicationProvider.getApplicationContext();
        SharedPreferences state=ctx.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE);
        state.edit().clear().commit();ctx.getSharedPreferences("tab_page_counts",Context.MODE_PRIVATE).edit().putInt("spreads:builtin-1",5).commit();
        new BinderStateStore(state).save(java.util.Arrays.asList("Absen","Nilai","Jurnal","Materi","Soal"),5,2,0);
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            java.lang.reflect.Field turning=BinderView.class.getDeclaredField("turning"),spread=BinderView.class.getDeclaredField("spreadIndex");
            turning.setAccessible(true);spread.setAccessible(true);
            scenario.onActivity(a->{try{
                BinderView v=binder(a);long t=SystemClock.uptimeMillis();
                event(v,MotionEvent.ACTION_DOWN,MotionEvent.TOOL_TYPE_FINGER,800,60,t);
                event(v,MotionEvent.ACTION_MOVE,MotionEvent.TOOL_TYPE_FINGER,770,60,t+20);
                assertTrue(turning.getBoolean(v));assertEquals(0,spread.getInt(v));
                event(v,MotionEvent.ACTION_CANCEL,MotionEvent.TOOL_TYPE_FINGER,770,60,t+40);
            }catch(Exception e){throw new AssertionError(e);}});
            SystemClock.sleep(500);
            scenario.onActivity(a->{try{assertFalse(turning.getBoolean(binder(a)));assertEquals(0,spread.getInt(binder(a)));nextSpread(binder(a));}catch(Exception e){throw new AssertionError(e);}});
            SystemClock.sleep(500);
            scenario.onActivity(a->{try{assertFalse(turning.getBoolean(binder(a)));assertEquals(1,spread.getInt(binder(a)));}catch(Exception e){throw new AssertionError(e);}});
        } finally {state.edit().clear().commit();ctx.getSharedPreferences("tab_page_counts",Context.MODE_PRIVATE).edit().remove("spreads:builtin-1").commit();}
    }

    @Test public void addPagesPersistsPerTab() throws Exception {
        Context ctx=ApplicationProvider.getApplicationContext();
        SharedPreferences state=ctx.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE);
        SharedPreferences counts=ctx.getSharedPreferences("tab_page_counts",Context.MODE_PRIVATE);
        state.edit().clear().commit();counts.edit().clear().putInt("spreads:builtin-1",5).commit();
        new BinderStateStore(state).save(java.util.Arrays.asList("Absen","Nilai","Jurnal","Materi","Soal"),5,2,0);
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            ViewTestUtils.awaitBinderLayout(scenario);
            for(int i=0;i<4;i++){scenario.onActivity(a->nextSpread(binder(a)));SystemClock.sleep(500);}
            scenario.onActivity(a->binder(a).addTwoPages());SystemClock.sleep(500);
            assertEquals(6,counts.getInt("spreads:builtin-1",5));
            assertEquals(5,counts.getInt("spreads:builtin-2",5));
            java.lang.reflect.Field spread=BinderView.class.getDeclaredField("spreadIndex");spread.setAccessible(true);
            scenario.onActivity(a->{try{assertEquals(5,spread.getInt(binder(a)));}catch(IllegalAccessException e){throw new AssertionError(e);}});
            scenario.recreate();ViewTestUtils.awaitBinderLayout(scenario);
            for(int i=0;i<5;i++){scenario.onActivity(a->nextSpread(binder(a)));SystemClock.sleep(500);}
            scenario.onActivity(a->{try{assertEquals(5,spread.getInt(binder(a)));}catch(IllegalAccessException e){throw new AssertionError(e);}});
        } finally {state.edit().clear().commit();counts.edit().clear().commit();}
    }

    @Test public void journalStartsWithOneSpreadAndKeepsLegacyPagesReachable() throws Exception {
        Context ctx=ApplicationProvider.getApplicationContext();SharedPreferences state=ctx.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE),counts=ctx.getSharedPreferences("tab_page_counts",Context.MODE_PRIVATE),inks=ctx.getSharedPreferences("home_page_ink",Context.MODE_PRIVATE),objects=ctx.getSharedPreferences("home_page_objects",Context.MODE_PRIVATE),journal=ctx.getSharedPreferences("teaching_schedule",Context.MODE_PRIVATE);
        state.edit().clear().commit();counts.edit().clear().commit();inks.edit().clear().commit();objects.edit().clear().commit();journal.edit().clear().commit();new BinderStateStore(state).save(java.util.Arrays.asList("Absen","Nilai","Jurnal","Materi","Soal"),5,2,0);
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ViewTestUtils.awaitBinderLayout(scenario);java.lang.reflect.Method count=BinderView.class.getDeclaredMethod("tabSpreadCount",int.class);count.setAccessible(true);scenario.onActivity(a->{try{BinderView v=binder(a);assertEquals(1,count.invoke(v,2));assertEquals(1,v.journalSpreadCount());v.addTwoPages();}catch(Exception e){throw new AssertionError(e);}});SystemClock.sleep(500);assertEquals(2,counts.getInt("spreads:builtin-1",0));counts.edit().remove("spreads:builtin-1").commit();inks.edit().putString("tab_page_v1:builtin-1:7","{}").commit();scenario.onActivity(a->{try{assertEquals(4,count.invoke(binder(a),2));}catch(Exception e){throw new AssertionError(e);}});
        }finally{state.edit().clear().commit();counts.edit().clear().commit();inks.edit().clear().commit();objects.edit().clear().commit();journal.edit().clear().commit();}
    }

}
