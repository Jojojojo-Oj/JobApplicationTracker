package jobapplicationtracker.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import jobapplicationtracker.config.FontConfig;

/**
 * A rounded column with a header ("Applied" ... 5) and a stack of JobCards.
 */
public class PipelineColumn extends JPanel {

    private final JPanel cardList = new JPanel();
    private final JLabel countLabel = new JLabel("0");
    private int count = 0;

    public PipelineColumn(String title) {
        setLayout(new BorderLayout(0, 10));
        setBackground(new Color(0x121212));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        putClientProperty("FlatLaf.style", "arc: 14");

        // Header: title on the left, count on the right
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        titleLabel.setForeground(new Color(0xDCE1EB));

        countLabel.setFont(FontConfig.loadInter("Inter-Regular.ttf", 13f));
        countLabel.setForeground(new Color(0x9A9A9A));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        header.add(titleLabel, BorderLayout.WEST);
        header.add(countLabel, BorderLayout.EAST);

        // Card stack
        cardList.setLayout(new BoxLayout(cardList, BoxLayout.Y_AXIS));
        cardList.setOpaque(false);

        add(header, BorderLayout.NORTH);
        add(cardList, BorderLayout.CENTER);
    }

    public void addCard(String role, String company) {
        if (count > 0) {
            JComponent gap = (JComponent) Box.createVerticalStrut(8);
            gap.setAlignmentX(LEFT_ALIGNMENT); // same alignment as the cards
            cardList.add(gap);
        }
        cardList.add(new JobCard(role, company));
        count++;
        countLabel.setText(String.valueOf(count));
        cardList.revalidate();
        cardList.repaint();
    }

    public void clearCards() {
        cardList.removeAll();
        count = 0;
        countLabel.setText("0");
        cardList.revalidate();
        cardList.repaint();
    }

    // Long text should never make the column wider.
    // The grid in pipeline_container decides the width; text gets cut off with "...".
    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        d.width = 0;
        return d;
    }

    @Override
    public Dimension getMinimumSize() {
        Dimension d = super.getMinimumSize();
        d.width = 0;
        return d;
    }
}