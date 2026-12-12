package selfmc.cloud;

import selfmc.util.FileUtil;
import selfmc.util.Json;
import selfmc.util.OsUtil;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Cloud config for SelfMC cloud features.
 * Public client identifiers (Firebase Web API key / Google Desktop OAuth client ID / DB URL)
 * have safe built-in defaults so cloud features work out of the box.
 * Values can be overridden via env vars or ~/.local/share/SelfMC/cloud-config.json.
 * Do NOT put private server secrets here.
 */
public final class CloudConfig {
    // Built-in public defaults (can be overridden by env/local config).
    private static final String DEFAULT_FIREBASE_WEB_API_KEY = "AIzaSyBG78vVDruom_H1XXUGUgEDaaYGG6Ek1ls";
    private static final String DEFAULT_FIREBASE_DB_URL = "https://selfmc-cloud-default-rtdb.europe-west1.firebasedatabase.app";
    private static final String DEFAULT_GOOGLE_CLIENT_ID = "21729976664-0h9d2tu3sleba45nv0fvmab0iopksjno.apps.googleusercontent.com";
    private static final String DEFAULT_GOOGLE_CLIENT_SECRET = """";

    private CloudConfig() {}

    public static Path path() {
        return OsUtil.getAppDir().resolve("cloud-config.json");
    }

    public static Map<String, String> load() {
        Map<String, String> out = new HashMap<>();
        // env first
        putIfEnv(out, "FIREBASE_WEB_API_KEY", "FIREBASE_WEB_API_KEY");
        putIfEnv(out, "GOOGLE_CLIENT_ID", "GOOGLE_CLIENT_ID");
        putIfEnv(out, "GOOGLE_CLIENT_SECRET", "GOOGLE_CLIENT_SECRET"); // optional (desktop clients may not need it)
        putIfEnv(out, "FIREBASE_DB_URL", "FIREBASE_DB_URL");
        // local config file fallback
        try {
            Path p = path();
            if (p.toFile().exists()) {
                Object root = Json.parse(FileUtil.readString(p));
                Map<String, Object> m = Json.obj(root);
                if (m != null) {
                    putIfMissing(out, "FIREBASE_WEB_API_KEY", Json.getStr(m, "FIREBASE_WEB_API_KEY"));
                    putIfMissing(out, "GOOGLE_CLIENT_ID", Json.getStr(m, "GOOGLE_CLIENT_ID"));
                    putIfMissing(out, "GOOGLE_CLIENT_SECRET", Json.getStr(m, "GOOGLE_CLIENT_SECRET"));
                    putIfMissing(out, "FIREBASE_DB_URL", Json.getStr(m, "FIREBASE_DB_URL"));
                }
            }
        } catch (Exception ignored) {}
        // built-in defaults (public client config)
        putIfMissing(out, "FIREBASE_WEB_API_KEY", DEFAULT_FIREBASE_WEB_API_KEY);
        putIfMissing(out, "GOOGLE_CLIENT_ID", DEFAULT_GOOGLE_CLIENT_ID);
        putIfMissing(out, "GOOGLE_CLIENT_SECRET", DEFAULT_GOOGLE_CLIENT_SECRET);
        putIfMissing(out, "FIREBASE_DB_URL", DEFAULT_FIREBASE_DB_URL);
        return out;
    }

    public static String get(String key) {
        return load().get(key);
    }

    public static String firebaseWebApiKey() { return trim(get("FIREBASE_WEB_API_KEY")); }
    public static String googleClientId() { return trim(get("GOOGLE_CLIENT_ID")); }
    public static String googleClientSecret() { return trim(get("GOOGLE_CLIENT_SECRET")); }
    public static String firebaseDbUrl() {
        String u = trim(get("FIREBASE_DB_URL"));
        if (u == null) return null;
        while (u.endsWith("/")) u = u.substring(0, u.length()-1);
        return u;
    }

    public static boolean isConfigured() {
        return firebaseWebApiKey() != null && googleClientId() != null && firebaseDbUrl() != null;
    }

    public static void saveTemplateIfMissing() {
        try {
            Path p = path();
            if (p.toFile().exists()) return;
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("FIREBASE_WEB_API_KEY", "");
            m.put("GOOGLE_CLIENT_ID", "");
            m.put("GOOGLE_CLIENT_SECRET", "");
            m.put("FIREBASE_DB_URL", "https://YOUR_PROJECT-default-rtdb.firebaseio.com");
            FileUtil.writeString(p, Json.stringifyPretty(m));
        } catch (Exception ignored) {}
    }

    private static void putIfEnv(Map<String, String> out, String key, String env) {
        String v = System.getenv(env);
        if (v != null && !v.isBlank()) out.put(key, v.trim());
    }
    private static void putIfMissing(Map<String, String> out, String key, String v) {
        if (!out.containsKey(key) && v != null && !v.isBlank()) out.put(key, v.trim());
    }
    private static String trim(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
