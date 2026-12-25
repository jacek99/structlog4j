package com.github.structlog4j.backend;

import static com.github.structlog4j.test.TestUtils.initForTesting;
import static org.junit.Assert.assertTrue;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.util.LogbackMDCAdapter;
import ch.qos.logback.core.OutputStreamAppender;
import com.github.structlog4j.SLogger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Proves the runtime received the entry as native key/value data: Logback's %kvp pattern renders the
 * pairs on their own. It is asserted separately from %msg, which prints the same pairs a second time.
 */
public class LogbackKeyValuePairsTests {

    private LoggerContext context;
    private ByteArrayOutputStream output;
    private SLogger log;

    @Before
    public void setup() {
        initForTesting();
        context = new LoggerContext();
        context.setMDCAdapter(new LogbackMDCAdapter());
        context.start();
        output = new ByteArrayOutputStream();
        ch.qos.logback.classic.Logger logbackLogger = context.getLogger(LogbackKeyValuePairsTests.class.getName());
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern("%kvp");
        encoder.start();
        OutputStreamAppender<ILoggingEvent> appender = new OutputStreamAppender<>();
        appender.setName("kvp");
        appender.setContext(context);
        appender.setEncoder(encoder);
        appender.setOutputStream(output);
        appender.start();
        logbackLogger.addAppender(appender);
        log = new SLogger(logbackLogger);
    }

    @After
    public void tearDown() {
        context.stop();
    }

    @Test
    public void rendersTheNativeKeyValuePairs() {
        log.error("This is an error", "user", "Jacek", "requestId", 1234, "nothing", null);
        String rendered = new String(output.toByteArray(), StandardCharsets.UTF_8);
        assertTrue(rendered, rendered.contains("user=\"Jacek\""));
        assertTrue(rendered, rendered.contains("requestId=\"1234\""));
        assertTrue(rendered, rendered.contains("nothing=\"null\""));
    }
}
