package id.minilauncher;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/** Open-Meteo request and parsing, independent of drawing and screen state. */
final class WeatherClient {
    private static final String ENDPOINT = "https://api.open-meteo.com/v1/forecast"
            + "?latitude=-6.7063&longitude=111.3414&current=temperature_2m%2Cweather_code"
            + "&hourly=weather_code%2Cis_day&daily=weather_code%2Ctemperature_2m_min%2Ctemperature_2m_max"
            + "&timeformat=unixtime&forecast_days=4&timezone=Asia%2FJakarta";
    static final class Hour {
        final long seconds; final int code, day;
        Hour(long seconds,int code,int day){this.seconds=seconds;this.code=code;this.day=day;}
    }
    static final class Day {
        final String key; final int code; final double min,max;
        Day(String key,int code,double min,double max){this.key=key;this.code=code;this.min=min;this.max=max;}
    }
    static final class Snapshot {
        final double temperature; final int code; final List<Hour> hours; final List<Day> days;
        Snapshot(double temperature,int code,List<Hour> hours,List<Day> days){
            this.temperature=temperature;this.code=code;
            this.hours=Collections.unmodifiableList(hours);this.days=Collections.unmodifiableList(days);
        }
    }
    static Snapshot load() throws IOException, JSONException {
        HttpURLConnection connection=(HttpURLConnection)new URL(ENDPOINT).openConnection();
        connection.setConnectTimeout(12000); connection.setReadTimeout(12000);
        connection.setRequestProperty("Accept","application/json");
        try {
            if(connection.getResponseCode()!=200)throw new IOException("Weather request failed");
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            try(InputStream in=connection.getInputStream()) {
                byte[] buffer=new byte[8192]; int n;
                while((n=in.read(buffer))!=-1) {
                    if(bytes.size()+n>1024*1024)throw new IOException("Weather response too large");
                    bytes.write(buffer,0,n);
                }
            }
            return parse(new JSONObject(bytes.toString("UTF-8")));
        } finally { connection.disconnect(); }
    }
    static Snapshot parse(JSONObject data) throws JSONException {
        JSONObject current=data.getJSONObject("current");
        double temp=current.getDouble("temperature_2m"); int code=current.getInt("weather_code");
        if(Double.isNaN(temp)||Double.isInfinite(temp))throw new JSONException("Invalid temperature");
        List<Hour> hours=new ArrayList<>();
        JSONObject hourly=data.optJSONObject("hourly");
        if(hourly!=null) {
            JSONArray times=hourly.optJSONArray("time"), codes=hourly.optJSONArray("weather_code"), daylight=hourly.optJSONArray("is_day");
            if(times!=null && codes!=null) for(int i=0;i<times.length();i++) {
                if(times.isNull(i)||i>=codes.length()||codes.isNull(i))continue;
                long time=times.optLong(i,Long.MIN_VALUE); int c=codes.optInt(i,Integer.MIN_VALUE);
                if(time!=Long.MIN_VALUE&&c!=Integer.MIN_VALUE)hours.add(new Hour(time,c,daylight==null?-1:daylight.optInt(i,-1)));
            }
        }
        List<Day> days=new ArrayList<>();
        JSONObject daily=data.optJSONObject("daily");
        if(daily!=null) {
            JSONArray times=daily.optJSONArray("time"), codes=daily.optJSONArray("weather_code"), lows=daily.optJSONArray("temperature_2m_min"), highs=daily.optJSONArray("temperature_2m_max");
            int offset=data.optInt("utc_offset_seconds",25200);
            SimpleDateFormat formatter=new SimpleDateFormat("yyyy-MM-dd",Locale.US);formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
            if(times!=null)for(int i=0;i<times.length();i++) {
                if(times.isNull(i))continue;
                long time=times.optLong(i,Long.MIN_VALUE);if(time==Long.MIN_VALUE)continue;
                String key=formatter.format(new Date((time+offset)*1000L));
                days.add(new Day(key,codes==null?-1:codes.optInt(i,-1),lows==null?Double.NaN:lows.optDouble(i,Double.NaN),highs==null?Double.NaN:highs.optDouble(i,Double.NaN)));
            }
        }
        return new Snapshot(temp,code,hours,days);
    }
    static List<Hour> nextThreeHours(List<Hour> hours,long nowMillis) {
        List<Hour> next=new ArrayList<>();
        for(Hour h:hours)if(h.seconds*1000L>nowMillis && next.size()<3)next.add(h);
        return next;
    }
    static Day dayAfter(List<Day> days,long nowMillis,int offset) {
        java.util.Calendar day=java.util.Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta"),Locale.US);
        day.setTimeInMillis(nowMillis);day.add(java.util.Calendar.DAY_OF_MONTH,offset);
        SimpleDateFormat key=new SimpleDateFormat("yyyy-MM-dd",Locale.US);key.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
        String date=key.format(day.getTime());
        for(Day entry:days)if(entry.key.equals(date))return entry;
        return null;
    }
    static String describe(int code) {
        if(code==0)return "Cerah";
        if(code>=1&&code<=3)return "Berawan";
        if(code==45||code==48)return "Berkabut";
        if((code>=51&&code<=67)||(code>=80&&code<=82))return "Hujan";
        if((code>=71&&code<=77)||code==85||code==86)return "Salju";
        if(code>=95&&code<=99)return "Badai petir";
        return "Kondisi lain";
    }
}
