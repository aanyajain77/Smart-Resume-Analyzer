package gui.components;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Centralized SmartHire visual design tokens and modern Swing styling helpers.
 */
public final class Theme {

    public static final Color BG_MAIN = Color.decode("#F7F8FA");
    public static final Color BG_SUBTLE = Color.decode("#F1F3F9");
    public static final Color BG_CARD = Color.decode("#FFFFFF");
    public static final Color BG_ROW_HOVER = Color.decode("#F8F9FE");
    public static final Color PRIMARY = Color.decode("#5145E5");
    public static final Color PRIMARY_LIGHT = Color.decode("#7C6FF6");
    public static final Color PRIMARY_HOVER = Color.decode("#4338CA");
    public static final Color LAVENDER = Color.decode("#EEF0FF");
    public static final Color BAR_MUTED = Color.decode("#DDE3FA");
    public static final Color TEXT_MAIN = Color.decode("#1E2030");
    public static final Color TEXT_SECONDARY = Color.decode("#6E7385");
    public static final Color BORDER = Color.decode("#E5E7EB");
    public static final Color BORDER_FOCUS = Color.decode("#C7D2FE");
    public static final Color SUCCESS = Color.decode("#16A36A");
    public static final Color SUCCESS_BG = Color.decode("#E6F7F0");
    public static final Color WARNING = Color.decode("#D98A1A");
    public static final Color WARNING_BG = Color.decode("#FEF4E6");
    public static final Color ERROR = Color.decode("#DC5555");
    public static final Color ERROR_BG = Color.decode("#FCECEC");
    public static final Color INFO = Color.decode("#2563EB");
    public static final Color INFO_BG = Color.decode("#EFF6FF");

    private static final String FONT_FAMILY = resolveFontFamily();

    private Theme() {}

    private static String resolveFontFamily() {
        String[] preferred = {"Segoe UI Variable", "Segoe UI", "Inter", "SF Pro Text", "SansSerif"};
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

    public static void installDefaults() {
        UIManager.put("ToolTip.background", TEXT_MAIN);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", new EmptyBorder(5, 9, 5, 9));
        UIManager.put("ToolTip.font", font(12));
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("Panel.background", BG_CARD);
        UIManager.put("OptionPane.messageFont", font(13));
        UIManager.put("OptionPane.buttonFont", fontBold(12));
        UIManager.put("ComboBox.selectionBackground", LAVENDER);
        UIManager.put("ComboBox.selectionForeground", PRIMARY);
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(BORDER, 1));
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

    @SuppressWarnings("unchecked")
    public static <T> void styleCombo(JComboBox<T> combo) {
        combo.setFont(font(13));
        combo.setForeground(TEXT_MAIN);
        combo.setBackground(BG_CARD);
        combo.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        combo.setFocusable(false);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(font(13));
                lbl.setBorder(new EmptyBorder(5, 10, 5, 10));
                if (isSelected) {
                    lbl.setBackground(LAVENDER);
                    lbl.setForeground(PRIMARY);
                } else {
                    lbl.setBackground(BG_CARD);
                    lbl.setForeground(TEXT_MAIN);
                }
                return lbl;
            }
        });
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        scrollPane.getViewport().setBackground(BG_CARD);
        applySlimScrollBars(scrollPane);
    }

    public static void styleBorderlessScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG_CARD);
        applySlimScrollBars(scrollPane);
    }

    public static void applySlimScrollBars(JScrollPane scrollPane) {
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
        scrollPane.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        scrollPane.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
    }

    private static class SlimScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = Color.decode("#CBD5E1");
            this.thumbHighlightColor = Color.decode("#94A3B8");
            this.trackColor = BG_CARD;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(c.getParent() != null ? c.getParent().getBackground() : BG_CARD);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() || isDragging ? Color.decode("#94A3B8") : Color.decode("#CBD5E1"));
            int pad = 1;
            g2.fill(new RoundRectangle2D.Float(
                    thumbBounds.x + pad, thumbBounds.y + pad,
                    Math.max(4, thumbBounds.width - pad * 2),
                    Math.max(4, thumbBounds.height - pad * 2),
                    6, 6));
            g2.dispose();
        }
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

    public static JLabel pillBadge(String text, Color bg, Color fg) {
        JLabel badge = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(fontBold(11));
        badge.setForeground(fg);
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        return badge;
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
