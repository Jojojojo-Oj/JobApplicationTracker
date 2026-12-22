package jobapplicationtracker.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import jobapplicationtracker.config.FontConfig;
import jobapplicationtracker.dao.CompanyDAO;

/**
 * Pop-up form for adding or editing a company.
 * Validates the fields and checks that the company name is not already used.
 * The caller does the actual save (insert / update) after isSaved() is true.
 */
public class CompanyDialog extends JDialog {

    // ---- Colors (same as AddApplicationDialog) ----
    private static final Color BG      = new Color(0x1F1F1F);
    private static final Color DIVIDER = new Color(0x2E2E2E);
    private static final Color LABEL   = new Color(0xB5B5B5);
    private static final Color MUTED   = new Color(0x8A8A8A);
    private static final Color TEXT    = new Color(0xDCE1EB);

    private static final int DIALOG_WIDTH = 540;
    private static final int INPUT_HEIGHT = 44;

    // Limits from the database columns
    private static final int MAX_NAME = 150, MAX_INDUSTRY = 100, MAX_URL = 255;

    private static final String INPUT_STYLE =
            "arc: 10;"
            + "borderWidth: 1;"
            + "focusWidth: 0;"
            + "innerFocusWidth: 1;"
            + "borderColor: #3A3A3A;"
            + "focusedBorderColor: #257DE0;"
            + "background: #161616;"
            + "margin: 0,12,0,12";

    private final CompanyDAO dao = new CompanyDAO();

    private final JTextField nameField = new JTextField();
    private final JTextField industryField = new JTextField();
    private final JTextField urlField = new JTextField();

    private final boolean editMode;
    private final int companyId;                 // -1 in add mode
    private String origName = "", origIndustry = "", origUrl = "";

    private boolean saved = false;
    private JButton saveBtn;
    private Point dragOffset;

    /** Add mode: empty form. */
    public CompanyDialog(Window owner) {
        this(owner, false, -1);
    }

    /** Edit mode: same form, pre-filled with an existing company. */
    public CompanyDialog(Window owner, int id, String name, String industry, String url) {
        this(owner, true, id);
        origName = name == null ? "" : name.trim();
        origIndustry = industry == null ? "" : industry.trim();
        origUrl = url == null ? "" : url.trim();
        nameField.setText(origName);
        industryField.setText(origIndustry);
        urlField.setText(origUrl);
    }

    private CompanyDialog(Window owner, boolean editMode, int companyId) {
        super(owner, editMode ? "Edit Company" : "Add Company", ModalityType.APPLICATION_MODAL);
        this.editMode = editMode;
        this.companyId = companyId;
        setUndecorated(true);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.setBorder(BorderFactory.createLineBorder(new Color(0x333333)));

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(saveBtn);

        // Esc closes the dialog
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        pack();
        setSize(DIALOG_WIDTH, getHeight());
        setLocationRelativeTo(owner);
        SwingUtilities.invokeLater(nameField::requestFocusInWindow);
    }

