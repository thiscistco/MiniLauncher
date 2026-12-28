package id.minilauncher;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class LinedAgendaViewTest {
    private static void send(LinedAgendaView view,int action,float x,float y){
        long time=SystemClock.uptimeMillis();MotionEvent.PointerProperties p=new MotionEvent.PointerProperties();p.id=0;p.toolType=MotionEvent.TOOL_TYPE_STYLUS;
        MotionEvent.PointerCoords c=new MotionEvent.PointerCoords();c.x=x;c.y=y;c.pressure=1;c.size=1;
        MotionEvent e=MotionEvent.obtain(time,time,action,1,new MotionEvent.PointerProperties[]{p},new MotionEvent.PointerCoords[]{c},0,0,1,1,0,0,InputDevice.SOURCE_STYLUS,0);
        view.dispatchTouchEvent(e);e.recycle();
    }
    @Test public void recognizeDifferentLinesWithoutLosingEmptyLines() throws Exception {
        CountDownLatch done=new CountDownLatch(1);AtomicReference<LinedAgendaView> ref=new AtomicReference<>();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            scenario.onActivity(a->{
                LinedAgendaView v=new LinedAgendaView(a,"");ref.set(v);FrameLayout root=(FrameLayout)((FrameLayout)a.findViewById(android.R.id.content)).getChildAt(0);root.addView(v,new FrameLayout.LayoutParams(500,400));
                final int[] count={0};v.configure((ink,success,failure)->success.accept(count[0]++==0?"Satu":"Tiga"),s->{if(v.canSave() && v.text().equals("Satu\n\nTiga"))done.countDown();});v.setModelReady(true);
                float h=2*9.5f*a.getResources().getDisplayMetrics().heightPixels/600f;
                send(v,MotionEvent.ACTION_DOWN,10,h*.5f);send(v,MotionEvent.ACTION_UP,16,h*.7f);
                send(v,MotionEvent.ACTION_DOWN,10,h*2.5f);send(v,MotionEvent.ACTION_UP,16,h*2.7f);
                assertFalse(v.canSave());
            });
            assertTrue("Each line is recognized separately",done.await(10,TimeUnit.SECONDS));
            scenario.onActivity(a->{LinedAgendaView v=ref.get();assertEquals("Satu\n\nTiga",v.text());assertTrue(v.canSave());v.close();});
        }
    }
    @Test public void cancelledPenStrokeIsRetainedOnItsOwnLine() throws Exception {
        CountDownLatch done=new CountDownLatch(1);AtomicReference<LinedAgendaView> ref=new AtomicReference<>();
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            scenario.onActivity(a->{
                LinedAgendaView v=new LinedAgendaView(a,"");ref.set(v);
                FrameLayout root=(FrameLayout)((FrameLayout)a.findViewById(android.R.id.content)).getChildAt(0);
                root.addView(v,new FrameLayout.LayoutParams(500,400));
                v.configure((ink,success,failure)->success.accept("123, ya!"),status->{if(v.canSave() && v.text().equals("\n123, ya!"))done.countDown();});v.setModelReady(true);
                float h=2*9.5f*a.getResources().getDisplayMetrics().heightPixels/600f;
                send(v,MotionEvent.ACTION_DOWN,10,h+1);send(v,MotionEvent.ACTION_MOVE,14,h*1.7f);
                send(v,MotionEvent.ACTION_CANCEL,14,h*1.7f);assertFalse(v.canSave());
            });
            assertTrue("Cancelled input must not silently discard ink",done.await(8,TimeUnit.SECONDS));
            scenario.onActivity(a->{assertEquals("\n123, ya!",ref.get().text());ref.get().close();});
        }
    }
    @Test public void ruledLinesUseTwoGridCells(){
        android.content.Context c=androidx.test.core.app.ApplicationProvider.getApplicationContext();LinedAgendaView v=new LinedAgendaView(c,"");
        v.layout(0,0,500,300);Bitmap image=Bitmap.createBitmap(500,300,Bitmap.Config.ARGB_8888);v.draw(new Canvas(image));
        float step=2*9.5f*c.getResources().getDisplayMetrics().heightPixels/600f;int y=Math.round(step);
        int darkest=255;for(int dy=-1;dy<=1;dy++)darkest=Math.min(darkest,Color.red(image.getPixel(220,y+dy)));
        assertTrue("A thin dark guide belongs at two grid cells",darkest<180);image.recycle();
    }
    @Test public void manualEditAndUndoPreserveEmptyLinesAndPendingInk(){android.content.Context c=androidx.test.core.app.ApplicationProvider.getApplicationContext();LinedAgendaView v=new LinedAgendaView(c,"Satu\n\nTiga");v.layout(0,0,500,400);assertTrue(v.setSelectedText("Baru"));assertEquals("Baru\n\nTiga",v.text());v.undoPending();assertEquals("Satu\n\nTiga",v.text());float h=2*9.5f*c.getResources().getDisplayMetrics().heightPixels/600f;long t=SystemClock.uptimeMillis();MotionEvent down=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,10,h*2.5f,0),up=MotionEvent.obtain(t,t+1,MotionEvent.ACTION_UP,10,h*2.5f,0);v.dispatchTouchEvent(down);v.dispatchTouchEvent(up);down.recycle();up.recycle();assertEquals(2,v.selectedLine());assertTrue(v.setSelectedText("Empat"));assertEquals("Satu\n\nEmpat",v.text());v.undoPending();assertEquals("Satu\n\nTiga",v.text());send(v,MotionEvent.ACTION_DOWN,10,h*.5f);send(v,MotionEvent.ACTION_UP,16,h*.7f);assertFalse(v.canSave());assertFalse(v.setSelectedText("Jangan hilang"));assertEquals("Satu\n\nTiga",v.text());v.undoPending();assertTrue(v.canSave());assertTrue(v.setSelectedText("Lima"));assertEquals("Lima\n\nTiga",v.text());v.close();}
}
