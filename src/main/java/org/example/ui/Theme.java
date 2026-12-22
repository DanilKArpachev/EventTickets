package org.example.ui;

import org.example.model.EventType;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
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
    public static final Color SELECTED = new Color(0x2563C9);
    public static final Color TAKEN = new Color(0xC9CBD1);

    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM, HH:mm", Locale.of("ru"));

    private Theme() {}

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
