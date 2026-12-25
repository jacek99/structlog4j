![Structlog4J](img/logo.png)

[![CI](https://github.com/jacek99/structlog4j/actions/workflows/ci.yml/badge.svg)](https://github.com/jacek99/structlog4j/actions/workflows/ci.yml)

Structured logging Java, on top of the SLF4J API.
Designed to generate easily parsable log messages for consumption in services such as LogStash, Splunk, ElasticSearch, etc.

# Overview

Standard Java messages look something like this

    Processed 23 flight records for flight UA1234 for airline United

This is human readable, but very difficult to parse by code in a log aggregation serivce, as every developer can enter any free form text they want, in any format.

Instead, we can generate a message like this

    Processed flight records recordCount=23 airlineCode=UA flightNumber=1234 airlineName=United

or, on runtimes that consume SLF4J 2.x fluent events (e.g. Logback), rendered by your runtime's
own serializer from the native key/value data StructLog4J attaches to every log event, e.g. in JSON:

```json
{
  "message": "Processed flight records recordCount=23 airlineCode=UA flightNumber=1234 airlineName=United",
  "recordCount": 23,
  "airlineCode": "UA",
  "flightNumber": 1234,
  "airlineName": "United"
}
```

This is very easy to parse, the message itself is just a plain description and all the context information is 
passed as separate key/value pairs.

When this type of log entry is forwarded to a log aggregation service (such as Splunk, Logstash, etc) it is trivial to parse it and extract context information from it.
Thus, it is very easy to perform log analytics, which are criticial to many open applications (especially multi-tenant cloud applications).

# Usage

StructLog4J is implemented itself on top of the SLF4J API. Therefore any application that already uses SLF4J can
start using it immediately as it requires no other changes to existing logging configuration.

Instead of the standard SLF4J Logger, you must instantiate the StructLog4J Logger:

    private ILogger log = SLoggerFactory.getLogger(MyClass.class);

The **ILogger** interface is very simple and offers just these basic methods:

    public interface ILogger {
        public void error(String message, Object...params);
        public void warn(String message, Object...params);
        public void info(String message, Object...params);
        public void debug(String message, Object...params);
        public void trace(String message, Object...params);
    }

## Logging key value pairs

Just pass in key/value pairs as parameters (all keys **must** be String, values can be anything), e.g.

    log.info("Starting processing",
                "user", securityContext.getPrincipal().getName(),
                "tenanId",securityContext.getTenantId());

which would generate a log message like:

    Starting processing user=johndoe@gmail.com tenantId=SOME_TENANT_ID

## Logging exceptions

There is no separate API for Throwable (like in SLF4j), just pass in the exception as one of the parameters (order is not
important) and we will log its root cause message and the entire exception stack trace:

    } catch (Exception e) {
        log.error("Error occcurred during batch processing",
            "user",securityContext.getPrincipal().getName(),
            "tenanId",securityContext.getTenantId(),
            e);
    }

which would generate a log message like:

    Error occurred during batch processing user=johndoe@gmail.com tenantId=SOME_TENANT_ID errorMessage="ORA-14094: Oracle Hates You"
    ...followed by regular full stack trace of the exception...

## Enforcing custom logging format per object

If you wish, any POJO in your app can implement the **IToLog** interface, e.g.

    public class TenantSecurityContext implements IToLog {

        private String userName;
        private String tenantId;

        @Override
        public Object[] toLog() {
            return new Object[]{"userName",getUserName(),"tenantId",getTenantId()};
        }
    }

Then you can just pass in the object instance directly, without the need to specify any key/value pairs:

    log.info("Starting processing",securityContext);

and that will generate a log entry like:

    Starting processing user=johndoe@gmail.com tenantId=SOME_TENANT_ID

## All together now

You can mix and match all of these together without any issues:

        } catch (Exception e) {
            log.error("Error occcurred during batch processing",
                securityContext,
                e,
                "hostname", InetAddress.getLocalHost().getHostName());
        }

and you would get:

    Error occurred during batch processing user=johndoe@gmail.com tenantId=SOME_TENANT_ID errorMessage="ORA-14094: Oracle Hates You" hostname=DEV_SERVER1
    ...followed by regular full stack trace of the exception...

## Specifying mandatory context key/value pairs

If you have specific key/value pairs that you would like logged automatically with every log entry (host name and service name are a good example),
then you just have to specify a mandatory context lambda:

    StructLog4J.setMandatoryContextSupplier(() -> new Object[]{
        "hostname", InetAddress.getLocalHost().getHostName(),
        "serviceName","MyService"});

