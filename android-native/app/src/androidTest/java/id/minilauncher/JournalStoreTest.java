package id.minilauncher;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public final class JournalStoreTest {
    @Test public void pagesRemainIndependentAndMalformedDataIsNotOverwritten(){Context c=ApplicationProvider.getApplicationContext();SharedPreferences prefs=c.getSharedPreferences("journal_test",Context.MODE_PRIVATE);prefs.edit().clear().commit();JournalStore store=new JournalStore(prefs);JournalStore.Page first=store.load(1);first.date="15/12/2026";first.cells[0][1]="Aljabar";assertTrue(store.save(1,first));JournalStore.Page second=store.load(2);second.cells[9][0]="Matematika";assertTrue(store.save(2,second));assertEquals("15/12/2026",store.load(1).date);assertEquals("Aljabar",store.load(1).cells[0][1]);assertEquals("Matematika",store.load(2).cells[9][0]);assertEquals("",store.load(3).cells[0][1]);prefs.edit().putString("journal_page_v1:3","invalid").commit();JournalStore.Page broken=store.load(3);assertFalse(broken.readable);assertFalse(store.save(3,broken));assertEquals("invalid",prefs.getString("journal_page_v1:3",null));prefs.edit().clear().commit();}
}
