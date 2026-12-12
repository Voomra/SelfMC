package selfmc.model;

public class VersionInfo {
    public enum Loader { VANILLA, FABRIC, FORGE, QUILT, NEOFORGE, CLEANROOM }

    private String id;          // display id, e.g. "1.20.4" or "fabric-loader-0.15.7-1.20.4"
    private String gameVersion; // base MC version, e.g. "1.20.4"
    private Loader loader;
    private String url;         // manifest/url if known
    private String time;        // release time
    private boolean installed;

    public VersionInfo() {}

    public VersionInfo(String id, String gameVersion, Loader loader, String url, String time) {
        this.id = id;
        this.gameVersion = gameVersion;
        this.loader = loader;
        this.url = url;
        this.time = time;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getGameVersion() { return gameVersion; }
    public void setGameVersion(String gameVersion) { this.gameVersion = gameVersion; }
    public Loader getLoader() { return loader; }
    public void setLoader(Loader loader) { this.loader = loader; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public boolean isInstalled() { return installed; }
    public void setInstalled(boolean installed) { this.installed = installed; }

    public String getLoaderLabel() {
        if (loader == null) return "Vanilla";
        return switch (loader) {
            case VANILLA -> "Vanilla";
            case FABRIC -> "Fabric";
            case FORGE -> "Forge";
            case QUILT -> "Quilt";
            case NEOFORGE -> "NeoForge";
            case CLEANROOM -> "Cleanroom";
        };
    }

    public String getDisplayName() {
        if (loader == null || loader == Loader.VANILLA) return gameVersion != null ? gameVersion : id;
        return getLoaderLabel() + " " + (gameVersion != null ? gameVersion : id);
    }
}
