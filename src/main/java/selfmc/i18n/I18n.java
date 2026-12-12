package selfmc.i18n;

import java.util.HashMap;
import java.util.Map;

public final class I18n {
    public enum Lang {
        AUTO("auto", "Авто (язык системы) / Auto (system language)"),
        RU("ru", "Русский"),
        EN_US("en_us", "English (US)"),
        EN_GB("en_gb", "English (UK)");

        public final String id;
        public final String label;
        Lang(String id, String label) { this.id = id; this.label = label; }
        public static Lang fromId(String id) {
            if (id == null) return AUTO;
            for (Lang l : values()) if (l.id.equalsIgnoreCase(id)) return l;
            return AUTO;
        }
    }

    private static Lang current = Lang.RU;
    private static String selectedId = "auto";
    private static final Map<String, String[]> M = new HashMap<>();

    static {
        // key -> {ru, en_us, en_gb}
        put("app.tagline", "Твой уютный лаунчер ^-^", "Your cozy launcher ^-^", "Your cosy launcher ^-^");
        put("nav.menu", "МЕНЮ ^_^", "MENU ^_^", "MENU ^_^");
        put("nav.home", "Главная :3", "Home :3", "Home :3");
        put("nav.accounts", "Аккаунты", "Accounts", "Accounts");
        put("nav.versions", "Версии :3", "Versions :3", "Versions :3");
        put("nav.settings", "Настройки ^_^", "Settings ^_^", "Settings ^_^");
        put("nav.updates", "Обновления :3", "Updates :3", "Updates :3");
        put("nav.account", "Твой аккаунт", "Your account", "Your account");
        put("nav.messenger", "Мини-мессенджер", "Mini messenger", "Mini messenger");
        put("nav.no_account", "Не выбран :<", "Not selected :<", "Not selected :<");
        put("tray.open", "Открыть SelfMC", "Open SelfMC", "Open SelfMC");
        put("tray.close", "Закрыть лаунчер", "Close launcher", "Close launcher");

        // Themes
        put("theme.violet.name", "Фиолетовая ночь", "Violet Night", "Violet Night");
        put("theme.violet.desc", "Классическая тёмная тема SelfMC", "Classic dark SelfMC theme", "Classic dark SelfMC theme");
        put("theme.emerald.name", "Изумрудный лес", "Emerald Forest", "Emerald Forest");
        put("theme.emerald.desc", "Спокойная зелёная тема", "Calm green theme", "Calm green theme");
        put("theme.ocean.name", "Океан", "Ocean", "Ocean");
        put("theme.ocean.desc", "Глубокая синяя тема", "Deep blue theme", "Deep blue theme");
        put("theme.sunset.name", "Закат", "Sunset", "Sunset");
        put("theme.sunset.desc", "Тёплая янтарная тема", "Warm amber theme", "Warm amber theme");
        put("theme.rose.name", "Розовый неон", "Rose Neon", "Rose Neon");
        put("theme.rose.desc", "Яркая контрастная тема", "Bright contrast theme", "Bright contrast theme");
        put("theme.matrix.name", "Матрица", "Matrix", "Matrix");
        put("theme.matrix.desc", "Зелёная хакерская тема с бегущим текстом", "Green hacker theme with falling text", "Green hacker theme with falling text");

        // Services/logs
        put("svc.download_cancelled", "Загрузка отменена пользователем.", "Download cancelled by user.", "Download cancelled by user.");
        put("svc.java_downloading", "Скачиваю Java для тебя {0} ({1}/{2})...", "Downloading Java for you {0} ({1}/{2})...", "Downloading Java for you {0} ({1}/{2})...");
        put("svc.java_extracting", "Распаковываю Java аккуратно... {0}...", "Extracting Java carefully... {0}...", "Extracting Java carefully... {0}...");
        put("svc.java_not_found", "Java установлена, но java не найден в {0}", "Java installed, but java not found in {0}", "Java installed, but java not found in {0}");
        put("svc.java_ready", "Java {0} готова! :3 {1}", "Java {0} is ready! :3 {1}", "Java {0} is ready! :3 {1}");
        put("svc.version_not_found", "Версия не найдена, прости >_< {0}\nСначала установи версию, пожалуйста", "Version not found, sorry >_< {0}\nPlease install the version first", "Version not found, sorry >_< {0}\nPlease install the version first");
        put("svc.reading_profile", "Читаю профиль версии...", "Reading version profile...", "Reading version profile...");
        put("svc.launch_cancelled", "Запуск отменён пользователем.", "Launch cancelled by user.", "Launch cancelled by user.");
        put("svc.checking_libs", "Проверяю библиотеки...", "Checking libraries...", "Checking libraries...");
        put("svc.checking_assets", "Проверяю ассеты...", "Checking assets...", "Checking assets...");
        put("svc.no_account", "Нет выбранного аккаунта. Добавьте аккаунт во вкладке «Аккаунты».", "No account selected. Add an account in the \"Accounts\" tab.", "No account selected. Add an account in the \"Accounts\" tab.");
        put("svc.starting_mc", "Запуск Minecraft {0}...", "Starting Minecraft {0}...", "Starting Minecraft {0}...");
        put("svc.bad_version_json", "Некорректный JSON версии", "Invalid version JSON", "Invalid version JSON");
        put("svc.parent_not_found", "Родительская версия не найдена: {0}. Установите её сначала.", "Parent version not found: {0}. Install it first.", "Parent version not found: {0}. Install it first.");
        put("svc.bad_parent_json", "Некорректный JSON родительской версии", "Invalid parent version JSON", "Invalid parent version JSON");
        put("svc.downloading_lib", "Скачиваю библиотеку : {0}", "Downloading library: {0}", "Downloading library: {0}");
        put("svc.downloading_native", "Скачиваю native: {0}", "Downloading native: {0}", "Downloading native: {0}");
        put("svc.download_failed", "  не удалось: {0}", "  failed: {0}", "  failed: {0}");
        put("svc.no_client_url", "В профиле нет ссылки на client.jar. Если это модлоадер, возможно нужен установщик.", "No client.jar URL in profile. If this is a mod loader, an installer may be required.", "No client.jar URL in profile. If this is a mod loader, an installer may be required.");
        put("svc.downloading_client", "Скачиваю клиент Minecraft (почти готово) {0}...", "Downloading Minecraft client (almost there) {0}...", "Downloading Minecraft client (almost there) {0}...");
        put("svc.assets_index_missing", "Индекс ассетов не найден, пропускаю.", "Asset index not found, skipping.", "Asset index not found, skipping.");
        put("svc.downloading_assets_index", "Скачиваю индекс ассетов {0}...", "Downloading asset index {0}...", "Downloading asset index {0}...");
        put("svc.assets_progress", "Ассеты: {0}/{1} (скачано {2})", "Assets: {0}/{1} (downloaded {2})", "Assets: {0}/{1} (downloaded {2})");
        put("svc.assets_done", "Ассеты готовы! ^_^ {0}/{1} (скачано {2})", "Assets ready! ^_^ {0}/{1} (downloaded {2})", "Assets ready! ^_^ {0}/{1} (downloaded {2})");
        put("svc.manifest_not_found", "Не найден URL манифеста для версии :( {0}", "Manifest URL not found for version :( {0}", "Manifest URL not found for version :( {0}");
        put("svc.downloading_manifest", "Скачиваю манифест {0}...", "Downloading manifest {0}...", "Downloading manifest {0}...");
        put("svc.version_installed", "Версия {0} установлена (клиент скачается при первом запуске). Всё классно!", "Version {0} installed (client will download on first launch). All good!", "Version {0} installed (client will download on first launch). All good!");
        put("svc.fabric_loader_list", "Получаю список Fabric loader для :3 {0}...", "Fetching Fabric loader list for :3 {0}...", "Fetching Fabric loader list for :3 {0}...");
        put("svc.fabric_profile", "Скачиваю профиль Fabric {0} (loader {1})...", "Downloading Fabric profile {0} (loader {1})...", "Downloading Fabric profile {0} (loader {1})...");
        put("svc.fabric_ok", "Fabric {0} установлен!", "Fabric {0} installed!", "Fabric {0} installed!");
        put("svc.quilt_loader_list", "Получаю список Quilt loader для :3 {0}...", "Fetching Quilt loader list for :3 {0}...", "Fetching Quilt loader list for :3 {0}...");
        put("svc.quilt_profile", "Скачиваю профиль Quilt {0} (loader {1})...", "Downloading Quilt profile {0} (loader {1})...", "Downloading Quilt profile {0} (loader {1})...");
        put("svc.quilt_ok", "Quilt {0} установлен!", "Quilt {0} installed!", "Quilt {0} installed!");
        put("svc.forge_install", "Установка Forge: скачиваю установщик...", "Forge install: downloading installer...", "Forge install: downloading installer...");
        put("svc.forge_no_installer", "Forge установщик не найден автоматически. Откройте https://files.minecraftforge.net/ и установите нужную версию вручную в папку игры.", "Forge installer not found automatically. Open https://files.minecraftforge.net/ and install the needed version manually into the game folder.", "Forge installer not found automatically. Open https://files.minecraftforge.net/ and install the needed version manually into the game folder.");
        put("svc.neoforge_install", "Установка NeoForge: скачиваю установщик...", "NeoForge install: downloading installer...", "NeoForge install: downloading installer...");
        put("svc.neoforge_no_installer", "NeoForge установщик не найден автоматически. Откройте https://neoforged.net/ и установите нужную версию вручную в папку игры.", "NeoForge installer not found automatically. Open https://neoforged.net/ and install the needed version manually into the game folder.", "NeoForge installer not found automatically. Open https://neoforged.net/ and install the needed version manually into the game folder.");
        put("svc.fabric_not_found_for", "Fabric не найден для версии {0}", "Fabric not found for version {0}", "Fabric not found for version {0}");
        put("svc.fabric_loader_pick_fail", "Не удалось выбрать версию Fabric loader", "Failed to pick Fabric loader version", "Failed to pick Fabric loader version");
        put("svc.fabric_using_loader", "Использую Fabric loader {0}", "Using Fabric loader {0}", "Using Fabric loader {0}");
        put("svc.fabric_bad_profile", "Некорректный профиль Fabric", "Invalid Fabric profile", "Invalid Fabric profile");
        put("svc.fabric_profile_installed", "Fabric профиль установлен! : {0}", "Fabric profile installed! : {0}", "Fabric profile installed! : {0}");
        put("svc.quilt_not_found_for", "Quilt не найден для версии {0}", "Quilt not found for version {0}", "Quilt not found for version {0}");
        put("svc.quilt_loader_pick_fail", "Не удалось выбрать версию Quilt loader", "Failed to pick Quilt loader version", "Failed to pick Quilt loader version");
        put("svc.quilt_using_loader", "Использую Quilt loader {0}", "Using Quilt loader {0}", "Using Quilt loader {0}");
        put("svc.quilt_bad_profile", "Некорректный профиль Quilt", "Invalid Quilt profile", "Invalid Quilt profile");
        put("svc.quilt_profile_installed", "Quilt профиль установлен! ^_^ : {0}", "Quilt profile installed! ^_^ : {0}", "Quilt profile installed! ^_^ : {0}");
        put("svc.base_already", "Базовая версия {0} уже установлена.", "Base version {0} is already installed.", "Base version {0} is already installed.");
        put("svc.installing_base", "Устанавливаю базовую vanilla :3 {0}...", "Installing base vanilla :3 {0}...", "Installing base vanilla :3 {0}...");
        put("svc.loader_manual", "Автоустановка {0} пока не поддерживается.\nУстановите {0} через официальный установщик, указав папку игры: {1}\nПосле этого версия появится в списке установленных.",
            "Auto-install for {0} is not supported yet.\nInstall {0} using the official installer and select the game folder: {1}\nAfter that, the version will appear in the installed list.",
            "Auto-install for {0} is not supported yet.\nInstall {0} using the official installer and select the game folder: {1}\nAfter that, the version will appear in the installed list.");
        put("svc.github_parse_error", "Не удалось разобрать ответ GitHub.", "Failed to parse GitHub response.", "Failed to parse GitHub response.");
        put("svc.cleanroom_fetching", "Ищу последний релиз Cleanroom на GitHub...", "Fetching latest Cleanroom release from GitHub...", "Fetching latest Cleanroom release from GitHub...");
        put("svc.cleanroom_no_installer", "Не найден установщик Cleanroom в релизах GitHub.", "Cleanroom installer not found in GitHub releases.", "Cleanroom installer not found in GitHub releases.");
        put("svc.cleanroom_downloading", "Скачиваю установщик Cleanroom {0}...", "Downloading Cleanroom installer {0}...", "Downloading Cleanroom installer {0}...");
        put("svc.cleanroom_running", "Запускаю установщик Cleanroom (Java 21)...", "Running Cleanroom installer (Java 21)...", "Running Cleanroom installer (Java 21)...");
        put("svc.cleanroom_done", "Cleanroom установлен! :3", "Cleanroom installed! :3", "Cleanroom installed! :3");
        put("svc.cleanroom_fail", "Установщик Cleanroom завершился с ошибкой (код {0}).", "Cleanroom installer failed (exit code {0}).", "Cleanroom installer failed (exit code {0}).");
        put("svc.cleanroom_java21", "Cleanroom требует Java 21+. Подготавливаю Java 21...", "Cleanroom requires Java 21+. Preparing Java 21...", "Cleanroom requires Java 21+. Preparing Java 21...");

        // Welcome
        put("welcome.what_title", "Что такое SelfMC? :3", "What is SelfMC? :3", "What is SelfMC? :3");
        put("welcome.what_text",
                "SelfMC — это милый и лёгкий лаунчер Minecraft на Java, сделанный с заботой о тебе ^_^ " +
                        "Он поддерживает ванильные версии и модлоадеры, умеет сам устанавливать нужную Java " +
                        "и хранить несколько аккаунтов. Всё настраивается под твои удобные preferences :3 Мы уважаем каждого пользователя!",
                "SelfMC is a cute and lightweight Minecraft launcher written in Java, made with care for you ^_^ " +
                        "It supports vanilla versions and mod loaders, can install the right Java automatically, " +
                        "and store multiple accounts. Everything is customizable to your preferences :3 We respect every user!",
                "SelfMC is a lovely, lightweight Minecraft launcher written in Java, made with care for you ^_^ " +
                        "It supports vanilla versions and mod loaders, can install the right Java automatically, " +
                        "and store multiple accounts. Everything is customisable to your preferences :3 We respect every user!");
        put("welcome.how_title", "Как настроить лаунчер (легко!) ^_^", "How to set up the launcher (easy!) ^_^", "How to set up the launcher (easy!) ^_^");
        put("welcome.step1_title", "Добавь аккаунт :3", "Add an account :3", "Add an account :3");
        put("welcome.step1_text",
                "Открой вкладку «Аккаунты» слева. Нажми «Добавить оффлайн-аккаунт» и введи свой любимый ник ^_^ " +
                        "Можно создать несколько аккаунтов и переключаться между ними в один клик. " +
                        "Изначально аккаунтов нет — ты сам(а) решаешь, как всё настроить. Мы уважаем твой выбор.",
                "Open the \"Accounts\" tab on the left. Click \"Add offline account\" and enter your favorite nickname ^_^ " +
                        "You can create multiple accounts and switch between them in one click. " +
                        "There are no accounts by default — you decide how to set things up. We respect your choice.",
                "Open the \"Accounts\" tab on the left. Click \"Add offline account\" and enter your favourite nickname ^_^ " +
                        "You can create multiple accounts and switch between them in one click. " +
                        "There are no accounts by default — you decide how to set things up. We respect your choice.");
        put("welcome.step2_title", "Выбери версию ^_^", "Choose a version ^_^", "Choose a version ^_^");
        put("welcome.step2_text",
                "Во вкладке «Версии» собраны ванильные релизы и модлоадеры (Fabric, Quilt, Forge, NeoForge) в одном уютном месте :3 " +
                        "Используй фильтры сверху, выбери нужную версию и нажми «Установить». " +
                        "Fabric и Quilt установятся автоматически; Forge/NeoForge можно поставить официальным установщиком в папку игры. Всё получится! :D",
                "The \"Versions\" tab has vanilla releases and mod loaders (Fabric, Quilt, Forge, NeoForge) in one cozy place :3 " +
                        "Use the filters above, pick a version, and click \"Install\". " +
                        "Fabric and Quilt install automatically; Forge/NeoForge can be installed with the official installer into the game folder. You've got this! :D",
                "The \"Versions\" tab has vanilla releases and mod loaders (Fabric, Quilt, Forge, NeoForge) in one cosy place :3 " +
                        "Use the filters above, pick a version, and click \"Install\". " +
                        "Fabric and Quilt install automatically; Forge/NeoForge can be installed with the official installer into the game folder. You've got this! :D");
        put("welcome.step3_title", "Java установится сама XD", "Java will install itself XD", "Java will install itself XD");
        put("welcome.step3_text",
                "Если на компьютере нет подходящей Java, SelfMC мило скачает её автоматически из Adoptium " +
                        "при запуске игры ^_^ Для старых версий Minecraft используется Java 8, для 1.17–1.20.4 — Java 17, " +
                        "для 1.20.5+ — Java 21. Вручную путь к Java можно указать в «Настройках», если захочешь :3",
                "If your computer doesn't have the right Java, SelfMC will kindly download it automatically from Adoptium " +
                        "when you launch the game ^_^ Older Minecraft versions use Java 8, 1.17–1.20.4 use Java 17, " +
                        "and 1.20.5+ use Java 21. You can also set a custom Java path in \"Settings\" if you want :3",
                "If your computer doesn't have the right Java, SelfMC will kindly download it automatically from Adoptium " +
                        "when you launch the game ^_^ Older Minecraft versions use Java 8, 1.17–1.20.4 use Java 17, " +
                        "and 1.20.5+ use Java 21. You can also set a custom Java path in \"Settings\" if you want :3");
        put("welcome.step4_title", "Нажми «Играть»! :3", "Press \"Play\"! :3", "Press \"Play\"! :3");
        put("welcome.step4_text",
                "После выбора аккаунта и версии вернись во вкладку «Версии» и нажми «Играть». " +
                        "Лаунчер скачает недостающие файлы, подготовит всё окружение и запустит Minecraft. Приятной игры!",
                "After choosing an account and version, go back to the \"Versions\" tab and press \"Play\". " +
                        "The launcher will download missing files, prepare everything, and start Minecraft. Have fun!",
                "After choosing an account and version, go back to the \"Versions\" tab and press \"Play\". " +
                        "The launcher will download missing files, prepare everything, and start Minecraft. Have fun!");
        put("welcome.tips_title", "Полезно знать :3", "Good to know :3", "Good to know :3");
        put("welcome.tips_text",
                "• Данные лаунчера аккуратно хранятся в ~/.local/share/SelfMC (конфиг, кэши, установленные среды Java) ^_^\n" +
                        "• По умолчанию используется стандартная папка Minecraft (~/.minecraft). Её можно изменить в настройках.\n" +
                        "• Мульти-аккаунты: добавь сколько нужно профилей и выбирай активный перед запуском :3\n" +
                        "• Если версия уже установлена в .minecraft другим лаунчером, SelfMC заметит её в списке. Мы ценим твой комфорт!",
                "• Launcher data is stored neatly in ~/.local/share/SelfMC (config, caches, installed Java runtimes) ^_^\n" +
                        "• The default Minecraft folder is used (~/.minecraft). You can change it in settings.\n" +
                        "• Multi-accounts: add as many profiles as you need and choose the active one before launch :3\n" +
                        "• If a version is already installed in .minecraft by another launcher, SelfMC will detect it. We value your comfort!",
                "• Launcher data is stored neatly in ~/.local/share/SelfMC (config, caches, installed Java runtimes) ^_^\n" +
                        "• The default Minecraft folder is used (~/.minecraft). You can change it in settings.\n" +
                        "• Multi-accounts: add as many profiles as you need and choose the active one before launch :3\n" +
                        "• If a version is already installed in .minecraft by another launcher, SelfMC will detect it. We value your comfort!");
        put("welcome.footer_tip", "Подсказка: начни с вкладки «Аккаунты», затем выбери версию во вкладке «Версии». Ты справишься! (ﾉ◕ヮ◕)ﾉ*:･ﾟ✧",
                "Tip: start with the \"Accounts\" tab, then pick a version in \"Versions\". You've got this! (ﾉ◕ヮ◕)ﾉ*:･ﾟ✧",
                "Tip: start with the \"Accounts\" tab, then pick a version in \"Versions\". You've got this! (ﾉ◕ヮ◕)ﾉ*:･ﾟ✧");
        put("welcome.brand_sub", "Твой уютный личный лаунчер Minecraft ^_^", "Your cozy personal Minecraft launcher ^_^", "Your cosy personal Minecraft launcher ^_^");
        put("welcome.brand_sub2", "Ванилла и модлоадеры • Автоустановка Java • Мульти-аккаунты • С заботой о тебе <3",
                "Vanilla & mod loaders • Auto Java install • Multi-accounts • Made with care <3",
                "Vanilla & mod loaders • Auto Java install • Multi-accounts • Made with care <3");

        // Accounts
        put("accounts.title", "Аккаунты ^_^", "Accounts ^_^", "Accounts ^_^");
        put("accounts.subtitle", "Управляй своими профилями для запуска игры. Можно добавить несколько аккаунтов — как тебе удобно :3",
                "Manage your profiles for launching the game. You can add multiple accounts — whatever works for you :3",
                "Manage your profiles for launching the game. You can add multiple accounts — whatever works for you :3");
        put("accounts.add", "+ Добавить оффлайн :3", "+ Add offline :3", "+ Add offline :3");
        put("accounts.empty_title", "Аккаунтов пока нет (пока) :>", "No accounts yet :>", "No accounts yet :>");
        put("accounts.empty_text", "Создай оффлайн-аккаунт, чтобы начать играть. Ник можно выбрать любой — мы уважаем твой стиль =)",
                "Create an offline account to start playing. You can pick any nickname — we respect your style =)",
                "Create an offline account to start playing. You can pick any nickname — we respect your style =)");
        put("accounts.offline", "Оффлайн :3", "Offline :3", "Offline :3");
        put("accounts.active", "Активный", "Active", "Active");
        put("accounts.select", "Выбрать :3", "Select :3", "Select :3");
        put("accounts.selected", "Выбран ^_^", "Selected ^_^", "Selected ^_^");
        put("accounts.delete", "Удалить", "Delete", "Delete");
        put("accounts.delete_confirm", "Удалить аккаунт \"{0}\"?", "Delete account \"{0}\"?", "Delete account \"{0}\"?");
        put("accounts.confirm_title", "Подтверждение :3", "Confirmation :3", "Confirmation :3");
        put("accounts.nickname_prompt", "Никнейм (3-16 символов, латиница/цифры/_). Выбери что-нибудь классное! ^_^",
                "Nickname (3-16 chars, letters/digits/_). Pick something cool! ^_^",
                "Nickname (3-16 chars, letters/digits/_). Pick something cool! ^_^");
        put("accounts.new_title", "Новый оффлайн-аккаунт :3", "New offline account :3", "New offline account :3");
        put("accounts.invalid_name", "Ой, ник должен содержать 3-16 символов: латиницу, цифры или подчёркивание. Попробуй ещё раз, у тебя получится! :3",
                "Oops, nickname must be 3-16 characters: letters, digits or underscore. Try again, you can do it! :3",
                "Oops, nickname must be 3-16 characters: letters, digits or underscore. Try again, you can do it! :3");
        put("accounts.invalid_name_title", "Некорректный ник :P", "Invalid nickname :P", "Invalid nickname :P");
        put("accounts.duplicate", "Аккаунт с таким ником уже есть. Давай выберем другой, ты креативный! ^_^",
                "An account with this nickname already exists. Let's pick another one, you're creative! ^_^",
                "An account with this nickname already exists. Let's pick another one, you're creative! ^_^");
        put("accounts.duplicate_title", "Дубликат :3", "Duplicate :3", "Duplicate :3");

        // Versions
        put("versions.title", "Версии :3", "Versions :3", "Versions :3");
        put("versions.subtitle", "Ванильные версии и модлоадеры — в одном уютном списке. Выбирай, устанавливай и играй с удовольствием! ^_^",
                "Vanilla versions and mod loaders in one cozy list. Pick, install, and play with joy! ^_^",
                "Vanilla versions and mod loaders in one cosy list. Pick, install, and play with joy! ^_^");
        put("versions.all", "Все :3", "All :3", "All :3");
        put("versions.refresh", "Обновить", "Refresh", "Refresh");
        put("versions.search", "Поиск версии... :3", "Search version... :3", "Search version... :3");
        put("versions.search_tooltip", "Поиск по номеру версии (например 1.20.4) ^_^", "Search by version number (e.g. 1.20.4) ^_^", "Search by version number (e.g. 1.20.4) ^_^");
        put("versions.search_label", "Поиск:", "Search:", "Search:");
        put("versions.loaded_count", "Готово! Версий в каталоге: {0}", "Done! Versions in catalog: {0}", "Done! Versions in catalogue: {0}");
        put("versions.java_required", "Требуется Java: {0}", "Java required: {0}", "Java required: {0}");
        put("versions.selected", "Выбранная версия :3", "Selected version :3", "Selected version :3");
        put("versions.none", "Версия не выбрана", "No version selected", "No version selected");
        put("versions.pick", "Выбери версию из списка слева, пожалуйста", "Pick a version from the list on the left, please", "Pick a version from the list on the left, please");
        put("versions.play", "▶  Играть!", "▶  Play!", "▶  Play!");
        put("versions.install", "Установить ^_^", "Install ^_^", "Install ^_^");
        put("versions.cancel", "Отмена", "Cancel", "Cancel");
        put("versions.hint", "Для Fabric/Quilt/Cleanroom базовая vanilla установится автоматически. Мы позаботимся о тебе! ^_^",
                "For Fabric/Quilt/Cleanroom, the base vanilla version will be installed automatically. We've got you! ^_^",
                "For Fabric/Quilt/Cleanroom, the base vanilla version will be installed automatically. We've got you! ^_^");
        put("versions.log_title", "Лог запуска / установки (тут всё под контролем)", "Launch / install log (everything under control)", "Launch / install log (everything under control)");
        put("versions.ready", "Готово!", "Ready!", "Ready!");
        put("versions.not_found", "Ничего не найдено. Нажми «Обновить» или измени фильтр, пожалуйста ^_^",
                "Nothing found. Click \"Refresh\" or change the filter, please ^_^",
                "Nothing found. Click \"Refresh\" or change the filter, please ^_^");
        put("versions.shown_first", "Показаны первые :3 ", "Showing first :3 ", "Showing first :3 ");
        put("versions.refine", ". Уточни поиск, пожалуйста ^_^", ". Please refine your search ^_^", ". Please refine your search ^_^");
        put("versions.installed", " • установлена ✓", " • installed ✓", " • installed ✓");
        put("versions.not_installed", " • не установлена (пока) :3", " • not installed (yet) :3", " • not installed (yet) :3");
        put("versions.add_account_first", "Сначала добавь и выбери аккаунт во вкладке «Аккаунты», пожалуйста :3",
                "Please add and select an account in the \"Accounts\" tab first :3",
                "Please add and select an account in the \"Accounts\" tab first :3");
        put("versions.no_account_title", "Нет аккаунта :<", "No account :<", "No account :<");
        put("versions.preparing", "Подготовка к запуску... ^_^", "Preparing to launch... ^_^", "Preparing to launch... ^_^");
        put("versions.loading_versions", "Загружаю список версий... минутку...", "Loading version list... one moment...", "Loading version list... one moment...");
        put("versions.versions_loaded", "Список версий загружен! ^_^", "Version list loaded! ^_^", "Version list loaded! ^_^");
        put("versions.load_error", "Ошибка загрузки >_<", "Loading error >_<", "Loading error >_<");
        put("versions.installing", "Установка ", "Installing ", "Installing ");
        put("versions.install_done", "Установка завершена! Ура!", "Installation complete! Yay!", "Installation complete! Yay!");
        put("versions.install_error", "Ошибка установки >_<", "Installation error >_<", "Installation error >_<");
        put("versions.launch_cancelled", "Запуск отменён :3", "Launch cancelled :3", "Launch cancelled :3");
        put("versions.launch_error", "Ошибка запуска >_<", "Launch error >_<", "Launch error >_<");
        put("versions.mc_running", "Minecraft уже запущен", "Minecraft is already running", "Minecraft is already running");
        put("versions.mc_running_msg", "Minecraft уже запущен. Дождись закрытия игры или закрой её перед новым запуском :3",
                "Minecraft is already running. Wait for it to close or close it before launching again :3",
                "Minecraft is already running. Wait for it to close or close it before launching again :3");
        put("versions.downloading_java", "Скачивание Java: ", "Downloading Java: ", "Downloading Java: ");
        put("versions.wait", "Подожди немного... ^_^", "Please wait... ^_^", "Please wait... ^_^");
        put("versions.checking_assets", "Проверка ассетов", "Checking assets", "Checking assets");
        put("versions.game_started", "Minecraft запущен! Удачной игры! :>", "Minecraft started! Have fun! :>", "Minecraft started! Have fun! :>");
        put("versions.game_closed", "Игра завершена (код {0}). С возвращением! ^_^", "Game closed (code {0}). Welcome back! ^_^", "Game closed (code {0}). Welcome back! ^_^");
        put("versions.cancel_requested", "Запрошена отмена... :3", "Cancellation requested... :3", "Cancellation requested... :3");
        put("versions.cancelling", "Отменяем...", "Cancelling...", "Cancelling...");
        put("versions.install_vulkanmod", "VulkanMod (Modrinth)", "VulkanMod (Modrinth)", "VulkanMod (Modrinth)");
        put("versions.vulkanmod_installing", "Устанавливаю VulkanMod... :3", "Installing VulkanMod... :3", "Installing VulkanMod... :3");
        put("versions.vulkanmod_searching", "Ищу VulkanMod на Modrinth...", "Searching VulkanMod on Modrinth...", "Searching VulkanMod on Modrinth...");
        put("versions.vulkanmod_downloading", "Скачиваю {0}...", "Downloading {0}...", "Downloading {0}...");
        put("versions.vulkanmod_done", "VulkanMod установлен! ^_^", "VulkanMod installed! ^_^", "VulkanMod installed! ^_^");
        put("versions.vulkanmod_done_path", "VulkanMod установлен! ^_^\n\nФайл: {0}", "VulkanMod installed! ^_^\n\nFile: {0}", "VulkanMod installed! ^_^\n\nFile: {0}");
        put("versions.vulkanmod_error", "Ошибка установки VulkanMod", "VulkanMod install error", "VulkanMod install error");
        put("versions.vulkanmod_not_found", "VulkanMod не найден для Minecraft {0} ({1}) на Modrinth.", "VulkanMod not found for Minecraft {0} ({1}) on Modrinth.", "VulkanMod not found for Minecraft {0} ({1}) on Modrinth.");
        put("versions.vulkanmod_no_file", "У версии VulkanMod нет подходящего файла для скачивания.", "No downloadable file found for this VulkanMod version.", "No downloadable file found for this VulkanMod version.");
        put("versions.vulkanmod_loader_unsupported", "VulkanMod нельзя установить автоматически для загрузчика: {0}. Выбери Fabric/Quilt/Forge/NeoForge.", "VulkanMod can't be auto-installed for loader: {0}. Choose Fabric/Quilt/Forge/NeoForge.", "VulkanMod can't be auto-installed for loader: {0}. Choose Fabric/Quilt/Forge/NeoForge.");

        // Settings
        put("settings.title", "Настройки", "Settings", "Settings");
        put("settings.subtitle", "Настрой SelfMC под себя, как тебе уютнее. Мы уважаем твои предпочтения.",
                "Customize SelfMC the way you like. We respect your preferences.",
                "Customise SelfMC the way you like. We respect your preferences.");
        put("settings.game_folder", "Папка игры :3", "Game folder :3", "Game folder :3");
        put("settings.game_folder_hint", "Папка с версиями, ассетами и библиотеками Minecraft. Выбирай, где тебе удобнее ^_^",
                "Folder with Minecraft versions, assets, and libraries. Choose what’s convenient for you ^_^",
                "Folder with Minecraft versions, assets, and libraries. Choose what’s convenient for you ^_^");
        put("settings.java", "Java ^_^", "Java ^_^", "Java ^_^");
        put("settings.java_hint", "Оставь пустым для автоопределения/автоустановки Java — мы всё сделаем сами",
                "Leave empty for auto-detect/auto-install Java — we'll handle it",
                "Leave empty for auto-detect/auto-install Java — we'll handle it");
        put("settings.ram", "Память (RAM) :3", "Memory (RAM) :3", "Memory (RAM) :3");
        put("settings.ram_hint", "МБ (рекомендуется 2048-4096) ^_^", "MB (recommended 2048-4096) ^_^", "MB (recommended 2048-4096) ^_^");
        put("settings.catalog", "Каталог версий ^_^", "Version catalog ^_^", "Version catalogue ^_^");
        put("settings.show_snapshots", "Показывать снапшоты (для смелых!) :D", "Show snapshots (for the brave!) :D", "Show snapshots (for the brave!) :D");
        put("settings.show_old", "Показывать старые версии (alpha/beta)", "Show old versions (alpha/beta)", "Show old versions (alpha/beta)");
        put("settings.close_on_launch", "Закрывать лаунчер при запуске игры (и открыть обратно после выхода)",
                "Close launcher when game starts (and reopen after exit)",
                "Close launcher when game starts (and reopen after exit)");
        put("settings.theme", "Тема оформления :3", "Theme :3", "Theme :3");
        put("settings.theme_hint", "Выбери одну из 6 тем. Переключение анимированное и красивое! ^_^",
                "Choose one of 6 themes. Switching is animated and pretty! ^_^",
                "Choose one of 6 themes. Switching is animated and pretty! ^_^");
        put("settings.language", "Язык / Language", "Language / Язык", "Language / Язык");
        put("settings.language_hint", "Выбери язык интерфейса лаунчера.",
                "Choose the launcher interface language.",
                "Choose the launcher interface language.");
        put("settings.save", "Сохранить настройки :3", "Save settings :3", "Save settings :3");
        put("settings.reset", "Сбросить Java/папку", "Reset Java/folder", "Reset Java/folder");
        put("settings.open_game_folder", "Открыть папку игры ^_^", "Open game folder ^_^", "Open game folder ^_^");
        put("settings.saved", "Настройки сохранены! Спасибо, что настраиваешь всё под себя ^_^",
                "Settings saved! Thanks for making it yours ^_^",
                "Settings saved! Thanks for making it yours ^_^");
        put("settings.browse", "Обзор ^_^", "Browse ^_^", "Browse ^_^");
        put("settings.open_folder_error", "Не удалось открыть папку, прости >_< ", "Couldn't open folder, sorry >_< ", "Couldn't open folder, sorry >_< ");
        put("settings.google_account", "Аккаунт Google", "Google account", "Google account");
        put("settings.google_hint", "Войди через Google, чтобы привязать ники и открыть мини-мессенджер. Без входа лаунчер работает как раньше (офлайн).",
                "Sign in with Google to bind nicknames and open the mini messenger. Without signing in, the launcher works as before (offline).",
                "Sign in with Google to bind nicknames and open the mini messenger. Without signing in, the launcher works as before (offline).");
        put("settings.google_sign_in", "Войти через Google", "Sign in with Google", "Sign in with Google");
        put("settings.google_sign_out", "Выйти", "Sign out", "Sign out");
        put("settings.google_no_email", "Email не указан", "No email", "No email");
        put("settings.google_signed_in", "Вход выполнен", "Signed in", "Signed in");
        put("settings.google_friend_code", "Код дружбы: {0}", "Friend code: {0}", "Friend code: {0}");
        put("settings.google_not_signed", "Не выполнен вход", "Not signed in", "Not signed in");
        put("settings.google_not_signed_hint", "Нажми кнопку ниже, чтобы войти через браузер.", "Click the button below to sign in via browser.", "Click the button below to sign in via browser.");
        put("settings.google_not_configured", "Cloud не настроен (нет ключей Firebase/Google).", "Cloud is not configured (Firebase/Google keys missing).", "Cloud is not configured (Firebase/Google keys missing).");
        put("settings.google_config_missing", "Не настроены ключи Firebase/Google.\\nСоздан шаблон: {0}\\nЗаполни FIREBASE_WEB_API_KEY, GOOGLE_CLIENT_ID, FIREBASE_DB_URL (и при необходимости GOOGLE_CLIENT_SECRET).",
                "Firebase/Google keys are not configured.\\nTemplate created: {0}\\nFill in FIREBASE_WEB_API_KEY, GOOGLE_CLIENT_ID, FIREBASE_DB_URL (and GOOGLE_CLIENT_SECRET if needed).",
                "Firebase/Google keys are not configured.\\nTemplate created: {0}\\nFill in FIREBASE_WEB_API_KEY, GOOGLE_CLIENT_ID, FIREBASE_DB_URL (and GOOGLE_CLIENT_SECRET if needed).");
        put("settings.google_signing_in", "Открываю браузер для входа...", "Opening browser for sign-in...", "Opening browser for sign-in...");
        put("settings.google_signed_in_as", "Вход выполнен: {0}", "Signed in as: {0}", "Signed in as: {0}");
        put("settings.google_sign_in_failed", "Не удалось войти: {0}", "Sign-in failed: {0}", "Sign-in failed: {0}");
        put("settings.google_sign_out_confirm", "Выйти из Google-аккаунта в SelfMC?", "Sign out of Google account in SelfMC?", "Sign out of Google account in SelfMC?");


        // Updates
        put("updates.title", "Обновления", "Updates", "Updates");
        put("updates.subtitle", "SelfMC проверяет релизы на GitHub и может скачать обновление (.pkg.tar.zst) самостоятельно. Мы стараемся для тебя!",
                "SelfMC checks GitHub releases and can download updates (.pkg.tar.zst) by itself. We do our best for you!",
                "SelfMC checks GitHub releases and can download updates (.pkg.tar.zst) by itself. We do our best for you!");
        put("updates.current", "Текущая версия: v", "Current version: v", "Current version: v");
        put("updates.source", "Источник (наш любимый репозиторий): https://github.com/", "Source (our favorite repository): https://github.com/", "Source (our favourite repository): https://github.com/");
        put("updates.beta_checkbox", "Показывать бета-версии (vX.X.X_BETA)", "Show beta versions (vX.X.X_BETA)", "Show beta versions (vX.X.X_BETA)");
        put("updates.check", "Проверить обновления :3", "Check for updates :3", "Check for updates :3");
        put("updates.open_releases", "Открыть релизы", "Open releases", "Open releases");
        put("updates.prompt", "Нажми «Проверить обновления», пожалуйста", "Click \"Check for updates\", please", "Click \"Check for updates\", please");
        put("updates.checking", "Проверяю обновления на GitHub... секундочку...", "Checking GitHub for updates... one moment...", "Checking GitHub for updates... one moment...");
        put("updates.done", "Проверка завершена! ^_^", "Check complete! ^_^", "Check complete! ^_^");
        put("updates.error", "Ошибка проверки :( ", "Check error :( ", "Check error :( ");
        // Messenger / Cloud
        put("messenger.locked_hint", "Войди через Google, чтобы открыть мини-мессенджер", "Sign in with Google to open mini messenger", "Sign in with Google to open mini messenger");
        put("messenger.sign_in", "Войти через Google", "Sign in with Google", "Sign in with Google");
        put("messenger.locked_title", "Мини-мессенджер", "Mini messenger", "Mini messenger");
        put("messenger.locked_text", "Войди через Google, чтобы открыть чат и привязать ники.", "Sign in with Google to open chat and bind nicknames.", "Sign in with Google to open chat and bind nicknames.");
        put("messenger.title", "Друзья", "Friends", "Friends");
        put("messenger.no_chat", "Выбери друга для чата", "Select a friend to chat", "Select a friend to chat");
        put("messenger.send", "Отправить", "Send", "Send");
        put("messenger.add", "Добавить", "Add", "Add");
        put("messenger.add_hint", "Добавить по нику или коду дружбы:", "Add by nickname or friend code:", "Add by nickname or friend code:");
        put("messenger.add_placeholder", "Ник или код", "Nickname or code", "Nickname or code");
        put("messenger.refresh", "Обновить", "Refresh", "Refresh");
        put("messenger.my_code", "Мой код дружбы: {0}", "My friend code: {0}", "My friend code: {0}");
        put("messenger.user_not_found", "Пользователь не найден. Проверь ник/код и убедись, что он вошёл в SelfMC.", "User not found. Check nick/code and make sure they signed into SelfMC.", "User not found. Check nick/code and make sure they signed into SelfMC.");
        put("messenger.cannot_add_self", "Нельзя добавить самого себя :3", "You can't add yourself :3", "You can't add yourself :3");
        put("messenger.friend_added", "Друг добавлен! ^_^", "Friend added! ^_^", "Friend added! ^_^");
        put("messenger.loading_chat", "Загружаю чат...", "Loading chat...", "Loading chat...");
        put("messenger.too_long", "Сообщение слишком длинное (макс. 500 символов).", "Message is too long (max 500 characters).", "Message is too long (max 500 characters).");
        put("messenger.select_friend", "Сначала выбери друга слева.", "Select a friend on the left first.", "Select a friend on the left first.");
        put("messenger.slow_down", "Антиспам: можно отправлять 1 сообщение в секунду.", "Anti-spam: 1 message per second.", "Anti-spam: 1 message per second.");
        put("messenger.no_peer_key", "У друга нет E2EE-ключа. Попроси его открыть SelfMC и зайти в мессенджер.", "Friend has no E2EE key yet. Ask them to open SelfMC and enter messenger.", "Friend has no E2EE key yet. Ask them to open SelfMC and enter messenger.");
        put("messenger.sent", "Отправлено ✓", "Sent ✓", "Sent ✓");
        put("messenger.error", "Ошибка: {0}", "Error: {0}", "Error: {0}");
        put("messenger.encrypted_waiting_key", "[зашифрованное сообщение: нет ключа]", "[encrypted message: key missing]", "[encrypted message: key missing]");
        put("messenger.decrypt_failed", "[не удалось расшифровать сообщение]", "[failed to decrypt message]", "[failed to decrypt message]");
        put("messenger.e2ee_ready", "E2EE активен (AES-256-GCM + ECDH) :3", "E2EE active (AES-256-GCM + ECDH) :3", "E2EE active (AES-256-GCM + ECDH) :3");
        put("messenger.me", "Я", "Me", "Me");
        put("messenger.tab_friends", "Все друзья", "All friends", "All friends");
        put("messenger.tab_requests", "Заявки", "Requests", "Requests");
        put("messenger.tab_requests_count", "Заявки ({0})", "Requests ({0})", "Requests ({0})");
        put("messenger.pending_short", "ожидает", "pending", "pending");
        put("messenger.request_from", "Заявка от: {0}", "Request from: {0}", "Request from: {0}");
        put("messenger.accept", "Принять", "Accept", "Accept");
        put("messenger.decline", "Отклонить", "Decline", "Decline");
        put("messenger.request_sent", "Заявка отправлена! Ждём подтверждения :3", "Friend request sent! Waiting for approval :3", "Friend request sent! Waiting for approval :3");
        put("messenger.request_accepted", "Заявка принята! Теперь вы друзья ^_^", "Request accepted! You are now friends ^_^", "Request accepted! You are now friends ^_^");
        put("messenger.request_declined", "Заявка отклонена.", "Request declined.", "Request declined.");
        put("messenger.no_requests", "Входящих заявок нет.", "No incoming requests.", "No incoming requests.");
        put("messenger.remove_friend", "Удалить из друзей", "Remove friend", "Remove friend");
        put("messenger.remove_confirm", "Удалить {0} из друзей?", "Remove {0} from friends?", "Remove {0} from friends?");
        put("messenger.friend_removed", "Друг удалён.", "Friend removed.", "Friend removed.");
        put("messenger.clear_history", "Очистить историю", "Clear history", "Clear history");
        put("messenger.clear_history_title", "Очистить историю", "Clear history", "Clear history");
        put("messenger.clear_for_me", "Удалить историю для себя", "Delete history for me", "Delete history for me");
        put("messenger.clear_for_both_short", "Удалить историю для обоих", "Delete history for both", "Delete history for both");
        put("messenger.clear_for_both_short_name", "Удалить историю для меня и {0}", "Delete history for me and {0}", "Delete history for me and {0}");
        put("messenger.clear_for_me_confirm", "Удалить всю историю переписки для себя? Это скроет все сообщения в этом чате на этом устройстве.",
                "Delete all chat history for yourself? This will hide all messages in this chat on this device.",
                "Delete all chat history for yourself? This will hide all messages in this chat on this device.");
        put("messenger.clear_for_both_confirm", "Удалить всю историю переписки для вас и {0}? История будет скрыта у обоих.",
                "Delete all chat history for you and {0}? History will be hidden for both users.",
                "Delete all chat history for you and {0}? History will be hidden for both users.");
        put("messenger.history_cleared", "История очищена.", "History cleared.", "History cleared.");
        put("messenger.pending_cannot_chat", "Заявка ещё не принята — писать сообщения пока нельзя.", "Request is not accepted yet — messaging is disabled.", "Request is not accepted yet — messaging is disabled.");
        put("messenger.already_friend", "Этот пользователь уже у тебя в друзьях.", "This user is already in your friends list.", "This user is already in your friends list.");


        put("cloud.not_logged_in", "Сначала войди в Google-аккаунт.", "Sign in with Google first.", "Sign in with Google first.");
        put("cloud.nick_taken", "Этот логин уже привязан к другому аккаунту.", "This nickname is already linked to another account.", "This nickname is already linked to another account.");
        put("cloud.nick_limit", "Можно привязать не больше 3 уникальных ников на один Google-аккаунт.", "You can link no more than 3 unique nicknames per Google account.", "You can link no more than 3 unique nicknames per Google account.");
        put("cloud.nick_bound", "Ник привязан к аккаунту :3", "Nickname linked to account :3", "Nickname linked to account :3");
        put("cloud.checking_nick", "Проверяю ник в облаке...", "Checking nickname in cloud...", "Checking nickname in cloud...");
        put("cloud.error_title", "Облако SelfMC", "SelfMC Cloud", "SelfMC Cloud");
        put("cloud.bind_failed", "Не удалось привязать ник: {0}", "Failed to bind nickname: {0}", "Failed to bind nickname: {0}");

        put("updates.not_found_title", "Подходящих релизов не найдено :3", "No suitable releases found :3", "No suitable releases found :3");
        put("updates.not_found_text", "На GitHub нет релизов с файлом .pkg.tar.zst. Когда появится релиз с тегом vX.X.X или vX.X.X_BETA и прикреплённым .pkg.tar.zst, он будет показан здесь.",
                "There are no GitHub releases with a .pkg.tar.zst file. When a release with tag vX.X.X or vX.X.X_BETA and a .pkg.tar.zst asset appears, it will be shown here.",
                "There are no GitHub releases with a .pkg.tar.zst file. When a release with tag vX.X.X or vX.X.X_BETA and a .pkg.tar.zst asset appears, it will be shown here.");
        put("updates.stable", "Стабильная версия", "Stable version", "Stable version");
        put("updates.beta", "Бета-версия", "Beta version", "Beta version");
        put("updates.hidden_beta_title", "Бета-версии скрыты :3", "Beta versions hidden :3", "Beta versions hidden :3");
        put("updates.hidden_beta_text", "Включи галочку «Показывать бета-версии», чтобы видеть теги вида vX.X.X_BETA ^_^",
                "Enable \"Show beta versions\" to see tags like vX.X.X_BETA ^_^",
                "Enable \"Show beta versions\" to see tags like vX.X.X_BETA ^_^");
        put("updates.up_to_date_title", "У вас актуальная версия! ^_^", "You're up to date! ^_^", "You're up to date! ^_^");
        put("updates.up_to_date_text", "Установлена версия v{0}, а на GitHub актуальная: {1}.",
                "Installed version: v{0}, latest on GitHub: {1}.",
                "Installed version: v{0}, latest on GitHub: {1}.");
        put("updates.available_dialog_title", "Найдено обновление :3", "Update found :3", "Update found :3");
        put("updates.available_msg", "Найден{0} SelfMC: {1}\nТекущая версия: v{2}\n\nСкачать .pkg.tar.zst сейчас?",
                "Found {0} SelfMC: {1}\nCurrent version: v{2}\n\nDownload .pkg.tar.zst now?",
                "Found {0} SelfMC: {1}\nCurrent version: v{2}\n\nDownload .pkg.tar.zst now?");
        put("updates.stable_word", " стабильный релиз", "a stable release", "a stable release");
        put("updates.beta_word", " бета-релиз", "a beta release", "a beta release");
        put("updates.download", "Скачать обновление :3", "Download update :3", "Download update :3");
        put("updates.release_page", "Страница релиза ^_^", "Release page ^_^", "Release page ^_^");
        put("updates.downloaded_status", "Обновление скачано! : ", "Update downloaded! : ", "Update downloaded! : ");
        put("updates.download_error", "Ошибка скачивания >_< ", "Download error >_< ", "Download error >_< ");
        put("updates.install_prompt", "Файл обновления скачан:\n{0}\n\nУстановить эту версию сейчас?",
                "Update file downloaded:\n{0}\n\nInstall this version now?",
                "Update file downloaded:\n{0}\n\nInstall this version now?");
        put("updates.install_prompt_beta", "\n\nЭто бета-версия: перед установкой будут два предупреждения.",
                "\n\nThis is a beta version: there will be two warnings before installation.",
                "\n\nThis is a beta version: there will be two warnings before installation.");
        put("updates.install_title", "Установить обновление? :3", "Install update? :3", "Install update? :3");
        put("updates.install_not_done", "Обновление скачано, но не установлено: ", "Update downloaded but not installed: ", "Update downloaded but not installed: ");
        put("updates.beta_warn1", "Ты собираешься установить БЕТА-обновление SelfMC.\nБета может содержать баги. Продолжить?",
                "You are about to install a BETA update of SelfMC.\nBeta may contain bugs. Continue?",
                "You are about to install a BETA update of SelfMC.\nBeta may contain bugs. Continue?");
        put("updates.beta_warn2", "Точно установить бета-версию?\nЕсли что-то пойдёт не так, можно будет установить стабильный релиз вручную.",
                "Are you sure you want to install the beta version?\nIf something goes wrong, you can install a stable release manually.",
                "Are you sure you want to install the beta version?\nIf something goes wrong, you can install a stable release manually.");
        put("updates.beta_warn1_title", "Бета-предупреждение 1/2", "Beta warning 1/2", "Beta warning 1/2");
        put("updates.beta_warn2_title", "Бета-предупреждение 2/2", "Beta warning 2/2", "Beta warning 2/2");
        put("updates.installed_ok", "Обновление установлено! Перезапусти SelfMC, пожалуйста ^_^",
                "Update installed! Please restart SelfMC ^_^",
                "Update installed! Please restart SelfMC ^_^");
        put("updates.install_failed", "Установка не завершена (код {0}).\n\n{1}\n\nМожно установить вручную:\nsudo pacman -U \"{2}\"",
                "Installation did not complete (code {0}).\n\n{1}\n\nYou can install manually:\nsudo pacman -U \"{2}\"",
                "Installation did not complete (code {0}).\n\n{1}\n\nYou can install manually:\nsudo pacman -U \"{2}\"");
        put("updates.pkexec_fail", "Не удалось запустить pkexec/pacman :( ", "Failed to run pkexec/pacman :( ", "Failed to run pkexec/pacman :( ");
        put("updates.link_fail", "Не удалось открыть ссылку, прости >_<\n", "Couldn't open link, sorry >_<\n", "Couldn't open link, sorry >_<\n");
        put("updates.no_desc", "(без описания, но релиз всё равно хороший!) :3", "(no description, but the release is still good!) :3", "(no description, but the release is still good!) :3");
        put("updates.available_badge", "  (доступно обновление! :3)", "  (update available! :3)", "  (update available! :3)");
        put("updates.current_badge", "  (у тебя актуальная/новее) ^_^", "  (you're on latest/newer) ^_^", "  (you're on latest/newer) ^_^");
        put("updates.asset_missing", " • asset .pkg.tar.zst не найден", " • .pkg.tar.zst asset not found", " • .pkg.tar.zst asset not found");
        put("updates.check_failed_title", "Не удалось проверить обновления >_<", "Failed to check updates >_<", "Failed to check updates >_<");
        put("updates.check_failed_text", "Проверьте интернет или откройте страницу релизов вручную.", "Check your internet connection or open the releases page manually.", "Check your internet connection or open the releases page manually.");
    }

