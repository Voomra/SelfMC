package selfmc.ui;

import selfmc.model.AppConfig;
import selfmc.service.DownloadService;
import selfmc.service.UpdateService;
import selfmc.service.UpdateService.ReleaseInfo;
import selfmc.service.UpdateService.UpdateCheckResult;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;

public class UpdatesPanel extends JPanel {
    private final AppConfig config;
    private final UpdateService updateService = new UpdateService(new DownloadService());

    private final JLabel status = Theme.label("Нажми «Проверить обновления», пожалуйста", 13f, Theme.MUTED);
    private final JPanel resultPanel = new JPanel();
    private final JCheckBox betaBox = new JCheckBox("Показывать бета-версии (vX.X.X_BETA)");
    private final JProgressBar progress = new JProgressBar(0, 100);

    public UpdatesPanel(AppConfig config) {
        this.config = config;
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(28, 32, 24, 32));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = Theme.title("Обновления", 28f);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = Theme.label("SelfMC проверяет релизы на GitHub и может скачать обновление (.pkg.tar.zst) самостоятельно. Мы стараемся для тебя!", 14f, Theme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title); header.add(Box.createVerticalStrut(6)); header.add(sub);
        header.add(Box.createVerticalStrut(14));

        JPanel topCard = Theme.card();
        topCard.setLayout(new BoxLayout(topCard, BoxLayout.Y_AXIS));
        topCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        topCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        topCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

        JLabel cur = Theme.label("Текущая версия: v" + UpdateService.CURRENT_VERSION + " :3", 15f, Theme.TEXT);
        cur.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel repo = Theme.label("Источник (наш любимый репозиторий): https://github.com/" + UpdateService.REPO + "/releases", 12f, Theme.MUTED);
        repo.setAlignmentX(Component.LEFT_ALIGNMENT);

        betaBox.setOpaque(false);
        betaBox.setForeground(Theme.TEXT);
        betaBox.setFont(Theme.font(13f));
        betaBox.setFocusPainted(false);
        betaBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        betaBox.setSelected(config.isCheckBetaUpdates());
        betaBox.addActionListener(e -> { config.setCheckBetaUpdates(betaBox.isSelected()); config.save(); });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton checkBtn = Theme.primaryButton("Проверить обновления :3");
        checkBtn.addActionListener(e -> checkUpdates());
        JButton openRepo = Theme.secondaryButton("Открыть релизы");
        openRepo.addActionListener(e -> openUrl("https://github.com/" + UpdateService.REPO + "/releases"));
        actions.add(checkBtn);
        actions.add(openRepo);

        topCard.add(cur);
        topCard.add(Box.createVerticalStrut(4));
        topCard.add(repo);
        topCard.add(Box.createVerticalStrut(10));
        topCard.add(betaBox);
        topCard.add(Box.createVerticalStrut(12));
        topCard.add(actions);

