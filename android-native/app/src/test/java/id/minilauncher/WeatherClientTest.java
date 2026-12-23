package id.minilauncher;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public final class WeatherClientTest {
    @Test public void parsesCurrentHoursAndJakartaDayRollover() throws Exception {
        JSONObject response = new JSONObject("{\"utc_offset_seconds\":25200,"
                + "\"current\":{\"temperature_2m\":27.6,\"weather_code\":61},"
                + "\"hourly\":{\"time\":[1767200400,1767204000],\"weather_code\":[1,61],\"is_day\":[0,1]},"
                + "\"daily\":{\"time\":[1767200400],\"weather_code\":[61],\"temperature_2m_min\":[24.5],\"temperature_2m_max\":[31.2]}}");
        WeatherClient.Snapshot result=WeatherClient.parse(response);
        assertEquals(27.6,result.temperature,.001);assertEquals(61,result.code);
        assertEquals(2,result.hours.size());assertEquals(0,result.hours.get(0).day);
        assertEquals("2026-01-01",result.days.get(0).key);
        assertEquals(24.5,result.days.get(0).min,.001);
        assertEquals("Hujan",WeatherClient.describe(result.code));
    }
    @Test public void toleratesMissingForecastArrays() throws Exception {
        WeatherClient.Snapshot result=WeatherClient.parse(new JSONObject("{\"current\":{\"temperature_2m\":30,\"weather_code\":0}}"));
        assertTrue(result.hours.isEmpty());assertTrue(result.days.isEmpty());
    }
    @Test(expected=JSONException.class) public void rejectsMissingCurrentData() throws Exception {
        WeatherClient.parse(new JSONObject("{}"));
    }
    @Test public void nextHoursAndTomorrowCrossYearInJakarta() throws Exception {
        long now=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm XXX",java.util.Locale.US).parse("2025-12-31 23:30 +07:00").getTime();
        java.util.List<WeatherClient.Hour> hours=new java.util.ArrayList<>();
        for(int i=-1;i<=6;i++)hours.add(new WeatherClient.Hour(now/1000+i*3600,i,1));
        java.util.List<WeatherClient.Hour> next=WeatherClient.nextThreeHours(hours,now);
        assertEquals(3,next.size());assertEquals(1,next.get(0).code);assertEquals(3,next.get(2).code);
        java.util.List<WeatherClient.Day> days=java.util.Arrays.asList(
            new WeatherClient.Day("2025-12-31",0,20,30),new WeatherClient.Day("2026-01-01",1,21,31),new WeatherClient.Day("2026-01-02",61,22,32));
        assertEquals("2026-01-01",WeatherClient.dayAfter(days,now,1).key);
        assertEquals("2026-01-02",WeatherClient.dayAfter(days,now,2).key);
        assertNull(WeatherClient.dayAfter(days,now,3));
    }

}
