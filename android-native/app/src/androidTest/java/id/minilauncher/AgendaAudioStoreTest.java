package id.minilauncher;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public final class AgendaAudioStoreTest {
    @Test public void legacyAndAudioSurviveEditAndCategoryMove(){
        Context context=ApplicationProvider.getApplicationContext();SharedPreferences prefs=context.getSharedPreferences("test_agenda_audio",Context.MODE_PRIVATE);prefs.edit().clear().putString("agenda_titles_0","[\"Lama\",{\"title\":\"Dua\",\"body\":\"Isi\"}]").commit();
        AgendaStore store=new AgendaStore(prefs);assertTrue(store.readable());assertEquals("",store.audio(0,0));assertEquals("Isi",store.body(0,1));assertTrue(store.edit(0,1,1,"Baru","Isi\nKedua","note-123.audio"));
        store=new AgendaStore(prefs);assertEquals("Lama",store.list(0).get(0));assertEquals("Baru",store.list(1).get(0));assertEquals("Isi\nKedua",store.body(1,0));assertEquals("note-123.audio",store.audio(1,0));assertTrue(store.edit(1,0,1,"Edit","Isi"));store=new AgendaStore(prefs);assertEquals("note-123.audio",store.audio(1,0));assertTrue(store.remove(1,0));assertEquals(0,new AgendaStore(prefs).list(1).size());prefs.edit().clear().commit();
    }
}
