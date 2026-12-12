package selfmc.ui;

import selfmc.model.AppConfig;
import selfmc.model.VersionInfo;
import selfmc.model.VersionInfo.Loader;
import selfmc.service.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class VersionsPanel extends JPanel {
    private final AppConfig config;
    private final VersionService versionService;
    private final InstallService installService;
    private final JavaManager javaManager;
    private final LaunchService launchService;
    private final MainFrame frame;

    private final JPanel listPanel = new JPanel();
    private final JTextField searchField = Theme.textField();
    private final JLabel statusLabel = Theme.label("Готово!", 13f, Theme.MUTED);
    private final JTextArea logArea = new JTextArea();
    private final JLabel selectedLabel = Theme.title("Версия не выбрана", 18f);
    private final JLabel selectedMeta = Theme.label("Выбери версию из списка слева, пожалуйста", 13f, Theme.MUTED);
    private final JButton playBtn = Theme.primaryButton("▶  Играть!");
    private final JButton installBtn = Theme.secondaryButton("Установить ^_^");
    private final JButton cancelBtn = Theme.secondaryButton("Отмена");
    private final JProgressBar progressBar = new JProgressBar(0, 100);

    private final AtomicBoolean busy = new AtomicBoolean(false);
    private final AtomicBoolean cancelRequested = new AtomicBoolean(false);
    private volatile Process runningProcess;
    private Loader filter = null; // null = all
    private List<VersionInfo> allVersions = new ArrayList<>();
    private List<VersionInfo> shownVersions = new ArrayList<>();
    private VersionInfo selected;
    private final Map<Loader, JButton> filterButtons = new EnumMap<>(Loader.class);
    private JButton allFilterBtn;

    public VersionsPanel(AppConfig config, VersionService versionService, InstallService installService,
                         JavaManager javaManager, LaunchService launchService, MainFrame frame) {
        this.config = config;
        this.versionService = versionService;
        this.installService = installService;
        this.javaManager = javaManager;
        this.launchService = launchService;
        this.frame = frame;

        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 28, 20, 28));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);

        loadVersionsAsync();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = Theme.title("Версии :3", 28f);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = Theme.label("Ванильные версии и модлоадеры — в одном уютном списке. Выбирай, устанавливай и играй с удовольствием! ^_^", 14f, Theme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(sub);
        header.add(Box.createVerticalStrut(16));

        // filters row
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.setAlignmentX(Component.LEFT_ALIGNMENT);

        allFilterBtn = chip("Все :3", true);
        allFilterBtn.addActionListener(e -> { filter = null; updateFilterChips(); applyFilter(); });
        filters.add(allFilterBtn);

        for (Loader l : Loader.values()) {
            JButton b = chip(l == Loader.VANILLA ? "Vanilla" : l.name().charAt(0) + l.name().substring(1).toLowerCase(Locale.ROOT), false);
            b.addActionListener(e -> { filter = l; updateFilterChips(); applyFilter(); });
            filterButtons.put(l, b);
            filters.add(b);
        }

        JButton refreshBtn = Theme.secondaryButton("Обновить ^_^");
        refreshBtn.setBorder(new EmptyBorder(8, 14, 8, 14));
        refreshBtn.addActionListener(e -> loadVersionsAsync());
        filters.add(Box.createHorizontalStrut(8));
        filters.add(refreshBtn);

        header.add(filters);
        header.add(Box.createVerticalStrut(12));

        // search
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        searchField.putClientProperty("JTextField.placeholderText", "Поиск версии... :3");
        searchField.setToolTipText("Поиск по номеру версии (например 1.20.4) ^_^");
        searchField.getDocument().addDocumentListener(new SimpleDocumentListener(this::applyFilter));
        JLabel searchLbl = Theme.label("Поиск:", 13f, Theme.MUTED);
        searchRow.add(searchLbl, BorderLayout.WEST);
        searchRow.add(searchField, BorderLayout.CENTER);
        header.add(searchRow);
        header.add(Box.createVerticalStrut(14));

        return header;
    }

    private JComponent buildBody() {
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.gridy = 0;

        // left: list
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        JPanel listWrap = new JPanel(new BorderLayout());
        listWrap.setOpaque(false);
        listWrap.add(listPanel, BorderLayout.NORTH);
        JScrollPane listScroll = new JScrollPane(listWrap);
        Theme.styleScrollPane(listScroll);
        listScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        listScroll.getViewport().setBackground(Theme.BG);
        JPanel listCard = Theme.card();
        listCard.setLayout(new BorderLayout());
        listCard.setBorder(new EmptyBorder(10, 10, 10, 10));
        listCard.add(listScroll, BorderLayout.CENTER);

        gc.gridx = 0;
        gc.weightx = 0.55;
        gc.insets = new Insets(0, 0, 0, 12);
        body.add(listCard, gc);

        // right: details + log
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JPanel detail = Theme.card();
        detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));
        detail.setBorder(new EmptyBorder(20, 20, 20, 20));
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        selectedLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectedMeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.add(Theme.label("Выбранная версия :3", 12f, Theme.MUTED));
        detail.add(Box.createVerticalStrut(8));
        detail.add(selectedLabel);
        detail.add(Box.createVerticalStrut(6));
        detail.add(selectedMeta);
        detail.add(Box.createVerticalStrut(16));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        playBtn.addActionListener(e -> launchSelected());
        installBtn.addActionListener(e -> installSelected());
        cancelBtn.addActionListener(e -> cancelCurrent());
        cancelBtn.setVisible(false);
        actions.add(playBtn);
        actions.add(installBtn);
        actions.add(cancelBtn);
        detail.add(actions);
        detail.add(Box.createVerticalStrut(10));

        progressBar.setStringPainted(true);
        progressBar.setVisible(false);
        progressBar.setBorderPainted(false);
        progressBar.setForeground(Theme.ACCENT_2);
        progressBar.setBackground(new Color(0x12, 0x15, 0x1D));
        progressBar.setFont(Theme.font(11f));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.add(progressBar);
        detail.add(Box.createVerticalStrut(8));

        JLabel hint = Theme.label("Для Fabric/Quilt базовая vanilla установится автоматически. Мы позаботимся о тебе! ^_^", 12f, Theme.MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.add(hint);

        right.add(detail);
        right.add(Box.createVerticalStrut(12));

        // log
        JPanel logCard = Theme.card();
        logCard.setLayout(new BorderLayout(0, 8));
        logCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        logCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel logTop = new JPanel(new BorderLayout());
        logTop.setOpaque(false);
        logTop.add(Theme.label("Лог запуска / установки (тут всё под контролем)", 12f, Theme.MUTED), BorderLayout.WEST);
        statusLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        logTop.add(statusLabel, BorderLayout.EAST);
        logCard.add(logTop, BorderLayout.NORTH);

        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        logArea.setBackground(new Color(0x12, 0x15, 0x1D));
        logArea.setForeground(new Color(0xC8, 0xD2, 0xE0));
        logArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER));
        logScroll.getViewport().setBackground(new Color(0x12, 0x15, 0x1D));
        Theme.styleScrollPane(logScroll);
        logCard.add(logScroll, BorderLayout.CENTER);

        right.add(logCard);

        gc.gridx = 1;
        gc.weightx = 0.45;
        gc.insets = new Insets(0, 0, 0, 0);
        body.add(right, gc);

        return body;
    }

    private JButton chip(String text, boolean active) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean act = Boolean.TRUE.equals(getClientProperty("activeChip"));
                Color bg = act ? Theme.ACCENT : getModel().isRollover() ? Theme.CARD_HOVER : new Color(36, 40, 55);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                if (!act) {
                    g2.setColor(Theme.CARD_BORDER);
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.putClientProperty("activeChip", active);
        b.setFont(Theme.bold(12f));
        b.setForeground(Theme.TEXT);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        return b;
    }

    private void setChipActive(JButton b, boolean active) {
        // store via client property for paint
        b.putClientProperty("activeChip", active);
        // repaint with override: easiest to replace paint logic by checking property
        b.repaint();
    }

    private void updateFilterChips() {
        // We can't easily toggle the anonymous class flag; rebuild colors by repainting with property check.
        // Simpler: set background hint and use a custom check in paint. We'll handle by recreating logic:
        updateChipLook(allFilterBtn, filter == null);
        for (Map.Entry<Loader, JButton> e : filterButtons.entrySet()) {
            updateChipLook(e.getValue(), filter == e.getKey());
        }
    }

    private void updateChipLook(JButton b, boolean active) {
        b.putClientProperty("activeChip", active);
        b.repaint();
        // also force a custom paint by installing a UI-like paint wrapper
        b.setForeground(active ? Color.WHITE : Theme.TEXT);
    }

    private void applyFilter() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        shownVersions = new ArrayList<>();
        for (VersionInfo v : allVersions) {
            if (filter != null && v.getLoader() != filter) continue;
            if (!q.isEmpty()) {
                String hay = (v.getId() + " " + v.getGameVersion() + " " + v.getLoaderLabel()).toLowerCase(Locale.ROOT);
                if (!hay.contains(q)) continue;
            }
            shownVersions.add(v);
        }
        renderList();
    }

    private void renderList() {
        listPanel.removeAll();
        if (shownVersions.isEmpty()) {
            JLabel empty = Theme.label("Ничего не найдено. Нажми «Обновить» или измени фильтр, пожалуйста ^_^", 13f, Theme.MUTED);
            empty.setBorder(new EmptyBorder(20, 16, 20, 16));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            listPanel.add(empty);
        } else {
            int limit = Math.min(shownVersions.size(), 200); // keep UI responsive
            for (int i = 0; i < limit; i++) {
                VersionInfo v = shownVersions.get(i);
                listPanel.add(versionRow(v));
                listPanel.add(Box.createVerticalStrut(6));
            }
            if (shownVersions.size() > limit) {
                JLabel more = Theme.label("Показаны первые " + limit + " из " + shownVersions.size() + ". Уточни поиск, пожалуйста ^_^", 12f, Theme.MUTED);
                more.setBorder(new EmptyBorder(8,8,8,8));
                more.setAlignmentX(Component.LEFT_ALIGNMENT);
                listPanel.add(more);
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel versionRow(VersionInfo v) {
        boolean isSel = selected != null && Objects.equals(selected.getId(), v.getId()) && selected.getLoader() == v.getLoader()
                && Objects.equals(selected.getGameVersion(), v.getGameVersion());
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.putClientProperty("hover", Boolean.FALSE);
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(10, 12, 10, 12));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.setUI(new javax.swing.plaf.PanelUI() {
            @Override public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean hover = Boolean.TRUE.equals(c.getClientProperty("hover"));
                g2.setColor(isSel ? new Color(50, 56, 84) : hover ? Theme.CARD_HOVER : new Color(28, 32, 46));
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                g2.setColor(isSel ? Theme.ACCENT : new Color(46, 52, 70));
                g2.drawRoundRect(0, 0, c.getWidth()-1, c.getHeight()-1, 12, 12);
                g2.dispose();
            }
        });

        JLabel name = Theme.label(v.getLoader() == Loader.VANILLA ? v.getGameVersion() : v.getDisplayName(), 14f, Theme.TEXT);
        JLabel meta = Theme.label(v.getLoaderLabel() + (v.isInstalled() ? " • установлена ✓" : ""), 11f, v.isInstalled() ? Theme.ACCENT_2 : Theme.MUTED);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(name);
        text.add(meta);

        row.add(text, BorderLayout.CENTER);
        row.add(makeLoaderBadge(v.getLoader()), BorderLayout.EAST);

        row.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { selectVersion(v); }
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { row.putClientProperty("hover", Boolean.TRUE); row.repaint(); }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { row.putClientProperty("hover", Boolean.FALSE); row.repaint(); }
        });
        return row;
    }

    private JLabel makeLoaderBadge(Loader loader) {
        String text = loader == Loader.VANILLA ? "Vanilla" : loader.name().charAt(0) + loader.name().substring(1).toLowerCase(Locale.ROOT);
        Color c = switch (loader) {
            case VANILLA -> new Color(120, 140, 170);
            case FABRIC -> new Color(200, 170, 120);
            case QUILT -> new Color(180, 140, 240);
            case FORGE -> new Color(130, 170, 220);
            case NEOFORGE -> new Color(240, 140, 100);
        };
        JLabel l = new JLabel(text, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 35));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setForeground(c);
        l.setFont(Theme.bold(11f));
        l.setBorder(new EmptyBorder(4, 10, 4, 10));
        return l;
    }

    private void selectVersion(VersionInfo v) {
        this.selected = v;
        selectedLabel.setText(v.getDisplayName());
        String meta = v.getLoaderLabel() + " • " + v.getGameVersion();
        meta += v.isInstalled() ? " • установлена ✓" : " • не установлена (пока) :3";
        selectedMeta.setText(meta);
        config.setLastVersionId(v.getId());
        config.setLastVersionLoader(v.getLoader() == null ? "VANILLA" : v.getLoader().name());
        config.save();
        renderList();
        updatePlayInfo();
    }

    public void updatePlayInfo() {
        boolean hasAccount = config.getSelectedAccount() != null;
        playBtn.setEnabled(hasAccount && selected != null && !busy.get());
        installBtn.setEnabled(selected != null && !busy.get());
        if (!hasAccount) {
            statusLabel.setText("Добавь аккаунт для запуска, пожалуйста :3");
        }
    }

    public void refreshInstalledMarker() {
        markInstalled(allVersions);
        applyFilter();
    }

    private void markInstalled(List<VersionInfo> versions) {
        try {
            Path gameDir = config.resolveGameDir();
            List<VersionInfo> installed = versionService.getInstalledVersions(gameDir);
            Set<String> installedIds = new HashSet<>();
            Set<String> installedGameVanilla = new HashSet<>();
            for (VersionInfo iv : installed) {
                installedIds.add(iv.getId());
                if (iv.getLoader() == Loader.VANILLA) installedGameVanilla.add(iv.getGameVersion());
            }
            for (VersionInfo v : versions) {
                if (installedIds.contains(v.getId())) { v.setInstalled(true); continue; }
                if (v.getLoader() == Loader.VANILLA && installedGameVanilla.contains(v.getGameVersion())) { v.setInstalled(true); continue; }
                // fabric/quilt installed profiles have different id; mark by presence of any matching installed profile
                if (v.getLoader() == Loader.FABRIC || v.getLoader() == Loader.QUILT) {
                    boolean found = false;
                    for (VersionInfo iv : installed) {
                        if (iv.getLoader() == v.getLoader() && Objects.equals(iv.getGameVersion(), v.getGameVersion())) { found = true; break; }
                    }
                    v.setInstalled(found);
                } else {
                    v.setInstalled(false);
                }
            }
        } catch (Exception ignored) {}
    }

    private Thread bg(String name, Runnable r) {
        Thread t = new Thread(r, name);
        t.setDaemon(true);
        return t;
    }

    private void loadVersionsAsync() {
        if (busy.get()) return;
        setBusy(true, "Загружаю список версий... минутку...");
        log("Загрузка манифестов версий... :3");
        bg("selfmc-version-loader", () -> {
            try {
                List<VersionInfo> vanilla = versionService.loadVanilla(config.isShowSnapshots(), config.isShowOld());
                // load modloader catalogs in parallel-ish (sequential is fine, small)
                versionService.loadFabricSupported();
                versionService.loadQuiltSupported();
                versionService.loadForgeSupported();
                versionService.loadNeoForgeSupported();

                List<VersionInfo> all = new ArrayList<>();
                // Interleave: show vanilla releases. The same tab will also include modloader entries.
                all.addAll(vanilla);
                // add modloader variants
                all.addAll(versionService.buildModloaderList(Loader.FABRIC, config.isShowSnapshots(), config.isShowOld()));
                all.addAll(versionService.buildModloaderList(Loader.QUILT, config.isShowSnapshots(), config.isShowOld()));
                all.addAll(versionService.buildModloaderList(Loader.FORGE, config.isShowSnapshots(), config.isShowOld()));
                all.addAll(versionService.buildModloaderList(Loader.NEOFORGE, config.isShowSnapshots(), config.isShowOld()));

                // Sort: by game version desc roughly, then loader
                all.sort((a, b) -> {
                    int c = compareVersionsDesc(a.getGameVersion(), b.getGameVersion());
                    if (c != 0) return c;
                    return Integer.compare(loaderOrder(a.getLoader()), loaderOrder(b.getLoader()));
                });

                markInstalled(all);

                SwingUtilities.invokeLater(() -> {
                    allVersions = all;
                    applyFilter();
                    restoreSelection();
                    setBusy(false, "Список версий загружен! ^_^");
                    log("Готово! Версий в каталоге: " + all.size());
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Ошибка загрузки >_<");
                    log("Ой, ошибка: " + e.getMessage());
                    // show cached/installed only
                    List<VersionInfo> installed = versionService.getInstalledVersions(config.resolveGameDir());
                    allVersions = new ArrayList<>(installed);
                    applyFilter();
                });
            }
        }).start();
    }

    private void restoreSelection() {
        if (selected != null) return;
        String lastId = config.getLastVersionId();
        String lastLoader = config.getLastVersionLoader();
        if (lastId == null) return;
        for (VersionInfo v : allVersions) {
            if (lastId.equals(v.getId()) && (lastLoader == null || lastLoader.equals(v.getLoader().name()))) {
                selectVersion(v);
                return;
            }
        }
        // fallback by gameVersion
        for (VersionInfo v : allVersions) {
            if (lastId.equals(v.getGameVersion())) { selectVersion(v); return; }
        }
    }

    private int loaderOrder(Loader l) {
        if (l == null) return 0;
        return switch (l) {
            case VANILLA -> 0;
            case FABRIC -> 1;
            case QUILT -> 2;
            case FORGE -> 3;
            case NEOFORGE -> 4;
        };
    }

    private int compareVersionsDesc(String a, String b) {
        if (a == null && b == null) return 0;
        if (a == null) return 1;
        if (b == null) return -1;
        int[] aa = nums(a); int[] bb = nums(b);
        int n = Math.max(aa.length, bb.length);
        for (int i = 0; i < n; i++) {
            int va = i < aa.length ? aa[i] : -1;
            int vb = i < bb.length ? bb[i] : -1;
            if (va != vb) return Integer.compare(vb, va);
        }
        return b.compareTo(a);
    }
    private int[] nums(String s) {
        String[] p = s.split("[^0-9]+");
        List<Integer> out = new ArrayList<>();
        for (String x : p) { if (!x.isEmpty()) try { out.add(Integer.parseInt(x)); } catch (Exception ignored) {} }
        return out.stream().mapToInt(i->i).toArray();
    }

    private void installSelected() {
        if (selected == null || busy.get() || isMinecraftRunning()) return;
        VersionInfo v = selected;
        setBusy(true, "Установка " + v.getDisplayName() + "...");
        log("=== Установка " + v.getDisplayName() + " ===");
        bg("selfmc-install", () -> {
            try {
                installService.ensureVersionInstalled(v, config.resolveGameDir(), this::log);
                markInstalled(allVersions);
                SwingUtilities.invokeLater(() -> {
                    applyFilter();
                    selectVersion(v);
                    setBusy(false, "Установка завершена! Ура!");
                    log("Установка завершена, всё супер: " + v.getDisplayName());
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Ошибка установки >_<");
                    log("Ой, ошибка: " + e.getMessage());
                    JOptionPane.showMessageDialog(this, String.valueOf(e.getMessage()), "Установка :3", JOptionPane.WARNING_MESSAGE);
                });
            }
        }).start();
    }

    private void launchSelected() {
        if (selected == null || busy.get() || isMinecraftRunning()) {
            if (isMinecraftRunning()) {
                JOptionPane.showMessageDialog(this, "Minecraft уже запущен. Дождись закрытия игры или закрой её перед новым запуском :3", "SelfMC", JOptionPane.INFORMATION_MESSAGE);
            }
            return;
        }
        if (config.getSelectedAccount() == null) {
            JOptionPane.showMessageDialog(this, "Сначала добавь и выбери аккаунт во вкладке «Аккаунты», пожалуйста :3", "Нет аккаунта :<", JOptionPane.WARNING_MESSAGE);
            frame.showPage("accounts");
            return;
        }
        VersionInfo v = selected;
        cancelRequested.set(false);
        runningProcess = null;
        setBusy(true, "Подготовка к запуску... ^_^", true);
        log("=== Запуск " + v.getDisplayName() + " ===");
        bg("selfmc-launch", () -> {
            try {
                Path gameDir = config.resolveGameDir();
                // install if needed
                if (!isVersionJsonPresent(v, gameDir)) {
                    log("Версия ещё не установлена, сейчас всё мило установим... :3");
                    installService.ensureVersionInstalled(v, gameDir, this::log);
                }
                if (cancelRequested.get()) throw new InterruptedException("Запуск отменён пользователем.");
                String versionId = resolveInstalledVersionId(v, gameDir);
                if (versionId == null) versionId = v.getId();

                // ensure java
                Path versionJson = gameDir.resolve("versions").resolve(versionId).resolve(versionId + ".json");
                int requiredJava = javaManager.requiredJavaMajor(v.getGameVersion(), versionJson);
                log("Требуется Java: " + requiredJava);
                String javaPath = javaManager.resolveJava(requiredJava, config.getJavaPath());
                if (javaPath == null) {
                    log("Подходящая Java не найдена. Сейчас установим автоматически, не переживай ^_^");
                    javaPath = javaManager.installJava(requiredJava, this::log, p -> {
                        int pct = (int) (p * 100);
                        SwingUtilities.invokeLater(() -> {
                            statusLabel.setText("Скачивание Java: " + pct + "%");
                            progressBar.setVisible(true);
                            progressBar.setIndeterminate(false);
                            progressBar.setValue(pct);
                            progressBar.setString("Скачивание Java: " + pct + "%");
                        });
                    });
                }
                if (cancelRequested.get()) throw new InterruptedException("Запуск отменён пользователем.");
                log("Используется Java: " + javaPath);

                String finalVersionId = versionId;
                String finalJavaPath = javaPath;
                Process process = launchService.launch(config, finalVersionId, finalJavaPath, this::log,
                        (done, total) -> setProgress("Проверка ассетов", done, total),
                        cancelRequested::get);
                runningProcess = process;
                log("Процесс запущен (PID " + process.pid() + "). Всё идёт отлично!");

                final boolean hideLauncher = config.isCloseOnLaunch();
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Minecraft запущен! Удачной игры! :>");
                    if (hideLauncher) {
                        frame.hideForMinecraftLaunch();
                    }
                });

                // drain output in background
                try (var reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String l = line;
                        SwingUtilities.invokeLater(() -> appendLog("[MC] " + l));
                    }
                }
                int code = process.waitFor();
                runningProcess = null;
                SwingUtilities.invokeLater(() -> {
                    if (hideLauncher) {
                        frame.restoreFromMinecraftLaunch();
                    }
                    log("Minecraft завершился с кодом " + code + " ^_^");
                    setBusy(false, "Игра завершена (код " + code + "). С возвращением! ^_^");
                });
            } catch (InterruptedException e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Запуск отменён :3");
                    log("Запуск отменён пользователем.");
                });
            } catch (Exception e) {
                if (cancelRequested.get()) {
                    SwingUtilities.invokeLater(() -> {
                        setBusy(false, "Запуск отменён :3");
                        log("Запуск отменён пользователем.");
                    });
                    return;
                }
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Ошибка запуска >_<");
                    log("Ой, ошибка: " + e.getMessage());
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, String.valueOf(e.getMessage()), "Ошибка запуска >_<", JOptionPane.ERROR_MESSAGE);
                });
            } finally {
                runningProcess = null;
            }
        }).start();
    }

    private boolean isVersionJsonPresent(VersionInfo v, Path gameDir) {
        Path p = gameDir.resolve("versions").resolve(v.getId()).resolve(v.getId() + ".json");
        if (java.nio.file.Files.exists(p)) return true;
        // for modloaders we may have installed with different id; check by scanning
        String resolved = resolveInstalledVersionId(v, gameDir);
        return resolved != null;
    }

    private String resolveInstalledVersionId(VersionInfo v, Path gameDir) {
        Path p = gameDir.resolve("versions").resolve(v.getId()).resolve(v.getId() + ".json");
        if (java.nio.file.Files.exists(p)) return v.getId();
        // try find installed matching loader+gameVersion
        if (v.getLoader() == Loader.VANILLA) {
            Path p2 = gameDir.resolve("versions").resolve(v.getGameVersion()).resolve(v.getGameVersion() + ".json");
            if (java.nio.file.Files.exists(p2)) return v.getGameVersion();
            return null;
        }
        List<VersionInfo> installed = versionService.getInstalledVersions(gameDir);
        for (VersionInfo iv : installed) {
            if (iv.getLoader() == v.getLoader() && Objects.equals(iv.getGameVersion(), v.getGameVersion())) {
                return iv.getId();
            }
        }
        return null;
    }

    private void setBusy(boolean b, String status) {
        setBusy(b, status, false);
    }

    private void setBusy(boolean b, String status, boolean canCancel) {
        busy.set(b);
        statusLabel.setText(status);
        boolean mcRunning = isMinecraftRunning();
        playBtn.setEnabled(!b && !mcRunning && selected != null && config.getSelectedAccount() != null);
        installBtn.setEnabled(!b && !mcRunning && selected != null);
        cancelBtn.setVisible(b && canCancel);
        cancelBtn.setEnabled(b && canCancel);
        playBtn.setText(mcRunning ? "Minecraft уже запущен" : (b ? "Подожди немного... ^_^" : "▶  Играть!"));
        if (!b) {
            cancelRequested.set(false);
            progressBar.setVisible(false);
            progressBar.setValue(0);
            progressBar.setString("");
        }
    }

    private boolean isMinecraftRunning() {
        Process p = runningProcess;
        return p != null && p.isAlive();
    }

    private void cancelCurrent() {
        if (!busy.get()) return;
        cancelRequested.set(true);
        log("Запрошена отмена... :3");
        statusLabel.setText("Отменяем...");
        cancelBtn.setEnabled(false);
        Process p = runningProcess;
        if (p != null && p.isAlive()) {
            p.destroy();
        }
    }

    private void setProgress(String text, int done, int total) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setVisible(true);
            if (total > 0) {
                int pct = (int) Math.max(0, Math.min(100, (done * 100L) / total));
                progressBar.setIndeterminate(false);
                progressBar.setValue(pct);
                progressBar.setString(text + " " + pct + "% (" + done + "/" + total + ")");
            } else {
                progressBar.setIndeterminate(true);
                progressBar.setString(text);
            }
            statusLabel.setText(text);
        });
    }

    private void log(String msg) {
        String line = msg == null ? "" : msg;
        System.out.println("[SelfMC] " + line);
        SwingUtilities.invokeLater(() -> appendLog(line));
    }

    private void appendLog(String line) {
        logArea.append(line + "\n");
        try {
            int maxChars = 120_000;
            int extra = logArea.getDocument().getLength() - maxChars;
            if (extra > 0) {
                // trim a bit more to avoid frequent trims
                int cut = Math.min(logArea.getDocument().getLength(), extra + 20_000);
                logArea.getDocument().remove(0, cut);
            }
        } catch (Exception ignored) { }
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // Small document listener helper
    static class SimpleDocumentListener implements javax.swing.event.DocumentListener {
        private final Runnable r;
        SimpleDocumentListener(Runnable r) { this.r = r; }
        public void insertUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
    }
}
