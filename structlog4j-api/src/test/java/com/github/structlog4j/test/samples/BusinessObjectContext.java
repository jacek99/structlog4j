package com.github.structlog4j.test.samples;

import com.github.structlog4j.IToLog;

/**
 * A Sample of an object that implements the IToLog
 */
public class BusinessObjectContext implements IToLog {

    private final String entityName;
    private final String entityId;

    public BusinessObjectContext(String entityName, String entityId) {
        this.entityName = entityName;
        this.entityId = entityId;
    }

    public String getEntityName() {
        return entityName;
    }

    public String getEntityId() {
        return entityId;
    }

    @Override
    public Object[] toLog() {
        return new Object[]{"entityName",getEntityName(),"entityId",getEntityId()};
    }
}
