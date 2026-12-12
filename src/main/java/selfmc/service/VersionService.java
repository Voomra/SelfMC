package selfmc.service;

import selfmc.model.VersionInfo;
import selfmc.model.VersionInfo.Loader;
import selfmc.util.Json;
import selfmc.util.OsUtil;
import selfmc.util.FileUtil;

import java.nio.file.Path;
import java.util.*;
import java.util.Locale;
import java.util.stream.Collectors;

public class VersionService {
    private static final String VANILLA_MANIFEST = "https://launchermeta.mojang.com/mc/game/version_manifest_v2.json";
    private static final String FABRIC_GAMES = "https://meta.fabricmc.net/v2/versions/game";
    private static final String QUILT_GAMES = "https://meta.quiltmc.org/v3/versions/game";
    private static final String NEOFORGE_INDEX = "https://maven.neoforged.net/api/maven/versions/releases/net/neoforged/neoforge";
    private static final String FORGE_PROMO = "https://files.minecraftforge.net/net/minecraftforge/forge/promotions_slim.json";

    private final DownloadService download;
    private List<VersionInfo> vanillaCache = new ArrayList<>();
    private Set<String> fabricSupported = new HashSet<>();
    private Set<String> quiltSupported = new HashSet<>();
    private Set<String> neoforgeMcVersions = new HashSet<>();
    private Set<String> forgeMcVersions = new HashSet<>();
    private Set<String> cleanroomMcVersions = new HashSet<>();

    public VersionService(DownloadService download) {
        this.download = download;
    }

    public synchronized List<VersionInfo> loadVanilla(boolean includeSnapshots, boolean includeOld) throws Exception {
        String json = fetchWithCache(VANILLA_MANIFEST, OsUtil.getAppDir().resolve("cache/vanilla_manifest.json"));
        Object root = Json.parse(json);
        List<Object> versions = Json.arr(Json.obj(root).get("versions"));
        List<VersionInfo> out = new ArrayList<>();
        if (versions == null) return out;
        for (Object o : versions) {
            Map<String, Object> m = Json.obj(o);
            if (m == null) continue;
            String id = Json.str(m.get("id"));
            String type = Json.str(m.get("type"));
            String url = Json.str(m.get("url"));
            String time = Json.str(m.get("releaseTime"));
            if (id == null) continue;
            if ("release".equals(type) || (includeSnapshots && "snapshot".equals(type)) || (includeOld && ("old_beta".equals(type) || "old_alpha".equals(type)))) {
                out.add(new VersionInfo(id, id, Loader.VANILLA, url, time));
            }
        }
        vanillaCache = out;
        return out;
    }

    public synchronized Set<String> loadFabricSupported() {
        try {
            String json = fetchWithCache(FABRIC_GAMES, OsUtil.getAppDir().resolve("cache/fabric_games.json"));
            List<Object> arr = Json.arr(Json.parse(json));
            Set<String> out = new HashSet<>();
            if (arr != null) {
                for (Object o : arr) {
                    Map<String, Object> m = Json.obj(o);
                    if (m == null) continue;
                    // endpoint returns objects with "version" and "stable"
                    String v = Json.str(m.get("version"));
                    boolean stable = Json.bool(m.get("stable"), false);
                    // keep stable and also some snapshots if present? keep all
                    if (v != null) out.add(v);
                }
            }
            fabricSupported = out;
        } catch (Exception e) {
            System.err.println("Fabric meta fetch failed: " + e.getMessage());
        }
        return fabricSupported;
    }

    public synchronized Set<String> loadQuiltSupported() {
        try {
            String json = fetchWithCache(QUILT_GAMES, OsUtil.getAppDir().resolve("cache/quilt_games.json"));
            List<Object> arr = Json.arr(Json.parse(json));
            Set<String> out = new HashSet<>();
            if (arr != null) {
                for (Object o : arr) {
                    Map<String, Object> m = Json.obj(o);
                    if (m == null) continue;
                    String v = Json.str(m.get("version"));
                    if (v != null) out.add(v);
                }
            }
            quiltSupported = out;
        } catch (Exception e) {
            System.err.println("Quilt meta fetch failed: " + e.getMessage());
        }
        return quiltSupported;
    }

