package org.slf4j.impl;

import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.event.LoggingEvent;
import org.slf4j.spi.LoggingEventAware;

import java.util.LinkedList;

/**
 * Test logger implementing the SLF4J 2.x fluent SPI ({@link LoggingEventAware}),
 * for testing native key/value pair emission. Classic {@link Logger} calls are
 * delegated to an embedded {@link TestLogger} (level filtering/formatting);
 * fluent events are recorded as-is (message, level, key/value pairs, throwable).
 * Fluent events bypass level checks and include SLogger's internal {@code atError()}
 * diagnostics (invalid key, bad {@code toLog()}), so tests indexing {@code events}
 * must account for them.
 */
public class AwareTestLogger implements Logger, LoggingEventAware {

    private final TestLogger testLogger = new TestLogger(AwareTestLogger.class.getName());

    private final LinkedList<LoggingEvent> events = new LinkedList<>();

    public LinkedList<LoggingEvent> getEvents() {
        return events;
    }

    public LinkedList<LogEntry> getEntries() {
        return testLogger.getEntries();
    }

    @Override
    public void log(LoggingEvent event) {
        events.add(event);
    }

    @Override
    public String getName() {
        return testLogger.getName();
    }

    @Override
    public boolean isTraceEnabled() {
        return testLogger.isTraceEnabled();
    }

    @Override
    public void trace(String msg) {
        testLogger.trace(msg);
    }

    @Override
    public void trace(String format, Object arg) {
        testLogger.trace(format, arg);
    }

    @Override
    public void trace(String format, Object arg1, Object arg2) {
        testLogger.trace(format, arg1, arg2);
    }

    @Override
    public void trace(String format, Object... arguments) {
        testLogger.trace(format, arguments);
    }

    @Override
    public void trace(String msg, Throwable t) {
        testLogger.trace(msg, t);
    }

    @Override
    public boolean isTraceEnabled(Marker marker) {
        return testLogger.isTraceEnabled(marker);
    }

    @Override
    public void trace(Marker marker, String msg) {
        testLogger.trace(marker, msg);
    }

    @Override
    public void trace(Marker marker, String format, Object arg) {
        testLogger.trace(marker, format, arg);
    }

    @Override
    public void trace(Marker marker, String format, Object arg1, Object arg2) {
        testLogger.trace(marker, format, arg1, arg2);
    }

    @Override
    public void trace(Marker marker, String format, Object... argArray) {
        testLogger.trace(marker, format, argArray);
    }

    @Override
    public void trace(Marker marker, String msg, Throwable t) {
        testLogger.trace(marker, msg, t);
    }

    @Override
    public boolean isDebugEnabled() {
        return testLogger.isDebugEnabled();
    }

    @Override
    public void debug(String msg) {
        testLogger.debug(msg);
    }

    @Override
    public void debug(String format, Object arg) {
        testLogger.debug(format, arg);
    }

    @Override
    public void debug(String format, Object arg1, Object arg2) {
        testLogger.debug(format, arg1, arg2);
    }

    @Override
    public void debug(String format, Object... arguments) {
        testLogger.debug(format, arguments);
    }

    @Override
    public void debug(String msg, Throwable t) {
        testLogger.debug(msg, t);
    }

    @Override
    public boolean isDebugEnabled(Marker marker) {
        return testLogger.isDebugEnabled(marker);
    }

    @Override
    public void debug(Marker marker, String msg) {
        testLogger.debug(marker, msg);
    }

    @Override
    public void debug(Marker marker, String format, Object arg) {
        testLogger.debug(marker, format, arg);
    }

    @Override
    public void debug(Marker marker, String format, Object arg1, Object arg2) {
        testLogger.debug(marker, format, arg1, arg2);
    }

    @Override
    public void debug(Marker marker, String format, Object... argArray) {
        testLogger.debug(marker, format, argArray);
    }

    @Override
    public void debug(Marker marker, String msg, Throwable t) {
        testLogger.debug(marker, msg, t);
    }

