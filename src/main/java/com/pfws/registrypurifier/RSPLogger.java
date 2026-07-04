package com.pfws.registrypurifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * RSP 统一日志工具。
 * <p>
 * 所有日志均带 {@code [PFWs|RSP]} 前缀，便于运维排查。
 *
 * @author PFWs项目组
 */
public final class RSPLogger {

    private static final String LOG_PREFIX = "[PFWs|RSP]";
    private static final Logger LOGGER = LoggerFactory.getLogger(RegistryPurifierMod.MOD_ID);

    private RSPLogger() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void debug(String msg, Object... args) {
        if (RegistryPurifierMod.getConfig() != null
            && "DEBUG".equalsIgnoreCase(RegistryPurifierMod.getConfig().logLevel)) {
            LOGGER.info(LOG_PREFIX + " [DEBUG] " + msg, args);
        }
    }

    public static void info(String msg, Object... args) {
        LOGGER.info(LOG_PREFIX + " " + msg, args);
    }

    public static void warn(String msg, Object... args) {
        LOGGER.warn(LOG_PREFIX + " " + msg, args);
    }

    public static void error(String msg, Object... args) {
        LOGGER.error(LOG_PREFIX + " " + msg, args);
    }

    public static void error(String msg, Throwable t) {
        LOGGER.error(LOG_PREFIX + " " + msg, t);
    }
}
