package com.github.structlog4j;
import lombok.experimental.UtilityClass;
import java.util.Optional;
/**
 * Common settings
 *
 * @author Jacek Furmankiewicz
 */
@UtilityClass // Lombok
public class StructLog4J {
    private Optional<IToLog> mandatoryContextSupplier = Optional.empty();

    /**
     * Allows to pas in a lambda that will be invoked on every log entry to add additional mandatory
     * key/value pairs (e.g. hostname, service name, etc). Saves the hassle of having to specify it explicitly
     * on every log invocation
     *
     * @param mandatoryContextSupplier Lambda that will executed on every log entry.
     */
    public void setMandatoryContextSupplier(IToLog mandatoryContextSupplier) {
        StructLog4J.mandatoryContextSupplier = Optional.of(mandatoryContextSupplier);
    }

    /**
     * Gets optional mandatory context supplier
     */
    public Optional<IToLog> getMandatoryContextSupplier() {
        return mandatoryContextSupplier;
    }

    /**
     * Clears the mandatory context supplier (usually for testing purposes only)
     */
    public void clearMandatoryContextSupplier() {
        mandatoryContextSupplier = Optional.empty();
    }
}