Now these mandatory key/value pairs will be logged automatically on **every** log entry, without the need to specify them manually.

# Logging Formats

## Key/Value Pairs

By default we log in the standard key/value pair format, e.g.:

    Starting processing user=johndoe@gmail.com tenantId=SOME_TENANT_ID

No extra configuration is necesary.

In addition, on runtimes that consume SLF4J 2.x fluent events (e.g. Logback), every pair is
attached to the log event as native key/value data — see "Migrating to StructLog4J 2.0" below
for how to get structured JSON/YAML output from your runtime's own serializers.

# Migrating to StructLog4J 2.0

**The JSON and YAML formatter modules (`structlog4j-json`, `structlog4j-yaml`) have been removed.**
StructLog4J no longer ships its own serializers — serialization is delegated to the logging
runtime. Users should use the default serializers shipped with Logback or any other runtime
that uses the SLF4J API:

- **Plain text**: nothing changes — the default key/value pair format is byte-identical to 1.x.
  Logback also ships built-in key/value pattern support (`%kvp`), which renders the native pairs
  in your pattern layout — note that the pairs are already part of the message, so a pattern using
  both `%msg` and `%kvp` prints every pair twice.
- **JSON / YAML**: remove the `structlog4j-json` / `structlog4j-yaml` dependency and the
  `StructLog4J.setFormatter(JsonFormatter/YamlFormatter.getInstance())` call from your startup
  code, and configure your runtime's own encoder instead. Logback ships no JSON encoder itself;
  the ecosystem-standard choice is
  [logstash-logback-encoder](https://github.com/logfellow/logstash-logback-encoder), which
  renders SLF4J key/value pairs as JSON fields.

The `structlog4j-test` module has been removed as well: the SLF4J test harness (`TestLoggerFactory`,
`TestLogger`, `AwareTestLogger`) now lives in the `structlog4j-api` test sources, so the project
builds a single module. That module was never published, so no dependency needs to be dropped.

Under the hood, StructLog4J 2.0 emits every key/value pair through the SLF4J 2.x fluent API
(`addKeyValue`), in addition to the formatted message. On runtimes that consume fluent events
(e.g. Logback) each pair arrives as native event data with its original type — numbers, booleans
and `null` stay typed — so structured encoders can render it directly, with no message parsing.
The public `ILogger` / `SLoggerFactory` API and the plain-text output are unchanged, and custom
message formatters via `StructLog4J.setFormatter` continue to work. Native pairs are attached
regardless of the formatter in use, so a custom formatter that already serializes pairs into the
message will have them duplicated as native fields in structured encoders. A value that is
neither a string, a number, a boolean nor `null` is handed to the runtime as the original
object, so a structured encoder renders its whole structure — log the individual fields
rather than the object.

Not every runtime consumes fluent events. **Logback** does — its `%kvp` pattern and encoders such
as `logstash-logback-encoder` see the pairs as native data. **Log4j2's SLF4J adapter**,
**JBoss LogManager (Quarkus)**, **`slf4j-simple`** and **`reload4j`** do not implement
`org.slf4j.spi.LoggingEventAware`; with those runtimes the pairs stay in the message text only. The per-framework picture is in
[Migrating to StructLog4J for 100% of the features](#migrating-to-structlog4j-for-100-of-the-features) below.

# Migrating to StructLog4J for 100% of the features

**With plain-text logging everything works exactly the same on every runtime.** The message,
the key/value pairs, the level and the exceptions are identical whichever backend you use —
nothing in this section changes that. The differences only show up when the runtime renders
structured output (JSON or YAML).

The structured features — each key/value pair as its own typed top-level field in JSON or
YAML — need two things from the runtime:

1. **A fluent-aware backend.** The logger must implement
   [`org.slf4j.spi.LoggingEventAware`](https://www.slf4j.org/api/org/slf4j/spi/LoggingEventAware.html),
   so it receives the whole `org.slf4j.event.LoggingEvent` — message *and* pairs — instead of
   only a string. Logback implements it since 1.3.
2. **A pair-aware encoder.** The encoder must read `ILoggingEvent.getKeyValuePairs()` and render
   the pairs as fields — `logstash-logback-encoder` 7.4+ with `setIncludeKeyValuePairs(true)`,
   Spring Boot 3.4+ structured logging, or your own encoder.

StructLog4J checks the first condition on every log call (`instanceof LoggingEventAware`). When
the backend is not fluent-aware it does not attach native pairs at all: the pairs are already in
the formatted message, and attaching them again would make SLF4J's
[`org.slf4j.helpers.DefaultLoggingEventBuilder`](https://www.slf4j.org/api/org/slf4j/helpers/DefaultLoggingEventBuilder.html)
prepend them a second time. Nothing is lost for a human reader; the structured fields are.

## JSON / YAML encoding

Everything in this sub-section applies to JSON and YAML output only — plain-text output is
unaffected.

With both conditions met, every pair becomes a top-level field that keeps its type:

```json
{
  "level": "ERROR",
  "message": "This is an error user=Jacek tenant=System requestId=1234 flag=true",
  "user": "Jacek",
  "tenant": "System",
  "requestId": 1234,
  "flag": true
}
```

The `message` field still carries the pairs, because StructLog4J's default formatter appends
them there — the top-level fields above are the ones you can query in your log aggregation
service.

Without them, a JSON entry is a single `message` field holding the formatted text — no
top-level `user`, `requestId` or `flag` field to query in your log aggregation service:

```json
{
  "level": "ERROR",
  "message": "This is an error user=Jacek tenant=System requestId=1234 flag=true"
}
```

Framework support as of December 2026:

| Framework | Backend | Native pairs reach the event | Pair-aware encoder | Result |
| --- | --- | --- | --- | --- |
| Spring Boot / Spring Cloud | Logback | yes (Logback 1.3+) | yes — built-in structured logging (Boot 3.4+, `logging.structured.format.*`) | **100%** — typed top-level fields |
| Micronaut | Logback | yes | needs `logstash-logback-encoder` | 100% with that encoder |
| Play Framework | SLF4J + Logback | yes | needs a pair-aware encoder | 100% with that encoder |
| Dropwizard | Logback 1.6.x | yes | no — `dropwizard-json-logging`'s `EventJsonLayout` has no key/value attribute and never calls `getKeyValuePairs()` | single `message` field, unless you swap in `LogstashEncoder` |
| Quarkus | JBoss LogManager (`org.slf4j.impl.Slf4jLogger`) | no — `LocationAwareLogger` only | no (`quarkus-logging-json` included) | single `message` field |
| WildFly / JBoss EAP | JBoss LogManager | no | no | single `message` field |
| Log4j2 (`log4j-slf4j2-impl`) | `Log4jLogger` | no — `LocationAwareLogger` only | no | single `message` field |
| Helidon SE / MP | JUL | no | no | single `message` field |
| Eclipse Vert.x | JUL | no | no | single `message` field |
| Open Liberty | JUL | no | no | single `message` field |
| Payara / GlassFish | JUL | no | no | single `message` field |
| `slf4j-simple`, `reload4j` | classic SLF4J | no | no | single `message` field |

- Every "single `message` field" row is fixed the same way: put Logback 1.3+ and a pair-aware
  encoder on the classpath and route SLF4J to them.
- Log4j2's gap is tracked in [apache/logging-log4j2#1813](https://github.com/apache/logging-log4j2/issues/1813)
  (open since September 2023); the JBoss LogManager binding still declares
  `implements Serializable, LocationAwareLogger` in 2.1.0.Final.
- YAML follows the same rule: no YAML encoder exists for Logback, so you need a custom encoder
  that renders `getKeyValuePairs()` — the test suite ships one as an example.
- Two encoder details: `logstash-logback-encoder` 8.1 omits pairs whose value is `null`, and a
  non-scalar value is serialized in full, so log the fields you want rather than the object.

Verified in December 2026 against Spring Boot's structured-logging documentation, Logback 1.3.0
and 1.5.x bytecode, `logstash-logback-encoder` 8.1, the Dropwizard 5.0.3 jars, the JBoss LogManager
binding and the Log4j2 SLF4J adapter. The JUL rows (Helidon, Vert.x, Open Liberty, Payara) and
Play Framework follow the frameworks' documented defaults and were not re-verified.

## Building from source

The artifacts are not yet published to a Maven repository. Build locally with Java 21 and Gradle 9.9.4, both pinned in `mise.toml`.

Run `mise install` once and activate mise, then build and test with the pinned Gradle:

    gradle build
    gradle test

The build runs tests and SpotBugs with FindSecBugs, and creates library, sources, and Javadoc JARs in each module's `build/libs/` directory.

# License

MIT License.

