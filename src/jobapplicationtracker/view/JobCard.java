package jobapplicationtracker.view;

import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import jobapplicationtracker.config.FontConfig;

/**
 * One rounded card: role on top, "Company · Date" underneath.
 */
public class JobCard extends JPanel {

    public JobCard(String role, String company) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(0x303030));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        putClientProperty("FlatLaf.style", "arc: 10");
        setAlignmentX(LEFT_ALIGNMENT);

        JLabel roleLabel = new JLabel(role);
        roleLabel.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        roleLabel.setForeground(new Color(0xE6E6E6));

        JLabel metaLabel = new JLabel(company + " \u00B7 ");
        metaLabel.setFont(FontConfig.loadInter("Inter-Regular.ttf", 12f));
        metaLabel.setForeground(new Color(0x9A9A9A));

        add(roleLabel);
        add(Box.createVerticalStrut(3));
        add(metaLabel);
    }

    // Stretch to the column's full width, but never taller than the content.
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
