package id.minilauncher;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class BookThicknessTest {
    @Test public void depthTracksAllTabLeavesAndSpreads() {
        assertEquals(2f,BinderView.paperBlockDepth(-1,5,0,true),.001f);
        assertEquals(6f,BinderView.paperBlockDepth(-1,5,0,false),.001f);
        float previous=1;
        for(int tab=0;tab<5;tab++) for(int spread=0;spread<5;spread++) {
            float left=BinderView.paperBlockDepth(tab,5,spread,true);
            float right=BinderView.paperBlockDepth(tab,5,spread,false);
            assertTrue(left>previous);assertEquals(8f,left+right,.001f);previous=left;
        }
        assertEquals(6f,previous,.001f);
        assertTrue(BinderView.paperBlockDepth(2,6,0,true)<BinderView.paperBlockDepth(2,5,0,true));
    }
}
