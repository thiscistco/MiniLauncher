package id.minilauncher;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import java.util.ArrayList;
import java.util.List;

/** Separate lists keep ordering and duplicates; invalid saved data is never overwritten. */
final class AgendaStore {
    private final SharedPreferences prefs;
    private final List<String>[] lists;
    private boolean readable=true;
    @SuppressWarnings("unchecked") AgendaStore(SharedPreferences prefs) {
        this.prefs=prefs;lists=new List[]{new ArrayList<String>(),new ArrayList<String>()};
        try {
            for(int k=0;k<2;k++) {
                JSONArray a=new JSONArray(prefs.getString("agenda_titles_"+k,"[]"));
                for(int i=0;i<a.length();i++)lists[k].add(a.getString(i));
            }
        } catch(JSONException | ClassCastException e) {readable=false;}
    }
    boolean readable(){return readable;}
    List<String> list(int category){return java.util.Collections.unmodifiableList(lists[category]);}
    boolean add(int category,String title) {
        if(!readable || title==null || title.trim().isEmpty())return false;
        lists[category].add(clean(title));save(category);return true;
    }
    boolean edit(int from,int index,int to,String title) {
        if(!readable || from<0 || from>1 || to<0 || to>1 || index<0 || index>=lists[from].size() || title==null || title.trim().isEmpty())return false;
        if(from==to)lists[from].set(index,clean(title));
        else {lists[from].remove(index);lists[to].add(clean(title));}
        prefs.edit().putString("agenda_titles_0",new JSONArray(lists[0]).toString())
                .putString("agenda_titles_1",new JSONArray(lists[1]).toString()).apply();
        return true;
    }
    boolean remove(int category,int index) {
        if(!readable || index<0 || index>=lists[category].size())return false;
        lists[category].remove(index);save(category);return true;
    }
    private static String clean(String title){return title.replaceAll("^[\\t ]+|[\\t ]+$","");}
    private void save(int category){prefs.edit().putString("agenda_titles_"+category,new JSONArray(lists[category]).toString()).apply();}
}
