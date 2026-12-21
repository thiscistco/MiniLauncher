package id.minilauncher;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.Arrays;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class BinderStateStoreTest {
    @Test public void persistsCustomTabsAndSelectionAndHandlesInvalidState() {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences prefs=context.getSharedPreferences("binder_state_test",Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        try {
            BinderStateStore store=new BinderStateStore(prefs);
            BinderStateStore.State initial=store.load(5);
            assertEquals(-1,initial.selected);assertTrue(initial.customTabs.isEmpty());
            store.save(Arrays.asList("Absen","Jurnal","Nilai","Materi","Soal","Belajar","Kerja"),5,6,3);
            BinderStateStore.State restored=new BinderStateStore(prefs).load(5);
            assertEquals(Arrays.asList("Belajar","Kerja"),restored.customTabs);
            assertEquals(6,restored.selected);assertEquals(3,restored.sequence);
            store.save(Arrays.asList("Absen","Jurnal","Nilai","Materi","Soal","Kerja"),5,5,3);
            restored=store.load(5);
            assertEquals(Arrays.asList("Kerja"),restored.customTabs);
            assertEquals(5,restored.selected);assertEquals(3,restored.sequence);
            prefs.edit().putString("state_v1","{broken").commit();
            restored=store.load(5);
            assertTrue(restored.customTabs.isEmpty());assertEquals(-1,restored.selected);
        } finally { prefs.edit().clear().commit(); }
    }
}
