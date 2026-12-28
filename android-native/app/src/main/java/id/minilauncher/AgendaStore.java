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
    private final List<String>[] lists,bodies,audios;
    private boolean readable=true;
    @SuppressWarnings("unchecked") AgendaStore(SharedPreferences prefs) {
        this.prefs=prefs;lists=new List[]{new ArrayList<String>(),new ArrayList<String>()};bodies=new List[]{new ArrayList<String>(),new ArrayList<String>()};audios=new List[]{new ArrayList<String>(),new ArrayList<String>()};
        try {
            for(int k=0;k<2;k++) {
                JSONArray a=new JSONArray(prefs.getString("agenda_titles_"+k,"[]"));
                for(int i=0;i<a.length();i++){
                    Object item=a.get(i);
                    if(item instanceof String){lists[k].add((String)item);bodies[k].add("");audios[k].add("");}
                    else if(item instanceof JSONObject){JSONObject o=(JSONObject)item;lists[k].add(o.getString("title"));bodies[k].add(o.getString("body"));audios[k].add(o.optString("audio", ""));}
                    else throw new JSONException("Invalid note");
                }
            }
        } catch(JSONException | ClassCastException e) {readable=false;}
    }
    boolean readable(){return readable;}
    List<String> list(int category){return java.util.Collections.unmodifiableList(lists[category]);}
    String body(int category,int index){return bodies[category].get(index);}
    String audio(int category,int index){return audios[category].get(index);}
    boolean add(int category,String title){return add(category,title,"");}
    boolean add(int category,String title,String body) {
        return add(category,title,body,"");
    }
    boolean add(int category,String title,String body,String audio) {
        if(!readable || category<0 || category>1 || title==null || title.trim().isEmpty() || body==null || audio==null)return false;
        lists[category].add(clean(title));bodies[category].add(body);audios[category].add(audio);if(save())return true;int last=lists[category].size()-1;lists[category].remove(last);bodies[category].remove(last);audios[category].remove(last);return false;
    }
    boolean edit(int from,int index,int to,String title){return from>=0 && from<2 && index>=0 && index<lists[from].size() && edit(from,index,to,title,body(from,index));}
    boolean edit(int from,int index,int to,String title,String body) {
        return from>=0 && from<2 && index>=0 && index<lists[from].size() && edit(from,index,to,title,body,audio(from,index));
    }
    boolean edit(int from,int index,int to,String title,String body,String audio) {
        if(!readable || from<0 || from>1 || to<0 || to>1 || index<0 || index>=lists[from].size() || title==null || title.trim().isEmpty() || body==null || audio==null)return false;
        String previousTitle=lists[from].get(index),previousBody=bodies[from].get(index),previousAudio=audios[from].get(index);
        if(from==to){lists[from].set(index,clean(title));bodies[from].set(index,body);audios[from].set(index,audio);}
        else {lists[from].remove(index);bodies[from].remove(index);audios[from].remove(index);lists[to].add(clean(title));bodies[to].add(body);audios[to].add(audio);}
        if(save())return true;
        if(from==to){lists[from].set(index,previousTitle);bodies[from].set(index,previousBody);audios[from].set(index,previousAudio);}else{int last=lists[to].size()-1;lists[to].remove(last);bodies[to].remove(last);audios[to].remove(last);lists[from].add(index,previousTitle);bodies[from].add(index,previousBody);audios[from].add(index,previousAudio);}return false;
    }
    boolean remove(int category,int index) {
        if(!readable || category<0 || category>1 || index<0 || index>=lists[category].size())return false;
        String title=lists[category].remove(index),body=bodies[category].remove(index),audio=audios[category].remove(index);if(save())return true;lists[category].add(index,title);bodies[category].add(index,body);audios[category].add(index,audio);return false;
    }
    private static String clean(String title){return title.replaceAll("^[\\t ]+|[\\t ]+$","");}
    private JSONArray encode(int k){JSONArray a=new JSONArray();for(int i=0;i<lists[k].size();i++){JSONObject o=new JSONObject();try{o.put("title",lists[k].get(i));o.put("body",bodies[k].get(i));o.put("audio",audios[k].get(i));}catch(JSONException impossible){throw new IllegalStateException(impossible);}a.put(o);}return a;}
    private boolean save(){return prefs.edit().putString("agenda_titles_0",encode(0).toString()).putString("agenda_titles_1",encode(1).toString()).commit();}
}
