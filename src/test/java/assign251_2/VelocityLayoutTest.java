package assign251_2;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class VelocityLayoutTest {

    @Test
    public void testBasicFormatting() {
        VelocityLayout layout = new VelocityLayout("[$p] $c - $m$n");

        LoggingEvent e = new LoggingEvent(
                "x", Logger.getLogger("MyLogger"),
                Level.WARN, "test message", null);

        String out = layout.format(e);
        assertTrue(out.contains("WARN"));
        assertTrue(out.contains("MyLogger"));
        assertTrue(out.contains("test message"));
    }

    @Test
    public void testCustomPatternUpdate() {
        VelocityLayout layout = new VelocityLayout();
        layout.setPattern("$m ($p)$n");

        LoggingEvent e = new LoggingEvent(
                "x", Logger.getLogger("MyLogger"),
                Level.ERROR, "boom", null);

        String out = layout.format(e);
        assertEquals("boom (ERROR)" + System.lineSeparator(), out);
    }
}
