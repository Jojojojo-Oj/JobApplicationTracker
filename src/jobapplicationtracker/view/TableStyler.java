package jobapplicationtracker.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import jobapplicationtracker.config.FontConfig;

/**
 * Shared dark table look: rows, header, scrollbars and a rounded card around the table.
 */
public final class TableStyler {

    public static final Color BG     = new Color(0x1F1F1F);
    public static final Color LINE   = new Color(0x2E2E2E);
    public static final Color TEXT   = new Color(0xE6E6E6);
    public static final Color MUTED  = new Color(0x8A8A8A);
    public static final Color SELECT = new Color(0x1C2633);

    /** Left/right padding inside every cell (header uses the same). */
    public static final int PAD = 8;

    private TableStyler() {
    }

    public static void style(JTable table, JScrollPane scroll) {
        // Rows
        table.setBackground(BG);
        table.setForeground(TEXT);
        table.setFont(FontConfig.loadInter("Inter-Regular.ttf", 13f));
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(SELECT);
        table.setSelectionForeground(TEXT);
        table.setFocusable(false);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new WrapRenderer());

        // Header
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setBackground(BG);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, v, false, false, r, c);
                setHorizontalAlignment(LEFT);
                setBackground(BG);
                setForeground(MUTED);
                setFont(FontConfig.loadInter("Inter-Bold.ttf", 12f));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                        BorderFactory.createEmptyBorder(12, PAD, 12, PAD)));
                return this;
            }
        });

        // Scroll pane
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG);
        JPanel corner = new JPanel();
        corner.setBackground(BG);
        scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, corner);
        styleScrollBars(scroll, "#1F1F1F");
    }

    /** Thin, rounded, dark scrollbars. */
    public static void styleScrollBars(JScrollPane scroll, String trackHex) {
        String style = "width: 8; thumbArc: 999; thumbInsets: 0,1,0,1;"
                + "track: " + trackHex + "; thumb: #3A3A3A;"
                + "hoverThumbColor: #4A4A4A; pressedThumbColor: #555555";
        scroll.getVerticalScrollBar().putClientProperty("FlatLaf.style", style);
        scroll.getHorizontalScrollBar().putClientProperty("FlatLaf.style", style);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
    }

    /** Wraps a component in a rounded card with a thin border. */
    public static JComponent roundedCard(JComponent inner, Color bg, Color border, int arc) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                g2.dispose();
            }

            @Override
            public void paint(Graphics g) {
                super.paint(g);
                // Border on top of the children so nothing covers it
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    /** Normal cell: padded, wraps long text by word, vertically centered, full text on hover. */
    public static class WrapRenderer extends JTextArea implements TableCellRenderer {

        public WrapRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setEditable(false);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean focus, int r, int c) {
            String s = v == null ? "" : v.toString();
            setFont(t.getFont());
            setForeground(sel ? t.getSelectionForeground() : t.getForeground());
            setBackground(sel ? t.getSelectionBackground() : t.getBackground());
            setText(s);

            // Measure wrapped height, then center it vertically
            int w = t.getColumnModel().getColumn(c).getWidth();
            setBorder(BorderFactory.createEmptyBorder(0, PAD, 0, PAD));
            setSize(w, Short.MAX_VALUE);
            int textH = getPreferredSize().height;
            int top = Math.max(0, (t.getRowHeight(r) - textH) / 2);
            setBorder(BorderFactory.createEmptyBorder(top, PAD, 0, PAD));

            setToolTipText(s.isEmpty() ? null : s);
            return this;
        }
    }
}