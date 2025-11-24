package assign251_2.jmx;

import assign251_2.MemAppender;
import org.apache.log4j.spi.LoggingEvent;

import java.util.List;

public class MemAppenderMonitor implements MemAppenderMBean {

    private final MemAppender appender;

    public MemAppenderMonitor(MemAppender appender) {
        this.appender = appender;
    }

    @Override
    public String[] getLogMessages() {
        List<LoggingEvent> events = appender.getCurrentLogs();
        return events.stream()
                .map(e -> e.getRenderedMessage())
                .toArray(String[]::new);
    }

    @Override
    public long getEstimatedSize() {
        return appender.getCurrentLogs().stream()
                .map(LoggingEvent::getRenderedMessage)
                .mapToInt(s -> s.length())
                .sum();
    }

    @Override
    public long getDiscardedCount() {
        return appender.getDiscardedLogCount();
    }
}
