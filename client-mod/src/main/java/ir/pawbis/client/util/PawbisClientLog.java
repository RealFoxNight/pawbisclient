package ir.pawbis.client.util;

import ir.pawbis.client.PawbisClient;

public final class PawbisClientLog {
	private PawbisClientLog() {}

	public static void info(String message, Object... args) {
		PawbisClient.LOGGER.info(message, args);
	}

	public static void warn(String message, Object... args) {
		PawbisClient.LOGGER.warn(message, args);
	}
}
