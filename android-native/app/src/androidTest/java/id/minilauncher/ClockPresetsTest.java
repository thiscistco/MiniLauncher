package id.minilauncher;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class ClockPresetsTest {
    @Test public void persistsListsAndRefusesToOverwriteInvalidData() throws Exception {
        Context c=ApplicationProvider.getApplicationContext();SharedPreferences p=c.getSharedPreferences("clock_presets_test",Context.MODE_PRIVATE);p.edit().clear().commit();
        ClockPresets list=new ClockPresets(p,"saved");assertTrue(list.readable());assertTrue(list.add(new JSONObject().put("h",6).put("m",30).put("days",2)));
        ClockPresets reload=new ClockPresets(p,"saved");assertEquals(1,reload.size());assertEquals(2,reload.get(0).getInt("days"));assertTrue(reload.remove(0));assertEquals(0,new ClockPresets(p,"saved").size());
        p.edit().putString("saved","bad").commit();ClockPresets broken=new ClockPresets(p,"saved");assertFalse(broken.readable());assertFalse(broken.add(new JSONObject()));assertEquals("bad",p.getString("saved",""));p.edit().clear().commit();
    }
}
