package id.minilauncher;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public final class JournalGeometryTest {
    @Test public void tenOneGridRowsHaveIndependentHitRegions(){float top=125.7f,cy=9.5f;assertEquals(-1,BinderView.journalRowAt(top+cy,top));for(int row=0;row<10;row++){assertEquals(row,BinderView.journalRowAt(top+(2+row+.01f)*cy,top));assertEquals(row,BinderView.journalRowAt(top+(2+row+.99f)*cy,top));}assertEquals(-1,BinderView.journalRowAt(top+12*cy,top));}
}
