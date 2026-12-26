package id.minilauncher;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public final class AttendancePrintPlanTest {
    @Test public void twoPagesKeepEveryStudentAndMeeting() throws Exception {
        JSONObject data=AttendanceData.empty();String c=AttendanceData.addClass(data,"XI A"),p=AttendanceData.addPeriod(data,c,"Jan–Mar",31);for(int i=0;i<36;i++)AttendanceData.addStudent(data,c,"00"+i,"Siswa "+i,"L");String id=AttendanceData.classById(data,c).getJSONArray("students").getJSONObject(35).getString("id");AttendanceData.setMark(data,c,p,id,31,"A");AttendancePrintPlan plan=AttendancePrintPlan.create(data,c,p);
        assertEquals(36,plan.students.size());assertEquals(1,plan.first(0));assertEquals(16,plan.last(0));assertEquals(17,plan.first(1));assertEquals(31,plan.last(1));assertEquals("A",plan.students.get(35).marks.get(30));assertEquals("",plan.students.get(35).marks.get(29));AttendanceData.setMark(data,c,p,id,31,"H");assertEquals("A",plan.students.get(35).marks.get(30));
    }
    @Test public void recognizerAcceptsOnlyUnambiguousCodes(){assertEquals("H",AttendanceData.recognizedMark(" h "));assertEquals("I",AttendanceData.recognizedMark("i"));assertEquals("S",AttendanceData.recognizedMark("S"));assertEquals("A",AttendanceData.recognizedMark("a"));for(String x:new String[]{"","0","I S","Hadir","l",null})assertNull(AttendanceData.recognizedMark(x));}
}
