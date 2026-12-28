package com.github.structlog4j;

import static org.junit.Assert.*;
import static com.github.structlog4j.test.TestUtils.*;

import com.github.structlog4j.test.samples.TestSecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.event.KeyValuePair;
import org.slf4j.event.Level;
import org.slf4j.event.LoggingEvent;
import org.slf4j.impl.AwareTestLogger;
import org.slf4j.impl.LogEntry;

import java.util.LinkedList;
import java.util.List;

/**
 * Tests for native key/value pair emission on fluent-aware (LoggingEventAware) backends.
 * The formatted message must stay byte-identical to the classic path.
 */
public class SLoggerAwareTests {

    private SLogger log;
    private LinkedList<LoggingEvent> events;

    private TestSecurityContext iToLog = new TestSecurityContext("Test User","TEST_TENANT");

    @Before
    public void setup() {
        initForTesting();

        log = new SLogger(new AwareTestLogger());
        events = ((AwareTestLogger)log.getSlfjLogger()).getEvents();
    }

    @Test
    public void messageOnlyTest() {
        log.error("This is an error");

        assertEquals(events.toString(),1,events.size());
        LoggingEvent event = events.get(0);
        assertEquals(Level.ERROR, event.getLevel());
        assertEquals("This is an error", event.getMessage());
        assertTrue(events.toString(), event.getKeyValuePairs() == null || event.getKeyValuePairs().isEmpty());
        assertNull(event.getThrowable());
    }

    @Test
    public void kvpContentAndOrderTest() {
        log.error("This is an error","user","Jacek","tenant","System","requestId",1234);

        LoggingEvent event = events.get(0);
        // byte-identical to the classic path
        assertEquals("This is an error", event.getMessage());

        List<KeyValuePair> kvps = event.getKeyValuePairs();
        assertEquals(events.toString(), 3, kvps.size());
        assertEquals("user", kvps.get(0).key);
        assertEquals("Jacek", kvps.get(0).value);
        assertEquals("tenant", kvps.get(1).key);
        assertEquals("System", kvps.get(1).value);
        assertEquals("requestId", kvps.get(2).key);
        assertEquals("requestId value stays a native number", 1234, kvps.get(2).value);
    }

    @Test
    public void typedAndNullValuesTest() {
        log.error("This is an error","count",10,"active",true,"missing",null);

        LoggingEvent event = events.get(0);
        assertEquals("This is an error", event.getMessage());

        List<KeyValuePair> kvps = event.getKeyValuePairs();
        assertEquals(10, kvps.get(0).value);
        assertEquals(true, kvps.get(1).value);
        assertNull("null value stays a native null", kvps.get(2).value);
    }

    @Test
    public void sanitizedStringValuesTest() {
        log.error("This is an error","text","line1\r\nline2");

        LoggingEvent event = events.get(0);
        assertEquals("This is an error", event.getMessage());

        assertEquals("line1\\r\\nline2", event.getKeyValuePairs().get(0).value);
    }

    @Test
    public void exceptionTest() {
        Exception ex = new IllegalStateException("outer", new RuntimeException("root cause"));
        log.error("This is an error", ex, "user","Jacek");

        LoggingEvent event = events.get(0);
        assertEquals("This is an error", event.getMessage());
        assertSame("full stack trace conveyed as the event cause", ex, event.getThrowable());

        List<KeyValuePair> kvps = event.getKeyValuePairs();
        assertEquals(2, kvps.size());
        assertEquals("errorMessage", kvps.get(0).key);
        assertEquals("root cause", kvps.get(0).value);
        assertEquals("user", kvps.get(1).key);
    }

    @Test
    public void iToLogTest() {
        log.error("This is an error", iToLog, "user","Jacek");

        LoggingEvent event = events.get(0);
        assertEquals("This is an error", event.getMessage());

        List<KeyValuePair> kvps = event.getKeyValuePairs();
        assertEquals(3, kvps.size());
        assertEquals("userName", kvps.get(0).key);
        assertEquals("tenantId", kvps.get(1).key);
        assertEquals("user", kvps.get(2).key);
    }

    @Test
    public void mandatoryContextTest() {
        StructLog4J.setMandatoryContextSupplier(iToLog);
        log.error("This is an error","user","Jacek");

        LoggingEvent event = events.get(0);
        assertEquals("This is an error", event.getMessage());

        List<KeyValuePair> kvps = event.getKeyValuePairs();
        assertEquals(3, kvps.size());
        assertEquals("user", kvps.get(0).key);
        assertEquals("userName", kvps.get(1).key);
        assertEquals("tenantId", kvps.get(2).key);
    }

    @Test
    public void sanitizedNonStringValuesAndKeysTest() {
        Object dirty = new DirtyValue();
        log.error("This is an error","data",dirty,"bad\nkey","x");

        LoggingEvent event = events.get(0);
        // message path: the message is sanitized, the pair carries the sanitized value
        assertEquals("This is an error", event.getMessage());

        List<KeyValuePair> kvps = event.getKeyValuePairs();
        assertEquals("dirty non-String value sanitized in native pair", "line1\\r\\nline2", kvps.get(0).value);
        assertEquals("bad\\nkey", kvps.get(1).key);
        assertEquals("x", kvps.get(1).value);
    }

    @Test
    public void throwingToStringKeepsEntryTest() {
        Object flaky = new FlakyValue();
        log.error("This is an error", "data", flaky);

        LoggingEvent event = events.get(0);
        assertEquals("This is an error", event.getMessage());
        assertSame("a second toString() failure must not drop the entry", flaky, event.getKeyValuePairs().get(0).value);
    }

    @Test
    public void reservedMessageKeyIsRenamedTest() {
        log.error("This is an error", "message", "hello");

        List<LogEntry> entries = ((AwareTestLogger) log.getSlfjLogger()).getEntries();
        assertEquals("one warning entry per renamed key", 1, entries.size());
        assertEquals(Level.WARN, entries.get(0).getLevel());
        assertTrue(entries.get(0).getMessage().contains("renamed to 'message2'"));

        LoggingEvent event = events.get(0);
        assertEquals("This is an error", event.getMessage());
        assertEquals("message2", event.getKeyValuePairs().get(0).key);
        assertEquals("hello", event.getKeyValuePairs().get(0).value);
    }

    /** Non-String value whose toString() carries a line break. */
    private static final class DirtyValue {
        @Override
        public String toString() {
            return "line1\r\nline2";
        }
    }

    /** Value that fails on the second toString() call. */
    private static final class FlakyValue {
        private int calls = 0;
        @Override
        public String toString() {
            if (++calls > 1) {
                throw new IllegalStateException("boom");
            }
            return "clean";
        }
    }
}
