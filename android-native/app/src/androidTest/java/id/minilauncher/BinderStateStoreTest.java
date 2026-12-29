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
    @Test public void insertingJadwalPreservesLegacySelectedTab() {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences prefs=context.getSharedPreferences("binder_state_migration_test",Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        try {
            BinderStateStore store=new BinderStateStore(prefs);
            prefs.edit().putString("state_v1","{\"customTabs\":[\"Belajar\"],\"selected\":0,\"sequence\":1}").commit();
            assertEquals(1,store.load(6).selected); // Absen
            prefs.edit().putString("state_v1","{\"customTabs\":[\"Belajar\"],\"selected\":5,\"sequence\":1}").commit();
            BinderStateStore.State migrated=store.load(6);
            assertEquals(6,migrated.selected);
            assertEquals(Arrays.asList("Belajar"),migrated.customTabs);
            store.save(Arrays.asList("Jadwal","Absen","Jurnal","Nilai","Materi","Soal","Belajar"),6,migrated.selected,migrated.sequence);
            assertEquals(6,store.load(6).selected); // no second shift
            prefs.edit().putString("state_v1","{\"customTabs\":[],\"selected\":-1,\"sequence\":0}").commit();
            assertEquals(-1,store.load(6).selected);
        } finally {prefs.edit().clear().commit();}
    }

    @Test public void removingJadwalPreservesCustomTabsAndOtherSelections() {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences prefs=context.getSharedPreferences("binder_state_remove_jadwal_test",Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        try {
            BinderStateStore store=new BinderStateStore(prefs);
            for(int old=-1;old<=7;old++) {
                prefs.edit().putString("state_v1","{\"builtInCount\":6,\"customTabs\":[\"Belajar\",\"Kerja\"],\"selected\":"+old+",\"sequence\":3}").commit();
                BinderStateStore.State state=store.load(5);
                int expected=old<=0?-1:old-1; if(expected==1||expected==2)expected=3-expected;
                assertEquals(expected,state.selected);
                assertEquals(Arrays.asList("Belajar","Kerja"),state.customTabs);
                assertEquals(3,state.sequence);
            }
            store.save(Arrays.asList("Absen","Jurnal","Nilai","Materi","Soal","Belajar","Kerja"),5,6,3);
            assertEquals(6,store.load(5).selected);
        } finally {prefs.edit().clear().commit();}
    }

    @Test public void customIdsSurviveRenameAndDeletionOfAnotherTab() {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences prefs=context.getSharedPreferences("binder_stable_ids_test",Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        try {
            BinderStateStore store=new BinderStateStore(prefs);
            String first=java.util.UUID.randomUUID().toString(),second=java.util.UUID.randomUUID().toString();
            store.save(Arrays.asList("Absen","Jurnal","Nilai","Materi","Soal","Pertama","Kedua"),Arrays.asList(first,second),5,6,2);
            assertEquals(Arrays.asList(first,second),store.load(5).customIds);
            store.save(Arrays.asList("Absen","Jurnal","Nilai","Materi","Soal","Ganti nama"),Arrays.asList(second),5,5,2);
            assertEquals(Arrays.asList(second),store.load(5).customIds);
        } finally {prefs.edit().clear().commit();}
    }

    @Test public void swappedBuiltinsPreserveLegacySelectionAndNewSelection() {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences prefs=context.getSharedPreferences("binder_tab_order_test",Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        try {
            BinderStateStore store=new BinderStateStore(prefs);
            for(int old=1;old<=2;old++) {
                prefs.edit().putString("state_v1","{\"customTabs\":[],\"selected\":"+old+",\"sequence\":0}").commit();
                assertEquals(3-old,store.load(5).selected);
                store.save(Arrays.asList("Absen","Nilai","Jurnal","Materi","Soal"),5,3-old,0);
                assertEquals(3-old,store.load(5).selected);
            }
        } finally {prefs.edit().clear().commit();}
    }

}