    @Override
    public boolean isInfoEnabled() {
        return testLogger.isInfoEnabled();
    }

    @Override
    public void info(String msg) {
        testLogger.info(msg);
    }

    @Override
    public void info(String format, Object arg) {
        testLogger.info(format, arg);
    }

    @Override
    public void info(String format, Object arg1, Object arg2) {
        testLogger.info(format, arg1, arg2);
    }

    @Override
    public void info(String format, Object... arguments) {
        testLogger.info(format, arguments);
    }

    @Override
    public void info(String msg, Throwable t) {
        testLogger.info(msg, t);
    }

    @Override
    public boolean isInfoEnabled(Marker marker) {
        return testLogger.isInfoEnabled(marker);
    }

    @Override
    public void info(Marker marker, String msg) {
        testLogger.info(marker, msg);
    }

    @Override
    public void info(Marker marker, String format, Object arg) {
        testLogger.info(marker, format, arg);
    }

    @Override
    public void info(Marker marker, String format, Object arg1, Object arg2) {
        testLogger.info(marker, format, arg1, arg2);
    }

    @Override
    public void info(Marker marker, String format, Object... argArray) {
        testLogger.info(marker, format, argArray);
    }

    @Override
    public void info(Marker marker, String msg, Throwable t) {
        testLogger.info(marker, msg, t);
    }

    @Override
    public boolean isWarnEnabled() {
        return testLogger.isWarnEnabled();
    }

    @Override
    public void warn(String msg) {
        testLogger.warn(msg);
    }

    @Override
    public void warn(String format, Object arg) {
        testLogger.warn(format, arg);
    }

    @Override
    public void warn(String format, Object arg1, Object arg2) {
        testLogger.warn(format, arg1, arg2);
    }

    @Override
    public void warn(String format, Object... arguments) {
        testLogger.warn(format, arguments);
    }

    @Override
    public void warn(String msg, Throwable t) {
        testLogger.warn(msg, t);
    }

    @Override
    public boolean isWarnEnabled(Marker marker) {
        return testLogger.isWarnEnabled(marker);
    }

    @Override
    public void warn(Marker marker, String msg) {
        testLogger.warn(marker, msg);
    }

    @Override
    public void warn(Marker marker, String format, Object arg) {
        testLogger.warn(marker, format, arg);
    }

    @Override
    public void warn(Marker marker, String format, Object arg1, Object arg2) {
        testLogger.warn(marker, format, arg1, arg2);
    }

    @Override
    public void warn(Marker marker, String format, Object... argArray) {
        testLogger.warn(marker, format, argArray);
    }

    @Override
    public void warn(Marker marker, String msg, Throwable t) {
        testLogger.warn(marker, msg, t);
    }

    @Override
    public boolean isErrorEnabled() {
        return testLogger.isErrorEnabled();
    }

    @Override
    public void error(String msg) {
        testLogger.error(msg);
    }

    @Override
    public void error(String format, Object arg) {
        testLogger.error(format, arg);
    }

    @Override
    public void error(String format, Object arg1, Object arg2) {
        testLogger.error(format, arg1, arg2);
    }

    @Override
    public void error(String format, Object... arguments) {
        testLogger.error(format, arguments);
    }

    @Override
    public void error(String msg, Throwable t) {
        testLogger.error(msg, t);
    }

    @Override
    public boolean isErrorEnabled(Marker marker) {
        return testLogger.isErrorEnabled(marker);
    }

    @Override
    public void error(Marker marker, String msg) {
        testLogger.error(marker, msg);
    }

    @Override
    public void error(Marker marker, String format, Object arg) {
        testLogger.error(marker, format, arg);
    }

    @Override
    public void error(Marker marker, String format, Object arg1, Object arg2) {
        testLogger.error(marker, format, arg1, arg2);
    }

    @Override
    public void error(Marker marker, String format, Object... argArray) {
        testLogger.error(marker, format, argArray);
    }

    @Override
    public void error(Marker marker, String msg, Throwable t) {
        testLogger.error(marker, msg, t);
    }
}