    private static void put(String key, String ru, String enUs, String enGb) {
        M.put(key, new String[]{ru, enUs, enGb});
    }

    public static Lang detectSystem() {
        java.util.Locale loc = java.util.Locale.getDefault();
        String lang = loc == null ? "" : String.valueOf(loc.getLanguage()).toLowerCase(java.util.Locale.ROOT);
        String country = loc == null ? "" : String.valueOf(loc.getCountry()).toUpperCase(java.util.Locale.ROOT);
        if ("ru".equals(lang)) return Lang.RU;
        if ("gb".equals(country) || "uk".equals(country)) return Lang.EN_GB;
        return Lang.EN_US;
    }

    public static void setCurrent(Lang lang) {
        if (lang == null || lang == Lang.AUTO) {
            selectedId = "auto";
            current = detectSystem();
        } else {
            selectedId = lang.id;
            current = lang;
        }
    }
    public static Lang getCurrent() { return current; }
    public static String getSelectedId() { return selectedId; }
    public static String getId() { return current.id; }
    public static void setCurrentById(String id) {
        selectedId = (id == null || id.isBlank()) ? "auto" : id.toLowerCase(java.util.Locale.ROOT);
        Lang l = Lang.fromId(selectedId);
        if (l == Lang.AUTO) current = detectSystem();
        else current = l;
    }

    public static String s(String key) {
        String[] arr = M.get(key);
        if (arr == null) return key;
        int idx = switch (current) {
            case RU -> 0;
            case EN_US -> 1;
            case EN_GB -> 2;
            case AUTO -> 1; // should be resolved already; fallback to EN_US
        };
        String v = arr[idx];
        return v != null ? v : arr[0];
    }

    public static String f(String key, Object... args) {
        String v = s(key);
        for (int i = 0; i < args.length; i++) {
            v = v.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return v;
    }

    private I18n() {}
}
