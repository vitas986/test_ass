package assign251_2.jmx;

import assign251_2.MemAppender;

import javax.management.*;
import java.lang.management.ManagementFactory;

public class JmxRegistrar {

    public static void registerMemAppender(MemAppender appender) {
        try {
            MBeanServer server = ManagementFactory.getPlatformMBeanServer();

            ObjectName name = new ObjectName(
                    "assign251_2.jmx:type=MemAppender,name=MemAppenderMonitor"
            );

            MemAppenderMonitor monitor = new MemAppenderMonitor(appender);

            if (!server.isRegistered(name)) {
                server.registerMBean(monitor, name);
                System.out.println("MemAppender JMX registered: " + name);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
