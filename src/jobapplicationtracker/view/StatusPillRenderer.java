package jobapplicationtracker.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Draws the Status cell as a colored rounded "pill" (Applied, Interviewing, Offer, Rejected).
 */
public class StatusPillRenderer extends DefaultTableCellRenderer {

    private Color pillBg = new Color(0, 0, 0, 0);
    private Color rowBg = Color.BLACK;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {

        super.getTableCellRendererComponent(table, value, isSelected, false, row, column);

        String status = value == null ? "" : value.toString().trim().toLowerCase();

        switch (status) {
            case "applied":
                setForeground(new Color(0x5AA9F5));
                pillBg = new Color(0x1A2A3D);
                break;
            case "interviewing":
                setForeground(new Color(0xE0A030));
                pillBg = new Color(0x3A2E12);
                break;
            case "offer":
                setForeground(new Color(0x4CC46A));
                pillBg = new Color(0x15301F);
                break;
            case "rejected":
                setForeground(new Color(0xE06C6C));
                pillBg = new Color(0x3A1B1D);
                break;
            default:
                setForeground(new Color(0x9A9A9A));
                pillBg = new Color(0, 0, 0, 0);
        }

        rowBg = isSelected ? table.getSelectionBackground() : table.getBackground();
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Row background
        g2.setColor(rowBg);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Pill
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        String text = getText();
        int padX = 10;
        int pillW = fm.stringWidth(text) + padX * 2;
        int pillH = fm.getHeight() + 6;
        int x = 8;
        int y = (getHeight() - pillH) / 2;

        g2.setColor(pillBg);
        g2.fillRoundRect(x, y, pillW, pillH, pillH, pillH);

        // Text
        g2.setColor(getForeground());
        int textY = y + (pillH - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, x + padX, textY);

        g2.dispose();
    }
}