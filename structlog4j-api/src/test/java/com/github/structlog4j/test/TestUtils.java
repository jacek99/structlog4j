package com.github.structlog4j.test;

import static org.junit.Assert.*;
import com.github.structlog4j.IToLog;
import com.github.structlog4j.KeyValuePairFormatter;
import com.github.structlog4j.StructLog4J;
import org.slf4j.event.Level;
import org.slf4j.impl.LogEntry;

import java.lang.reflect.Proxy;
import java.util.List;

/**
 * Common testing helper methods
 */
public class TestUtils {
    private TestUtils() {
    }

    /**
     * Resets the config to default settings for every test
     */
    public static void initForTesting() {
        StructLog4J.clearMandatoryContextSupplier();
        StructLog4J.setFormatter(KeyValuePairFormatter.getInstance());
    }

    public static IToLog nullToLog() {
        return (IToLog) Proxy.newProxyInstance(
                IToLog.class.getClassLoader(),
                new Class<?>[]{IToLog.class},
                (proxy, method, args) -> null);
    }

    public static void assertMessage(List<LogEntry> entries, int entryIndex, Level expectedLevel, String expectedMessage, boolean expectedExceptionPresent) {
        assertEquals(entries.toString(), expectedLevel, entries.get(entryIndex).getLevel());
        assertEquals(entries.toString(),expectedMessage, entries.get(entryIndex).getMessage());
        assertTrue(entries.toString(),entries.get(entryIndex).getError().isPresent() == expectedExceptionPresent);
    }
}