        header.add(topCard);
        header.add(Box.createVerticalStrut(10));
        progress.setVisible(false);
        progress.setStringPainted(true);
        progress.setForeground(Theme.ACCENT_2);
        progress.setBackground(Theme.INPUT);
        progress.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER));
        progress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        progress.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(progress);
        header.add(Box.createVerticalStrut(6));
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(status);
        add(header, BorderLayout.NORTH);

        resultPanel.setOpaque(false);
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(16, 0, 0, 0));
        wrap.add(resultPanel, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(wrap);
        Theme.styleScrollPane(sp);
        sp.setBorder(null);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(sp, BorderLayout.CENTER);
    }

    private void checkUpdates() {
        status.setText("Проверяю обновления на GitHub... секундочку...");
        resultPanel.removeAll();
        resultPanel.revalidate(); resultPanel.repaint();
        Thread t = new Thread(() -> {
            UpdateCheckResult r = updateService.check();
            SwingUtilities.invokeLater(() -> renderResult(r));
        }, "selfmc-update-check");
        t.setDaemon(true);
        t.start();
    }

    private void renderResult(UpdateCheckResult r) {
        resultPanel.removeAll();
        ReleaseInfo updateToAnnounce = null;
        ReleaseInfo relevant = null;
        if (r.error != null) {
            status.setText("Ошибка проверки :( " + r.error);
            resultPanel.add(infoBox("Не удалось проверить обновления >_<", r.error + "\n\nПроверьте интернет или откройте страницу релизов вручную.", Theme.DANGER));
        } else {
            status.setText("Проверка завершена! ^_^");
            if (r.latestStable == null && r.latestBeta == null) {
                resultPanel.add(infoBox("Подходящих релизов не найдено :3", "На GitHub нет релизов с файлом .pkg.tar.zst. Когда появится релиз с тегом vX.X.X или vX.X.X_BETA и прикреплённым .pkg.tar.zst, он будет показан здесь.", Theme.MUTED));
            }
            if (r.latestStable != null) {
                resultPanel.add(releaseCard("Стабильная версия", r.latestStable, false));
                resultPanel.add(Box.createVerticalStrut(10));
                relevant = r.latestStable;
                if (UpdateService.isUpdateAvailable(UpdateService.CURRENT_VERSION, r.latestStable.version)) {
                    updateToAnnounce = r.latestStable;
                }
            }
            if (betaBox.isSelected() && r.latestBeta != null) {
                resultPanel.add(releaseCard("Бета-версия", r.latestBeta, true));
                resultPanel.add(Box.createVerticalStrut(10));
                if (relevant == null || UpdateService.compareVersions(r.latestBeta.version, relevant.version) > 0) {
                    relevant = r.latestBeta;
                }
                if (UpdateService.isUpdateAvailable(UpdateService.CURRENT_VERSION, r.latestBeta.version)) {
                    if (updateToAnnounce == null || UpdateService.compareVersions(r.latestBeta.version, updateToAnnounce.version) > 0) {
                        updateToAnnounce = r.latestBeta;
                    }
                }
            }
            if (!betaBox.isSelected()) {
                resultPanel.add(infoBox("Бета-версии скрыты :3", "Включи галочку «Показывать бета-версии», чтобы видеть теги вида vX.X.X_BETA ^_^", Theme.ACCENT));
            }

            if (updateToAnnounce == null && relevant != null) {
                resultPanel.add(Box.createVerticalStrut(10), 0);
                resultPanel.add(infoBox("У вас актуальная версия! ^_^", "Установлена версия v" + UpdateService.CURRENT_VERSION + ", а на GitHub актуальная: " + relevant.displayVersion() + ".", Theme.ACCENT_2));
                status.setText("У вас актуальная версия! ^_^");
            }
        }
        resultPanel.revalidate(); resultPanel.repaint();

        if (updateToAnnounce != null) {
            ReleaseInfo rel = updateToAnnounce;
            boolean beta = rel.prerelease || UpdateService.isBetaTag(rel.tag);
            String msg = "Найден" + (beta ? " бета-релиз" : " стабильный релиз") + " SelfMC: " + rel.displayVersion() + "\n"
                    + "Текущая версия: v" + UpdateService.CURRENT_VERSION + "\n\n"
                    + "Скачать .pkg.tar.zst сейчас?";
            int yn = JOptionPane.showConfirmDialog(this, msg, "Найдено обновление :3", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (yn == JOptionPane.YES_OPTION) {
                downloadRelease(rel);
            }
        }
    }

    private JPanel releaseCard(String label, ReleaseInfo rel, boolean beta) {
        boolean newer = UpdateService.isUpdateAvailable(UpdateService.CURRENT_VERSION, rel.version);
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        JLabel t = Theme.title(label + ": " + rel.displayVersion() + (newer ? "  (доступно обновление! :3)" : "  (у тебя актуальная/новее) ^_^"), 16f);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel meta = Theme.label((beta ? "Pre-release" : "Release") + (rel.publishedAt != null ? " • " + rel.publishedAt : "") + (rel.assetName != null ? " • " + rel.assetName : " • asset .pkg.tar.zst не найден"), 12f, Theme.MUTED);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea body = new JTextArea(rel.body == null || rel.body.isBlank() ? "(без описания, но релиз всё равно хороший!) :3" : rel.body);
        body.setEditable(false); body.setOpaque(false); body.setLineWrap(true); body.setWrapStyleWord(true);
        body.setFont(Theme.font(13f)); body.setForeground(new Color(210, 218, 228));
        body.setBorder(new EmptyBorder(8,0,8,0));
        body.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton download = Theme.primaryButton("Скачать обновление :3");
        download.setEnabled(rel.assetUrl != null && !rel.assetUrl.isBlank());
        download.addActionListener(e -> downloadRelease(rel));
        actions.add(download);

        JButton page = Theme.secondaryButton("Страница релиза ^_^");
        page.setEnabled(rel.htmlUrl != null);
        page.addActionListener(e -> openUrl(rel.htmlUrl));
        actions.add(page);

        card.add(t);
        card.add(Box.createVerticalStrut(4));
        card.add(meta);
        card.add(Box.createVerticalStrut(6));
        card.add(body);
        card.add(actions);
        return card;
    }

    private JPanel infoBox(String title, String text, Color accent) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        JLabel t = Theme.title(title, 15f);
        JTextArea a = new JTextArea(text);
        a.setEditable(false); a.setOpaque(false); a.setLineWrap(true); a.setWrapStyleWord(true);
        a.setFont(Theme.font(13f)); a.setForeground(Theme.MUTED);
        JPanel inner = new JPanel();
        inner.setOpaque(false); inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        t.setAlignmentX(Component.LEFT_ALIGNMENT); a.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(t); inner.add(Box.createVerticalStrut(6)); inner.add(a);
        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private void downloadRelease(ReleaseInfo rel) {
        if (rel.assetUrl == null) return;
        Path target = updateService.defaultDownloadPath(rel.assetName);
        boolean beta = rel.prerelease || UpdateService.isBetaTag(rel.tag);
        progress.setVisible(true);
        progress.setValue(0);
        status.setText("Скачиваю с заботой " + rel.assetName + "...");
        Thread t = new Thread(() -> {
            try {
                new DownloadService().downloadToFile(rel.assetUrl, target, p -> {
                    int pct = (int) Math.round(p * 100);
                    SwingUtilities.invokeLater(() -> { progress.setValue(pct); progress.setString(pct + "%"); });
                });
                SwingUtilities.invokeLater(() -> {
                    progress.setValue(100);
                    progress.setString("100%");
                    status.setText("Обновление скачано! : " + target);
                    showInstallOptions(target, beta);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    progress.setVisible(false);
                    status.setText("Ошибка скачивания >_< " + e.getMessage());
                    JOptionPane.showMessageDialog(this, "Не удалось скачать обновление, прости >_<\n" + e.getMessage(), "Обновление", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "selfmc-update-download");
        t.setDaemon(true);
        t.start();
    }

    private void showInstallOptions(Path pkg, boolean beta) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Файл обновления скачан:\n" + pkg + "\n\nУстановить эту версию сейчас?"
                        + (beta ? "\n\nЭто бета-версия: перед установкой будут два предупреждения." : ""),
                "Установить обновление? :3", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            installWithPacman(pkg, beta);
        } else {
            status.setText("Обновление скачано, но не установлено: " + pkg);
        }
    }

    private void installWithPacman(Path pkg, boolean beta) {
        if (beta) {
            int w1 = JOptionPane.showConfirmDialog(this,
                    "Ты собираешься установить БЕТА-обновление SelfMC.\nБета может содержать баги. Продолжить?",
                    "Бета-предупреждение 1/2", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (w1 != JOptionPane.YES_OPTION) return;
            int w2 = JOptionPane.showConfirmDialog(this,
                    "Точно установить бета-версию?\nЕсли что-то пойдёт не так, можно будет установить стабильный релиз вручную.",
                    "Бета-предупреждение 2/2", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (w2 != JOptionPane.YES_OPTION) return;
        }
        new Thread(() -> {
            try {
                ProcessBuilder pb = new ProcessBuilder("pkexec", "pacman", "-U", "--noconfirm", pkg.toAbsolutePath().toString());
                pb.redirectErrorStream(true);
                Process p = pb.start();
                String out = new String(p.getInputStream().readAllBytes());
                int code = p.waitFor();
                SwingUtilities.invokeLater(() -> {
                    if (code == 0) {
                        JOptionPane.showMessageDialog(this, "Обновление установлено! Перезапусти SelfMC, пожалуйста ^_^", "Обновление", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Установка не завершена (код " + code + ").\n\n" + tail(out) +
                                "\n\nМожно установить вручную:\nsudo pacman -U \"" + pkg + "\"", "Обновление", JOptionPane.WARNING_MESSAGE);
                    }
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                        "Не удалось запустить pkexec/pacman :( " + e.getMessage() + "\n\nУстановите вручную:\nsudo pacman -U \"" + pkg + "\"",
                        "Обновление", JOptionPane.WARNING_MESSAGE));
            }
        }, "selfmc-update-install").start();
    }

    private String tail(String s) {
        if (s == null) return "";
        if (s.length() <= 800) return s;
        return s.substring(s.length() - 800);
    }

    private void openUrl(String url) {
        if (url == null) return;
        try {
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(new java.net.URI(url));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Не удалось открыть ссылку, прости >_<\n" + url);
        }
    }
}
