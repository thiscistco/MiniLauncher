package id.minilauncher;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

/** Validated versioned data, independent of Android storage and view code. */
final class AttendanceData {
    private AttendanceData(){}
    static JSONObject empty() throws JSONException {return new JSONObject().put("version",1).put("classes",new JSONArray());}
    private static boolean objectString(JSONObject o,String key,int limit,boolean nonempty){Object v=o.opt(key);return v instanceof String && ((String)v).length()<=limit && (!nonempty||!((String)v).trim().isEmpty());}
    private static boolean id(String s){return s!=null&&s.matches("[A-Za-z0-9-]{1,100}");}
    static JSONObject validate(JSONObject root) throws JSONException {
        if(root==null||!(root.opt("version") instanceof Number)||((Number)root.opt("version")).doubleValue()!=1.0||!(root.opt("classes") instanceof JSONArray))throw new JSONException("Format data absen tidak valid.");
        JSONArray classes=root.getJSONArray("classes");if(classes.length()>200)throw new JSONException("Terlalu banyak kelas.");Set<String> classIds=new HashSet<>();
        for(int i=0;i<classes.length();i++){
            JSONObject c=classes.getJSONObject(i);String cid=c.optString("id","");if(!id(cid)||!classIds.add(cid)||!objectString(c,"name",100,true)||!(c.opt("students") instanceof JSONArray)||!(c.opt("periods") instanceof JSONArray))throw new JSONException("Data kelas tidak valid.");
            JSONArray students=c.getJSONArray("students"),periods=c.getJSONArray("periods");if(students.length()>36||periods.length()>200)throw new JSONException("Batas data terlampaui.");Set<String> studentIds=new HashSet<>(),periodIds=new HashSet<>();
            for(int j=0;j<students.length();j++){JSONObject s=students.getJSONObject(j);String sid=s.optString("id","");if(!id(sid)||!studentIds.add(sid)||!objectString(s,"name",120,true)||!objectString(s,"nisn",40,false)||!objectString(s,"sex",1,false)||!(s.getString("sex").equals("L")||s.getString("sex").equals("P")||s.getString("sex").isEmpty()))throw new JSONException("Data siswa tidak valid.");}
            for(int j=0;j<periods.length();j++){
                JSONObject p=periods.getJSONObject(j);String pid=p.optString("id","");Object meetingValue=p.opt("meetings");if(!id(pid)||!periodIds.add(pid)||!objectString(p,"name",100,true)||!(meetingValue instanceof Number)||((Number)meetingValue).doubleValue()!=((Number)meetingValue).intValue()||p.getInt("meetings")<2||p.getInt("meetings")>60||!(p.opt("marks") instanceof JSONObject))throw new JSONException("Data periode tidak valid.");
                if(p.has("dates")){if(!(p.opt("dates") instanceof JSONObject))throw new JSONException("Tanggal pertemuan tidak valid.");JSONObject dates=p.getJSONObject("dates");Iterator<String> keys=dates.keys();while(keys.hasNext()){String k=keys.next();if(!k.matches("[1-9][0-9]{0,1}")||Integer.parseInt(k)>p.getInt("meetings")||!(dates.opt(k) instanceof String)||!validDate(dates.getString(k)))throw new JSONException("Tanggal pertemuan tidak valid.");}}
                JSONObject marks=p.getJSONObject("marks");Iterator<String> it=marks.keys();while(it.hasNext()){String sid=it.next();if(!studentIds.contains(sid)||!(marks.opt(sid) instanceof JSONObject))throw new JSONException("Referensi siswa tidak valid.");JSONObject rows=marks.getJSONObject(sid);Iterator<String> n=rows.keys();while(n.hasNext()){String key=n.next();if(!key.matches("[1-9][0-9]{0,1}")||Integer.parseInt(key)>p.getInt("meetings")||!(rows.opt(key) instanceof String)||!(rows.getString(key).equals("H")||rows.getString(key).equals("I")||rows.getString(key).equals("S")||rows.getString(key).equals("A")))throw new JSONException("Isi kehadiran tidak valid.");}}
            }
        }return root;
    }
    static JSONObject copy(JSONObject root) throws JSONException{return new JSONObject(root.toString());}
    static String newId(){return UUID.randomUUID().toString();}
    static JSONObject find(JSONArray array,String id) throws JSONException {for(int i=0;i<array.length();i++){JSONObject o=array.getJSONObject(i);if(o.getString("id").equals(id))return o;}throw new JSONException("Data tidak ditemukan.");}
    static JSONObject classById(JSONObject data,String id) throws JSONException{return find(data.getJSONArray("classes"),id);}
    static JSONObject periodById(JSONObject data,String classId,String periodId) throws JSONException{return find(classById(data,classId).getJSONArray("periods"),periodId);}
    static String addClass(JSONObject data,String name) throws JSONException {String id=newId();data.getJSONArray("classes").put(new JSONObject().put("id",id).put("name",name.trim()).put("students",new JSONArray()).put("periods",new JSONArray()));validate(data);return id;}
    static String addPeriod(JSONObject data,String classId,String name,int count) throws JSONException {String id=newId();classById(data,classId).getJSONArray("periods").put(new JSONObject().put("id",id).put("name",name.trim()).put("meetings",count).put("marks",new JSONObject()));validate(data);return id;}
    static void addStudent(JSONObject data,String classId,String nisn,String name,String sex) throws JSONException {classById(data,classId).getJSONArray("students").put(new JSONObject().put("id",newId()).put("nisn",nisn.trim()).put("name",name.trim()).put("sex",sex));validate(data);}
    static void addPagePair(JSONObject data,String classId,String periodId) throws JSONException {JSONObject p=periodById(data,classId,periodId);int current=p.getInt("meetings");if(current>=60)throw new JSONException("Maksimal 60 pertemuan.");p.put("meetings",AttendancePages.extendedMeetings(current));validate(data);}
    static boolean matchesTotal(String category,String mark){return "I/S".equals(category)?"I".equals(mark)||"S".equals(mark):("H".equals(category)||"A".equals(category))&&category.equals(mark);}
    static boolean validDate(String value){if(value==null||!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))return false;try{java.time.LocalDate date=java.time.LocalDate.parse(value);return date.getYear()>=1900&&date.getYear()<=9999;}catch(java.time.DateTimeException e){return false;}}
    static String meetingDate(JSONObject period,int meeting){JSONObject dates=period.optJSONObject("dates");return dates==null?"":dates.optString(Integer.toString(meeting),"");}
    static String displayDate(String date){return validDate(date)?date.substring(8,10)+"/"+date.substring(5,7):"--/--";}
    static void setMeetingDate(JSONObject data,String classId,String periodId,int meeting,String value) throws JSONException {JSONObject p=periodById(data,classId,periodId);if(meeting<1||meeting>p.getInt("meetings")||(!value.isEmpty()&&!validDate(value)))throw new JSONException("Tanggal tidak valid.");JSONObject dates=p.optJSONObject("dates");if(dates==null){dates=new JSONObject();p.put("dates",dates);}if(value.isEmpty())dates.remove(Integer.toString(meeting));else dates.put(Integer.toString(meeting),value);validate(data);}
    static void fillMeetingDates(JSONObject data,String classId,String periodId,String start,java.util.Set<Integer> weekdays) throws JSONException {if(!validDate(start)||weekdays==null||weekdays.isEmpty())throw new JSONException("Isi tanggal awal dan hari mengajar.");for(Integer day:weekdays)if(day==null||day<1||day>7)throw new JSONException("Hari tidak valid.");JSONObject period=periodById(data,classId,periodId),dates=new JSONObject();java.time.LocalDate date=java.time.LocalDate.parse(start);try{for(int n=1;n<=period.getInt("meetings");){if(date.getDayOfWeek().getValue()>=1&&weekdays.contains(date.getDayOfWeek().getValue()))dates.put(Integer.toString(n++),date.toString());if(n<=period.getInt("meetings"))date=date.plusDays(1);if(date.getYear()>9999)throw new JSONException("Jadwal melewati tahun yang didukung.");}}catch(java.time.DateTimeException e){throw new JSONException("Tanggal jadwal tidak valid.");}period.put("dates",dates);validate(data);}
    /** Accept only one recognised letter; ambiguous results are never mapped automatically. */
    static String recognizedMark(String text){if(text==null)return null;String value=text.trim().toUpperCase(java.util.Locale.ROOT);return value.equals("H")||value.equals("I")||value.equals("S")||value.equals("A")?value:null;}
    static void setMark(JSONObject data,String classId,String periodId,String studentId,int meeting,String value) throws JSONException {
        JSONObject c=classById(data,classId);find(c.getJSONArray("students"),studentId);JSONObject p=periodById(data,classId,periodId);if(meeting<1||meeting>p.getInt("meetings")||!(value.equals("")||value.equals("H")||value.equals("I")||value.equals("S")||value.equals("A")))throw new JSONException("Kehadiran tidak valid.");
        JSONObject marks=p.getJSONObject("marks"),row=marks.optJSONObject(studentId);if(row==null){row=new JSONObject();marks.put(studentId,row);}if(value.isEmpty())row.remove(Integer.toString(meeting));else row.put(Integer.toString(meeting),value);validate(data);
    }
}
