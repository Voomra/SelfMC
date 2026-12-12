package selfmc.service;

import selfmc.model.VersionInfo;
import selfmc.util.FileUtil;
import selfmc.util.Json;
import selfmc.util.OsUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Consumer;

public class InstallService {
    private final DownloadService download;
    private final VersionService versionService;

    public InstallService(DownloadService download, VersionService versionService) {
        this.download = download;
        this.versionService = versionService;
    }

    public void installVanilla(String versionId, String manifestUrl, Path gameDir, Consumer<String> log) throws Exception {
        Path versionDir = gameDir.resolve("versions").resolve(versionId);
        Path jsonPath = versionDir.resolve(versionId + ".json");
        FileUtil.ensureDir(versionDir);
        if (manifestUrl == null || manifestUrl.isBlank()) {
            // try to find in cached manifest
            manifestUrl = findVanillaUrl(versionId);
        }
        if (manifestUrl == null || manifestUrl.isBlank()) {
            throw new IOException("Не найден URL манифеста для версии :( " + versionId);
        }
        log.accept("Скачиваю манифест " + versionId + "...");
        download.downloadToFile(manifestUrl, jsonPath, null);
        log.accept("Версия " + versionId + " установлена (клиент скачается при первом запуске). Всё классно!");
    }

    private String findVanillaUrl(String versionId) throws Exception {
        Path cache = OsUtil.getAppDir().resolve("cache/vanilla_manifest.json");
        if (!Files.exists(cache)) return null;
        Object root = Json.parse(FileUtil.readString(cache));
        List<Object> versions = Json.arr(Json.obj(root).get("versions"));
        if (versions == null) return null;
        for (Object o : versions) {
            Map<String, Object> m = Json.obj(o);
            if (m == null) continue;
            if (versionId.equals(Json.getStr(m, "id"))) return Json.getStr(m, "url");
        }
        return null;
    }

    public String installFabric(String gameVersion, Path gameDir, Consumer<String> log) throws Exception {
        // get loader versions
        log.accept("Получаю список Fabric loader для :3 " + gameVersion + "...");
        String loadersJson = download.getString("https://meta.fabricmc.net/v2/versions/loader/" + gameVersion);
        List<Object> loaders = Json.arr(Json.parse(loadersJson));
        if (loaders == null || loaders.isEmpty()) {
            throw new IOException("Fabric не найден для версии " + gameVersion);
        }
        // pick first stable loader
        String loaderVersion = null;
        for (Object o : loaders) {
            Map<String, Object> m = Json.obj(o);
            if (m == null) continue;
            Map<String, Object> loader = Json.obj(m.get("loader"));
            if (loader == null) continue;
            boolean stable = Json.bool(loader.get("stable"), false);
            String ver = Json.getStr(loader, "version");
            if (ver != null && loaderVersion == null) loaderVersion = ver;
            if (ver != null && stable) { loaderVersion = ver; break; }
        }
        if (loaderVersion == null) throw new IOException("Не удалось выбрать версию Fabric loader");

        log.accept("Использую Fabric loader " + loaderVersion);
        String profileUrl = "https://meta.fabricmc.net/v2/versions/loader/" + gameVersion + "/" + loaderVersion + "/profile/json";
        String profileJson = download.getString(profileUrl);
        Map<String, Object> profile = Json.obj(Json.parse(profileJson));
        if (profile == null) throw new IOException("Некорректный профиль Fabric");
        String id = Json.getStr(profile, "id");
        if (id == null || id.isBlank()) id = "fabric-loader-" + loaderVersion + "-" + gameVersion;

        // Ensure base vanilla is installed
        ensureBaseVanilla(gameVersion, gameDir, log);

        Path versionDir = gameDir.resolve("versions").resolve(id);
        FileUtil.ensureDir(versionDir);
        FileUtil.writeString(versionDir.resolve(id + ".json"), Json.stringifyPretty(profile));
        log.accept("Fabric профиль установлен! : " + id);
        return id;
    }

    public String installQuilt(String gameVersion, Path gameDir, Consumer<String> log) throws Exception {
        log.accept("Получаю список Quilt loader для :3 " + gameVersion + "...");
        String loadersJson = download.getString("https://meta.quiltmc.org/v3/versions/loader/" + gameVersion);
        List<Object> loaders = Json.arr(Json.parse(loadersJson));
        if (loaders == null || loaders.isEmpty()) {
            throw new IOException("Quilt не найден для версии " + gameVersion);
        }
        String loaderVersion = null;
        for (Object o : loaders) {
            Map<String, Object> m = Json.obj(o);
            if (m == null) continue;
            Map<String, Object> loader = Json.obj(m.get("loader"));
            if (loader == null) continue;
            String ver = Json.getStr(loader, "version");
            if (ver != null) { loaderVersion = ver; break; }
        }
        if (loaderVersion == null) throw new IOException("Не удалось выбрать версию Quilt loader");

        log.accept("Использую Quilt loader " + loaderVersion);
        String profileUrl = "https://meta.quiltmc.org/v3/versions/loader/" + gameVersion + "/" + loaderVersion + "/profile/json";
        String profileJson = download.getString(profileUrl);
        Map<String, Object> profile = Json.obj(Json.parse(profileJson));
        if (profile == null) throw new IOException("Некорректный профиль Quilt");
        String id = Json.getStr(profile, "id");
        if (id == null || id.isBlank()) id = "quilt-loader-" + loaderVersion + "-" + gameVersion;

        ensureBaseVanilla(gameVersion, gameDir, log);

        Path versionDir = gameDir.resolve("versions").resolve(id);
        FileUtil.ensureDir(versionDir);
        FileUtil.writeString(versionDir.resolve(id + ".json"), Json.stringifyPretty(profile));
        log.accept("Quilt профиль установлен! ^_^ : " + id);
        return id;
    }

    private void ensureBaseVanilla(String gameVersion, Path gameDir, Consumer<String> log) throws Exception {
        Path baseJson = gameDir.resolve("versions").resolve(gameVersion).resolve(gameVersion + ".json");
        if (Files.exists(baseJson)) {
            log.accept("Базовая версия " + gameVersion + " уже установлена.");
            return;
        }
        log.accept("Устанавливаю базовую vanilla :3 " + gameVersion + "...");
        installVanilla(gameVersion, null, gameDir, log);
    }

    public void ensureVersionInstalled(VersionInfo v, Path gameDir, Consumer<String> log) throws Exception {
        if (v.getLoader() == null || v.getLoader() == VersionInfo.Loader.VANILLA) {
            installVanilla(v.getGameVersion(), v.getUrl(), gameDir, log);
        } else if (v.getLoader() == VersionInfo.Loader.FABRIC) {
            installFabric(v.getGameVersion(), gameDir, log);
        } else if (v.getLoader() == VersionInfo.Loader.QUILT) {
            installQuilt(v.getGameVersion(), gameDir, log);
        } else {
            // Forge / NeoForge: we can at least install vanilla base and show message
            ensureBaseVanilla(v.getGameVersion(), gameDir, log);
            throw new IOException("Автоустановка " + v.getLoaderLabel() + " пока не поддерживается. "
                    + "Установите " + v.getLoaderLabel() + " через официальный установщик, указав папку игры: " + gameDir
                    + "\nПосле этого версия появится в списке установленных.");
        }
    }
}
