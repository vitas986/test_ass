package assign251_2.jmx;

public interface MemAppenderMBean {

    /**
     * Return log messages as array of strings.
     */
    String[] getLogMessages();

    /**
     * Estimated memory usage in characters.
     */
    long getEstimatedSize();

    /**
     * Number of logs discarded due to size limit.
     */
    long getDiscardedCount();
}
