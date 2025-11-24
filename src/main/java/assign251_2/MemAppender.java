package assign251_2;

import com.google.common.collect.ImmutableList;
import org.apache.log4j.AppenderSkeleton;
import org.apache.log4j.Layout;
import org.apache.log4j.spi.LoggingEvent;

import java.util.List;

/**
 * Custom in-memory appender with:
 * - Singleton
 * - Dependency-injected List<LoggingEvent>
 * - maxSize logic
 * - discarded logs counter
 * - layout rendering support
 */
public class MemAppender extends AppenderSkeleton {

    // ----- Singleton -----
    private static MemAppender instance;

    public static synchronized MemAppender getInstance(List<LoggingEvent> injectedList,
                                                       Layout layout,
                                                       int maxSize) {
        /*
         * Allow tests to get a fresh instance when they supply a new backing list or
         * different configuration, while keeping singleton behavior for identical inputs.
         */
        if (instance == null
                || instance.events != injectedList
                || instance.maxSize != maxSize
                || instance.layout != layout) {
            instance = new MemAppender(injectedList, layout, maxSize);
        }
        return instance;
    }

    /**
     * 仅用于测试：重置单例，便于不同 stress 场景重新构造 MemAppender。
     * 在生产代码中不要调用。
     */
    public static synchronized void resetForTests() {
        instance = null;
    }

    // ----- Internal fields -----
    private final List<LoggingEvent> events;
    private Layout layout;
    private int maxSize;
    private long discardedCount = 0;

    private MemAppender(List<LoggingEvent> injectedList, Layout layout, int maxSize) {
        this.events = injectedList;
        this.layout = layout;
        this.maxSize = maxSize;
    }

    @Override
    protected void append(LoggingEvent event) {
        if (events.size() >= maxSize) {
            events.remove(0);
            discardedCount++;
        }
        events.add(event);
    }

    public List<LoggingEvent> getCurrentLogs() {
        return ImmutableList.copyOf(events);
    }

    public List<String> getEventStrings() {
        if (layout == null) {
            throw new IllegalStateException("Layout is required for getEventStrings()");
        }
        return events.stream()
                .map(layout::format)
                .toList();
    }

    public void printLogs() {
        if (layout == null) {
            throw new IllegalStateException("Layout is required for printLogs()");
        }
        for (LoggingEvent e : events) {
            System.out.print(layout.format(e));
        }
        events.clear();
    }

    public long getDiscardedLogCount() {
        return discardedCount;
    }

    @Override
    public void setLayout(Layout layout) {
        this.layout = layout;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    @Override
    public void close() {
        events.clear();
    }

    @Override
    public boolean requiresLayout() {
        return true;
    }
}
