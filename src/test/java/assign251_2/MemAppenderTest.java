package assign251_2;

import org.apache.log4j.Layout;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MemAppenderTest {

    private List<LoggingEvent> injectedList;
    private Layout layout;

    @BeforeEach
    public void setup() {
        injectedList = new ArrayList<>();
        layout = new PatternLayout("%p %c %m%n");
        MemAppender.getInstance(injectedList, layout, 3); // reset singleton
    }

    @Test
    public void testSingletonInstance() {
        MemAppender a1 = MemAppender.getInstance(injectedList, layout, 3);
        MemAppender a2 = MemAppender.getInstance(injectedList, layout, 3);

        assertSame(a1, a2);
    }

    @Test
    public void testAppendAndRetrieveLogs() {
        MemAppender app = MemAppender.getInstance(injectedList, layout, 3);

        LoggingEvent e = new LoggingEvent(
                "x", org.apache.log4j.Logger.getLogger("test"),
                org.apache.log4j.Level.INFO, "hello", null);

        app.doAppend(e);

        assertEquals(1, app.getCurrentLogs().size());
        assertEquals("hello", app.getCurrentLogs().get(0).getMessage());
    }

    @Test
    public void testMaxSizeDiscardBehavior() {
        MemAppender app = MemAppender.getInstance(injectedList, layout, 3);

        for (int i = 0; i < 5; i++) {
            LoggingEvent e = new LoggingEvent(
                    "x", org.apache.log4j.Logger.getLogger("L" + i),
                    org.apache.log4j.Level.INFO, "msg" + i, null);
            app.doAppend(e);
        }

        assertEquals(3, app.getCurrentLogs().size());
        assertEquals(2, app.getDiscardedLogCount()); // two discarded
    }

    @Test
    public void testGetEventStringsRequiresLayout() {
        MemAppender app = MemAppender.getInstance(injectedList, layout, 3);

        app.setLayout(layout);
        app.doAppend(new LoggingEvent(
                "x", org.apache.log4j.Logger.getLogger("test"),
                org.apache.log4j.Level.INFO, "hello", null));

        List<String> logs = app.getEventStrings();
        assertTrue(logs.get(0).contains("hello"));
    }
}
