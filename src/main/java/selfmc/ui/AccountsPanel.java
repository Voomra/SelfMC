package selfmc.ui;

import selfmc.model.Account;
import selfmc.model.AppConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AccountsPanel extends JPanel {
    private final AppConfig config;
    private final Runnable onChange;
    private final JPanel listPanel = new JPanel();

    public AccountsPanel(AppConfig config, Runnable onChange) {
        this.config = config;
        this.onChange = onChange;
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(28, 32, 24, 32));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = Theme.title("Аккаунты", 28f);
        JLabel sub = Theme.label("Управляй своими профилями для запуска игры. Можно добавить несколько аккаунтов — как тебе удобно", 14f, Theme.MUTED);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);
        titles.add(Box.createVerticalStrut(6));
        titles.add(sub);
        header.add(titles, BorderLayout.CENTER);

        JButton addBtn = Theme.primaryButton("+ Добавить оффлайн");
        addBtn.addActionListener(e -> showAddDialog());
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(addBtn);
        header.add(btnWrap, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        JPanel listWrap = new JPanel(new BorderLayout());
        listWrap.setOpaque(false);
        listWrap.setBorder(new EmptyBorder(20, 0, 0, 0));
        listWrap.add(listPanel, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(listWrap);
        Theme.styleScrollPane(sp);
        sp.setBorder(null);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(sp, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        listPanel.removeAll();
        if (config.getAccounts().isEmpty()) {
            JPanel empty = Theme.card();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setBorder(new EmptyBorder(30, 28, 30, 28));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
            JLabel icon = Theme.label("👤", 28f, Theme.MUTED);
            icon.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel t = Theme.title("Аккаунтов пока нет (пока) :>", 18f);
            t.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel s = Theme.label("Создай оффлайн-аккаунт, чтобы начать играть. Ник можно выбрать любой — мы уважаем твой стиль", 14f, Theme.MUTED);
            s.setAlignmentX(Component.LEFT_ALIGNMENT);
            empty.add(icon);
            empty.add(Box.createVerticalStrut(10));
            empty.add(t);
            empty.add(Box.createVerticalStrut(6));
            empty.add(s);
            listPanel.add(empty);
        } else {
            for (Account a : config.getAccounts()) {
                listPanel.add(accountRow(a));
                listPanel.add(Box.createVerticalStrut(10));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel accountRow(Account a) {
        boolean selected = a.getId() != null && a.getId().equals(config.getSelectedAccountId());
        JPanel row = new JPanel(new BorderLayout(14, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(selected ? new Color(45, 52, 78) : Theme.CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(selected ? Theme.ACCENT : Theme.CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.dispose();
            }
        };
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(16, 18, 16, 18));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        // avatar
        String uname = (a.getUsername() == null || a.getUsername().isBlank()) ? "?" : a.getUsername().trim();
        String initial = uname.substring(0, 1).toUpperCase();
        JLabel avatar = new JLabel(initial, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(124, 108, 240, 60));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setOpaque(false);
        avatar.setForeground(Theme.ACCENT);
        avatar.setFont(Theme.bold(18f));
        avatar.setPreferredSize(new Dimension(44, 44));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel name = Theme.title(a.getUsername(), 16f);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        String details = a.getTypeLabel() + " • UUID: " + shortUuid(a.getUuid());
        if (selected) details += "  •  Активный";
        JLabel meta = Theme.label(details, 12f, selected ? new Color(180, 210, 255) : Theme.MUTED);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(name);
        info.add(Box.createVerticalStrut(4));
        info.add(meta);

        JPanel left = new JPanel(new BorderLayout(14, 0));
        left.setOpaque(false);
        left.add(avatar, BorderLayout.WEST);
        left.add(info, BorderLayout.CENTER);
        row.add(left, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        if (!selected) {
            JButton select = Theme.secondaryButton("Выбрать :3");
            select.addActionListener(e -> {
                config.selectAccount(a.getId());
                refresh();
                onChange.run();
            });
            actions.add(select);
        } else {
            JLabel active = Theme.label("Выбран ^_^", 13f, Theme.ACCENT_2);
            active.setBorder(new EmptyBorder(10, 10, 10, 10));
            actions.add(active);
        }
        JButton delete = Theme.dangerButton("Удалить");
        delete.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Удалить аккаунт \"" + a.getUsername() + "\"?",
                    "Подтверждение :3", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                config.removeAccount(a.getId());
                refresh();
                onChange.run();
            }
        });
        actions.add(delete);
        row.add(actions, BorderLayout.EAST);

        return row;
    }

    private String shortUuid(String uuid) {
        if (uuid == null) return "-";
        String u = uuid.replace("-", "");
        if (u.length() <= 12) return u;
        return u.substring(0, 8) + "..." + u.substring(u.length() - 4);
    }

    private void showAddDialog() {
        JTextField nameField = Theme.textField();
        nameField.setColumns(20);

        JPanel panel = new JPanel();
        panel.setBackground(Theme.CARD);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel lbl = Theme.label("Никнейм (3-16 символов, латиница/цифры/_). Выбери что-нибудь классное! ^_^", 13f, Theme.TEXT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(8));
        panel.add(nameField);

        int res = JOptionPane.showConfirmDialog(this, panel, "Новый оффлайн-аккаунт :3",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            if (!name.matches("[A-Za-z0-9_]{3,16}")) {
                JOptionPane.showMessageDialog(this,
                        "Ой, ник должен содержать 3-16 символов: латиницу, цифры или подчёркивание. Попробуй ещё раз, у тебя получится! :3",
                        "Некорректный ник :P", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // check duplicate
            for (Account a : config.getAccounts()) {
                if (a.getUsername().equalsIgnoreCase(name)) {
                    JOptionPane.showMessageDialog(this, "Аккаунт с таким ником уже есть. Давай выберем другой, ты креативный! ^_^", "Дубликат :3", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            config.addAccount(Account.offline(name));
            refresh();
            onChange.run();
        }
    }
}
