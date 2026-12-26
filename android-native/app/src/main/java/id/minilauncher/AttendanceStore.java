package id.minilauncher;

import android.content.SharedPreferences;
import org.json.JSONException;
import org.json.JSONObject;

/** Per-operation copy and synchronous commit. A failed commit disables editing. */
final class AttendanceStore {
    interface Change {void apply(JSONObject next) throws JSONException;}
    private final SharedPreferences prefs;
    private JSONObject data;
    private boolean readable=true;
    AttendanceStore(SharedPreferences prefs){this.prefs=prefs;try{String raw=prefs.getString("data",null);data=raw==null?AttendanceData.empty():AttendanceData.validate(new JSONObject(raw));}catch(JSONException|ClassCastException e){readable=false;try{data=AttendanceData.empty();}catch(JSONException impossible){throw new IllegalStateException(impossible);}}}
    boolean readable(){return readable;}
    JSONObject snapshot() throws JSONException{return AttendanceData.copy(data);}
    boolean restore(JSONObject incoming) throws JSONException {JSONObject next=AttendanceData.validate(AttendanceData.copy(incoming));if(!prefs.edit().putString("data",next.toString()).commit()){readable=false;return false;}data=next;readable=true;return true;}
    boolean change(Change change) throws JSONException {if(!readable)return false;JSONObject next=AttendanceData.copy(data);change.apply(next);AttendanceData.validate(next);if(!prefs.edit().putString("data",next.toString()).commit()){readable=false;return false;}data=next;return true;}
}
