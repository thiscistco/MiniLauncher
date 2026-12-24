package id.minilauncher;

import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class InkPadViewTest {
    private MotionEvent event(int action,int tool,long time,float x,float y) {
        MotionEvent.PointerProperties properties=new MotionEvent.PointerProperties();properties.id=0;properties.toolType=tool;
        MotionEvent.PointerCoords coords=new MotionEvent.PointerCoords();coords.x=x;coords.y=y;coords.pressure=1;coords.size=1;
        return MotionEvent.obtain(time,time,action,1,new MotionEvent.PointerProperties[]{properties},new MotionEvent.PointerCoords[]{coords},0,0,1,1,0,0,InputDevice.SOURCE_STYLUS,0);
    }
    @Test public void stylusIsCapturedAndFingerIsIgnored() {
        InkPadView pad=new InkPadView(ApplicationProvider.getApplicationContext());long t=SystemClock.uptimeMillis();
        MotionEvent finger=event(MotionEvent.ACTION_DOWN,MotionEvent.TOOL_TYPE_FINGER,t,10,10);
        assertFalse(pad.onTouchEvent(finger));finger.recycle();assertFalse(pad.hasInk());
        MotionEvent down=event(MotionEvent.ACTION_DOWN,MotionEvent.TOOL_TYPE_STYLUS,t,10,10);
        MotionEvent up=event(MotionEvent.ACTION_UP,MotionEvent.TOOL_TYPE_STYLUS,t+30,40,20);
        assertTrue(pad.onTouchEvent(down));assertTrue(pad.onTouchEvent(up));down.recycle();up.recycle();
        assertTrue(pad.hasInk());assertEquals(1,pad.ink().getStrokes().size());
        pad.undo();assertFalse(pad.hasInk());
    }
    @Test public void cancelledStrokeIsNotLost() {
        InkPadView pad=new InkPadView(ApplicationProvider.getApplicationContext());long t=SystemClock.uptimeMillis();
        MotionEvent down=event(MotionEvent.ACTION_DOWN,MotionEvent.TOOL_TYPE_STYLUS,t,10,10);
        MotionEvent move=event(MotionEvent.ACTION_MOVE,MotionEvent.TOOL_TYPE_STYLUS,t+15,30,20);
        MotionEvent cancel=event(MotionEvent.ACTION_CANCEL,MotionEvent.TOOL_TYPE_STYLUS,t+30,30,20);
        assertTrue(pad.onTouchEvent(down));assertTrue(pad.onTouchEvent(move));assertTrue(pad.onTouchEvent(cancel));
        assertTrue(pad.hasInk());assertEquals(1,pad.ink().getStrokes().size());
        down.recycle();move.recycle();cancel.recycle();
    }
}
