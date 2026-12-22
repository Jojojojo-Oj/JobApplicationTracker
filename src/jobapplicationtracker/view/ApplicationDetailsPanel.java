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
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import jobapplicationtracker.config.FontConfig;

/**
 * Shows the Job URL and Notes of the selected application.
 */
public class ApplicationDetailsPanel extends JPanel {

    private static final Color PANEL_BG = new Color(0x262626);
    private static final Color FIELD_BG = new Color(0x1A1A1A);
    private static final Color BORDER   = new Color(0x3A3A3A);
    private static final Color TEXT     = new Color(0xDCE1EB);
    private static final Color MUTED    = new Color(0x8A8A8A);
    private static final Color LINK     = new Color(0x5AA9F5);

    private static final int FIELD_H = 36;

    private final JLabel subtitle = new JLabel();
    private final JTextField urlField = new JTextField();
    private final JButton openBtn = new JButton("Open");
    private final JTextArea notesArea = new JTextArea();

    public ApplicationDetailsPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(PANEL_BG);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));
        putClientProperty("FlatLaf.style", "arc: 14");

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);

        clear();
    }

    // ---------------- Header ----------------
    private JComponent buildHeader() {
        JLabel title = new JLabel("Application details");
        title.setFont(FontConfig.loadInter("Inter-Bold.ttf", 15f));
        title.setForeground(Color.WHITE);

        subtitle.setFont(FontConfig.loadInter("Inter-Regular.ttf", 12f));
        subtitle.setForeground(MUTED);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.add(title);
        header.add(Box.createVerticalStrut(3));
        header.add(subtitle);
        return header;
    }

    // ---------------- Body: URL on top, Notes fills the rest ----------------
    private JComponent buildBody() {
        // Job URL
        urlField.setEditable(false);
        urlField.setFont(FontConfig.loadInter("Inter-Regular.ttf", 13f));
        urlField.setForeground(LINK);
        urlField.putClientProperty("FlatLaf.style",
                "arc: 10; borderWidth: 1; focusWidth: 0; innerFocusWidth: 0;"
                + "borderColor: #3A3A3A; focusedBorderColor: #3A3A3A;"
                + "background: #1A1A1A; inactiveBackground: #1A1A1A;"
                + "margin: 0,10,0,10");
        urlField.putClientProperty("JTextField.placeholderText", "No job URL");
        urlField.setPreferredSize(new Dimension(10, FIELD_H));

        openBtn.setFont(FontConfig.loadInter("Inter-Bold.ttf", 12f));
        openBtn.setForeground(TEXT);
        openBtn.putClientProperty("FlatLaf.style",
                "arc: 10; background: #2E2E2E; borderWidth: 0; focusWidth: 0");
        openBtn.setPreferredSize(new Dimension(80, FIELD_H));
        openBtn.setFocusable(false);
        openBtn.addActionListener(e -> openUrl());

        JPanel urlRow = new JPanel(new BorderLayout(8, 0));
        urlRow.setOpaque(false);
        urlRow.add(urlField, BorderLayout.CENTER);
        urlRow.add(openBtn, BorderLayout.EAST);

        JPanel urlSection = new JPanel(new BorderLayout(0, 6));
        urlSection.setOpaque(false);
        urlSection.add(sectionLabel("Job URL"), BorderLayout.NORTH);
        urlSection.add(urlRow, BorderLayout.CENTER);

        // Notes
        notesArea.setEditable(false);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setFont(FontConfig.loadInter("Inter-Regular.ttf", 13f));
        notesArea.setForeground(TEXT);
        notesArea.setBackground(FIELD_BG);
        notesArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        notesArea.putClientProperty("JTextField.placeholderText", "No notes");

        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setBorder(BorderFactory.createEmptyBorder());
        notesScroll.getViewport().setBackground(FIELD_BG);
        TableStyler.styleScrollBars(notesScroll, "#1A1A1A");

        JPanel notesSection = new JPanel(new BorderLayout(0, 6));
        notesSection.setOpaque(false);
        notesSection.add(sectionLabel("Notes"), BorderLayout.NORTH);
        notesSection.add(TableStyler.roundedCard(notesScroll, FIELD_BG, BORDER, 10), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(urlSection, BorderLayout.NORTH);
        body.add(notesSection, BorderLayout.CENTER);
        return body;
    }

    /** Fill the panel with the selected application. */
    public void showApplication(String id, String company, String role, String url, String notes) {
        subtitle.setText(id + "  \u00B7  " + company + "  \u2014  " + role);
        urlField.setText(url == null ? "" : url);
        urlField.setCaretPosition(0);
        openBtn.setEnabled(url != null && !url.isBlank());
        notesArea.setText(notes == null ? "" : notes);
        notesArea.setCaretPosition(0);
    }

    /** Empty state when nothing is selected. */
    public void clear() {
        subtitle.setText("Select an application in the table to see its job link and notes.");
        urlField.setText("");
        openBtn.setEnabled(false);
        notesArea.setText("");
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

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FontConfig.loadInter("Inter-Bold.ttf", 12f));
        l.setForeground(MUTED);
        return l;
    }
}
