package ir.pawbis.client.util;

import net.minecraft.client.MinecraftClient;
import ir.pawbis.client.account.LauncherBridge;
import ir.pawbis.client.platform.Platform;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Small Pawbis backend client. Network work always runs off the render thread.
 */
public final class PawbisApi {
	public static final String BASE_URL = "https://pawbis.gnostalgic41.workers.dev";
	private static final Pattern JSON_ONLINE = Pattern.compile("\"online\"\\s*:\\s*(\\d+)");

	private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
		Thread t = new Thread(r, "Pawbis-API");
		t.setDaemon(true);
		return t;
	});

	private static volatile boolean healthy;
	private static volatile boolean authenticated;
	private static volatile int online;
	private static volatile String token;
	private static volatile String profileJson;
	private static volatile String syncJson;
	private static volatile long profileUpdated;
	private static volatile long syncUpdated;

	private PawbisApi() {}

	public static void start(MinecraftClient client) {
		EXECUTOR.execute(() -> {
			try {
				health();
				syncLauncherSession();
				signIn(client);
				refreshOnline();
			} catch (Exception e) {
				healthy = false;
				PawbisClientLog.warn("Backend connection failed: {}", e.getMessage());
			}
		});
	}

	public static void stop() {
		EXECUTOR.shutdownNow();
	}

	public static boolean isHealthy() {
		return healthy;
	}

	public static boolean isAuthenticated() {
		return authenticated;
	}

	public static int online() {
		return online;
	}

	public static String token() {
		return token;
	}

	/** Clears the local Pawbis session and cached account data. */
	public static void logout() {
		token = null;
		authenticated = false;
		profileJson = null;
		syncJson = null;
		profileUpdated = 0L;
		syncUpdated = 0L;
		online = 0;
	}

	/** Re-authenticates the current Minecraft session after a token expires. */
	public static void reconnect(MinecraftClient client) {
		EXECUTOR.execute(() -> {
			try {
				signIn(client);
				refreshOnlineInternal();
			} catch (Exception e) {
				authenticated = false;
				PawbisClientLog.warn("Pawbis reconnect failed: {}", e.getMessage());
			}
		});
	}

	public static String profileJson() { return profileJson; }
	public static String syncJson() { return syncJson; }
	public static long profileUpdated() { return profileUpdated; }
	public static long syncUpdated() { return syncUpdated; }

	/** Refreshes the authenticated Pawbis profile, including cosmetics, loadout and skin metadata. */
	public static void refreshProfile() {
		EXECUTOR.execute(() -> {
			if (!authenticated || token == null) return;
			try {
				String response = request("GET", "/v1/me", null, token);
				if (jsonString(response, "uuid") == null || jsonString(response, "name") == null) throw new IOException("Invalid profile response");
				profileJson = response;
				profileUpdated = System.currentTimeMillis();
			} catch (Exception e) {
				PawbisClientLog.warn("Profile sync failed: {}", e.getMessage());
			}
		});
	}

	/** Downloads the account settings document. The caller is responsible for applying/merging it. */
	public static void refreshSync() {
		EXECUTOR.execute(() -> {
			if (!authenticated || token == null) return;
			try {
				String response = request("GET", "/v1/sync", null, token);
				syncJson = jsonString(response, "data");
				if (syncJson == null) syncJson = "null";
				syncUpdated = jsonLong(response, "updated");
			} catch (Exception e) {
				PawbisClientLog.warn("Settings sync download failed: {}", e.getMessage());
			}
		});
	}

	/** Uploads a complete JSON settings document to Pawbis. */
	public static void uploadSync(String json) {
		if (!authenticated || token == null || json == null) return;
		EXECUTOR.execute(() -> {
			try {
				String response = request("PUT", "/v1/sync", json, token);
				syncJson = json;
				syncUpdated = jsonLong(response, "updated");
			} catch (Exception e) {
				PawbisClientLog.warn("Settings sync upload failed: {}", e.getMessage());
			}
		});
	}

	/** Updates the account loadout on the Pawbis server and refreshes the cached profile. */
	public static void updateLoadout(String loadoutJson) {
		if (!authenticated || token == null || loadoutJson == null) return;
		EXECUTOR.execute(() -> {
			try {
				request("PUT", "/v1/me/loadout", loadoutJson, token);
				refreshProfileInternal();
			} catch (Exception e) {
				PawbisClientLog.warn("Cosmetics loadout update failed: {}", e.getMessage());
			}
		});
	}

	/** Uploads the account skin metadata/picture payload through the authenticated Pawbis API. */
	public static void updateSkin(String skinJson) {
		if (!authenticated || token == null || skinJson == null) return;
		EXECUTOR.execute(() -> {
			try {
				request("PUT", "/v1/me/skin", skinJson, token);
				refreshProfileInternal();
			} catch (Exception e) {
				PawbisClientLog.warn("Skin update failed: {}", e.getMessage());
			}
		});
	}

	private static void refreshProfileInternal() throws IOException {
		String response = request("GET", "/v1/me", null, token);
		if (jsonString(response, "uuid") == null || jsonString(response, "name") == null) throw new IOException("Invalid profile response");
		profileJson = response;
		profileUpdated = System.currentTimeMillis();
	}

	private static void health() throws IOException {
		String response = request("GET", "/v1/health", null, null);
		if (!response.contains("\"ok\":true")) {
			throw new IOException("Pawbis health check returned an unexpected response");
		}
		healthy = true;
	}

	/** If the game was launched by Pawbis, use the launchers selected account/session before authenticating. */
	private static void syncLauncherSession() throws Exception {
		if (!LauncherBridge.launcher() || Platform.get() == null) return;
		LauncherBridge.Accounts accounts = LauncherBridge.accounts().get();
		String selected = accounts.selected();
		if (selected == null || selected.isBlank()) return;
		LauncherBridge.Session session = LauncherBridge.session(selected).get();
		Platform.get().switchSession(session);
		PawbisClientLog.info("Launcher session applied for {}", session.name());
	}

	private static void signIn(MinecraftClient client) throws Exception {
		if (client == null || client.getSession() == null) return;

		String name = client.getSession().getUsername();
		String accessToken = client.getSession().getAccessToken();
		if (name == null || name.isBlank() || accessToken == null || accessToken.isBlank()) return;

		String challengeResponse = request("POST", "/v1/auth/challenge", "{}", null);
		String challenge = jsonString(challengeResponse, "challenge");
		if (challenge == null || challenge.length() != 32) {
			throw new IOException("Pawbis did not return a valid sign-in challenge");
		}

		String payload = "{\"name\":\"" + escape(name) + "\",\"challenge\":\"" + challenge
			+ "\",\"mcToken\":\"" + escape(accessToken) + "\"}";
		String verified = request("POST", "/v1/auth/verify", payload, null);
		String sessionToken = jsonString(verified, "token");
		if (sessionToken == null || sessionToken.isBlank()) {
			throw new IOException("Pawbis did not issue a session token");
		}

		token = sessionToken;
		authenticated = true;

		String me = request("GET", "/v1/me", null, sessionToken);
		if (jsonString(me, "uuid") == null) {
			throw new IOException("Pawbis profile response was invalid");
		}
		profileJson = me;
		profileUpdated = System.currentTimeMillis();
		PawbisClientLog.info("Connected to Pawbis as {}", name);
		refreshSync();
	}

	public static void refreshOnline() {
		EXECUTOR.execute(PawbisApi::refreshOnlineInternal);
	}

	private static void refreshOnlineInternal() {
		try {
			String response = request("GET", "/v1/online", null, token);
			Matcher m = JSON_ONLINE.matcher(response);
			if (m.find()) online = Integer.parseInt(m.group(1));
		} catch (Exception e) {
			PawbisClientLog.warn("Online count update failed: {}", e.getMessage());
		}
	}

	private static String request(String method, String path, String body, String bearer) throws IOException {
		URL url = URI.create(BASE_URL + path).toURL();
		HttpURLConnection connection = (HttpURLConnection) url.openConnection();
		connection.setRequestMethod(method);
		connection.setConnectTimeout(8000);
		connection.setReadTimeout(8000);
		connection.setUseCaches(false);
		connection.setRequestProperty("Accept", "application/json");
		connection.setRequestProperty("X-Pawbis-Client", "1");
		if (bearer != null && !bearer.isBlank()) {
			connection.setRequestProperty("Authorization", "Bearer " + bearer);
		}
		if (body != null) {
			byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
			connection.setDoOutput(true);
			connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
			connection.setFixedLengthStreamingMode(bytes.length);
			connection.getOutputStream().write(bytes);
		}

		int status = connection.getResponseCode();
		InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
		String response = stream == null ? "" : new String(stream.readAllBytes(), StandardCharsets.UTF_8);
		connection.disconnect();

		if (status < 200 || status >= 300) {
			throw new IOException("HTTP " + status + (response.isBlank() ? "" : ": " + response));
		}
		return response;
	}

	private static long jsonLong(String json, String key) {
		Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(\\d+)");
		Matcher m = p.matcher(json);
		return m.find() ? Long.parseLong(m.group(1)) : 0L;
	}

	private static String jsonString(String json, String key) {
		Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]+)\"");
		Matcher m = p.matcher(json);
		return m.find() ? m.group(1) : null;
	}

	private static String escape(String value) {
		return value.replace("\\", "\\\\").replace("\"", "\\\"");
	}
}
