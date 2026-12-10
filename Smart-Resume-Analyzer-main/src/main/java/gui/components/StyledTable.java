package gui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;

/**
 * Clean SmartHire table with row hover highlights, horizontal dividers,
 * and reusable pill renderers for skills, ranks, and status badges.
 */
public class StyledTable extends JTable {

    private int hoveredRow = -1;

    public StyledTable(TableModel model) {
        super(model);
        setFont(Theme.font(13));
        setForeground(Theme.TEXT_MAIN);
        setBackground(Theme.BG_CARD);
        setRowHeight(46);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(Theme.BORDER);
        setIntercellSpacing(new Dimension(0, 1));
        setSelectionBackground(Theme.LAVENDER);
        setSelectionForeground(Theme.TEXT_MAIN);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFillsViewportHeight(true);

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = rowAtPoint(e.getPoint());
                if (r != hoveredRow) {
                    hoveredRow = r;
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredRow != -1) {
                    hoveredRow = -1;
                    repaint();
                }
            }
        });

        JTableHeader header = getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(Theme.BG_CARD);
        header.setForeground(Theme.TEXT_SECONDARY);
        header.setFont(Theme.fontBold(12));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(Theme.BG_MAIN);
                lbl.setForeground(Theme.TEXT_SECONDARY);
                lbl.setFont(Theme.fontBold(12));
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
                lbl.setFont(column == 1 ? Theme.fontBold(13) : Theme.font(13));
                lbl.setBackground(rowBackground(table, isSelected, row));
                lbl.setForeground(Theme.TEXT_MAIN);
                return lbl;
            }
        });
    }

    public int getHoveredRow() {
        return hoveredRow;
    }

    public static Color rowBackground(JTable table, boolean isSelected, int row) {
        if (isSelected) return Theme.LAVENDER;
        if (table instanceof StyledTable st && st.getHoveredRow() == row) {
            return Theme.BG_ROW_HOVER;
        }
        return Theme.BG_CARD;
    }

    /**
     * Renders comma-separated skills as soft lavender rounded chips.
     */
    public static class SkillChipsRenderer extends DefaultTableCellRenderer {
        private final int maxChips;

        public SkillChipsRenderer(int maxChips) {
            this.maxChips = maxChips;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
            panel.setBorder(new EmptyBorder(0, 8, 0, 8));
            panel.setBackground(rowBackground(table, isSelected, row));

            String raw = value == null ? "" : value.toString();
            String[] parts = raw.split(",");
            int colW = column >= 0 && column < table.getColumnModel().getColumnCount()
                    ? table.getColumnModel().getColumn(column).getWidth()
                    : 240;
            int usedW = 16;
            int count = 0;
            for (String p : parts) {
                String trimmed = p.trim();
                if (trimmed.isEmpty()) continue;
                JComponent chip = createChip(trimmed, isSelected ? Color.WHITE : Theme.LAVENDER, Theme.PRIMARY);
                int chipW = chip.getPreferredSize().width + 5;
                if (count >= maxChips || (count > 0 && usedW + chipW + 36 > colW)) {
                    int remaining = countRemaining(parts, count);
                    if (remaining > 0) {
                        panel.add(createChip("+" + remaining, Theme.BG_SUBTLE, Theme.TEXT_SECONDARY));
                    }
                    break;
                }
                panel.add(chip);
                panel.add(Box.createHorizontalStrut(5));
                usedW += chipW;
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
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 11));
            wrapper.setBackground(rowBackground(table, isSelected, row));

            String text = value == null ? "New" : value.toString();
            String lower = text.toLowerCase();

            Color bg = Theme.LAVENDER;
            Color fg = Theme.PRIMARY;
            if (lower.contains("shortlisted") || lower.contains("strong") || lower.contains("good") || lower.equals("valid")) {
                bg = Theme.SUCCESS_BG;
                fg = Theme.SUCCESS;
            } else if (lower.contains("moderate") || lower.contains("review") || lower.contains("pending") || lower.equals("duplicate")) {
                bg = Theme.WARNING_BG;
                fg = Theme.WARNING.darker();
            } else if (lower.contains("low") || lower.contains("reject") || lower.startsWith("invalid")) {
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

    /**
     * Renders leaderboard rank (#1, #2, #3...) with podium-tinted badges.
     */
    public static class RankBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 11));
            wrapper.setBackground(rowBackground(table, isSelected, row));

            String text = value == null ? "" : value.toString();
            Color bg = Theme.BG_SUBTLE;
            Color fg = Theme.TEXT_SECONDARY;
            if ("#1".equals(text)) {
                bg = Color.decode("#FEF3C7");
                fg = Color.decode("#B45309");
            } else if ("#2".equals(text)) {
                bg = Theme.LAVENDER;
                fg = Theme.PRIMARY;
            } else if ("#3".equals(text)) {
                bg = Theme.SUCCESS_BG;
                fg = Theme.SUCCESS;
            }

            final Color badgeBg = bg;
            JLabel badge = new JLabel(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(badgeBg);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 9, 9));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            badge.setFont(Theme.fontBold(11));
            badge.setForeground(fg);
            badge.setOpaque(false);
            badge.setBorder(new EmptyBorder(3, 8, 3, 8));
            wrapper.add(badge);
            return wrapper;
        }
    }
}
