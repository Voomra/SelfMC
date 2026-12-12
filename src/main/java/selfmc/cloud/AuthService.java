package selfmc.cloud;

import com.sun.net.httpserver.HttpServer;
import selfmc.util.FileUtil;
import selfmc.util.Json;
import selfmc.util.OsUtil;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.io.OutputStream;
import java.net.*;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class AuthService {
    public static class AuthSession {
        public String uid;
        public String email;
        public String displayName;
        public String photoUrl;
        public String idToken;
        public String refreshToken;
        public long expiresAtEpochMs;

        public boolean isExpiredSoon() {
            return System.currentTimeMillis() + 60_000 >= expiresAtEpochMs;
        }
        public boolean isLoggedIn() {
            return uid != null && !uid.isBlank() && idToken != null && !idToken.isBlank();
        }
    }

    private final HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
    private final Path authFile = OsUtil.getAppDir().resolve("cloud-auth.enc");
    private final Path keyFile = OsUtil.getAppDir().resolve("cloud.key");
    private AuthSession session;

    public synchronized AuthSession getSession() {
        if (session == null) session = load();
        return session;
    }

    public synchronized boolean isLoggedIn() {
        AuthSession s = getSession();
        return s != null && s.isLoggedIn();
    }

    public synchronized void logout() {
        session = new AuthSession();
        try { Files.deleteIfExists(authFile); } catch (Exception ignored) {}
    }

    public synchronized AuthSession signInWithGoogle() throws Exception {
        String apiKey = CloudConfig.firebaseWebApiKey();
        String clientId = CloudConfig.googleClientId();
        if (apiKey == null || clientId == null) {
            throw new IOException("Cloud config is missing. Set FIREBASE_WEB_API_KEY and GOOGLE_CLIENT_ID.");
        }

        CompletableFuture<String> codeFuture = new CompletableFuture<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int port = server.getAddress().getPort();
        String redirectUri = "http://127.0.0.1:" + port + "/callback";
        server.createContext("/callback", ex -> {
            String query = ex.getRequestURI().getRawQuery();
            Map<String, String> params = parseQuery(query);
            String code = params.get("code");
            String err = params.get("error");
            String msg;
            if (code != null) {
                msg = "<html><body style='font-family:sans-serif;background:#151821;color:#e8ecf3;padding:24px'>" +
                        "<h2>SelfMC</h2><p>Google sign-in successful. You can close this tab.</p></body></html>";
                codeFuture.complete(code);
            } else {
                msg = "<html><body style='font-family:sans-serif;background:#151821;color:#e8ecf3;padding:24px'>" +
                        "<h2>SelfMC</h2><p>Sign-in failed: " + esc(err == null ? "unknown" : err) + "</p></body></html>";
                codeFuture.completeExceptionally(new IOException("OAuth error: " + err));
            }
            byte[] bytes = msg.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
        });
        server.start();
        try {
            // PKCE (required for Desktop OAuth clients without client_secret)
            String codeVerifier = generateCodeVerifier();
            String codeChallenge = codeChallengeS256(codeVerifier);

            String authUrl = "https://accounts.google.com/o/oauth2/v2/auth?" +
                    "client_id=" + enc(clientId) +
                    "&redirect_uri=" + enc(redirectUri) +
                    "&response_type=code" +
                    "&scope=" + enc("openid email profile") +
                    "&access_type=offline" +
                    "&prompt=consent" +
                    "&code_challenge=" + enc(codeChallenge) +
                    "&code_challenge_method=S256";
            System.out.println("[SelfMC] Google auth URL: " + authUrl);
            tryOpenBrowserInBackground(authUrl);
            showAuthWaitingDialog(authUrl, codeFuture);

            String code;
            try {
                code = codeFuture.get(3, TimeUnit.MINUTES);
            } catch (java.util.concurrent.ExecutionException ee) {
                Throwable cause = ee.getCause();
                if (cause instanceof IOException ioe) throw ioe;
                throw new IOException("Google sign-in failed: " + (cause == null ? ee.getMessage() : cause.getMessage()), ee);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                throw new IOException("Google sign-in was interrupted.", ie);
            }

            // Exchange code -> Google tokens
            Map<String, String> form = new HashMap<>();
            form.put("code", code);
            form.put("client_id", clientId);
            String secret = CloudConfig.googleClientSecret();
            if (secret != null) {
                form.put("client_secret", secret);
            }
            // PKCE verifier (required when no client_secret; safe to send always)
            form.put("code_verifier", codeVerifier);
            form.put("redirect_uri", redirectUri);
            form.put("grant_type", "authorization_code");
            String tokenResp = postForm("https://oauth2.googleapis.com/token", form);
            Map<String, Object> tokenJson = Json.obj(Json.parse(tokenResp));
            if (tokenJson == null) throw new IOException("Bad token response");
            String googleIdToken = Json.getStr(tokenJson, "id_token");
            String googleAccessToken = Json.getStr(tokenJson, "access_token");
            if (googleIdToken == null && googleAccessToken == null) {
                throw new IOException("Google token exchange failed: " + tokenResp);
            }

            // Firebase signInWithIdp
            String postBody = "id_token=" + enc(googleIdToken != null ? googleIdToken : "") +
                    "&access_token=" + enc(googleAccessToken != null ? googleAccessToken : "") +
                    "&providerId=google.com";
            Map<String, Object> body = new HashMap<>();
            body.put("postBody", postBody);
            body.put("requestUri", redirectUri);
            body.put("returnIdpCredential", Boolean.TRUE);
            body.put("returnSecureToken", Boolean.TRUE);
            String fbResp = postJson("https://identitytoolkit.googleapis.com/v1/accounts:signInWithIdp?key=" + enc(apiKey), body);
            Map<String, Object> fb = Json.obj(Json.parse(fbResp));
            if (fb == null || Json.getStr(fb, "localId") == null) {
                throw new IOException("Firebase sign-in failed: " + fbResp);
            }

            AuthSession s = new AuthSession();
            s.uid = Json.getStr(fb, "localId");
            s.email = Json.getStr(fb, "email");
            s.displayName = Json.getStr(fb, "displayName");
            s.photoUrl = Json.getStr(fb, "photoUrl");
            s.idToken = Json.getStr(fb, "idToken");
            s.refreshToken = Json.getStr(fb, "refreshToken");
            int expiresIn = Json.numInt(fb.get("expiresIn"), 3600);
            s.expiresAtEpochMs = System.currentTimeMillis() + expiresIn * 1000L;
            save(s);
            synchronized (this) { this.session = s; }
            return s;
        } finally {
            server.stop(0);
        }
    }

    public synchronized String getValidIdToken() throws Exception {
        AuthSession s = getSession();
        if (s == null || !s.isLoggedIn()) throw new IOException("Not signed in");
        if (s.isExpiredSoon()) {
            refresh(s);
            save(s);
        }
        return s.idToken;
    }

    private void refresh(AuthSession s) throws Exception {
        String apiKey = CloudConfig.firebaseWebApiKey();
        if (apiKey == null) throw new IOException("Missing FIREBASE_WEB_API_KEY");
        if (s.refreshToken == null || s.refreshToken.isBlank()) throw new IOException("Missing refresh token");
        Map<String, String> form = new HashMap<>();
        form.put("grant_type", "refresh_token");
        form.put("refresh_token", s.refreshToken);
        String resp = postForm("https://securetoken.googleapis.com/v1/token?key=" + enc(apiKey), form);
        Map<String, Object> m = Json.obj(Json.parse(resp));
        if (m == null || Json.getStr(m, "id_token") == null) throw new IOException("Token refresh failed: " + resp);
        s.idToken = Json.getStr(m, "id_token");
        String rt = Json.getStr(m, "refresh_token");
        if (rt != null) s.refreshToken = rt;
        String uid = Json.getStr(m, "user_id");
        if (uid != null) s.uid = uid;
        int expiresIn = Json.numInt(m.get("expires_in"), 3600);
        s.expiresAtEpochMs = System.currentTimeMillis() + expiresIn * 1000L;
    }

    private String postJson(String url, Map<String, Object> body) throws Exception {
        String json = Json.stringify(body);
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 400) throw new IOException("HTTP " + resp.statusCode() + ": " + resp.body());
        return resp.body();
    }

    private String postForm(String url, Map<String, String> form) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : form.entrySet()) {
            if (sb.length() > 0) sb.append('&');
            sb.append(enc(e.getKey())).append('=').append(enc(e.getValue() == null ? "" : e.getValue()));
        }
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(sb.toString()))
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 400) throw new IOException("HTTP " + resp.statusCode() + ": " + resp.body());
        return resp.body();
    }

    private synchronized void save(AuthSession s) {
        try {
            Map<String, Object> m = new HashMap<>();
            m.put("uid", s.uid); m.put("email", s.email); m.put("displayName", s.displayName);
            m.put("photoUrl", s.photoUrl); m.put("idToken", s.idToken); m.put("refreshToken", s.refreshToken);
            m.put("expiresAtEpochMs", s.expiresAtEpochMs);
            byte[] plain = Json.stringify(m).getBytes(StandardCharsets.UTF_8);
            byte[] enc = encrypt(plain);
            FileUtil.ensureDir(authFile.getParent());
            Files.write(authFile, enc);
        } catch (Exception ignored) {}
    }

    private synchronized AuthSession load() {
        try {
            if (!Files.exists(authFile)) return new AuthSession();
            byte[] enc = Files.readAllBytes(authFile);
            byte[] plain = decrypt(enc);
            Map<String, Object> m = Json.obj(Json.parse(new String(plain, StandardCharsets.UTF_8)));
            if (m == null) return new AuthSession();
            AuthSession s = new AuthSession();
            s.uid = Json.getStr(m, "uid"); s.email = Json.getStr(m, "email");
            s.displayName = Json.getStr(m, "displayName"); s.photoUrl = Json.getStr(m, "photoUrl");
            s.idToken = Json.getStr(m, "idToken"); s.refreshToken = Json.getStr(m, "refreshToken");
            Object ex = m.get("expiresAtEpochMs");
            s.expiresAtEpochMs = ex instanceof Number ? ((Number) ex).longValue() : 0L;
            return s;
        } catch (Exception e) {
            return new AuthSession();
        }
    }

    private byte[] encrypt(byte[] plain) throws Exception {
        byte[] key = loadOrCreateKey();
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        byte[] cipher = c.doFinal(plain);
        byte[] out = new byte[1 + iv.length + cipher.length];
        out[0] = 1; // version
        System.arraycopy(iv, 0, out, 1, iv.length);
        System.arraycopy(cipher, 0, out, 1 + iv.length, cipher.length);
        return out;
    }

    private byte[] decrypt(byte[] in) throws Exception {
        if (in == null || in.length < 1 + 12 + 16 || in[0] != 1) throw new IOException("Bad auth blob");
        byte[] key = loadOrCreateKey();
        byte[] iv = new byte[12];
        System.arraycopy(in, 1, iv, 0, 12);
        byte[] cipher = new byte[in.length - 1 - 12];
        System.arraycopy(in, 1 + 12, cipher, 0, cipher.length);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        return c.doFinal(cipher);
    }

    private synchronized byte[] loadOrCreateKey() throws Exception {
        if (Files.exists(keyFile)) {
            byte[] raw = Base64.getDecoder().decode(Files.readString(keyFile).trim());
            if (raw.length == 32) return raw;
        }
        KeyGenerator kg = KeyGenerator.getInstance("AES");
        kg.init(256);
        SecretKey k = kg.generateKey();
        FileUtil.ensureDir(keyFile.getParent());
        Files.writeString(keyFile, Base64.getEncoder().encodeToString(k.getEncoded()));
        return k.getEncoded();
    }

    private void tryOpenBrowserInBackground(String authUrl) {
        Thread t = new Thread(() -> {
            String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
            boolean unixLike = os.contains("linux") || os.contains("nix") || os.contains("nux") || os.contains("aix") || os.contains("bsd") || os.contains("sunos");
            try {
                if (unixLike) {
                    String[] cmds = {"xdg-open", "kde-open", "gio", "firefox", "chromium", "google-chrome-stable", "google-chrome", "brave-browser"};
                    for (String cmd : cmds) {
                        try {
                            ProcessBuilder pb = "gio".equals(cmd) ? new ProcessBuilder("gio", "open", authUrl) : new ProcessBuilder(cmd, authUrl);
                            pb.redirectErrorStream(true);
                            pb.start();
                            return; // started; ignore result
                        } catch (Throwable ignored) { }
                    }
                } else if (os.contains("mac")) {
                    try { new ProcessBuilder("open", authUrl).start(); return; } catch (Throwable ignored) {}
                } else if (os.contains("win")) {
                    try { new ProcessBuilder("cmd", "/c", "start", "", authUrl).start(); return; } catch (Throwable ignored) {}
                }
            } catch (Throwable ignored) { }
        }, "selfmc-open-browser");
        t.setDaemon(true);
        t.start();
    }

    private void showAuthWaitingDialog(String authUrl, CompletableFuture<String> codeFuture) {
        Runnable show = () -> {
            javax.swing.JTextArea area = new javax.swing.JTextArea(authUrl, 4, 52);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setEditable(false);
            area.setCaretPosition(0);

            javax.swing.JButton copyBtn = new javax.swing.JButton("Скопировать ссылку / Copy link");
            copyBtn.addActionListener(e -> {
                try {
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(authUrl), null);
                    copyBtn.setText("Скопировано / Copied");
                } catch (Throwable ignored) {}
            });

            javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.BorderLayout(0, 10));
            panel.add(new javax.swing.JLabel("<html><b>Вход через Google / Google sign-in</b><br/>" +
                    "Открой ссылку в браузере и заверши вход.<br/>" +
                    "Open the link in your browser and complete sign-in.</html>"), java.awt.BorderLayout.NORTH);
            panel.add(new javax.swing.JScrollPane(area), java.awt.BorderLayout.CENTER);
            javax.swing.JPanel south = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
            south.add(copyBtn);
            panel.add(south, java.awt.BorderLayout.SOUTH);

            javax.swing.JDialog dialog = new javax.swing.JDialog((java.awt.Frame) null, "SelfMC — Google sign-in", false);
            dialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
            dialog.getContentPane().add(panel);
            dialog.pack();
            dialog.setLocationRelativeTo(null);

            // Close dialog when auth completes
            Thread waiter = new Thread(() -> {
                try {
                    codeFuture.get(3, TimeUnit.MINUTES);
                } catch (Throwable ignored) { }
                javax.swing.SwingUtilities.invokeLater(dialog::dispose);
            }, "selfmc-auth-waiter");
            waiter.setDaemon(true);
            waiter.start();

            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosed(java.awt.event.WindowEvent e) {
                    if (!codeFuture.isDone()) {
                        codeFuture.completeExceptionally(new IOException("Google sign-in was cancelled."));
                    }
                }
            });

            dialog.setVisible(true);
        };

        if (javax.swing.SwingUtilities.isEventDispatchThread()) {
            show.run();
        } else {
            try {
                javax.swing.SwingUtilities.invokeAndWait(show);
            } catch (Exception e) {
                // If we can't show dialog, still wait for callback (URL is printed to console)
            }
        }
    }

    private static String generateCodeVerifier() {
        // RFC 7636: 43-128 chars from unreserved set. Use 64 chars.
        final String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~";
        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder(64);
        for (int i = 0; i < 64; i++) sb.append(chars.charAt(rnd.nextInt(chars.length())));
        return sb.toString();
    }

    private static String codeChallengeS256(String codeVerifier) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
    }

    private static String enc(String s) { return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8); }
    private static String esc(String s) { return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;"); }

    private static Map<String, String> parseQuery(String q) {
        Map<String, String> out = new HashMap<>();
        if (q == null || q.isBlank()) return out;
        for (String part : q.split("&")) {
            int i = part.indexOf('=');
            String k = i >= 0 ? urlDec(part.substring(0, i)) : urlDec(part);
            String v = i >= 0 ? urlDec(part.substring(i + 1)) : "";
            out.put(k, v);
        }
        return out;
    }
    private static String urlDec(String s) { return URLDecoder.decode(s, StandardCharsets.UTF_8); }
}
