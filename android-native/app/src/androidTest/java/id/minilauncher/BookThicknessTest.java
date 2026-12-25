package id.minilauncher;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public final class BookThicknessTest {
    @Test public void depthMovesAcrossTheFiveSpreads() {
        assertEquals(4,BinderView.paperBlockDepth(-1,0,true));
        assertEquals(4,BinderView.paperBlockDepth(-1,0,false));
        for(int i=0;i<5;i++) {
            assertEquals(2+i,BinderView.paperBlockDepth(0,i,true));
            assertEquals(6-i,BinderView.paperBlockDepth(0,i,false));
        }
    }
}
