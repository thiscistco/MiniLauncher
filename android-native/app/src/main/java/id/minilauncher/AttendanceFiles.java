package id.minilauncher;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** JSON backup and UTF-8 CSV interchange shared by Android file-picker operations. */
final class AttendanceFiles {
    private AttendanceFiles(){}
    static String backup(JSONObject data) throws JSONException {return new JSONObject().put("format","minilauncher-absen-backup").put("version",1).put("data",AttendanceData.validate(AttendanceData.copy(data))).toString(2);}
    static JSONObject parseBackup(String text) throws JSONException {JSONObject envelope=new JSONObject(text);if(!"minilauncher-absen-backup".equals(envelope.optString("format"))||!(envelope.opt("version") instanceof Number)||((Number)envelope.opt("version")).doubleValue()!=1.0||!(envelope.opt("data") instanceof JSONObject))throw new JSONException("Format cadangan tidak dikenal.");return AttendanceData.validate(AttendanceData.copy(envelope.getJSONObject("data")));}
    static List<List<String>> parseCSV(String text) throws JSONException {
        List<List<String>> rows=new ArrayList<>();List<String> row=new ArrayList<>();StringBuilder value=new StringBuilder();boolean quoted=false,closed=false;
        for(int i=0;i<text.length();i++){char c=text.charAt(i);if(quoted){if(c=='"'){if(i+1<text.length()&&text.charAt(i+1)=='"'){value.append('"');i++;}else{quoted=false;closed=true;}}else value.append(c);}else if(c=='"'&&value.length()==0&&!closed)quoted=true;else if(c=='"')throw new JSONException("CSV tidak valid.");else if(c==','){row.add(value.toString());value.setLength(0);closed=false;}else if(c=='\r'||c=='\n'){row.add(value.toString());rows.add(row);row=new ArrayList<>();value.setLength(0);closed=false;if(c=='\r'&&i+1<text.length()&&text.charAt(i+1)=='\n')i++;}else if(closed){if(c!=' '&&c!='\t')throw new JSONException("CSV tidak valid.");}else value.append(c);}
        if(quoted)throw new JSONException("CSV tidak valid.");if(value.length()>0||!row.isEmpty()){row.add(value.toString());rows.add(row);}return rows;
    }
    static List<String[]> parseStudents(String text) throws JSONException {
        List<List<String>> rows=parseCSV(text.startsWith("\uFEFF")?text.substring(1):text);if(rows.isEmpty())throw new JSONException("CSV kosong.");List<String> header=rows.get(0);int nisn=-1,name=-1,sex=-1;for(int i=0;i<header.size();i++){String h=header.get(i).replace("\uFEFF","").trim().toLowerCase(Locale.ROOT);if(h.equals("nisn"))nisn=i;if(h.equals("nama"))name=i;if(h.equals("l/p")||h.equals("jenis kelamin")||h.equals("jenis kelamin(l/p)"))sex=i;}if(nisn<0||name<0||sex<0)throw new JSONException("Gunakan kolom NISN, Nama, L/P.");
        List<String[]> result=new ArrayList<>();for(int i=1;i<rows.size();i++){List<String> row=rows.get(i);boolean empty=true;for(String cell:row)if(!cell.trim().isEmpty()){empty=false;break;}if(empty)continue;String n=nisn<row.size()?row.get(nisn).trim():"",v=name<row.size()?row.get(name).trim():"",s=sex<row.size()?row.get(sex).trim().toUpperCase(Locale.ROOT):"";if(n.length()>40||v.isEmpty()||v.length()>120||!(s.equals("L")||s.equals("P")))throw new JSONException("NISN, nama, atau L/P tidak valid pada baris "+(i+1)+".");result.add(new String[]{n,v,s});if(result.size()>36)throw new JSONException("Maksimal 36 siswa.");}if(result.isEmpty())throw new JSONException("Tidak ada siswa untuk diimpor.");return result;
    }
    static void appendStudents(JSONObject data,String classId,List<String[]> students) throws JSONException {JSONObject c=AttendanceData.classById(data,classId);if(c.getJSONArray("students").length()+students.size()>36)throw new JSONException("Jumlah siswa melebihi 36; tidak ada siswa yang diimpor.");for(String[] s:students)AttendanceData.addStudent(data,classId,s[0],s[1],s[2]);}
    private static String field(String value,boolean forceText){String s=value==null?"":value;int i=0;while(i<s.length()&&(Character.isWhitespace(s.charAt(i))||Character.isSpaceChar(s.charAt(i))||s.charAt(i)<32))i++;if((forceText&&!s.isEmpty())||(i<s.length()&&"=+-@".indexOf(s.charAt(i))>=0))s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
    static String csv(JSONObject data,String classId,String periodId) throws JSONException {JSONObject c=AttendanceData.classById(data,classId),p=AttendanceData.periodById(data,classId,periodId);int count=p.getInt("meetings");StringBuilder out=new StringBuilder("\uFEFF\"No\",\"NISN\",\"Nama\",\"L/P\"");for(int n=1;n<=count;n++)out.append(',').append(field(AttendanceData.meetingDate(p,n).isEmpty()?"P"+n+" --/--":AttendanceData.displayDate(AttendanceData.meetingDate(p,n)),false));out.append("\r\n");JSONArray students=c.getJSONArray("students");JSONObject marks=p.getJSONObject("marks");for(int i=0;i<students.length();i++){JSONObject s=students.getJSONObject(i),row=marks.optJSONObject(s.getString("id"));out.append(field(Integer.toString(i+1),false)).append(',').append(field(s.getString("nisn"),true)).append(',').append(field(s.getString("name"),false)).append(',').append(field(s.getString("sex"),false));for(int n=1;n<=count;n++)out.append(',').append(field(row==null?"":row.optString(Integer.toString(n),""),false));out.append("\r\n");}return out.toString();}
}
