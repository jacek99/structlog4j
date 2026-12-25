package com.github.structlog4j.test.samples;

import com.github.structlog4j.IToLog;

/**
 * A Sample of an object that implements the IToLog
 */
public class TestSecurityContext implements IToLog {
    private final String userName;
    private final String tenantId;

    public TestSecurityContext(String userName, String tenantId) {
        this.userName = userName;
        this.tenantId = tenantId;
    }

    public String getUserName() {
        return userName;
    }

    public String getTenantId() {
        return tenantId;
    }

    @Override
    public Object[] toLog() {
        return new Object[]{"userName",getUserName(),"tenantId",getTenantId()};
    }
}
