package selfmc.ui;

import selfmc.model.AppConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

public class SettingsPanel extends JPanel {
    private final AppConfig config;
    private final Runnable onChange;

    private final JTextField javaPathField = Theme.textField();
    private final JTextField gameDirField = Theme.textField();
    private final JSpinner memorySpinner = new JSpinner(new SpinnerNumberModel(2048, 512, 32768, 256));
    private final JCheckBox snapshotsBox = new JCheckBox("Показывать снапшоты (для смелых!) :D");
    private final JCheckBox oldBox = new JCheckBox("Показывать старые версии (alpha/beta)");
    private final JCheckBox closeBox = new JCheckBox("Закрывать лаунчер при запуске игры (и открыть обратно после выхода)");

    private javax.swing.Timer themeRefreshTimer;

    public SettingsPanel(AppConfig config, Runnable onChange) {
        this.config = config;
        this.onChange = onChange;
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(28, 32, 24, 32));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = Theme.title("Настройки", 28f);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = Theme.label("Настрой SelfMC под себя, как тебе уютнее. Мы уважаем твои предпочтения.", 14f, Theme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(sub);
        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(20, 0, 0, 0));

        form.add(section("Папка игры"));
        form.add(Box.createVerticalStrut(8));
        form.add(rowWithBrowse(gameDirField, "Папка с версиями, ассетами и библиотеками Minecraft. Выбирай, где тебе удобнее ^_^", true));
        form.add(Box.createVerticalStrut(18));

        form.add(section("Java ^_^"));
        form.add(Box.createVerticalStrut(8));
        form.add(rowWithBrowse(javaPathField, "Оставь пустым для автоопределения/автоустановки Java — мы всё сделаем сами", false));
        form.add(Box.createVerticalStrut(18));

        form.add(section("Память (RAM) :3"));
        form.add(Box.createVerticalStrut(8));
        styleSpinner(memorySpinner);
        JPanel memRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        memRow.setOpaque(false);
        memRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        memRow.add(memorySpinner);
        memRow.add(Theme.label("МБ (рекомендуется 2048-4096) ^_^", 13f, Theme.MUTED));
        form.add(memRow);
        form.add(Box.createVerticalStrut(18));

        form.add(section("Каталог версий ^_^"));
        form.add(Box.createVerticalStrut(8));
        styleCheck(snapshotsBox);
        styleCheck(oldBox);
        styleCheck(closeBox);
        snapshotsBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        oldBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        closeBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(snapshotsBox);
        form.add(Box.createVerticalStrut(6));
        form.add(oldBox);
        form.add(Box.createVerticalStrut(6));
        form.add(closeBox);

        form.add(Box.createVerticalStrut(18));

