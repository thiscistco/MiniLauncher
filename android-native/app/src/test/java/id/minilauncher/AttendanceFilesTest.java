package id.minilauncher;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public final class AttendanceFilesTest {
    @Test public void backupRoundTripAndInvalidRejection() throws Exception {
        JSONObject data=AttendanceData.empty();String c=AttendanceData.addClass(data,"XI IPA"),p=AttendanceData.addPeriod(data,c,"Jan–Mar",30);AttendanceData.addStudent(data,c,"001234","Ayu","P");String s=AttendanceData.classById(data,c).getJSONArray("students").getJSONObject(0).getString("id");AttendanceData.setMark(data,c,p,s,1,"H");
        JSONObject restored=AttendanceFiles.parseBackup(AttendanceFiles.backup(data));assertEquals("001234",AttendanceData.classById(restored,c).getJSONArray("students").getJSONObject(0).getString("nisn"));assertEquals("H",AttendanceData.periodById(restored,c,p).getJSONObject("marks").getJSONObject(s).getString("1"));
        for(String bad:new String[]{"{}","{\"format\":\"minilauncher-absen-backup\",\"version\":2,\"data\":{}}","{\"format\":\"minilauncher-absen-backup\",\"version\":1,\"data\":{}}"}){try{AttendanceFiles.parseBackup(bad);fail();}catch(JSONException expected){}}
    }
    @Test public void csvImportPreservesZeroAndValidatesAllRows() throws Exception {
        List<String[]> incoming=AttendanceFiles.parseStudents("\ufeff\"NISN\",\"Nama\",\"L/P\"\r\n\"0012\",\"Dewi, Sri\",P\r\n003,Budi,L\r\n");assertEquals("0012",incoming.get(0)[0]);assertEquals("Dewi, Sri",incoming.get(0)[1]);
        JSONObject data=AttendanceData.empty();String c=AttendanceData.addClass(data,"X");AttendanceFiles.appendStudents(data,c,incoming);assertEquals(2,AttendanceData.classById(data,c).getJSONArray("students").length());
        for(String bad:new String[]{"NISN,Nama,L/P\n1,Ayu,X","NISN,Nama,L/P\n1,\"Ayu,P","NISN,Nama,L/P\n1,A\"yu,P"}){try{AttendanceFiles.parseStudents(bad);fail();}catch(JSONException expected){}}
        JSONObject full=AttendanceData.empty();String id=AttendanceData.addClass(full,"A");for(int i=0;i<35;i++)AttendanceData.addStudent(full,id,"1","Siswa "+i,"L");try{AttendanceFiles.appendStudents(full,id,incoming);fail();}catch(JSONException expected){}assertEquals(35,AttendanceData.classById(full,id).getJSONArray("students").length());
    }
    @Test public void csvExportProtectsFormulaAndMarks() throws Exception {
        JSONObject data=AttendanceData.empty();String c=AttendanceData.addClass(data,"X"),p=AttendanceData.addPeriod(data,c,"Q1",2);AttendanceData.addStudent(data,c,"0012","=1+1\nA","P");String student=AttendanceData.classById(data,c).getJSONArray("students").getJSONObject(0).getString("id");AttendanceData.setMark(data,c,p,student,2,"S");String csv=AttendanceFiles.csv(data,c,p);assertTrue(csv.contains("\"'0012\""));assertTrue(csv.contains("\"'=1+1\nA\""));assertTrue(csv.contains(",\"\",\"S\""));
    }
}
