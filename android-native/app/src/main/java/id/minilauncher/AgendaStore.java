package id.minilauncher;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.ArrayList;
import java.util.List;

/** Ordered notes; legacy strings remain readable as titles without a body. */
final class AgendaStore {
    private final SharedPreferences prefs;
    private final List<String>[] lists,bodies;
    private boolean readable=true;
    @SuppressWarnings("unchecked") AgendaStore(SharedPreferences prefs) {
        this.prefs=prefs;lists=new List[]{new ArrayList<String>(),new ArrayList<String>()};bodies=new List[]{new ArrayList<String>(),new ArrayList<String>()};
        try {
            for(int k=0;k<2;k++) {
                JSONArray a=new JSONArray(prefs.getString("agenda_titles_"+k,"[]"));
                for(int i=0;i<a.length();i++){
                    Object item=a.get(i);
                    if(item instanceof String){lists[k].add((String)item);bodies[k].add("");}
                    else if(item instanceof JSONObject){JSONObject o=(JSONObject)item;lists[k].add(o.getString("title"));bodies[k].add(o.getString("body"));}
                    else throw new JSONException("Invalid note");
                }
            }
        } catch(JSONException | ClassCastException e) {readable=false;}
    }
    boolean readable(){return readable;}
    List<String> list(int category){return java.util.Collections.unmodifiableList(lists[category]);}
    String body(int category,int index){return bodies[category].get(index);}
    boolean add(int category,String title){return add(category,title,"");}
    boolean add(int category,String title,String body) {
        if(!readable || category<0 || category>1 || title==null || title.trim().isEmpty() || body==null)return false;
        lists[category].add(clean(title));bodies[category].add(body);save();return true;
    }
    boolean edit(int from,int index,int to,String title){return from>=0 && from<2 && index>=0 && index<lists[from].size() && edit(from,index,to,title,body(from,index));}
    boolean edit(int from,int index,int to,String title,String body) {
        if(!readable || from<0 || from>1 || to<0 || to>1 || index<0 || index>=lists[from].size() || title==null || title.trim().isEmpty() || body==null)return false;
        if(from==to){lists[from].set(index,clean(title));bodies[from].set(index,body);}
        else {lists[from].remove(index);bodies[from].remove(index);lists[to].add(clean(title));bodies[to].add(body);}
        save();return true;
    }
    boolean remove(int category,int index) {
        if(!readable || category<0 || category>1 || index<0 || index>=lists[category].size())return false;
        lists[category].remove(index);bodies[category].remove(index);save();return true;
    }
    private static String clean(String title){return title.replaceAll("^[\\t ]+|[\\t ]+$","");}
    private JSONArray encode(int k){JSONArray a=new JSONArray();for(int i=0;i<lists[k].size();i++){JSONObject o=new JSONObject();try{o.put("title",lists[k].get(i));o.put("body",bodies[k].get(i));}catch(JSONException impossible){throw new IllegalStateException(impossible);}a.put(o);}return a;}
    private void save(){prefs.edit().putString("agenda_titles_0",encode(0).toString()).putString("agenda_titles_1",encode(1).toString()).apply();}
}
