package id.minilauncher;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/** Versioned, separate storage so existing handwritten ink is never rewritten by inserts. */
final class PageObjectStore {
    private static final String KEY="home_right_objects_v1";
    static final int TABLE=1, GRAPH=2, TEXT=3, IMAGE=4, PDF=5, MAX_OBJECTS=2;
    static final class PageObject {
        final int type,rows,columns,slot;
        final String text;
        PageObject(int type,int rows,int columns,int slot) {this(type,rows,columns,slot,"");}
        PageObject(int type,int rows,int columns,int slot,String text) {this.type=type;this.rows=rows;this.columns=columns;this.slot=slot;this.text=text;}
    }
    private final SharedPreferences preferences;
    private final String key;
    PageObjectStore(SharedPreferences preferences){this(preferences,KEY);}
    PageObjectStore(SharedPreferences preferences,String key){this.preferences=preferences;this.key=key;}
    List<PageObject> load() throws JSONException {
        List<PageObject> result=new ArrayList<>();String raw=preferences.getString(key,null);
        if(raw==null)return result;
        JSONObject root=new JSONObject(raw);if(root.getInt("version")!=1)throw new JSONException("Unsupported object version");
        JSONArray items=root.getJSONArray("objects");if(items.length()>MAX_OBJECTS)throw new JSONException("Too many objects");
        boolean[] used=new boolean[MAX_OBJECTS];
        for(int i=0;i<items.length();i++) {
            JSONObject item=items.getJSONObject(i);int type=item.getInt("type"),slot=item.getInt("slot");
            int rows=item.getInt("rows"),columns=item.getInt("columns");
            String text=item.optString("text","");
            if((type!=TABLE && type!=GRAPH && type!=TEXT && type!=IMAGE && type!=PDF)||((type==IMAGE || type==PDF) && !text.matches("page-[0-9a-f-]{36}[.]png"))||text.length()>5000||(type==TEXT && text.trim().isEmpty())||slot<0||slot>=MAX_OBJECTS||used[slot]||rows<1||rows>8||columns<1||columns>8)
                throw new JSONException("Invalid page object");
            used[slot]=true;result.add(new PageObject(type,rows,columns,slot,text));
        }
        return result;
    }
    boolean save(List<PageObject> objects) {
        try {
            JSONArray items=new JSONArray();
            for(PageObject o:objects)items.put(new JSONObject().put("type",o.type).put("slot",o.slot).put("rows",o.rows).put("columns",o.columns).put("text",o.text));
            return preferences.edit().putString(key,new JSONObject().put("version",1).put("objects",items).toString()).commit();
        } catch(JSONException e){return false;}
    }
}
