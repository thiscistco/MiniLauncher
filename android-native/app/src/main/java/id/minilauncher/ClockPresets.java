package id.minilauncher;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;

/** JSON lists fail closed to avoid overwriting unreadable user data. */
final class ClockPresets {
    private final SharedPreferences prefs;private final String key;private JSONArray values;private boolean readable=true;
    ClockPresets(SharedPreferences prefs,String key){this.prefs=prefs;this.key=key;try{values=new JSONArray(prefs.getString(key,"[]"));for(int i=0;i<values.length();i++)values.getJSONObject(i);}catch(Exception e){readable=false;values=new JSONArray();}}
    boolean readable(){return readable;}
    int size(){return values.length();}
    org.json.JSONObject get(int i){try{return values.getJSONObject(i);}catch(JSONException e){throw new IllegalStateException(e);}}
    boolean add(org.json.JSONObject value){if(!readable)return false;values.put(value);save();return true;}
    boolean remove(int index){if(!readable || index<0||index>=values.length())return false;values.remove(index);save();return true;}
    private void save(){prefs.edit().putString(key,values.toString()).apply();}
}
