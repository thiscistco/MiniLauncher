package id.minilauncher;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public final class JournalGeometryTest {
    @Test public void fiveTablesFitInsideTwoPages(){float gridTop=97.2f,cy=9.5f;assertEquals(3,BinderView.journalSlots(0));assertEquals(2,BinderView.journalSlots(1));for(int side=0;side<2;side++)for(int slot=0;slot<BinderView.journalSlots(side);slot++){assertEquals(side==1&&slot==1?9:10,BinderView.journalRows(side,slot));float start=gridTop+(1+14*slot)*cy,end=start+(4+BinderView.journalRows(side,slot))*cy;assertTrue(end<=gridTop+45*cy);assertEquals(slot,BinderView.journalSlotAt(side,start+.1f));assertEquals(slot,BinderView.journalSlotAt(side,end-.1f));}assertEquals(-1,BinderView.journalSlotAt(1,gridTop+28*cy+.1f));}
    @Test public void tenOneGridRowsHaveIndependentHitRegions(){float top=125.7f,cy=9.5f;assertEquals(-1,BinderView.journalRowAt(top+cy,top));for(int row=0;row<10;row++){assertEquals(row,BinderView.journalRowAt(top+(2+row+.01f)*cy,top));assertEquals(row,BinderView.journalRowAt(top+(2+row+.99f)*cy,top));}assertEquals(-1,BinderView.journalRowAt(top+12*cy,top));}
}
