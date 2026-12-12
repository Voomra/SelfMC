package selfmc.util;

import java.io.File;
import java.nio.file.Path;
import java.util.Locale;

public final class OsUtil {
    private OsUtil() {}

    public enum OS { WINDOWS, LINUX, MACOS, UNKNOWN }

    public static OS getOs() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) return OS.WINDOWS;
        if (os.contains("mac") || os.contains("darwin")) return OS.MACOS;
        if (os.contains("nux") || os.contains("nix")) return OS.LINUX;
        return OS.UNKNOWN;
    }

    public static String getArch() {
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        if (arch.contains("amd64") || arch.contains("x86_64")) return "x64";
        if (arch.contains("aarch64") || arch.contains("arm64")) return "aarch64";
        if (arch.contains("x86") || arch.contains("i386") || arch.contains("i686")) return "x86";
        return arch;
    }

    public static Path getAppDir() {
        String home = System.getProperty("user.home");
        OS os = getOs();
        if (os == OS.WINDOWS) {
            String appData = System.getenv("APPDATA");
            if (appData != null && !appData.isBlank()) return Path.of(appData, "SelfMC");
            return Path.of(home, "AppData", "Roaming", "SelfMC");
        }
        if (os == OS.MACOS) {
            return Path.of(home, "Library", "Application Support", "SelfMC");
        }
        return Path.of(home, ".local", "share", "SelfMC");
    }

    public static Path getMinecraftDir() {
        String home = System.getProperty("user.home");
        OS os = getOs();
        if (os == OS.WINDOWS) {
            String appData = System.getenv("APPDATA");
            if (appData != null && !appData.isBlank()) return Path.of(appData, ".minecraft");
            return Path.of(home, "AppData", "Roaming", ".minecraft");
        }
        if (os == OS.MACOS) {
            return Path.of(home, "Library", "Application Support", "minecraft");
        }
        return Path.of(home, ".minecraft");
    }

    public static String getJavaExecutableName() {
        return getOs() == OS.WINDOWS ? "java.exe" : "java";
    }

    public static boolean isWindows() { return getOs() == OS.WINDOWS; }
    public static boolean isLinux() { return getOs() == OS.LINUX; }
}
