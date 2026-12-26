package id.minilauncher;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class AttendanceStoreTest {
    @Test public void persistsAndRefusesCorruptData() throws Exception {
        Context context=ApplicationProvider.getApplicationContext();SharedPreferences prefs=context.getSharedPreferences("attendance_store_test",Context.MODE_PRIVATE);prefs.edit().clear().commit();
        try{
            AttendanceStore store=new AttendanceStore(prefs);final String[] ids=new String[3];assertTrue(store.change(data->ids[0]=AttendanceData.addClass(data,"XI")));assertTrue(store.change(data->AttendanceData.addStudent(data,ids[0],"00123","Dewi","P")));ids[1]=AttendanceData.classById(store.snapshot(),ids[0]).getJSONArray("students").getJSONObject(0).getString("id");assertTrue(store.change(data->ids[2]=AttendanceData.addPeriod(data,ids[0],"Jan–Mar",24)));assertTrue(store.change(data->AttendanceData.setMark(data,ids[0],ids[2],ids[1],1,"H")));
            AttendanceStore reloaded=new AttendanceStore(prefs);JSONObject c=AttendanceData.classById(reloaded.snapshot(),ids[0]);assertEquals("00123",c.getJSONArray("students").getJSONObject(0).getString("nisn"));assertEquals("H",AttendanceData.periodById(reloaded.snapshot(),ids[0],ids[2]).getJSONObject("marks").getJSONObject(ids[1]).getString("1"));
            String before=prefs.getString("data","");try{reloaded.change(data->AttendanceData.setMark(data,ids[0],ids[2],ids[1],1,"?"));fail();}catch(JSONException expected){}assertEquals(before,prefs.getString("data",""));
            JSONObject backup=AttendanceFiles.parseBackup(AttendanceFiles.backup(reloaded.snapshot()));prefs.edit().putString("data","invalid json").commit();AttendanceStore broken=new AttendanceStore(prefs);assertFalse(broken.readable());assertFalse(broken.change(data->AttendanceData.addClass(data,"jangan simpan")));assertEquals("invalid json",prefs.getString("data",""));assertTrue(broken.restore(backup));assertTrue(broken.readable());assertEquals("H",AttendanceData.periodById(broken.snapshot(),ids[0],ids[2]).getJSONObject("marks").getJSONObject(ids[1]).getString("1"));
        }finally{prefs.edit().clear().commit();}
    }
}
