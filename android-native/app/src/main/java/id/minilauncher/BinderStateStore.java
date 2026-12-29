package id.minilauncher;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/** Small local state only; built-in tabs are supplied by the view, never persisted. */
final class BinderStateStore {
    static final String PREFERENCES = "binder_state";
    private static final String KEY = "state_v1";
    private static final int MAX_CUSTOM_TABS = 3;
    private final SharedPreferences preferences;

    static final class State {
        final List<String> customTabs = new ArrayList<>();
        final List<String> customIds = new ArrayList<>();
        int selected = -1;
        int sequence = 0;
    }
    BinderStateStore(SharedPreferences preferences) { this.preferences=preferences; }
    State load(int builtInCount) {
        State state=new State();
        try {
            String raw=preferences.getString(KEY,null);
            if(raw==null)return state;
            JSONObject json=new JSONObject(raw);
            JSONArray tabs=json.getJSONArray("customTabs");
            if(tabs.length()>MAX_CUSTOM_TABS)return state;
            for(int i=0;i<tabs.length();i++) {
                Object value=tabs.get(i);
                if(!(value instanceof String))return new State();
                String name=((String)value).trim();
                if(name.isEmpty()||name.length()>24)return new State();
                state.customTabs.add(name);
            }
            JSONArray ids=json.optJSONArray("customIds");
            if(ids!=null && ids.length()!=state.customTabs.size())return new State();
            for(int i=0;i<state.customTabs.size();i++) {
                String id=ids==null ? java.util.UUID.randomUUID().toString() : ids.optString(i,"");
                if(!id.matches("[a-f0-9-]{36}") || state.customIds.contains(id))return new State();
                state.customIds.add(id);
            }
            int selected=json.getInt("selected");
            int sequence=json.getInt("sequence");
            // Older installs had five built-ins, before Jadwal was inserted at index 0.
            int savedBuiltInCount=json.optInt("builtInCount",5);
            if(savedBuiltInCount != builtInCount && !(savedBuiltInCount==5 && builtInCount==6) && !(savedBuiltInCount==6 && builtInCount==5))
                return new State();
            if(selected< -1 || selected>=savedBuiltInCount+state.customTabs.size() || sequence<0)
                return new State();
            if(selected>=0 && savedBuiltInCount==5 && builtInCount==6) selected++;
            // The removed Jadwal page returns to Beranda; every other tab shifts left.
            if(selected>=0 && savedBuiltInCount==6 && builtInCount==5) selected--;
            // Old snapshots used Absen, Jurnal, Nilai; retain the selected logical tab.
            if(builtInCount==5 && json.optInt("tabOrder",1)<2 && (selected==1 || selected==2)) selected=3-selected;
            state.selected=selected;
            state.sequence=sequence;
            return state;
        } catch(JSONException | ClassCastException e) { return new State(); }
    }
    void save(List<String> allTabs,int builtInCount,int selected,int sequence) {
        State current=load(builtInCount);
        List<String> ids=new ArrayList<>(current.customIds);
        while(ids.size()<allTabs.size()-builtInCount)ids.add(java.util.UUID.randomUUID().toString());
        while(ids.size()>allTabs.size()-builtInCount)ids.remove(ids.size()-1);
        save(allTabs,ids,builtInCount,selected,sequence);
    }
    void save(List<String> allTabs,List<String> ids,int builtInCount,int selected,int sequence) {
        JSONArray custom=new JSONArray();
        for(int i=builtInCount;i<allTabs.size();i++)custom.put(allTabs.get(i));
        try {
            JSONObject json=new JSONObject();
            json.put("customTabs",custom);
            json.put("customIds",new JSONArray(ids));
            json.put("builtInCount",builtInCount);
            if(builtInCount==5)json.put("tabOrder",2);
            json.put("selected",selected);
            json.put("sequence",sequence);
            preferences.edit().putString(KEY,json.toString()).apply();
        } catch(JSONException e) { throw new IllegalStateException("Cannot serialize binder state",e); }
    }
}
