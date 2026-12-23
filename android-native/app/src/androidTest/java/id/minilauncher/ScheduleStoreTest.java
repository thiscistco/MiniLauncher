package id.minilauncher;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class ScheduleStoreTest {
    @Test public void storesIndependentCellsAndProtectsInvalidData() {
        Context context=ApplicationProvider.getApplicationContext();
        SharedPreferences prefs=context.getSharedPreferences("schedule_test",Context.MODE_PRIVATE);prefs.edit().clear().commit();
        ScheduleStore store=new ScheduleStore(prefs);assertTrue(store.readable());
        assertTrue(store.set(0,0," 07.00 "));assertTrue(store.set(6,0,"08.00"));assertTrue(store.set(1,11,"Matematika"));
        assertFalse(store.set(7,0,"invalid"));assertFalse(store.set(0,12,"invalid"));
        ScheduleStore reload=new ScheduleStore(prefs);assertEquals("07.00",reload.get(0,0));assertEquals("08.00",reload.get(6,0));assertEquals("Matematika",reload.get(1,11));assertEquals("",reload.get(2,11));
        assertTrue(reload.set(1,11,""));assertEquals("",new ScheduleStore(prefs).get(1,11));
        prefs.edit().putString("schedule_v1","bad").commit();ScheduleStore bad=new ScheduleStore(prefs);assertFalse(bad.readable());assertFalse(bad.set(0,0,"new"));assertEquals("bad",prefs.getString("schedule_v1",""));prefs.edit().clear().commit();
    }
}
