package id.minilauncher;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Independent daily journal tables; slot zero reuses the original per-page key. */
final class JournalStore {
    static final int ROWS=10, COLS=3;
    static final class Page {
        String date=""; final String[][] cells=new String[ROWS][COLS]; boolean readable=true;
        Page(){for(String[] row:cells)java.util.Arrays.fill(row,"");}
    }
    private final SharedPreferences prefs;
    JournalStore(SharedPreferences prefs){this.prefs=prefs;}
    private String key(int number,int slot){return "journal_page_v1:"+number+(slot==0?"":":"+slot);}
    Page load(int number){return load(number,0);}
    Page load(int number,int slot){
        Page page=new Page();
        if(number<1||slot<0||slot>2){page.readable=false;return page;}
        try{
            String raw=prefs.getString(key(number,slot),null);if(raw==null)return page;
            JSONObject obj=new JSONObject(raw);if(obj.getInt("version")!=1)throw new JSONException("version");
            page.date=obj.getString("date");if(page.date.length()>32)throw new JSONException("date");
            JSONArray rows=obj.getJSONArray("rows");if(rows.length()!=ROWS)throw new JSONException("rows");
            for(int r=0;r<ROWS;r++){JSONArray row=rows.getJSONArray(r);if(row.length()!=COLS)throw new JSONException("cols");for(int c=0;c<COLS;c++){String value=row.getString(c);if(value.length()>500)throw new JSONException("cell");page.cells[r][c]=value;}}
        }catch(JSONException | ClassCastException e){page.readable=false;}
        return page;
    }
    boolean save(int number,Page page){return save(number,0,page);}
    boolean save(int number,int slot,Page page){
        if(number<1||slot<0||slot>2||!page.readable||page.date.length()>32)return false;
        try{JSONObject obj=new JSONObject().put("version",1).put("date",page.date);JSONArray rows=new JSONArray();for(String[] values:page.cells){JSONArray row=new JSONArray();for(String value:values){if(value==null||value.length()>500)return false;row.put(value);}rows.put(row);}obj.put("rows",rows);return prefs.edit().putString(key(number,slot),obj.toString()).commit();}catch(JSONException e){return false;}
    }
}
