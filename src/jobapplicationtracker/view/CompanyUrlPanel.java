package jobapplicationtracker.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.net.URI;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import jobapplicationtracker.config.FontConfig;

/**
 * Shows the website URL of the selected company, with an Open button.
 * Same look as ApplicationDetailsPanel.
 */
public class CompanyUrlPanel extends JPanel {

    private static final Color PANEL_BG = new Color(0x262626);
    private static final Color TEXT     = new Color(0xDCE1EB);
    private static final Color MUTED    = new Color(0x8A8A8A);
    private static final Color LINK     = new Color(0x5AA9F5);

    private static final int FIELD_H = 44;
    private static final int PANEL_H = 180;

    private final JLabel subtitle = new JLabel();
    private final JTextField urlField = new JTextField();
    private final JButton openBtn = new JButton("Open");

    public CompanyUrlPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(PANEL_BG);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 20, 20));
        putClientProperty("FlatLaf.style", "arc: 14");

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);

        clear();
    }

    /** Always tall enough for the title, label and the full-size field. */
    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, PANEL_H));
    }

    // ---------------- Header ----------------
    private JComponent buildHeader() {
        JLabel title = new JLabel("Company details");
        title.setFont(FontConfig.loadInter("Inter-Bold.ttf", 16f));
        title.setForeground(Color.WHITE);

        subtitle.setText("Select a company in the table to see its website.");
        subtitle.setFont(FontConfig.loadInter("Inter-Regular.ttf", 13f));
        subtitle.setForeground(MUTED);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        return header;
    }

    // ---------------- Body: label, URL field, Open button ----------------
    private JComponent buildBody() {
        JLabel label = new JLabel("Website URL");
        label.setFont(FontConfig.loadInter("Inter-Bold.ttf", 13f));
        label.setForeground(MUTED);

        urlField.setEditable(false);
        urlField.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));
        urlField.setForeground(LINK);
        urlField.putClientProperty("FlatLaf.style",
                "arc: 12; borderWidth: 1; focusWidth: 0; innerFocusWidth: 0;"
                + "borderColor: #3A3A3A; focusedBorderColor: #3A3A3A;"
                + "background: #1A1A1A; inactiveBackground: #1A1A1A;"
                + "margin: 0,14,0,14");
        urlField.putClientProperty("JTextField.placeholderText", "No website");
        urlField.setPreferredSize(new Dimension(10, FIELD_H));
        urlField.setMinimumSize(new Dimension(10, FIELD_H));

        openBtn.setFont(FontConfig.loadInter("Inter-Bold.ttf", 13f));
        openBtn.setForeground(TEXT);
        openBtn.putClientProperty("FlatLaf.style",
                "arc: 12; background: #2E2E2E; borderWidth: 0; focusWidth: 0");
        openBtn.setPreferredSize(new Dimension(100, FIELD_H));
        openBtn.setFocusable(false);
        openBtn.addActionListener(e -> openUrl());

        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(10, FIELD_H));
        row.add(urlField, BorderLayout.CENTER);
        row.add(openBtn, BorderLayout.EAST);

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(label, BorderLayout.NORTH);
        body.add(row, BorderLayout.CENTER);
        return body;
    }

    /** Fill the panel with the selected company. */
    public void showCompany(String id, String name, String industry, String url) {
        urlField.setText(url == null ? "" : url);
        urlField.setCaretPosition(0);
        openBtn.setEnabled(url != null && !url.isBlank());
    }

    /** Empty state when nothing is selected. */
    public void clear() {
        urlField.setText("");
        openBtn.setEnabled(false);
    }

    private void openUrl() {
        String url = urlField.getText().trim();
        if (url.isEmpty()) {
            return;
        }
        try {
            if (!url.startsWith("http")) {
                url = "https://" + url;
            }
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}