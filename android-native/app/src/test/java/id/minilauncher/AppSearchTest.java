package id.minilauncher;

import org.junit.Test;
import static org.junit.Assert.*;

public class AppSearchTest {
    @Test public void matchesLabelOrPackageIgnoringCaseAndWhitespace() {
        assertTrue(AppSearch.matches("  kaLender  ", "Kalender", "com.example.calendar"));
        assertTrue(AppSearch.matches("EXAMPLE", "Kalender", "com.example.calendar"));
        assertFalse(AppSearch.matches("  ", "Kalender", "com.example.calendar"));
        assertFalse(AppSearch.matches("kamera", "Kalender", "com.example.calendar"));
    }
}
