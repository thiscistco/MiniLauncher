package id.minilauncher;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/** Local home right page strokes, saved as normalized binder coordinates. */
final class PageInkStore {
    private static final String KEY="home_right_ink_v1";
    static final class Point {
        final float x,y;
        Point(float x,float y){this.x=x;this.y=y;}
    }
    static final class Stroke {
        final int tool;
        final int color;
        final List<Point> points=new ArrayList<>();
        Stroke(int tool){this(tool,defaultColor(tool));}
        Stroke(int tool,int color){this.tool=tool;this.color=color | 0xff000000;}
        private static int defaultColor(int tool){return tool==2?0xffe9b53d:tool==0?0xff515151:0xff1b1b1b;}
    }
    private final SharedPreferences prefs;
    private final String key;
    PageInkStore(SharedPreferences prefs){this(prefs,KEY);}
    PageInkStore(SharedPreferences prefs,String key){this.prefs=prefs;this.key=key;}
    List<Stroke> load() throws JSONException {
        List<Stroke> result=new ArrayList<>();
        String value=prefs.getString(key,null);if(value==null)return result;
        JSONObject root=new JSONObject(value);
        int version=root.getInt("version");
        if(version!=1 && version!=2)throw new JSONException("Unsupported ink version");
        JSONArray strokes=root.getJSONArray("strokes");
        for(int i=0;i<strokes.length();i++) {
            JSONObject item=strokes.getJSONObject(i);int tool=item.getInt("tool");
            if(tool<0||tool>2)throw new JSONException("Unknown tool");
            Stroke stroke;
            if(version==2) {
                Object valueColor=item.get("color");
                if(!(valueColor instanceof Number))throw new JSONException("Invalid ink color");
                stroke=new Stroke(tool,((Number)valueColor).intValue());
            } else stroke=new Stroke(tool);
            JSONArray points=item.getJSONArray("points");
            for(int j=0;j<points.length();j++) {
                JSONArray p=points.getJSONArray(j);float x=(float)p.getDouble(0),y=(float)p.getDouble(1);
                if(!Float.isFinite(x)||!Float.isFinite(y))throw new JSONException("Invalid coordinates");
                stroke.points.add(new Point(x,y));
            }
            if(stroke.points.isEmpty())throw new JSONException("Empty stroke");
            result.add(stroke);
        }
        return result;
    }
    boolean save(List<Stroke> strokes) {
        try {
            JSONArray array=new JSONArray();
            for(Stroke s:strokes) {
                JSONArray points=new JSONArray();
                for(Point p:s.points)points.put(new JSONArray().put(p.x).put(p.y));
                array.put(new JSONObject().put("tool",s.tool).put("color",s.color).put("points",points));
            }
            return prefs.edit().putString(key,new JSONObject().put("version",2).put("strokes",array).toString()).commit();
        } catch(JSONException e){return false;}
    }
}
