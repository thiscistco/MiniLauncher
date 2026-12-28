package id.minilauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;

/** Explicit, unencrypted, size-limited application backup. Never reads arbitrary paths. */
final class LauncherBackup {
    static final String[] PREFS={"binder_state","agenda_v1","teaching_schedule","home_page_ink","home_page_objects","tab_page_counts","attendance_v1","calculator_history","clock_alarm_v1"};
    private static final int MAX_ARCHIVE=64*1024*1024, MAX_BINARY=32*1024*1024;
    private static final Pattern FILE=Pattern.compile("(?:page-[0-9a-f-]{36}\\.png|note-[A-Za-z0-9._-]+\\.audio)");
    static byte[] exportData(Context c) throws Exception {
        JSONObject prefs=new JSONObject(),files=new JSONObject();Set<String> references=new HashSet<>();
        for(String name:PREFS){JSONObject values=encode(c.getSharedPreferences(name,Context.MODE_PRIVATE).getAll());prefs.put(name,values);references.addAll(references(name,values));}
        int total=0;for(String name:references){File file=new File(c.getFilesDir(),name);if(!file.isFile())throw new IOException("Berkas catatan atau halaman tidak ditemukan: "+name);byte[] bytes=read(new FileInputStream(file),MAX_BINARY-total);total+=bytes.length;files.put(name,Base64.encodeToString(bytes,Base64.NO_WRAP));}
        byte[] result=new JSONObject().put("format","MiniLauncher backup").put("version",1).put("preferences",prefs).put("files",files).toString().getBytes(StandardCharsets.UTF_8);
        if(result.length>MAX_ARCHIVE)throw new IOException("Cadangan melebihi 64 MB.");return result;
    }
    static final class Data {final Map<String,Map<String,Object>> prefs;final Map<String,byte[]> files;Data(Map<String,Map<String,Object>> p,Map<String,byte[]> f){prefs=p;files=f;}}
    static Data parse(InputStream stream) throws Exception {
        byte[] input=read(stream,MAX_ARCHIVE);JSONObject root=new JSONObject(new String(input,StandardCharsets.UTF_8));if(!"MiniLauncher backup".equals(root.getString("format"))||root.getInt("version")!=1)throw new IOException("Format cadangan tidak didukung.");
        JSONObject raw=root.getJSONObject("preferences"),files=root.getJSONObject("files");if(raw.length()!=PREFS.length||files.length()>10000)throw new IOException("Isi cadangan tidak valid.");
        Map<String,Map<String,Object>> prefs=new LinkedHashMap<>();Set<String> refs=new HashSet<>();for(String name:PREFS){JSONObject value=raw.getJSONObject(name);Map<String,Object> entries=decode(value);if("attendance_v1".equals(name)&&entries.containsKey("data")){if(!(entries.get("data") instanceof String))throw new IOException("Data absen tidak valid.");AttendanceData.validate(new JSONObject((String)entries.get("data")));}prefs.put(name,entries);refs.addAll(references(name,value));}
        Map<String,byte[]> decoded=new LinkedHashMap<>();int total=0;Iterator<String> names=files.keys();while(names.hasNext()){String name=names.next();if(!FILE.matcher(name).matches())throw new IOException("Nama berkas cadangan tidak valid.");String encoded=files.getString(name);if(encoded.length()>((MAX_BINARY-total+2L)/3)*4+4)throw new IOException("Berkas terlalu besar.");byte[] bytes=Base64.decode(encoded,Base64.NO_WRAP);total+=bytes.length;if(total>MAX_BINARY)throw new IOException("Berkas melebihi 32 MB.");decoded.put(name,bytes);}
        if(!decoded.keySet().equals(refs))throw new IOException("Berkas dalam cadangan tidak lengkap atau tidak sesuai.");return new Data(prefs,decoded);
    }
    static void restore(Context c,Data data) throws Exception {
        Map<String,Map<String,?>> old=new LinkedHashMap<>();for(String name:PREFS)old.put(name,new HashMap<>(c.getSharedPreferences(name,Context.MODE_PRIVATE).getAll()));List<File> created=new ArrayList<>();
        try{for(Map.Entry<String,byte[]> entry:data.files.entrySet()){File f=new File(c.getFilesDir(),entry.getKey());if(f.exists()){if(!f.isFile()||!Arrays.equals(read(new FileInputStream(f),MAX_BINARY),entry.getValue()))throw new IOException("Berkas lokal dengan nama sama berbeda; restore dibatalkan.");}else{try(FileOutputStream out=new FileOutputStream(f)){created.add(f);out.write(entry.getValue());out.getFD().sync();}}}
            for(String name:PREFS)if(!write(c.getSharedPreferences(name,Context.MODE_PRIVATE),data.prefs.get(name)))throw new IOException("Penyimpanan gagal.");
        }catch(Exception e){boolean rollback=true;for(String name:PREFS)rollback&=write(c.getSharedPreferences(name,Context.MODE_PRIVATE),old.get(name));if(rollback)for(File f:created)f.delete();if(!rollback)throw new IOException("Restore gagal dan pemulihan data lama tidak selesai. Jangan hapus aplikasi; simpan cadangan.",e);throw e;}
    }
    private static Set<String> references(String group,JSONObject values)throws Exception{
        Set<String> result=new HashSet<>();if("agenda_v1".equals(group)){for(int k=0;k<2;k++){JSONObject typed=values.optJSONObject("agenda_titles_"+k);if(typed==null)continue;if(!"s".equals(typed.getString("t")))throw new IOException("Data catatan tidak valid.");JSONArray notes=new JSONArray(typed.getString("v"));for(int i=0;i<notes.length();i++){Object entry=notes.get(i);if(entry instanceof JSONObject){String audio=((JSONObject)entry).optString("audio","");if(!audio.isEmpty()){if(!FILE.matcher(audio).matches()||!audio.startsWith("note-"))throw new IOException("Nama rekaman tidak valid.");result.add(audio);}}else if(!(entry instanceof String))throw new IOException("Data catatan tidak valid.");}}}
        else if("home_page_objects".equals(group)){Iterator<String> it=values.keys();while(it.hasNext()){JSONObject typed=values.getJSONObject(it.next());if(!"s".equals(typed.getString("t")))throw new IOException("Data halaman tidak valid.");JSONObject page=new JSONObject(typed.getString("v"));JSONArray objects=page.getJSONArray("objects");for(int i=0;i<objects.length();i++){JSONObject o=objects.getJSONObject(i);int type=o.getInt("type");if(type==4||type==5){String name=o.getString("text");if(!FILE.matcher(name).matches()||!name.startsWith("page-"))throw new IOException("Nama gambar tidak valid.");result.add(name);}}}}
        return result;
    }
    private static JSONObject encode(Map<String,?> map)throws Exception{JSONObject out=new JSONObject();for(Map.Entry<String,?> e:map.entrySet()){Object v=e.getValue();String t;if(v instanceof String)t="s";else if(v instanceof Boolean)t="b";else if(v instanceof Integer)t="i";else if(v instanceof Long)t="l";else if(v instanceof Float)t="f";else if(v instanceof Set){t="a";JSONArray a=new JSONArray();for(Object x:(Set<?>)v){if(!(x instanceof String))throw new IOException("Tipe data tidak didukung.");a.put(x);}v=a;}else throw new IOException("Tipe data tidak didukung.");out.put(e.getKey(),new JSONObject().put("t",t).put("v",v));}return out;}
    private static Map<String,Object> decode(JSONObject json)throws Exception{if(json.length()>100000)throw new IOException("Terlalu banyak data.");Map<String,Object> out=new LinkedHashMap<>();Iterator<String> it=json.keys();while(it.hasNext()){String key=it.next();if(key.length()>1024)throw new IOException("Kunci terlalu panjang.");JSONObject v=json.getJSONObject(key);String type=v.getString("t");Object value;switch(type){case "s":value=v.getString("v");break;case "b":value=v.getBoolean("v");break;case "i":value=v.getInt("v");break;case "l":value=v.getLong("v");break;case "f":value=(float)v.getDouble("v");if(!Float.isFinite((float)value))throw new IOException("Angka tidak valid.");break;case "a":JSONArray a=v.getJSONArray("v");Set<String> set=new HashSet<>();for(int i=0;i<a.length();i++)set.add(a.getString(i));value=set;break;default:throw new IOException("Tipe data tidak valid.");}out.put(key,value);}return out;}
    @SuppressWarnings("unchecked") private static boolean write(SharedPreferences p,Map<String,?> values){SharedPreferences.Editor e=p.edit().clear();for(Map.Entry<String,?> v:values.entrySet()){Object x=v.getValue();if(x instanceof String)e.putString(v.getKey(),(String)x);else if(x instanceof Boolean)e.putBoolean(v.getKey(),(boolean)x);else if(x instanceof Integer)e.putInt(v.getKey(),(int)x);else if(x instanceof Long)e.putLong(v.getKey(),(long)x);else if(x instanceof Float)e.putFloat(v.getKey(),(float)x);else if(x instanceof Set)e.putStringSet(v.getKey(),(Set<String>)x);}return e.commit();}
    private static byte[] read(InputStream input,int limit)throws IOException{if(input==null||limit<0)throw new IOException("Berkas tidak dapat dibaca.");try(InputStream in=input;ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buffer=new byte[8192];int n,total=0;while((n=in.read(buffer))!=-1){total+=n;if(total>limit)throw new IOException("Berkas melebihi batas ukuran.");out.write(buffer,0,n);}return out.toByteArray();}}
    private LauncherBackup(){}
}
