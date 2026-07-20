package service.matching;

import java.util.logging.Level;
import java.util.logging.Logger;

/** Opt-in diagnostics for semantic matching; enabled by FINE or a JVM flag. */
public final class SemanticMatchingDiagnostics {

    public static final String ENABLED_PROPERTY
            = "cvproject.semantic.diagnostics";

    private SemanticMatchingDiagnostics() {
    }

    public static boolean isEnabled(Logger logger) {
        return Boolean.getBoolean(ENABLED_PROPERTY)
                || (logger != null && logger.isLoggable(Level.FINE));
    }

    public static void log(Logger logger, String message, Object... values) {
        if (!isEnabled(logger)) {
            return;
        }
        Level level = Boolean.getBoolean(ENABLED_PROPERTY)
                ? Level.INFO : Level.FINE;
        logger.log(level, "[SEMANTIC_DIAGNOSTIC] " + message, values);
    }
}
