package assign251_2.stress;

import assign251_2.VelocityLayout;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.jupiter.api.Test;

public class LayoutStressTest {

    @Test
    public void comparePatternAndVelocityLayout() {
        int count = 10_000;

        PatternLayout patternLayout = new PatternLayout("[%p] %c %m%n");
        VelocityLayout velocityLayout = new VelocityLayout("[$p] $c $m$n");

        LoggingEvent event = new LoggingEvent(
                "fqcn",
                Logger.getLogger("LayoutLogger"),
                Level.INFO,
                "layout test message",
                null
        );

        System.out.println("===== Layout stress test =====");

        // 预热
        warmUp(patternLayout, event);
        warmUp(velocityLayout, event);

        long patternTime = measureLayout(patternLayout, event, count);
        long velocityTime = measureLayout(velocityLayout, event, count);

        System.out.println("PatternLayout  time = " + patternTime + " ms");
        System.out.println("VelocityLayout time = " + velocityTime + " ms");
    }

    private void warmUp(org.apache.log4j.Layout layout, LoggingEvent event) {
        for (int i = 0; i < 1_000; i++) {
            layout.format(event);
        }
    }

    private long measureLayout(org.apache.log4j.Layout layout,
                               LoggingEvent event,
                               int count) {
        long start = System.nanoTime();
        for (int i = 0; i < count; i++) {
            layout.format(event);
        }
        long elapsedNs = System.nanoTime() - start;
        return elapsedNs / 1_000_000;
    }
}