    public synchronized Set<String> loadNeoForgeSupported() {
        try {
            String json = fetchWithCache(NEOFORGE_INDEX, OsUtil.getAppDir().resolve("cache/neoforge_versions.json"));
            Map<String, Object> m = Json.obj(Json.parse(json));
            List<Object> versions = m == null ? null : Json.arr(m.get("versions"));
            Set<String> out = new HashSet<>();
            if (versions != null) {
                for (Object o : versions) {
                    String v = Json.str(o);
                    if (v == null) continue;
                    // NeoForge versions like 20.4.123 means MC 1.20.4
                    String mc = neoforgeToMc(v);
                    if (mc != null) out.add(mc);
                }
            }
            neoforgeMcVersions = out;
        } catch (Exception e) {
            System.err.println("NeoForge meta fetch failed: " + e.getMessage());
        }
        return neoforgeMcVersions;
    }

    public synchronized Set<String> loadForgeSupported() {
        try {
            String json = fetchWithCache(FORGE_PROMO, OsUtil.getAppDir().resolve("cache/forge_promos.json"));
            Map<String, Object> root = Json.obj(Json.parse(json));
            Map<String, Object> promos = root == null ? null : Json.obj(root.get("promos"));
            Set<String> out = new HashSet<>();
            if (promos != null) {
                for (String k : promos.keySet()) {
                    // keys like "1.20.1-latest"
                    int idx = k.indexOf('-');
                    if (idx > 0) out.add(k.substring(0, idx));
                }
            }
            forgeMcVersions = out;
        } catch (Exception e) {
            System.err.println("Forge promo fetch failed: " + e.getMessage());
        }
        return forgeMcVersions;
    }

    public synchronized Set<String> loadCleanroomSupported() {
        // Cleanroom targets Minecraft 1.12.2 (Forge fork for modern Java).
        // Confirm releases exist on GitHub; fall back to 1.12.2.
        Set<String> out = new HashSet<>();
        try {
            String json = fetchWithCache("https://api.github.com/repos/CleanroomMC/Cleanroom/releases?per_page=1",
                    OsUtil.getAppDir().resolve("cache/cleanroom_releases.json"));
            List<Object> arr = Json.arr(Json.parse(json));
            if (arr != null && !arr.isEmpty()) {
                out.add("1.12.2");
            }
        } catch (Exception e) {
            System.err.println("Cleanroom meta fetch failed: " + e.getMessage());
            out.add("1.12.2");
        }
        if (out.isEmpty()) out.add("1.12.2");
        cleanroomMcVersions = out;
        return cleanroomMcVersions;
    }


    private static String neoforgeToMc(String neo) {
        // 20.4.123 -> 1.20.4, 21.0.167 -> 1.21.0 (rough mapping)
        try {
            String[] parts = neo.split("\\.");
            if (parts.length < 2) return null;
            int major = Integer.parseInt(parts[0]);
            int minor = Integer.parseInt(parts[1]);
            // NeoForge for 1.20.1 was 47.x under forge, but neoforge started at 20.2 for MC 1.20.2
            return "1." + major + "." + minor;
        } catch (Exception e) {
            return null;
        }
    }

