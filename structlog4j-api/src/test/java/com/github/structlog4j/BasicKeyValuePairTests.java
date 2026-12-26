package com.github.structlog4j;

import static org.junit.Assert.*;
import static com.github.structlog4j.test.TestUtils.*;

import com.github.structlog4j.test.samples.BusinessObjectContext;
import com.github.structlog4j.test.samples.TestSecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.event.Level;
import org.slf4j.impl.LogEntry;
import org.slf4j.impl.TestLogger;

import java.util.LinkedList;

/**
 * Tests for core functionality
 * @author Jacek Furmankiewicz
 */
public class BasicKeyValuePairTests {

    private SLogger log;
    private LinkedList<LogEntry> entries;

    private TestSecurityContext iToLog = new TestSecurityContext("Test User","TEST_TENANT");

    @Before
    public void setup() {
        initForTesting();

        log = (SLogger) SLoggerFactory.getLogger(BasicKeyValuePairTests.class);
        entries = ((TestLogger)log.getSlfjLogger()).getEntries();
    }

    @Test
    public void basicTest() {
        log.error("This is an error");

        assertEquals(entries.toString(),1,entries.size());
        assertMessage(entries,0,Level.ERROR,"This is an error",false);
    }

    @Test
    public void singleKeyValueTest() {
        log.error("This is an error","user","Jacek");

        assertEquals(entries.toString(),1,entries.size());
        assertMessage(entries,0,Level.ERROR,"user=Jacek This is an error", false);
    }

    @Test
    public void singleKeyValueWithSpaceTest() {
        log.error("This is an error","user","Jacek Furmankiewicz");

        assertEquals(entries.toString(),1,entries.size());
        assertMessage(entries,0, Level.ERROR,"user=\"Jacek Furmankiewicz\" This is an error",false);
    }

    @Test
    public void singleKeyNullValueTest() {
        log.error("This is an error","user",null);

        assertEquals(entries.toString(),1,entries.size());
        assertMessage(entries,0,Level.ERROR,"user=null This is an error",false);
    }

    @Test
    public void multipleKeyValuePairsTest() {
        log.error("This is an error","user","John Doe","tenant","System","requestId","1234");

        assertEquals(entries.toString(),1,entries.size());
        assertMessage(entries,0,Level.ERROR, "user=\"John Doe\" tenant=System requestId=1234 This is an error",false);
    }

    @Test
    public void iToLogSingleTest() {
        log.error("This is an error",iToLog);

        assertEquals(entries.toString(),1,entries.size());
        assertMessage(entries,0,Level.ERROR,"userName=\"Test User\" tenantId=TEST_TENANT This is an error", false);
    }


    @Test
    public void iToLogMultipleTest() {

        BusinessObjectContext ctx = new BusinessObjectContext("Country","CA");

        log.error("This is an error",iToLog,ctx);

        assertEquals(entries.toString(),1,entries.size());
        assertMessage(entries, 0, Level.ERROR, "userName=\"Test User\" tenantId=TEST_TENANT entityName=Country entityId=CA This is an error",false);
    }

    @Test
    public void mixedKeyValueIToLogTest() {
        BusinessObjectContext ctx = new BusinessObjectContext("Country","CA");

        log.error("This is an error",iToLog,ctx,"key1",1L,"key2","Value 2");

        assertEquals(entries.toString(),1,entries.size());
        assertMessage(entries,0,Level.ERROR,
                "userName=\"Test User\" tenantId=TEST_TENANT entityName=Country entityId=CA key1=1 key2=\"Value 2\" This is an error",
                false);

    }

    @Test
    public void exceptionTest() {

        Throwable t = new RuntimeException("Major exception");

        log.error("This is an error",t);

        assertEquals(entries.toString(),1,entries.size());
        assertMessage(entries,0,Level.ERROR,"errorMessage=\"Major exception\" This is an error",true);
    }

    /**
     * Ensures the root cause of the exception gets logged as the default message, not the final re-thrown exception
     */
    @Test
    public void exceptionRootCauseTest() {

        Throwable rootCause = new RuntimeException("This is the root cause of the error");
        Throwable t = new RuntimeException("Major exception",rootCause);

        log.error("This is an error",t);

        assertEquals(entries.toString(),1,entries.size());
        assertMessage(entries,0,Level.ERROR,"errorMessage=\"This is the root cause of the error\" This is an error",true);
    }


    @Test
    public void exceptionWithKeyValueTest() {

        Throwable t = new RuntimeException("Major exception");

        log.error("This is an error","key1",1L,"key2","Value 2",t);

        assertEquals(entries.toString(),1,entries.size());
        assertMessage(entries,0,Level.ERROR,"key1=1 key2=\"Value 2\" errorMessage=\"Major exception\" This is an error",
                true);
    }

    @Test
    public void kitchenSinkTest() {

        BusinessObjectContext ctx = new BusinessObjectContext("Country","CA");
        Throwable rootCause = new RuntimeException("This is the root cause of the error");
        Throwable t = new RuntimeException("Major exception",rootCause);

        // mix and match in different order to ensure it all works
        log.error("This is an error",iToLog,ctx,"key1",1L,"key2","Value 2",t);
        log.error("This is an error",t,iToLog,ctx,"key1",1L,"key2","Value 2");
        log.error("This is an error",iToLog,"key1",1L,t,ctx,"key2","Value 2");

        assertEquals(entries.toString(),3,entries.size());
        for(LogEntry entry : entries) {
            assertEquals(entries.toString(), Level.ERROR,entry.getLevel());
            assertTrue(entries.toString(), entry.getError().isPresent());
        }

        // first
        assertEquals(entries.toString(),"userName=\"Test User\" tenantId=TEST_TENANT entityName=Country entityId=CA key1=1 key2=\"Value 2\" errorMessage=\"This is the root cause of the error\" This is an error",
                entries.get(0).getMessage());
        // second
        assertEquals(entries.toString(),"errorMessage=\"This is the root cause of the error\" userName=\"Test User\" tenantId=TEST_TENANT entityName=Country entityId=CA key1=1 key2=\"Value 2\" This is an error",
                entries.get(1).getMessage());
        // third
        assertEquals(entries.toString(),"userName=\"Test User\" tenantId=TEST_TENANT key1=1 errorMessage=\"This is the root cause of the error\" entityName=Country entityId=CA key2=\"Value 2\" This is an error",
                entries.get(2).getMessage());
    }

