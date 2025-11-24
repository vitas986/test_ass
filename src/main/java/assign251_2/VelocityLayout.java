package assign251_2;

import org.apache.log4j.Layout;
import org.apache.log4j.spi.LoggingEvent;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;

import java.io.StringWriter;
import java.util.Properties;

/**
 * Velocity-based layout similar to PatternLayout.
 */
public class VelocityLayout extends Layout {

    private String pattern;
    private final VelocityEngine engine;

    public VelocityLayout(String pattern) {
        this.pattern = pattern;
        this.engine = createEngine();
    }

    public VelocityLayout() {
        this("$p $c $d - $m$n"); // default
        this.engine.init();
    }

    private VelocityEngine createEngine() {
        Properties props = new Properties();
        props.put("resource.loader", "string");
        props.put("string.resource.loader.class",
                "org.apache.velocity.runtime.resource.loader.StringResourceLoader");
        VelocityEngine ve = new VelocityEngine();
        ve.init(props);
        return ve;
    }

    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    @Override
    public String format(LoggingEvent event) {
        VelocityContext ctx = new VelocityContext();

        ctx.put("m", event.getRenderedMessage());
        ctx.put("p", event.getLevel().toString());
        ctx.put("c", event.getLoggerName());
        ctx.put("t", event.getThreadName());
        ctx.put("d", event.getTimeStamp() + "");   // default toString
        ctx.put("n", System.lineSeparator());

        StringWriter writer = new StringWriter();
        engine.evaluate(ctx, writer, "log", pattern);

        return writer.toString();
    }

    @Override
    public boolean ignoresThrowable() {
        return true;
    }

    @Override
    public void activateOptions() {
    }
}