        form.add(section("Тема оформления :3"));
        form.add(Box.createVerticalStrut(8));
        form.add(Theme.label("Выбери одну из 6 тем. Переключение анимированное и красивое! ^_^", 12f, Theme.MUTED));
        form.add(Box.createVerticalStrut(10));
        JPanel themes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        themes.setOpaque(false);
        themes.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Theme.ThemeProfile p : Theme.THEMES) {
            themes.add(themeCard(p));
        }
        form.add(themes);

        form.add(Box.createVerticalStrut(24));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton save = Theme.primaryButton("Сохранить настройки :3");
        save.addActionListener(e -> save());
        JButton reset = Theme.secondaryButton("Сбросить Java/папку");
        reset.addActionListener(e -> {
            javaPathField.setText("");
            gameDirField.setText("");
            memorySpinner.setValue(2048);
            save();
        });
        JButton openDir = Theme.secondaryButton("Открыть папку игры ^_^");
        openDir.addActionListener(e -> openGameDir());
        actions.add(save);
        actions.add(reset);
        actions.add(openDir);
        form.add(actions);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(form, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(wrap);
        Theme.styleScrollPane(sp);
        sp.setBorder(null);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(sp, BorderLayout.CENTER);

        refresh();
    }

    private JLabel section(String text) {
        JLabel l = Theme.title(text, 16f);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel rowWithBrowse(JTextField field, String hint, boolean directory) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        row.add(field, BorderLayout.CENTER);
        JButton browse = Theme.secondaryButton("Обзор ^_^");
        browse.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileSelectionMode(directory ? JFileChooser.DIRECTORIES_ONLY : JFileChooser.FILES_ONLY);
            String cur = field.getText();
            if (cur != null && !cur.isBlank()) fc.setCurrentDirectory(new File(cur.trim()));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                field.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });
        row.add(browse, BorderLayout.EAST);

        JLabel hintLabel = Theme.label(hint, 12f, Theme.MUTED);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(row);
        p.add(Box.createVerticalStrut(4));
        p.add(hintLabel);
        return p;
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.setFont(Theme.font(14f));
        spinner.setPreferredSize(new Dimension(140, 40));
        spinner.setMaximumSize(new Dimension(140, 40));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor de) {
            de.getTextField().setBackground(Theme.INPUT);
            de.getTextField().setForeground(Theme.TEXT);
            de.getTextField().setCaretColor(Theme.TEXT);
            de.getTextField().setBorder(new EmptyBorder(6, 8, 6, 8));
        }
        spinner.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER));
    }

    private void styleCheck(JCheckBox cb) {
        cb.setOpaque(false);
        cb.setForeground(Theme.TEXT);
        cb.setFont(Theme.font(14f));
        cb.setFocusPainted(false);
    }

    private JPanel themeCard(Theme.ThemeProfile p) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sel = p.id.equals(Theme.currentThemeId);
                g2.setColor(sel ? Theme.SIDEBAR_ACTIVE : Theme.CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(sel ? p.accent : Theme.CARD_BORDER);
                g2.setStroke(new BasicStroke(sel ? 2f : 1f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 16, 16);
                // preview swatches
                int x = 14, y = 14;
                g2.setColor(p.bg); g2.fillRoundRect(x, y, 34, 34, 8, 8);
                g2.setColor(p.accent); g2.fillRoundRect(x+40, y, 18, 34, 8, 8);
                g2.setColor(p.accent2); g2.fillRoundRect(x+62, y, 18, 34, 8, 8);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(190, 110));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setBorder(new EmptyBorder(56, 14, 10, 14));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(p.name);
        name.setFont(Theme.bold(13f));
        name.setForeground(Theme.TEXT);
        JLabel desc = new JLabel("<html><span style='font-size:10px'>" + p.description + "</span></html>");
        desc.setFont(Theme.font(11f));
        desc.setForeground(Theme.MUTED);
        text.add(name);
        text.add(Box.createVerticalStrut(3));
        text.add(desc);
        card.add(text, BorderLayout.CENTER);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                config.setThemeId(p.id);
                config.save();
                JRootPane root = SwingUtilities.getRootPane(SettingsPanel.this);
                Theme.animateTo(p, root);
                // refresh UIManager basics (single delayed refresh)
                if (themeRefreshTimer != null && themeRefreshTimer.isRunning()) themeRefreshTimer.stop();
                themeRefreshTimer = new javax.swing.Timer(450, ev -> {
                    onChange.run();
                    if (root != null) SwingUtilities.updateComponentTreeUI(root);
                    ((javax.swing.Timer)ev.getSource()).stop();
                });
                themeRefreshTimer.setRepeats(false);
                themeRefreshTimer.start();
                repaint();
                if (card.getParent() != null) card.getParent().repaint();
            }
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { card.setBorder(new EmptyBorder(54, 14, 12, 14)); card.repaint(); }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { card.setBorder(new EmptyBorder(56, 14, 10, 14)); card.repaint(); }
        });
        return card;
    }

    public void refresh() {
        javaPathField.setText(config.getJavaPath() == null ? "" : config.getJavaPath());
        gameDirField.setText(config.getGameDir() == null ? "" : config.getGameDir());
        memorySpinner.setValue(config.getMemoryMb());
        snapshotsBox.setSelected(config.isShowSnapshots());
        oldBox.setSelected(config.isShowOld());
        closeBox.setSelected(config.isCloseOnLaunch());
    }

    private void save() {
        config.setJavaPath(emptyToNull(javaPathField.getText()));
        config.setGameDir(emptyToNull(gameDirField.getText()));
        config.setMemoryMb((Integer) memorySpinner.getValue());
        config.setShowSnapshots(snapshotsBox.isSelected());
        config.setShowOld(oldBox.isSelected());
        config.setCloseOnLaunch(closeBox.isSelected());
        config.save();
        onChange.run();
        JOptionPane.showMessageDialog(this, "Настройки сохранены! Спасибо, что настраиваешь всё под себя ^_^", "SelfMC", JOptionPane.INFORMATION_MESSAGE);
    }

    private void openGameDir() {
        try {
            File dir = config.resolveGameDir().toFile();
            dir.mkdirs();
            Desktop.getDesktop().open(dir);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Не удалось открыть папку, прости >_< " + e.getMessage());
        }
    }

    private String emptyToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
