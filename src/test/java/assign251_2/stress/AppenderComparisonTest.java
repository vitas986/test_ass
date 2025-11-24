package assign251_2.stress;

import assign251_2.MemAppender;
import assign251_2.VelocityLayout;
import org.apache.log4j.*;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

public class AppenderComparisonTest {

    @Test
    public void compareAppenders() throws Exception {
        int count = 10_000;

        System.out.println("===== Appender comparison =====");

        testConsoleAppender(count);
        testFileAppender(count);
        testMemAppender(count);
    }

    private void testConsoleAppender(int count) {
        ConsoleAppender console = new ConsoleAppender(
                new PatternLayout("[%p] %c %m%n")
        );
        runAppenderTest("ConsoleAppender", count, console);
    }

    private void testFileAppender(int count) throws IOException {
        FileAppender file = new FileAppender(
                new PatternLayout("[%p] %c %m%n"),
                "stress.log"
        );
        runAppenderTest("FileAppender", count, file);
    }

    private void testMemAppender(int count) {
        // 重置单例，避免与其他测试互相影响
        MemAppender.resetForTests();
        MemAppender mem = MemAppender.getInstance(
                new ArrayList<LoggingEvent>(),
                new VelocityLayout("$m$n"),
                1_000_000
        );
        runAppenderTest("MemAppender", count, mem);
        System.out.println("MemAppender discarded = " + mem.getDiscardedLogCount());
    }

    private void runAppenderTest(String name, int count, Appender appender) {
        Logger logger = Logger.getLogger("AppenderPerfLogger");
        logger.removeAllAppenders();
        logger.addAppender(appender);
        logger.setLevel(Level.INFO);

        // 简单预热（尤其是 FileAppender/ConsoleAppender）
        for (int i = 0; i < 1_000; i++) {
            logger.log(Level.INFO, "warmup " + i);
        }

        long start = System.nanoTime();
        for (int i = 0; i < count; i++) {
            logger.log(Level.INFO, "message " + i);
        }
        long elapsedNs = System.nanoTime() - start;

        long elapsedMs = elapsedNs / 1_000_000;

        System.out.println(name + " wrote " + count + " logs in " + elapsedMs + " ms");
    }
}
