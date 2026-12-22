package jobapplicationtracker.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import jobapplicationtracker.config.FontConfig;

/**
 * Draws stacked "Edit" and "Delete" buttons, centered in the cell.
 * Clicks are detected with {@link #hit(Rectangle, Point)}.
 */
public class ActionButtonsRenderer extends JComponent implements TableCellRenderer {

    public static final int BTN_W = 56;
    public static final int BTN_H = 22;
    public static final int GAP = 6;

    private final Font font = FontConfig.loadInter("Inter-Bold.ttf", 11f);
    private Color rowBg = Color.BLACK;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        rowBg = isSelected ? table.getSelectionBackground() : table.getBackground();
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(rowBg);
        g2.fillRect(0, 0, getWidth(), getHeight());

        int x = left(getWidth());
        int top = top(getHeight());
        drawButton(g2, x, top, "Edit", new Color(0x1E3A5F), new Color(0x8EC1FF));
        drawButton(g2, x, top + BTN_H + GAP, "Delete", new Color(0x4A1E22), new Color(0xFF8A8A));

        g2.dispose();
    }

    private void drawButton(Graphics2D g2, int x, int y, String text, Color bg, Color fg) {
        g2.setColor(bg);
        g2.fillRoundRect(x, y, BTN_W, BTN_H, 8, 8);

        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (BTN_W - fm.stringWidth(text)) / 2;
        int ty = y + (BTN_H - fm.getHeight()) / 2 + fm.getAscent();
        g2.setColor(fg);
        g2.drawString(text, tx, ty);
    }

    private static int left(int cellWidth) {
        return Math.max(0, (cellWidth - BTN_W) / 2);
    }

    private static int top(int cellHeight) {
        return (cellHeight - (BTN_H * 2 + GAP)) / 2;
    }

    /**
     * Which button is under the mouse?
     *
     * @param cell  table.getCellRect(row, col, false)
     * @param point mouse position in table coordinates
     * @return "edit", "delete", or null
     */
    public static String hit(Rectangle cell, Point point) {
        int x = point.x - cell.x;
        int y = point.y - cell.y;
        int bx = left(cell.width);
        if (x < bx || x > bx + BTN_W) {
            return null;
        }
        int top = top(cell.height);
        if (y >= top && y <= top + BTN_H) {
            return "edit";
        }
        if (y >= top + BTN_H + GAP && y <= top + BTN_H * 2 + GAP) {
            return "delete";
        }
        return null;
    }
}
