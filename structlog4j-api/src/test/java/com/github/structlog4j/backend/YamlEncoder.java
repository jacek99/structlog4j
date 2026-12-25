package com.github.structlog4j.backend;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.encoder.EncoderBase;
import org.slf4j.event.KeyValuePair;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.representer.Representer;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal Logback encoder that renders an event as a YAML mapping: the formatted message plus one
 * entry per native key/value pair. Logback ships no YAML encoder, so the test suite supplies one.
 * Test scope only.
 */
public class YamlEncoder extends EncoderBase<ILoggingEvent> {

    private final DumperOptions dumperOptions = new DumperOptions();
    private final Yaml yaml = new Yaml(new Representer(dumperOptions), dumperOptions);

    @Override
    public byte[] encode(ILoggingEvent event) {
        Map<String, Object> document = new LinkedHashMap<>();
        List<KeyValuePair> keyValuePairs = event.getKeyValuePairs();
        if (keyValuePairs != null) {
            for (KeyValuePair keyValuePair : keyValuePairs) {
                document.put(keyValuePair.key, yamlValue(keyValuePair.value));
            }
        }
        // reserved entries go last: a pair named "message"/"level"/"logger" cannot overwrite them
        document.put("message", event.getFormattedMessage());
        document.put("level", event.getLevel().toString());
        document.put("logger", event.getLoggerName());
        return yaml.dump(document).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public byte[] headerBytes() {
        return new byte[0];
    }

    @Override
    public byte[] footerBytes() {
        return new byte[0];
    }

    /**
     * Keeps numbers, booleans and null as they are, so the rendered types match the emitted ones.
     */
    private Object yamlValue(Object value) {
        if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean) {
            return value;
        }
        return String.valueOf(value);
    }
}
