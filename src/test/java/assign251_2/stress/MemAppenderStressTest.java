package assign251_2.stress;

import assign251_2.MemAppender;
import assign251_2.VelocityLayout;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class MemAppenderStressTest {

    @Test
    public void compareLinkedListAndArrayList() {
        int logCount = 10_000;
        int[] maxSizes = {1, 10, 1_000, 100_000, 1_000_000};

        for (int maxSize : maxSizes) {
            System.out.println("========== maxSize = " + maxSize + " ==========");

            runScenario("LinkedList", new LinkedList<>(), maxSize, logCount);
            runScenario("ArrayList", new ArrayList<>(), maxSize, logCount);

            System.out.println();
        }
    }

    private void runScenario(String name,
                             List<LoggingEvent> backingList,
                             int maxSize,
                             int logCount) {

        // 每个场景都重置单例，保证配置不互相污染
        MemAppender.resetForTests();
        VelocityLayout layout = new VelocityLayout("$m$n");
        MemAppender memAppender = MemAppender.getInstance(backingList, layout, maxSize);

        Logger logger = Logger.getLogger("MemStressLogger");
        logger.removeAllAppenders();
        logger.addAppender(memAppender);
        logger.setLevel(Level.INFO);

        // 预热，避免 JIT 冷启动影响
        for (int i = 0; i < 1_000; i++) {
            logger.log(Level.INFO, "warmup " + i);
        }

        // 尽量减少 GC 干扰，仍然不完全可靠，只是粗略参考
        System.gc();
        long beforeMem = usedMemory();
        long start = System.nanoTime();

        for (int i = 0; i < logCount; i++) {
            logger.log(Level.INFO, "message " + i);
        }

        long elapsedNs = System.nanoTime() - start;
        long afterMem = usedMemory();

        long elapsedMs = elapsedNs / 1_000_000;
        long memDelta = afterMem - beforeMem;

        System.out.println("Scenario: " + name +
                " | time = " + elapsedMs + " ms" +
                " | mem ~ " + memDelta + " bytes" +
                " | discarded = " + memAppender.getDiscardedLogCount());
    }

    private long usedMemory() {
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }
}
