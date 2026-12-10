package gui.components;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;

/**
 * Centralized SmartHire visual design tokens matching the reference UI and exact color palette.
 */
public final class Theme {

    public static final Color BG_MAIN = Color.decode("#F7F8FA");
    public static final Color BG_CARD = Color.decode("#FFFFFF");
    public static final Color PRIMARY = Color.decode("#5145E5");
    public static final Color PRIMARY_HOVER = Color.decode("#4338CA");
    public static final Color LAVENDER = Color.decode("#EEF0FF");
    public static final Color BAR_MUTED = Color.decode("#DDE3FA");
    public static final Color TEXT_MAIN = Color.decode("#252638");
    public static final Color TEXT_SECONDARY = Color.decode("#777B89");
    public static final Color BORDER = Color.decode("#E5E7EB");
    public static final Color SUCCESS = Color.decode("#16A36A");
    public static final Color SUCCESS_BG = Color.decode("#E6F7F0");
    public static final Color WARNING = Color.decode("#E7A23B");
    public static final Color WARNING_BG = Color.decode("#FEF4E6");
    public static final Color ERROR = Color.decode("#DC5555");
    public static final Color ERROR_BG = Color.decode("#FCECEC");

    private static final String FONT_FAMILY = resolveFontFamily();

    private Theme() {}

    private static String resolveFontFamily() {
        String[] preferred = {"Segoe UI", "Inter", "SF Pro Text", "SansSerif"};
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String p : preferred) {
            for (String a : available) {
                if (a.equalsIgnoreCase(p)) {
                    return a;
                }
            }
        }
        return "SansSerif";
    }

    public static Font font(int size) {
        return new Font(FONT_FAMILY, Font.PLAIN, size);
    }

    public static Font fontBold(int size) {
        return new Font(FONT_FAMILY, Font.BOLD, size);
    }

    public static Font fontItalic(int size) {
        return new Font(FONT_FAMILY, Font.ITALIC, size);
    }

    public static Border roundedInputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(7, 10, 7, 10)
        );
    }

    public static void styleInput(JTextComponent field) {
        field.setFont(font(13));
        field.setForeground(TEXT_MAIN);
        field.setBackground(BG_CARD);
        field.setCaretColor(PRIMARY);
        field.setBorder(roundedInputBorder());
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(font(13));
        area.setForeground(TEXT_MAIN);
        area.setBackground(BG_CARD);
        area.setCaretColor(PRIMARY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(font(13));
        combo.setForeground(TEXT_MAIN);
        combo.setBackground(BG_CARD);
        combo.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        combo.setFocusable(false);
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        scrollPane.getViewport().setBackground(BG_CARD);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
    }

    public static void styleBorderlessScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG_CARD);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
    }

    public static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(fontBold(15));
        label.setForeground(TEXT_MAIN);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(12));
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(fontBold(12));
        label.setForeground(TEXT_MAIN);
        return label;
    }

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String title, String message) {
        return JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                == JOptionPane.YES_OPTION;
    }
}
