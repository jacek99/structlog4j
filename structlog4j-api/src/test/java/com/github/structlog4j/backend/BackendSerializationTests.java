package com.github.structlog4j.backend;

import static com.github.structlog4j.test.TestUtils.initForTesting;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.util.LogbackMDCAdapter;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.structlog4j.SLogger;
import net.logstash.logback.encoder.LogstashEncoder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;

/**
 * Renders one log entry through a real Logback backend in three formats and asserts each output:
 * plain text (the message alone), JSON and YAML by parsed structure.
 */
@RunWith(Parameterized.class)
public class BackendSerializationTests {

    enum Format {
        PLAIN_TEXT, JSON, YAML
    }

    private static final String MESSAGE = "This is an error";

    @Parameterized.Parameters(name = "{0}")
    public static Collection<Object[]> formats() {
        return Arrays.asList(new Object[][]{{Format.PLAIN_TEXT}, {Format.JSON}, {Format.YAML}});
    }

    @Parameterized.Parameter
    public Format format;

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
        ch.qos.logback.classic.Logger logbackLogger = context.getLogger(BackendSerializationTests.class.getName());
        OutputStreamAppender<ILoggingEvent> appender = new OutputStreamAppender<>();
        appender.setName(format.name());
        appender.setContext(context);
        appender.setEncoder(encoder());
        appender.setOutputStream(output);
        appender.start();
        logbackLogger.addAppender(appender);
        log = new SLogger(logbackLogger);
    }

    @After
    public void tearDown() {
        context.stop();
    }

    private Encoder<ILoggingEvent> encoder() {
        if (format == Format.JSON) {
            LogstashEncoder encoder = new LogstashEncoder();
            encoder.setContext(context);
            encoder.setIncludeKeyValuePairs(true);
            encoder.start();
            return encoder;
        }
        if (format == Format.YAML) {
            YamlEncoder encoder = new YamlEncoder();
            encoder.setContext(context);
            encoder.start();
            return encoder;
        }
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern("%msg");
        encoder.start();
        return encoder;
    }

    @Test
    public void rendersTheEntryInTheConfiguredFormat() throws IOException {
        log.error(MESSAGE, "user", "Jacek", "tenant", "System", "requestId", 1234, "flag", true, "nothing", null);
        String rendered = new String(output.toByteArray(), StandardCharsets.UTF_8);
        switch (format) {
            case PLAIN_TEXT -> assertPlainText(rendered);
            case JSON -> assertJson(rendered);
            case YAML -> assertYaml(rendered);
        }
    }
    private void assertPlainText(String rendered) {
        assertEquals("the plain-text pattern prints the message alone", MESSAGE, rendered.trim());
        assertFalse("the plain-text message must not carry pair text", rendered.contains("user="));
    }

    private void assertJson(String rendered) throws IOException {
        JsonNode json = new ObjectMapper().readTree(rendered);
        assertEquals(MESSAGE, json.get("message").asText());
        assertEquals("Jacek", json.get("user").asText());
        assertEquals("System", json.get("tenant").asText());
        assertTrue("requestId must stay a JSON number", json.get("requestId").isNumber());
        assertEquals(1234, json.get("requestId").asInt());
        assertTrue("flag must stay a JSON boolean", json.get("flag").isBoolean());
        JsonNode nothing = json.get("nothing");
        assertTrue("a null pair must not be rendered as the string \"null\"", nothing == null || nothing.isNull());
    }

    private void assertYaml(String rendered) {
        Yaml yaml = new Yaml(new SafeConstructor(new LoaderOptions()));
        Map<String, Object> document = yaml.load(rendered);
        assertEquals(MESSAGE, document.get("message"));
        assertEquals("Jacek", document.get("user"));
        assertEquals("System", document.get("tenant"));
        assertEquals(1234, document.get("requestId"));
        assertEquals(Boolean.TRUE, document.get("flag"));
        assertTrue(document.toString(), document.containsKey("nothing"));
        assertNull(document.get("nothing"));
    }
}