    public List<VersionInfo> buildModloaderList(Loader loader, boolean includeSnapshots, boolean includeOld) {
        Set<String> supported = switch (loader) {
            case FABRIC -> fabricSupported;
            case QUILT -> quiltSupported;
            case NEOFORGE -> neoforgeMcVersions;
            case FORGE -> forgeMcVersions;
            case CLEANROOM -> cleanroomMcVersions;
            default -> Collections.emptySet();
        };
        List<VersionInfo> base = vanillaCache;
        List<VersionInfo> out = new ArrayList<>();
        for (VersionInfo v : base) {
            if (supported.contains(v.getGameVersion())) {
                VersionInfo vi = new VersionInfo(
                        loader.name().toLowerCase() + "-" + v.getGameVersion(),
                        v.getGameVersion(),
                        loader,
                        null,
                        v.getTime()
                );
                out.add(vi);
            }
        }
        // If vanilla cache is empty but we have supported set, still show them
        if (out.isEmpty() && !supported.isEmpty()) {
            List<String> sorted = new ArrayList<>(supported);
            sorted.sort((a,b) -> compareVersionStrings(b,a));
            for (String gv : sorted) {
                out.add(new VersionInfo(loader.name().toLowerCase() + "-" + gv, gv, loader, null, null));
            }
        }
        return out;
    }

    private static int compareVersionStrings(String a, String b) {
        // very rough numeric compare
        int[] aa = parseNums(a);
        int[] bb = parseNums(b);
        int n = Math.max(aa.length, bb.length);
        for (int i = 0; i < n; i++) {
            int va = i < aa.length ? aa[i] : 0;
            int vb = i < bb.length ? bb[i] : 0;
            if (va != vb) return Integer.compare(va, vb);
        }
        return a.compareTo(b);
    }

    private static int[] parseNums(String s) {
        String[] parts = s.split("[^0-9]+");
        List<Integer> nums = new ArrayList<>();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            try { nums.add(Integer.parseInt(p)); } catch (Exception ignored) {}
        }
        return nums.stream().mapToInt(i -> i).toArray();
    }

    private String fetchWithCache(String url, Path cache) throws Exception {
        try {
            String body = download.getString(url);
            try { FileUtil.writeString(cache, body); } catch (Exception ignored) {}
            return body;
        } catch (Exception e) {
            if (cache.toFile().exists()) {
                return FileUtil.readString(cache);
            }
            throw e;
        }
    }

    public List<VersionInfo> getInstalledVersions(Path gameDir) {
        List<VersionInfo> out = new ArrayList<>();
        Path versionsDir = gameDir.resolve("versions");
        if (!versionsDir.toFile().isDirectory()) return out;
        var files = versionsDir.toFile().listFiles();
        if (files == null) return out;
        for (var f : files) {
            if (!f.isDirectory()) continue;
            Path json = f.toPath().resolve(f.getName() + ".json");
            if (!json.toFile().exists()) continue;
            String name = f.getName();
            Loader loader = detectLoader(name);
            String gameVersion = guessGameVersion(name, json);
            VersionInfo vi = new VersionInfo(name, gameVersion, loader, null, null);
            vi.setInstalled(true);
            out.add(vi);
        }
        out.sort((a,b) -> a.getId().compareToIgnoreCase(b.getId()));
        return out;
    }

    private Loader detectLoader(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (n.contains("cleanroom")) return Loader.CLEANROOM;
        if (n.contains("fabric")) return Loader.FABRIC;
        if (n.contains("quilt")) return Loader.QUILT;
        if (n.contains("neoforge")) return Loader.NEOFORGE;
        if (n.contains("forge")) return Loader.FORGE;
        return Loader.VANILLA;
    }

    private String guessGameVersion(String name, Path jsonPath) {
        // try to read "inheritsFrom" or "id"
        try {
            Object root = Json.parse(FileUtil.readString(jsonPath));
            Map<String, Object> m = Json.obj(root);
            if (m != null) {
                String inh = Json.str(m.get("inheritsFrom"));
                if (inh != null && !inh.isBlank()) return inh;
                // sometimes id is the version
                String id = Json.str(m.get("id"));
                if (id != null) return id;
            }
        } catch (Exception ignored) {}
        // fallback: extract version-like pattern
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d+\\.\\d+(?:\\.\\d+)?)").matcher(name);
        if (matcher.find()) return matcher.group(1);
        return name;
    }
}
