package pt.pa;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * This Logger is responsible for recording in a text file the
 * operations performed by the user.
 */
public class LoggerManager {
    private static final Logger logger = LoggerFactory.getLogger(LoggerManager.class);

    /**
     * Logs INFO-level messages.
     *
     * @param mensagem [String]
     */
    public static void logInfo(String mensagem) {
        logger.info(mensagem);
    }

    /**
     * Logs ERROR-level messages.
     *
     * @param mensagem [String]
     */
    public static void logError(String mensagem) {
        logger.error(mensagem);
    }
}

