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
}
