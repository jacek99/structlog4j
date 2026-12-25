package com.github.structlog4j;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.slf4j.event.KeyValuePair;
import org.slf4j.event.Level;
import org.slf4j.spi.LoggingEventAware;
import org.slf4j.spi.LoggingEventBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Concrete implementation of the ILogger interface
 *
 * @author Jacek Furmankiewicz
 */
@RequiredArgsConstructor
public class SLogger implements ILogger {

    private static final String KEY_ERROR_MESSAGE = "errorMessage";
    private static final String SPACE = " ";

    @Getter // for testing
    private final org.slf4j.Logger slfjLogger;

    SLogger(String name) {
        slfjLogger = LoggerFactory.getLogger(name);
    }

    SLogger(Class<?> source) {
        slfjLogger = LoggerFactory.getLogger(source);
    }

    @Override
    public void error(String message, Object... params) {
        if (slfjLogger.isErrorEnabled()) {
          log(Level.ERROR,message,params);
        }
    }

    @Override
    public void warn(String message, Object... params) {
        if (slfjLogger.isWarnEnabled()) {
            log(Level.WARN,message,params);
        }
    }

    @Override
    public void info(String message, Object... params) {
        if (slfjLogger.isInfoEnabled()) {
            log(Level.INFO,message,params);
        }
    }

    @Override
    public void debug(String message, Object... params) {
        if (slfjLogger.isDebugEnabled()) {
            log(Level.DEBUG,message,params);
        }
    }

    @Override
    public void trace(String message, Object... params) {
        if (slfjLogger.isTraceEnabled()) {
            log(Level.TRACE,message,params);
        }
    }

    @Override
    public boolean isErrorEnabled() {
        return slfjLogger.isErrorEnabled();
    }

    @Override
    public boolean isWarnEnabled() {
        return slfjLogger.isWarnEnabled();
    }

    @Override
    public boolean isInfoEnabled() {
        return slfjLogger.isInfoEnabled();
    }

    @Override
    public boolean isDebugEnabled() {
        return slfjLogger.isDebugEnabled();
    }

    @Override
    public boolean isTraceEnabled() {
        return slfjLogger.isTraceEnabled();
    }

    private void log(Level level, String message, Object...params) {
        try {
            // just in case...
            if (message == null) {
                message = "";
            }

            Throwable e = null;
            IFormatter<Object> formatter = StructLog4J.getFormatter();
            Object bld = formatter.start(slfjLogger);

            // native key/value pairs are collected only for backends consuming SLF4J 2.x fluent
            // events; the classic path stays exactly as before (null list, zero new allocations)
            List<KeyValuePair> kvps = (slfjLogger instanceof LoggingEventAware) ? new ArrayList<>() : null;

            formatter.addMessage(slfjLogger, bld, message);

            boolean processKeyValues = true; // set to false in case we encounter errors and cannot rely on the order any more

            for(int i = 0; i < params.length;i++) {

                Object param = params[i];

                if (param instanceof IToLog) {
                    handleIToLog(formatter,bld, (IToLog) param, kvps);
                } else if (param instanceof Throwable) {
                    // exceptions are not logged directly (unless they implement IToLog)
                    // they will get passed separate as exceptions to the base SLF4J API
                    e = (Throwable) param;

                    // also log the error explicitly as a separate key/value pair for easy parsing
                    addKeyValue(formatter, bld,KEY_ERROR_MESSAGE, getCauseErrorMessage(e), kvps);

                } else {
                    // dynamic key/value pairs being passed in
                   // we only process the key/value pairs if no errors were encountered and we can rely
                    // on the order being correct
                    if (processKeyValues ) {

                        // move on to the next field automatically and assume it's the value
                        i++;
                        if (i < params.length) {
                            if (!handleKeyValue(formatter,bld,param,params[i],null, kvps)) {
                                // error encountered in the key, stop processing other key/value pairs
                                processKeyValues = false;
                            }
                        }
                    }
                }
            }

            // add mandatory context, if specified
            Optional<IToLog> mandatory = StructLog4J.getMandatoryContextSupplier();
            mandatory.ifPresent(iToLog -> handleIToLog(formatter, bld, iToLog, kvps));

            String logEntry = formatter.end(slfjLogger, bld);

            // actual logging via SLF4J
            log(level, logEntry, e, kvps);

        } catch (Exception ex) {
            /// should never happen, a logging library has no right to generate exceptions :-)
            slfjLogger.atError().setCause(ex).log("UNEXPECTED LOGGER ERROR: {}", sanitizeForLog(ex.getMessage()));
        }
    }

