package gui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Clean SmartHire table matching the screenshot's borderless horizontal-divider style,
 * including reusable pill renderers for skills and status badges.
 */
public class StyledTable extends JTable {

    public StyledTable(TableModel model) {
        super(model);
        setFont(Theme.font(13));
        setForeground(Theme.TEXT_MAIN);
        setBackground(Theme.BG_CARD);
        setRowHeight(42);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(Theme.BORDER);
        setIntercellSpacing(new Dimension(0, 1));
        setSelectionBackground(Theme.LAVENDER);
        setSelectionForeground(Theme.TEXT_MAIN);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFillsViewportHeight(true);

        JTableHeader header = getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(Theme.BG_CARD);
        header.setForeground(Theme.TEXT_SECONDARY);
        header.setFont(Theme.font(12));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(Theme.BG_CARD);
                lbl.setForeground(Theme.TEXT_SECONDARY);
                lbl.setFont(Theme.font(12));
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        };
        header.setDefaultRenderer(headerRenderer);

        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                lbl.setFont(Theme.font(13));
                lbl.setBackground(isSelected ? Theme.LAVENDER : Theme.BG_CARD);
                lbl.setForeground(Theme.TEXT_MAIN);
                return lbl;
            }
        });
    }

    /**
     * Renders comma-separated skills as soft lavender rounded chips (matching "Top skills" in reference).
     */
    public static class SkillChipsRenderer extends DefaultTableCellRenderer {
        private final int maxChips;

        public SkillChipsRenderer(int maxChips) {
            this.maxChips = maxChips;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 8));
            panel.setBackground(isSelected ? Theme.LAVENDER : Theme.BG_CARD);

            String raw = value == null ? "" : value.toString();
            String[] parts = raw.split(",");
            int count = 0;
            for (String p : parts) {
                String trimmed = p.trim();
                if (trimmed.isEmpty()) continue;
                if (count >= maxChips) {
                    int remaining = countRemaining(parts, count);
                    if (remaining > 0) {
                        panel.add(createChip("+" + remaining, Theme.BG_MAIN, Theme.TEXT_SECONDARY));
                    }
                    break;
                }
                panel.add(createChip(trimmed, isSelected ? Color.WHITE : Theme.LAVENDER, Theme.PRIMARY));
                count++;
            }
            if (count == 0) {
                JLabel none = new JLabel("-");
                none.setFont(Theme.font(12));
                none.setForeground(Theme.TEXT_SECONDARY);
                panel.add(none);
            }
            return panel;
        }

        private int countRemaining(String[] parts, int shown) {
            int nonEmpty = 0;
            for (String p : parts) {
                if (!p.trim().isEmpty()) nonEmpty++;
            }
            return Math.max(0, nonEmpty - shown);
        }

        private JComponent createChip(String text, Color bg, Color fg) {
            JLabel chip = new JLabel(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(bg);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            chip.setFont(Theme.font(11));
            chip.setForeground(fg);
            chip.setOpaque(false);
            chip.setBorder(new EmptyBorder(3, 8, 3, 8));
            return chip;
        }
    }

    /**
     * Renders status / match tier as a semantic colored pill badge.
     */
    public static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 9));
            wrapper.setBackground(isSelected ? Theme.LAVENDER : Theme.BG_CARD);

            String text = value == null ? "New" : value.toString();
            String lower = text.toLowerCase();

            Color bg = Theme.LAVENDER;
            Color fg = Theme.PRIMARY;
            if (lower.contains("shortlisted") || lower.contains("strong") || lower.contains("good")) {
                bg = Theme.SUCCESS_BG;
                fg = Theme.SUCCESS;
            } else if (lower.contains("moderate") || lower.contains("review") || lower.contains("pending")) {
                bg = Theme.WARNING_BG;
                fg = Theme.WARNING.darker();
            } else if (lower.contains("low") || lower.contains("reject")) {
                bg = Theme.ERROR_BG;
                fg = Theme.ERROR;
            }

            final Color badgeBg = bg;
            JLabel badge = new JLabel(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(badgeBg);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            badge.setFont(Theme.fontBold(11));
            badge.setForeground(fg);
            badge.setOpaque(false);
            badge.setBorder(new EmptyBorder(3, 9, 3, 9));
            wrapper.add(badge);
            return wrapper;
        }
    }
}
