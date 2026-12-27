package id.minilauncher;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable print snapshot: identities on page one and meeting numbers split across both pages. */
final class AttendancePrintPlan {
    static final class Student {final String number,nisn,name,sex;final List<String> marks;Student(String number,String nisn,String name,String sex,List<String> marks){this.number=number;this.nisn=nisn;this.name=name;this.sex=sex;this.marks=Collections.unmodifiableList(marks);}}
    final String className,periodName;final int meetings;final List<Student> students;final List<String> dates;
    private AttendancePrintPlan(String c,String p,int m,List<Student> s,List<String> d){className=c;periodName=p;meetings=m;students=Collections.unmodifiableList(s);dates=Collections.unmodifiableList(d);}
    String heading(int meeting){String date=dates.get(meeting-1);return date.isEmpty()?"P"+meeting+" --/--":AttendanceData.displayDate(date);}
    static AttendancePrintPlan create(JSONObject source,String classId,String periodId) throws JSONException {
        JSONObject data=AttendanceData.validate(AttendanceData.copy(source)),c=AttendanceData.classById(data,classId),p=AttendanceData.periodById(data,classId,periodId);int total=p.getInt("meetings");JSONArray people=c.getJSONArray("students");JSONObject marks=p.getJSONObject("marks");List<Student> result=new ArrayList<>();
        for(int i=0;i<people.length();i++){JSONObject s=people.getJSONObject(i),row=marks.optJSONObject(s.getString("id"));List<String> values=new ArrayList<>();for(int n=1;n<=total;n++)values.add(row==null?"":row.optString(Integer.toString(n),""));result.add(new Student(Integer.toString(i+1),s.getString("nisn"),s.getString("name"),s.getString("sex"),values));}
        List<String> dates=new ArrayList<>();for(int n=1;n<=total;n++)dates.add(AttendanceData.meetingDate(p,n));return new AttendancePrintPlan(c.getString("name"),p.getString("name"),total,result,dates);
    }
    int first(int page){checkPage(page);return page==0?1:(meetings+1)/2+1;}
    int last(int page){checkPage(page);return page==0?(meetings+1)/2:meetings;}
    private static void checkPage(int page){if(page<0||page>1)throw new IllegalArgumentException("Halaman tidak valid.");}
}
