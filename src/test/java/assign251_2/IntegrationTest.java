package assign251_2;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

public class IntegrationTest {

    @Test
    public void testMemAppenderWithVelocityLayout() {
        VelocityLayout vlayout = new VelocityLayout("[$p] $c $m$n");
        MemAppender app = MemAppender.getInstance(new ArrayList<>(), vlayout, 10);

        Logger logger = Logger.getLogger("TestLogger");
        logger.addAppender(app);

        logger.log(Level.INFO, "Hello world!");

        Assertions.assertEquals(1, app.getCurrentLogs().size());
        String formatted = app.getEventStrings().get(0);

        Assertions.assertTrue(formatted.contains("INFO"));
        Assertions.assertTrue(formatted.contains("Hello world!"));
    }
}
