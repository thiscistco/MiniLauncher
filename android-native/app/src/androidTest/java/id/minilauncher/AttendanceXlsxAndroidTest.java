package id.minilauncher;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.List;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class AttendanceXlsxAndroidTest {
    @Test public void exportsAndImportsOnAndroidXmlParser() throws Exception {
        JSONObject data=AttendanceData.empty();String c=AttendanceData.addClass(data,"X A"),p=AttendanceData.addPeriod(data,c,"Jan–Mar",30);AttendanceData.addStudent(data,c,"001234","Ayu","P");byte[] workbook=AttendanceXlsx.export(data,c,p);List<String[]> rows=AttendanceXlsx.parseStudents(workbook);assertEquals(1,rows.size());assertArrayEquals(new String[]{"001234","Ayu","P"},rows.get(0));
    }
}