    // handle IToLog implementations
    private void handleIToLog(IFormatter encoder, Object bld, IToLog loggable, List<KeyValuePair> kvps) {
        Object[] logParams = loggable.toLog();
        //sanity checks
        if (logParams == null) {
            slfjLogger.atError().addArgument(loggable.getClass()).log("Null returned from {}.toLog()");
            return;
        } else if (logParams.length % 2 != 0) {
            slfjLogger.atError().addArgument(logParams.length).addArgument(loggable.getClass()).log("Odd number of parameters ({}) returned from {}.toLog()");
            return;
        }

        for (int i = 0; i < logParams.length; i = i+2) {
            handleKeyValue(encoder, bld, logParams[i], logParams[i + 1], loggable, kvps);
        }
    }

    // common logic for handling keys
    // returns true/false depending on whether it was successful or not
    private boolean handleKeyValue(IFormatter formatter, Object bld, Object keyObject, Object value, IToLog source, List<KeyValuePair> kvps) {
        // key must be a String
        if (keyObject != null && keyObject instanceof String) {

            String key = (String)keyObject;
            if (key.indexOf(SPACE) < 0) {
                addKeyValue(formatter, bld, key, value, kvps);
            } else {
                if (source == null) {
                    slfjLogger.atError().addArgument(sanitizeForLog(key)).log("Key with spaces was passed in: {}");
                } else {
                    slfjLogger.atError().addArgument(source.getClass()).addArgument(sanitizeForLog(key)).log("Key with spaces was passed in from {}.toLog(): {}");
                }
                return false;
            }

        } else {

            // a non-String key was passed
            if (source == null) {
                slfjLogger.atError().addArgument(sanitizeForLog(keyObject)).addArgument(keyObject != null ? keyObject.getClass() : "null").log("Non-String or null key was passed in: {} ({})");
            } else {
                slfjLogger.atError().addArgument(source.getClass()).addArgument(sanitizeForLog(keyObject)).addArgument(keyObject != null ? keyObject.getClass() : "null").log("Non-String or null key was passed in from {}.toLog(): {} ({})");
            }
            return false;
        }

        // all good
        return true;
    }

    // single funnel for every accepted pair: feeds the message formatter and,
    // on fluent-aware backends, the native key/value pair list
    private void addKeyValue(IFormatter formatter, Object bld, String key, Object value, List<KeyValuePair> kvps) {
        formatter.addKeyValue(slfjLogger, bld, key, value);
        if (kvps != null) {
            // both channels must stay free of control bytes: the message path sanitizes
            // in KeyValuePairFormatter, the native pair path here
            kvps.add(new KeyValuePair(sanitizeForLog(key), toPairValue(value)));
        }
    }

    // native pair value: keeps its type when its string form is clean, so fluent backends
    // render true JSON numbers/booleans/nulls; a dirty string form is sanitized.
    // toString() already ran once for the message, so this is a second call: a failure here
    // must never drop the entry, the backend gets the value as-is
    private Object toPairValue(Object value) {
        if (value instanceof String) {
            return sanitizeForLog(value);
        }
        if (value != null) {
            try {
                String s = String.valueOf(value);
                if (s.indexOf('\r') >= 0 || s.indexOf('\n') >= 0) {
                    return sanitizeForLog(s);
                }
            } catch (RuntimeException e) {
                return value;
            }
        }
        return value;
    }

    private void log(Level level, String structuredMessage, Throwable err, List<KeyValuePair> kvps) {
        LoggingEventBuilder event = slfjLogger.atLevel(level).setMessage(structuredMessage);
        if (kvps != null) {
            for (KeyValuePair kvp : kvps) {
                event = event.addKeyValue(kvp.key, kvp.value);
            }
        }
        if (err != null) {
            event.setCause(err).log();
        } else {
            event.log();
        }
    }

    private String sanitizeForLog(Object value) {
        return String.valueOf(value).replace("\r", "\\r").replace("\n", "\\n");
    }

    // Goes down the exception hierarchy to find the actual error message at the root of the entire
    // stack trace
    private String getCauseErrorMessage(Throwable t) {
        if (t.getCause() == null) {
            return t.getMessage();
        } else {
            return getCauseErrorMessage(t.getCause());
        }
    }

}
