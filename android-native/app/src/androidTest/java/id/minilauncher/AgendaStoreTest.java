package id.minilauncher;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class AgendaStoreTest {
    @Test public void storesAndDeletesSeparateDuplicateTitles() {
        Context context=ApplicationProvider.getApplicationContext();
        SharedPreferences p=context.getSharedPreferences("agenda_test",Context.MODE_PRIVATE);p.edit().clear().commit();
        AgendaStore a=new AgendaStore(p);assertFalse(a.add(0,"  "));assertTrue(a.add(0," Rapat "));assertTrue(a.add(1,"Tugas"));assertTrue(a.add(0,"Rapat"));
        AgendaStore reload=new AgendaStore(p);assertEquals(2,reload.list(0).size());assertEquals("Rapat",reload.list(0).get(0));assertEquals("Tugas",reload.list(1).get(0));
        assertTrue(reload.remove(0,0));assertEquals(1,new AgendaStore(p).list(0).size());assertEquals(1,new AgendaStore(p).list(1).size());
        p.edit().putString("agenda_titles_0","invalid").commit();AgendaStore bad=new AgendaStore(p);assertFalse(bad.readable());assertFalse(bad.add(0,"lain"));assertEquals("invalid",p.getString("agenda_titles_0",""));p.edit().clear().commit();
    }
}