    // =====================================================================
    // Header (drag here to move the dialog)
    // =====================================================================
    private JComponent buildHeader() {
        JLabel title = new JLabel(editMode ? "Edit Company" : "Add Company");
        title.setFont(FontConfig.loadInter("Inter-Bold.ttf", 20f));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(editMode
                ? "Update the details of this company."
                : "Save a company you want to track.");
        subtitle.setFont(FontConfig.loadInter("Inter-Regular.ttf", 13f));
        subtitle.setForeground(MUTED);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(title);
        text.add(Box.createVerticalStrut(4));
        text.add(subtitle);

        JButton close = new JButton("\u2715");
        close.putClientProperty("JButton.buttonType", "toolBarButton");
        close.setFont(FontConfig.loadInter("Inter-Regular.ttf", 16f));
        close.setForeground(MUTED);
        close.setFocusable(false);
        close.addActionListener(e -> dispose());

        JPanel closeWrap = new JPanel(new BorderLayout());
        closeWrap.setOpaque(false);
        closeWrap.add(close, BorderLayout.NORTH);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER),
                BorderFactory.createEmptyBorder(22, 28, 20, 18)));
        header.add(text, BorderLayout.WEST);
        header.add(closeWrap, BorderLayout.EAST);

        MouseAdapter drag = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragOffset = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                Point p = e.getLocationOnScreen();
                setLocation(p.x - dragOffset.x, p.y - dragOffset.y);
            }
        };
        header.addMouseListener(drag);
        header.addMouseMotionListener(drag);
        return header;
    }

    // =====================================================================
    // Body: Name, Industry, URL
    // =====================================================================
    private JComponent buildBody() {
        styleTextField(nameField, "e.g. Northwind");
        styleTextField(industryField, "e.g. Technology");
        styleTextField(urlField, "https://");

        // The red outline goes away as soon as the user types again
        DocumentListener clear = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { clearErrors(); }
            @Override public void removeUpdate(DocumentEvent e)  { clearErrors(); }
            @Override public void changedUpdate(DocumentEvent e) { clearErrors(); }
        };
        nameField.getDocument().addDocumentListener(clear);
        industryField.getDocument().addDocumentListener(clear);
        urlField.getDocument().addDocumentListener(clear);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(24, 28, 26, 28));

        body.add(field("Company Name", true, nameField));
        body.add(Box.createVerticalStrut(18));
        body.add(field("Industry", false, industryField));
        body.add(Box.createVerticalStrut(18));
        body.add(field("Website URL", false, urlField));
        return body;
    }

    // =====================================================================
    // Footer
    // =====================================================================
    private JComponent buildFooter() {
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        cancelBtn.setForeground(TEXT);
        cancelBtn.putClientProperty("FlatLaf.style",
                "arc: 12; background: #2A2A2A; borderWidth: 0; focusWidth: 0");
        cancelBtn.setPreferredSize(new Dimension(120, 42));
        cancelBtn.addActionListener(e -> dispose());

        saveBtn = new JButton(editMode ? "Save Changes" : "Save Company");
        saveBtn.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.putClientProperty("FlatLaf.style",
                "arc: 12; background: #257DE0; borderWidth: 0; focusWidth: 0");
        saveBtn.setPreferredSize(new Dimension(160, 42));
        saveBtn.addActionListener(e -> onSave());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, DIVIDER),
                BorderFactory.createEmptyBorder(18, 28, 20, 16)));
        footer.add(cancelBtn);
        footer.add(saveBtn);
        return footer;
    }

    // =====================================================================
    // Validation + save
    // =====================================================================
    private void onSave() {
        clearErrors();

        // Tidy the text: trim, and collapse repeated spaces in the name
        String name = nameField.getText().trim().replaceAll("\\s+", " ");
        String industry = industryField.getText().trim();
        String url = urlField.getText().trim();

        // ---- Name ----
        if (name.isEmpty()) {
            fail(nameField, "Company Name is required.");
            return;
        }
        if (name.length() > MAX_NAME) {
            fail(nameField, "Company Name is too long (max " + MAX_NAME + " characters).");
            return;
        }

        // ---- Industry ----
        if (industry.length() > MAX_INDUSTRY) {
            fail(industryField, "Industry is too long (max " + MAX_INDUSTRY + " characters).");
            return;
        }

        // ---- URL (optional, but must look like a real website if given) ----
        if (!url.isEmpty()) {
            if (url.length() > MAX_URL) {
                fail(urlField, "Website URL is too long (max " + MAX_URL + " characters).");
                return;
            }
            // Add https:// if the user typed just "company.com"
            if (!url.matches("(?i)^https?://.*")) {
                url = "https://" + url;
            }
            if (!isValidUrl(url)) {
                fail(urlField, "Website URL is not valid.\nExample: https://company.com");
                return;
            }
        }

        // ---- Edit mode: nothing changed -> just close ----
        if (editMode && name.equals(origName) && industry.equals(origIndustry)
                && url.equals(origUrl)) {
            dispose();
            return;
        }

        // ---- Duplicate name ----
        try {
            if (dao.existsByName(name, companyId)) {
                fail(nameField, "A company named \"" + name + "\" already exists.");
                return;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Could not check for duplicates", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Everything is fine: keep the cleaned-up values and close
        nameField.setText(name);
        industryField.setText(industry);
        urlField.setText(url);
        saved = true;
        dispose();
    }

    /** A URL needs a host that contains a dot (company.com) or is localhost. */
    private boolean isValidUrl(String url) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            return host != null && (host.contains(".") || host.equalsIgnoreCase("localhost"));
        } catch (URISyntaxException e) {
            return false;
        }
    }

    /** Red outline on the field, a message, and focus back on the field. */
    private void fail(JTextField field, String message) {
        field.putClientProperty("JComponent.outline", "error");
        JOptionPane.showMessageDialog(this, message, "Check the form", JOptionPane.WARNING_MESSAGE);
        field.requestFocusInWindow();
    }

    private void clearErrors() {
        nameField.putClientProperty("JComponent.outline", null);
        industryField.putClientProperty("JComponent.outline", null);
        urlField.putClientProperty("JComponent.outline", null);
    }

    // =====================================================================
    // Results (read these after setVisible(true) returns)
    // =====================================================================
    public boolean isSaved()       { return saved; }
    public String getCompanyName() { return nameField.getText().trim(); }
    public String getIndustry()    { return industryField.getText().trim(); }
    public String getUrl()         { return urlField.getText().trim(); }

    // =====================================================================
    // Helpers
    // =====================================================================
    private void styleTextField(JTextField f, String placeholder) {
        f.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.putClientProperty("FlatLaf.style", INPUT_STYLE);
        f.putClientProperty("JTextField.placeholderText", placeholder);
        f.setPreferredSize(new Dimension(f.getPreferredSize().width, INPUT_HEIGHT));
    }

    /** Label above a component. Required fields get a red asterisk. */
    private JPanel field(String label, boolean required, JComponent comp) {
        String text = required
                ? "<html>" + label + " <font color='#E06C6C'>*</font></html>"
                : label;
        JLabel l = new JLabel(text);
        l.setFont(FontConfig.loadInter("Inter-Bold.ttf", 13f));
        l.setForeground(LABEL);

        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }
}
