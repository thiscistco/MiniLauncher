package id.minilauncher;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public final class AttendanceDataTest {
    @Test public void storesSeparateClassesPeriodsAndEmptyMarks() throws Exception {
        JSONObject data=AttendanceData.empty();String first=AttendanceData.addClass(data,"X A"),second=AttendanceData.addClass(data,"X B");AttendanceData.addStudent(data,first,"00123","Ayu","P");
        String id=AttendanceData.classById(data,first).getJSONArray("students").getJSONObject(0).getString("id");String period=AttendanceData.addPeriod(data,first,"Jan–Mar",30);String other=AttendanceData.addPeriod(data,first,"Apr–Jun",24);
        AttendanceData.setMark(data,first,period,id,1,"H");AttendanceData.setMark(data,first,period,id,30,"S");JSONObject marks=AttendanceData.periodById(data,first,period).getJSONObject("marks").getJSONObject(id);
        assertEquals("H",marks.getString("1"));assertEquals("S",marks.getString("30"));assertFalse(marks.has("2"));assertEquals(0,AttendanceData.classById(data,second).getJSONArray("students").length());assertEquals(0,AttendanceData.periodById(data,first,other).getJSONObject("marks").length());assertEquals("00123",AttendanceData.classById(data,first).getJSONArray("students").getJSONObject(0).getString("nisn"));
        AttendanceData.setMark(data,first,period,id,1,"");assertFalse(marks.has("1"));AttendanceData.validate(new JSONObject(data.toString()));
    }
    @Test public void rejectsInvalidMarksAndDanglingStudent() throws Exception {
        JSONObject data=AttendanceData.empty();String c=AttendanceData.addClass(data,"X"),p=AttendanceData.addPeriod(data,c,"Q1",3);AttendanceData.addStudent(data,c,"1","Budi","L");String s=AttendanceData.classById(data,c).getJSONArray("students").getJSONObject(0).getString("id");
        for(String code:new String[]{"?"," ","h"}){try{AttendanceData.setMark(AttendanceData.copy(data),c,p,s,1,code);fail();}catch(JSONException expected){}}
        try{AttendanceData.setMark(AttendanceData.copy(data),c,p,s,4,"H");fail();}catch(JSONException expected){}
        JSONObject bad=AttendanceData.copy(data);AttendanceData.periodById(bad,c,p).getJSONObject("marks").put("missing",new JSONObject().put("1","H"));try{AttendanceData.validate(bad);fail();}catch(JSONException expected){}
    }
    @Test public void rejectsDuplicateAndExcessStudents() throws Exception {
        JSONObject data=AttendanceData.empty();String c=AttendanceData.addClass(data,"X");for(int i=0;i<36;i++)AttendanceData.addStudent(data,c,"0"+i,"Siswa "+i,"L");
        try{AttendanceData.addStudent(AttendanceData.copy(data),c,"999","Siswa ekstra","P");fail();}catch(JSONException expected){}
        JSONObject duplicate=AttendanceData.copy(data);JSONArray students=AttendanceData.classById(duplicate,c).getJSONArray("students");students.getJSONObject(1).put("id",students.getJSONObject(0).getString("id"));try{AttendanceData.validate(duplicate);fail();}catch(JSONException expected){}
    }
    @org.junit.Test public void scheduleRetainsMarksAndSupportsManualDates() throws Exception {
        JSONObject data=AttendanceData.empty();String c=AttendanceData.addClass(data,"X"),p=AttendanceData.addPeriod(data,c,"Q1",4);AttendanceData.addStudent(data,c,"1","Ayu","P");String student=AttendanceData.classById(data,c).getJSONArray("students").getJSONObject(0).getString("id");AttendanceData.setMark(data,c,p,student,2,"H");
        AttendanceData.fillMeetingDates(data,c,p,"2028-02-28",new java.util.HashSet<>(java.util.Arrays.asList(1,3)));JSONObject period=AttendanceData.periodById(data,c,p);org.junit.Assert.assertEquals("2028-02-28",AttendanceData.meetingDate(period,1));org.junit.Assert.assertEquals("2028-03-01",AttendanceData.meetingDate(period,2));AttendanceData.setMeetingDate(data,c,p,2,"2028-03-02");org.junit.Assert.assertEquals("H",period.getJSONObject("marks").getJSONObject(student).getString("2"));org.junit.Assert.assertEquals("02/03",AttendanceData.displayDate(AttendanceData.meetingDate(period,2)));AttendanceData.validate(new JSONObject(data.toString()));try{AttendanceData.setMeetingDate(data,c,p,2,"2028-02-30");org.junit.Assert.fail();}catch(JSONException expected){}org.junit.Assert.assertEquals("2028-03-02",AttendanceData.meetingDate(period,2));
    }
    @org.junit.Test public void combinedSickAndPermissionTotalKeepsOriginalMarks() throws Exception {
        assertTrue(AttendanceData.matchesTotal("I/S","I"));assertTrue(AttendanceData.matchesTotal("I/S","S"));assertFalse(AttendanceData.matchesTotal("I/S","H"));assertFalse(AttendanceData.matchesTotal("I/S","A"));assertFalse(AttendanceData.matchesTotal("I/S",""));assertTrue(AttendanceData.matchesTotal("H","H"));assertTrue(AttendanceData.matchesTotal("A","A"));assertFalse(AttendanceData.matchesTotal("I","I"));
        JSONObject data=AttendanceData.empty();String c=AttendanceData.addClass(data,"X"),p=AttendanceData.addPeriod(data,c,"Q",2);AttendanceData.addStudent(data,c,"1","Ayu","P");AttendanceData.addStudent(data,c,"2","Budi","L");JSONArray people=AttendanceData.classById(data,c).getJSONArray("students");String a=people.getJSONObject(0).getString("id"),b=people.getJSONObject(1).getString("id");AttendanceData.setMark(data,c,p,a,1,"I");AttendanceData.setMark(data,c,p,b,1,"S");JSONObject marks=AttendanceData.periodById(data,c,p).getJSONObject("marks");int total=0;for(String id:new String[]{a,b})if(AttendanceData.matchesTotal("I/S",marks.getJSONObject(id).getString("1")))total++;assertEquals(2,total);AttendanceData.validate(new JSONObject(data.toString()));assertEquals("I",marks.getJSONObject(a).getString("1"));assertEquals("S",marks.getJSONObject(b).getString("1"));
    }
}
