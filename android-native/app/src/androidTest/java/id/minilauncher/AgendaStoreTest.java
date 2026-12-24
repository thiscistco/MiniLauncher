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
        assertTrue(reload.edit(0,0,0,"Rapat baru"));assertEquals("Rapat baru",new AgendaStore(p).list(0).get(0));
        assertFalse(reload.edit(0,0,1," "));assertTrue(reload.edit(0,0,1,"Pindah"));
        assertEquals(1,new AgendaStore(p).list(0).size());assertEquals("Pindah",new AgendaStore(p).list(1).get(1));
        assertTrue(reload.add(0,"\n\nBaris ketiga"));assertEquals("\n\nBaris ketiga",new AgendaStore(p).list(0).get(1));
        assertTrue(reload.remove(1,1));assertEquals(1,new AgendaStore(p).list(1).size());
        p.edit().putString("agenda_titles_0","invalid").commit();AgendaStore bad=new AgendaStore(p);assertFalse(bad.readable());assertFalse(bad.add(0,"lain"));assertEquals("invalid",p.getString("agenda_titles_0",""));p.edit().clear().commit();
    }
    @Test public void legacyTitlesAndSeparateBodiesSurviveReloadAndMove(){
        Context c=ApplicationProvider.getApplicationContext();SharedPreferences p=c.getSharedPreferences("note_migration_test",Context.MODE_PRIVATE);p.edit().clear().putString("agenda_titles_0","[\"Lama\"]").commit();
        AgendaStore s=new AgendaStore(p);assertEquals("Lama",s.list(0).get(0));assertEquals("",s.body(0,0));
        assertTrue(s.edit(0,0,1,"Baru","Satu\n\nTiga"));AgendaStore reload=new AgendaStore(p);
        assertEquals("Baru",reload.list(1).get(0));assertEquals("Satu\n\nTiga",reload.body(1,0));
        assertTrue(reload.remove(1,0));assertTrue(new AgendaStore(p).list(1).isEmpty());p.edit().clear().commit();
    }
}