    @Test
    public void allLevelsTest() {

        log.error("Error",iToLog);
        log.warn("Warning",iToLog);
        log.info("Information",iToLog);
        log.debug("Debug",iToLog);
        log.trace("Trace",iToLog);

        assertEquals(entries.toString(),5,entries.size());

        assertEquals(entries.toString(),Level.ERROR,entries.get(0).getLevel());
        assertEquals(entries.toString(),"userName=\"Test User\" tenantId=TEST_TENANT Error",entries.get(0).getMessage());

        assertEquals(entries.toString(),Level.WARN,entries.get(1).getLevel());
        assertEquals(entries.toString(),"userName=\"Test User\" tenantId=TEST_TENANT Warning",entries.get(1).getMessage());

        assertEquals(entries.toString(),Level.INFO,entries.get(2).getLevel());
        assertEquals(entries.toString(),"userName=\"Test User\" tenantId=TEST_TENANT Information",entries.get(2).getMessage());

        assertEquals(entries.toString(),Level.DEBUG,entries.get(3).getLevel());
        assertEquals(entries.toString(),"userName=\"Test User\" tenantId=TEST_TENANT Debug",entries.get(3).getMessage());

        assertEquals(entries.toString(),Level.TRACE,entries.get(4).getLevel());
        assertEquals(entries.toString(),"userName=\"Test User\" tenantId=TEST_TENANT Trace",entries.get(4).getMessage());

    }

    @Test
    public void crlfCharactersAreEscapedTest() {
        log.error("Line 1\r\nLine 2","user","Jacek Admin\r\nnext","tenant\nId","TEST");

        assertMessage(entries,0,Level.ERROR,"user=\"Jacek Admin\\r\\nnext\" tenant\\nId=TEST Line 1\\r\\nLine 2",false);
    }

    @Test
    public void kitchenSinkWithMandatoryContextTest() {

        BusinessObjectContext ctx = new BusinessObjectContext("Country","CA");
        Throwable rootCause = new RuntimeException("This is the root cause of the error");
        Throwable t = new RuntimeException("Major exception",rootCause);

        // define mandatory context lambfa
        StructLog4J.setMandatoryContextSupplier(() -> new Object[]{"hostname","Titanic","serviceName","MyService"});

        // mix and match in different order to ensure it all works
        log.error("This is an error",iToLog,ctx,"key1",1L,"key2","Value 2",t);
        log.error("This is an error",t,iToLog,ctx,"key1",1L,"key2","Value 2");
        log.error("This is an error",iToLog,"key1",1L,t,ctx,"key2","Value 2");

        assertEquals(entries.toString(),3,entries.size());
        for(LogEntry entry : entries) {
            assertEquals(entries.toString(), Level.ERROR,entry.getLevel());
            assertTrue(entries.toString(), entry.getError().isPresent());
        }

        // all messages should have mandatory context fields specified at the end

        // first
        assertEquals(entries.toString(),"userName=\"Test User\" tenantId=TEST_TENANT entityName=Country entityId=CA key1=1 key2=\"Value 2\" errorMessage=\"This is the root cause of the error\" hostname=Titanic serviceName=MyService This is an error",
                entries.get(0).getMessage());
        // second
        assertEquals(entries.toString(),"errorMessage=\"This is the root cause of the error\" userName=\"Test User\" tenantId=TEST_TENANT entityName=Country entityId=CA key1=1 key2=\"Value 2\" hostname=Titanic serviceName=MyService This is an error",
                entries.get(1).getMessage());
        // third
        assertEquals(entries.toString(),"userName=\"Test User\" tenantId=TEST_TENANT key1=1 errorMessage=\"This is the root cause of the error\" entityName=Country entityId=CA key2=\"Value 2\" hostname=Titanic serviceName=MyService This is an error",
                entries.get(2).getMessage());
    }


    @Test
    public void innerQuotesAreEscapedTest() {
        log.error("This is an error", "user", "say \"hi\"");

        assertMessage(entries,0,Level.ERROR,"user=\"say \\\"hi\\\"\" This is an error",false);
    }

    @Test
    public void reservedMessageKeyIsRenamedTest() {
        log.error("This is an error", "message", "hello");

        assertEquals(entries.toString(),2,entries.size());
        assertEquals(entries.toString(),Level.WARN,entries.get(0).getLevel());
        assertEquals(entries.toString(),"Key 'message' renamed to 'message2' in order to avoid overriding default message field. Please correct in your code.",entries.get(0).getMessage());
        assertMessage(entries,1,Level.ERROR,"message2=hello This is an error",false);
    }

    @Test
    public void backslashesAreEscapedTest() {
        log.error("This is an error","path","C:\\new\\records");

        assertMessage(entries,0,Level.ERROR,"path=C:\\\\new\\\\records This is an error",false);
    }
}
