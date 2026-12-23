package id.minilauncher;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;

/** Seven independent rows by twelve slots, including both time rows. */
final class ScheduleStore {
    static final int ROWS=7, COLS=12;
    private final SharedPreferences prefs;
    private String[][] values=new String[ROWS][COLS];
    private boolean readable=true;
    ScheduleStore(SharedPreferences prefs){
        this.prefs=prefs;
        for(int r=0;r<ROWS;r++)java.util.Arrays.fill(values[r],"");
        try {
            String saved=prefs.getString("schedule_v1",null);if(saved==null)return;
            JSONArray rows=new JSONArray(saved);if(rows.length()!=ROWS)throw new JSONException("rows");
            for(int r=0;r<ROWS;r++){JSONArray cols=rows.getJSONArray(r);if(cols.length()!=COLS)throw new JSONException("cols");for(int c=0;c<COLS;c++)values[r][c]=cols.getString(c);}
        } catch(JSONException | ClassCastException e){readable=false;}
    }
    boolean readable(){return readable;}
    String get(int row,int col){return values[row][col];}
    boolean set(int row,int col,String text){
        if(!readable || row<0 || row>=ROWS || col<0 || col>=COLS || text==null)return false;
        String[][] copy=new String[ROWS][];for(int r=0;r<ROWS;r++)copy[r]=values[r].clone();copy[row][col]=text.trim();
        JSONArray rows=new JSONArray();for(String[] cells:copy)rows.put(new JSONArray(java.util.Arrays.asList(cells)));
        if(!prefs.edit().putString("schedule_v1",rows.toString()).commit())return false;
        values=copy;return true;
    }
}
