package org.slf4j.impl;

import org.slf4j.event.Level;

import java.util.Optional;

/**
 * Log entry for testing
 * @author Jacek Furmankiewicz
 */
public class LogEntry {
    private final Level level;
    private final String message;
    private final Optional<Throwable> error;

    public LogEntry(Level level, String message, Optional<Throwable> error) {
        this.level = level;
        this.message = message;
        this.error = error;
    }

    public Level getLevel() {
        return level;
    }

    public String getMessage() {
        return message;
    }

    public Optional<Throwable> getError() {
        return error;
    }

    @Override
    public String toString() {
        return "LogEntry(level=" + level + ", message=" + message + ", error=" + error + ")";
    }
}
