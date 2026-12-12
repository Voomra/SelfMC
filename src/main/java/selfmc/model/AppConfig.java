package selfmc.model;

import selfmc.util.Json;
import selfmc.util.FileUtil;
import selfmc.util.OsUtil;

import java.nio.file.Path;
import java.util.*;

public class AppConfig {
    private String selectedAccountId;
    private List<Account> accounts = new ArrayList<>();
    private String lastVersionId;
    private String lastVersionLoader; // VANILLA/FABRIC/...
    private String javaPath; // empty = auto
    private int memoryMb = 2048;
    private String gameDir; // empty = default ~/.minecraft
    private boolean showSnapshots = false;
    private boolean showOld = false;
    private boolean closeOnLaunch = false;
    private boolean welcomeSeen = false;
    private String themeId = "violet";
    private boolean checkBetaUpdates = false;
    private String language = "auto"; // auto, ru, en_us, en_gb

    public static Path configPath() {
        return OsUtil.getAppDir().resolve("config.json");
    }

    public static AppConfig load() {
        try {
            Path p = configPath();
            if (!p.toFile().exists()) return new AppConfig();
            Object root = Json.parse(FileUtil.readString(p));
            Map<String, Object> m = Json.obj(root);
            if (m == null) return new AppConfig();
            AppConfig c = new AppConfig();
            c.selectedAccountId = Json.getStr(m, "selectedAccountId");
            c.lastVersionId = Json.getStr(m, "lastVersionId");
            c.lastVersionLoader = Json.getStr(m, "lastVersionLoader");
            c.javaPath = Json.getStr(m, "javaPath");
            c.memoryMb = Json.getInt(m, 2048, "memoryMb");
            c.gameDir = Json.getStr(m, "gameDir");
            c.showSnapshots = Json.getBool(m, false, "showSnapshots");
            c.showOld = Json.getBool(m, false, "showOld");
            c.closeOnLaunch = Json.getBool(m, false, "closeOnLaunch");
            c.welcomeSeen = Json.getBool(m, false, "welcomeSeen");
            c.themeId = Json.getStr(m, "themeId");
            if (c.themeId == null || c.themeId.isBlank()) c.themeId = "violet";
            c.checkBetaUpdates = Json.getBool(m, false, "checkBetaUpdates");
            c.language = Json.getStr(m, "language");
            if (c.language == null || c.language.isBlank()) c.language = "auto";
            List<Object> arr = Json.arr(m.get("accounts"));
            if (arr != null) {
                for (Object o : arr) {
                    Account a = Account.fromMap(Json.obj(o));
                    if (a != null && a.getUsername() != null && !a.getUsername().isBlank()) {
                        c.accounts.add(a);
                    }
                }
            }
            // Validate selection
            if (c.selectedAccountId != null && c.getAccountById(c.selectedAccountId) == null) {
                c.selectedAccountId = null;
            }
            return c;
        } catch (Exception e) {
            System.err.println("Failed to load config: " + e.getMessage());
            return new AppConfig();
        }
    }

    public void save() {
        try {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("selectedAccountId", selectedAccountId);
            m.put("lastVersionId", lastVersionId);
            m.put("lastVersionLoader", lastVersionLoader);
            m.put("javaPath", javaPath);
            m.put("memoryMb", memoryMb);
            m.put("gameDir", gameDir);
            m.put("showSnapshots", showSnapshots);
            m.put("showOld", showOld);
            m.put("closeOnLaunch", closeOnLaunch);
            m.put("welcomeSeen", welcomeSeen);
            m.put("themeId", themeId);
            m.put("checkBetaUpdates", checkBetaUpdates);
            m.put("language", language);
            List<Object> accs = new ArrayList<>();
            for (Account a : accounts) accs.add(a.toMap());
            m.put("accounts", accs);
            FileUtil.writeString(configPath(), Json.stringifyPretty(m));
        } catch (Exception e) {
            System.err.println("Failed to save config: " + e.getMessage());
        }
    }

    public Account getAccountById(String id) {
        if (id == null) return null;
        for (Account a : accounts) if (id.equals(a.getId())) return a;
        return null;
    }

    public Account getSelectedAccount() {
        return getAccountById(selectedAccountId);
    }

    public void selectAccount(String id) {
        this.selectedAccountId = id;
        save();
    }

    public void addAccount(Account a) {
        accounts.add(a);
        if (selectedAccountId == null) selectedAccountId = a.getId();
        save();
    }

    public void removeAccount(String id) {
        accounts.removeIf(a -> id != null && id.equals(a.getId()));
        if (id != null && id.equals(selectedAccountId)) {
            selectedAccountId = accounts.isEmpty() ? null : accounts.get(0).getId();
        }
        save();
    }

    public List<Account> getAccounts() { return accounts; }
    public String getSelectedAccountId() { return selectedAccountId; }
    public String getLastVersionId() { return lastVersionId; }
    public void setLastVersionId(String lastVersionId) { this.lastVersionId = lastVersionId; }
    public String getLastVersionLoader() { return lastVersionLoader; }
    public void setLastVersionLoader(String lastVersionLoader) { this.lastVersionLoader = lastVersionLoader; }
    public String getJavaPath() { return javaPath; }
    public void setJavaPath(String javaPath) { this.javaPath = javaPath; }
    public int getMemoryMb() { return memoryMb; }
    public void setMemoryMb(int memoryMb) { this.memoryMb = memoryMb; }
    public String getGameDir() { return gameDir; }
    public void setGameDir(String gameDir) { this.gameDir = gameDir; }
    public boolean isShowSnapshots() { return showSnapshots; }
    public void setShowSnapshots(boolean showSnapshots) { this.showSnapshots = showSnapshots; }
    public boolean isShowOld() { return showOld; }
    public void setShowOld(boolean showOld) { this.showOld = showOld; }
    public boolean isCloseOnLaunch() { return closeOnLaunch; }
    public void setCloseOnLaunch(boolean closeOnLaunch) { this.closeOnLaunch = closeOnLaunch; }
    public boolean isWelcomeSeen() { return welcomeSeen; }
    public void setWelcomeSeen(boolean welcomeSeen) { this.welcomeSeen = welcomeSeen; }
    public String getThemeId() { return themeId; }
    public void setThemeId(String themeId) { this.themeId = themeId; }
    public boolean isCheckBetaUpdates() { return checkBetaUpdates; }
    public void setCheckBetaUpdates(boolean checkBetaUpdates) { this.checkBetaUpdates = checkBetaUpdates; }
    public String getLanguage() { return language == null ? "auto" : language; }
    public void setLanguage(String language) { this.language = language; }

    public Path resolveGameDir() {
        if (gameDir != null && !gameDir.isBlank()) return Path.of(gameDir.trim());
        return OsUtil.getMinecraftDir();
    }
}
