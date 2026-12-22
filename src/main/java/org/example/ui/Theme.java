package org.example.ui;

import com.formdev.flatlaf.FlatLightLaf;
import org.example.model.EventType;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Единый стиль: цвета, шрифты, кнопки, форматы дат и цен, сообщения. */
public final class Theme {

    public static final Color BACKGROUND = new Color(0xF6F5F2);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(0xDEDBD4);
    public static final Color INK = new Color(0x1E2230);
    public static final Color MUTED = new Color(0x646A78);
    public static final Color ACCENT = new Color(0xD9412B);
    public static final Color FREE = new Color(0x2F9E6B);
    public static final Color PREMIUM = new Color(0x1E6E4A);   // более тёмный оттенок зелёного для мест с наценкой
    public static final Color SELECTED = new Color(0x2563C9);
    public static final Color TAKEN = new Color(0xC9CBD1);

    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM, HH:mm", Locale.of("ru"));

    private Theme() {}

    /** Ставит FlatLightLaf и наши настройки UIManager. Вызывать ОДИН раз, до создания любых окон. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            System.err.println("FlatLaf не загрузился, используется стандартный L&F: " + e.getMessage());
        }
        // Шрифт по умолчанию для всех компонентов (кроме тех, кому мы явно задаём свой)
        UIManager.put("defaultFont", font(14, false));
        // Общая палитра
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", INK);
        // Акцент (focus, radio, checkbox, слайдеры)
        UIManager.put("Component.focusColor", ACCENT);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 1);
        UIManager.put("Component.borderColor", BORDER);
        // Скругления, чтобы всё поле/кнопка/комбобокс были в одном стиле
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        // Тонкая, скруглённая полоса прокрутки
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 10);
        UIManager.put("ScrollBar.trackArc", 10);
        UIManager.put("ScrollBar.showButtons", false);
        UIManager.put("ScrollBar.track", BACKGROUND);
        UIManager.put("ScrollBar.thumb", new Color(0xC9CBD1));
        // Таблицы: хорошо видны на проекторе
        UIManager.put("Table.rowHeight", 32);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.alternateRowColor", new Color(0xFBFAF7));
        UIManager.put("Table.selectionBackground", new Color(0xE7EEFB));
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("TableHeader.background", SURFACE);
        UIManager.put("TableHeader.foreground", INK);
        UIManager.put("TableHeader.separatorColor", BORDER);
        UIManager.put("TableHeader.height", 36);
        UIManager.put("TableHeader.font", font(13, true));
    }

    public static Font font(int size, boolean bold) {
        return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size);
    }

    public static Color colorOf(EventType type) {
        return switch (type) {
            case CONCERT -> new Color(0x23436E);
            case STANDUP -> new Color(0xA85A12);
            case FESTIVAL -> new Color(0x1F6F5C);
        };
    }

    public static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, bold));
        label.setForeground(color);
        return label;
    }

    public static JButton primary(String text) { return new FlatButton(text, ACCENT, Color.WHITE); }

    public static JButton secondary(String text) { return new FlatButton(text, new Color(0xE9E6DF), INK); }

    public static JTextField field(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(font(14, false));
        field.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(6, 8, 6, 8)));
        return field;
    }

    public static <T> JComboBox<T> combo() {
        JComboBox<T> box = new JComboBox<>();
        box.setFont(font(14, false));
        box.setBackground(SURFACE);
        return box;
    }

    /** Заголовок страницы или секции — крупный жирный текст. */
    public static JLabel heading(String text) { return label(text, 20, true, INK); }

    /** Крупная подсказка «пусто» по центру — используется поверх таблицы, когда нечего показать. */
    public static JPanel emptyBox(String text) {
        JLabel label = label(text, 14, false, MUTED);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(SURFACE);
        box.setBorder(new LineBorder(BORDER));
        box.add(label);
        return box;
    }

    /** Единая настройка таблицы (стрижка строк, одиночный выбор) и обёртка в скролл с рамкой. */
    public static JScrollPane scrollTable(JTable table) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER));
        return scroll;
    }

    /** Рендерер колонки статуса билета: «Действует» зелёным, «Возвращён» приглушённым. */
    public static TableCellRenderer ticketStatusRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setFont(font(13, true));
                boolean active = "Действует".equals(value);
                setForeground(isSelected ? INK : (active ? FREE : MUTED));
                return this;
            }
        };
    }

    /** 9000 → «9 000 ₸» */
    public static String money(BigDecimal amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setGroupingSeparator(' ');
        return new DecimalFormat("#,##0", symbols).format(amount) + " ₸";
    }

    /** Ошибки проверки показываем как есть, ошибки базы — с пояснением. */
    public static void showError(Component parent, Exception e) {
        String text = e instanceof SQLException ? "Ошибка базы данных:\n" + e.getMessage() : e.getMessage();
        JOptionPane.showMessageDialog(parent, text, "Не получилось", JOptionPane.WARNING_MESSAGE);
    }

    /** Кнопка со скруглением: сама рисует фон, поэтому одинаково выглядит на любой системе. */
    public static class FlatButton extends JButton {
        private Color fill;

        public FlatButton(String text, Color fill, Color textColor) {
            super(text);
            this.fill = fill;
            setForeground(textColor);
            setFont(font(14, true));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(9, 16, 9, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        public void setFill(Color fill) {
            this.fill = fill;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(!isEnabled() ? TAKEN : getModel().isRollover() ? fill.darker() : fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            if (isFocusOwner()) {
                g2.setColor(INK);
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
