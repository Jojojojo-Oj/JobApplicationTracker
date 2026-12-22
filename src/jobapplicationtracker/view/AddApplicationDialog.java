package jobapplicationtracker.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingUtilities;
import jobapplicationtracker.config.FontConfig;
import jobapplicationtracker.dao.CompanyDAO;
import jobapplicationtracker.model.Company;

/**
 * Pop-up form for adding / editing a job application.
 * Companies come from the database; the caller reads the result with
 * isSaved(), getCompanyId(), getRole(), ... after setVisible(true) returns.
 */
public class AddApplicationDialog extends JDialog {

    // ---- Colors (match the dashboard) ----
    private static final Color BG       = new Color(0x1F1F1F);
    private static final Color FIELD_BG = new Color(0x161616);
    private static final Color BORDER   = new Color(0x3A3A3A);
    private static final Color FOCUS    = new Color(0x257DE0);
    private static final Color DIVIDER  = new Color(0x2E2E2E);
    private static final Color LABEL    = new Color(0xB5B5B5);
    private static final Color MUTED    = new Color(0x8A8A8A);
    private static final Color TEXT     = new Color(0xDCE1EB);

    private static final int DIALOG_WIDTH = 640;
    private static final int INPUT_HEIGHT = 44;

    private static final String INPUT_STYLE =
            "arc: 10;"
            + "borderWidth: 1;"
            + "focusWidth: 0;"
            + "innerFocusWidth: 1;"
            + "borderColor: #3A3A3A;"
            + "focusedBorderColor: #257DE0;"
            + "background: #161616";

    // ---- Inputs ----
    private final CompanyDAO companyDao = new CompanyDAO();
    private final List<Company> companies = new ArrayList<>();

    private final JComboBox<Company> companyBox = new JComboBox<>();
    private final JButton addCompanyBtn = new JButton("+");
    private final JTextField roleField = new JTextField();
    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"Applied", "Interviewing", "Offer", "Rejected"});
    private final JTextField urlField = new JTextField();
    private final JTextArea notesArea = new JTextArea(6, 20);

    private JButton saveBtn;
    private Point dragOffset;

    private final boolean editMode;
    private boolean saved = false;

    /** Add mode: empty form. */
    public AddApplicationDialog(Window owner) {
        this(owner, false);
    }

    /** Edit mode: same form, pre-filled with an existing application. */
    public AddApplicationDialog(Window owner, int companyId, String role, java.util.Date date,
            String status, String url, String notes) {
        this(owner, true);
        selectCompany(companyId);
        roleField.setText(role);
        if (date != null) {
            dateSpinner.setValue(date);
        }
        statusBox.setSelectedItem(status);
        urlField.setText(url);
        notesArea.setText(notes);
        notesArea.setCaretPosition(0);
    }

    private AddApplicationDialog(Window owner, boolean editMode) {
        super(owner, editMode ? "Edit Application" : "Add Application", ModalityType.APPLICATION_MODAL);
        this.editMode = editMode;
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
        SwingUtilities.invokeLater(companyBox::requestFocusInWindow);
    }

    // =====================================================================
    // Header: title, subtitle, close button (drag here to move the dialog)
    // =====================================================================
    private JComponent buildHeader() {
        JLabel title = new JLabel(editMode ? "Edit Application" : "Add Application");
        title.setFont(FontConfig.loadInter("Inter-Bold.ttf", 20f));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(editMode
                ? "Update the details of this application."
                : "Keep track of a new job you've applied for.");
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

        // Let the user drag the (undecorated) dialog by its header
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
    // Body: the form fields
    // =====================================================================
    private JComponent buildBody() {
        styleCompanyPicker();
        styleTextField(roleField, "e.g. Frontend engineer");
        styleTextField(urlField, "https://");

        // Date
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        dateSpinner.putClientProperty("FlatLaf.style", INPUT_STYLE);
        JFormattedTextField dateText = ((JSpinner.DefaultEditor) dateSpinner.getEditor()).getTextField();
        dateText.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));
        dateText.setForeground(TEXT);
        dateText.setHorizontalAlignment(JTextField.LEFT);
        setHeight(dateSpinner);

        // Status
        statusBox.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));
        statusBox.setBackground(FIELD_BG);
        statusBox.setForeground(TEXT);
        statusBox.putClientProperty("FlatLaf.style", INPUT_STYLE);
        setHeight(statusBox);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(24, 28, 26, 28));

        body.add(row(field("Company Name", true, buildCompanyPicker()),
                     field("Role", true, roleField)));
        body.add(Box.createVerticalStrut(18));
        body.add(row(field("Application Date", false, dateSpinner),
                     field("Status", false, statusBox)));
        body.add(Box.createVerticalStrut(18));
        body.add(field("Job URL", false, urlField));
        body.add(Box.createVerticalStrut(18));
        body.add(field("Notes", false, buildNotesBox()));

        return body;
    }

    /** Rounded box around the notes text area, matching the other inputs. */
    private JComponent buildNotesBox() {
        notesArea.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setOpaque(false);
        notesArea.setForeground(TEXT);
        notesArea.setCaretColor(TEXT);
        notesArea.setBorder(BorderFactory.createEmptyBorder());
        notesArea.putClientProperty("JTextField.placeholderText",
                "Recruiter name, salary range, next steps...");

        JScrollPane scroll = new JScrollPane(notesArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        JPanel box = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(FIELD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(notesArea.isFocusOwner() ? FOCUS : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        box.setOpaque(false);
        box.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        box.add(scroll, BorderLayout.CENTER);

        // Blue border while typing, like the other fields
        notesArea.addFocusListener(new FocusListener() {
            @Override public void focusGained(FocusEvent e) { box.repaint(); }
            @Override public void focusLost(FocusEvent e)   { box.repaint(); }
        });

        return box;
    }

    // =====================================================================
    // Footer: Cancel / Save
    // =====================================================================
    private JComponent buildFooter() {
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        cancelBtn.setForeground(TEXT);
        cancelBtn.putClientProperty("FlatLaf.style",
                "arc: 12; background: #2A2A2A; borderWidth: 0; focusWidth: 0");
        cancelBtn.setPreferredSize(new Dimension(120, 42));
        cancelBtn.addActionListener(e -> dispose());

        saveBtn = new JButton(editMode ? "Save Changes" : "Save Application");
        saveBtn.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.putClientProperty("FlatLaf.style",
                "arc: 12; background: #257DE0; borderWidth: 0; focusWidth: 0");
        saveBtn.setPreferredSize(new Dimension(180, 42));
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
    // Save (the panel does the actual database write)
    // =====================================================================
    private void onSave() {
        if (getCompanyId() <= 0 || roleField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a company and enter a role.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        saved = true;
        dispose();
    }

    // =====================================================================
    // Results (read these after setVisible(true) returns)
    // =====================================================================
    public boolean isSaved()          { return saved; }
    public String getRole()           { return roleField.getText().trim(); }
    public java.util.Date getDate()   { return (java.util.Date) dateSpinner.getValue(); }
    public String getStatus()         { return (String) statusBox.getSelectedItem(); }
    public String getUrl()            { return urlField.getText().trim(); }
    public String getNotes()          { return notesArea.getText().trim(); }

    public int getCompanyId() {
        Company c = (Company) companyBox.getSelectedItem();
        return c == null ? -1 : c.getId();
    }

    // =====================================================================
    // Company dropdown + "+" button
    // =====================================================================
    private void styleCompanyPicker() {
        companyBox.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));
        companyBox.setBackground(FIELD_BG);
        companyBox.setForeground(TEXT);
        companyBox.putClientProperty("FlatLaf.style", INPUT_STYLE);
        companyBox.putClientProperty("JComboBox.placeholderText", "Select a company");
        companyBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                setText(value instanceof Company ? ((Company) value).getName() : "");
                return this;
            }
        });
        setHeight(companyBox);
        loadCompanies(-1);

        addCompanyBtn.setFont(FontConfig.loadInter("Inter-Bold.ttf", 18f));
        addCompanyBtn.setForeground(Color.WHITE);
        addCompanyBtn.setToolTipText("Add a new company");
        addCompanyBtn.setFocusable(false);
        addCompanyBtn.putClientProperty("FlatLaf.style",
                "arc: 10; background: #257DE0; borderWidth: 0; focusWidth: 0");
        addCompanyBtn.setPreferredSize(new Dimension(INPUT_HEIGHT, INPUT_HEIGHT));
        addCompanyBtn.addActionListener(e -> onAddCompany());
    }

    /** Dropdown with the "+" button beside it. */
    private JComponent buildCompanyPicker() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.add(companyBox, BorderLayout.CENTER);
        p.add(addCompanyBtn, BorderLayout.EAST);
        return p;
    }

    /** "+" clicked: open the Add Company form, save to the DB, select the new company. */
    private void onAddCompany() {
        CompanyDialog dialog = new CompanyDialog(this);
        dialog.setVisible(true);   // waits here until it closes
        if (!dialog.isSaved()) {
            return;
        }
        try {
            Company c = new Company();
            c.setName(dialog.getCompanyName());
            c.setIndustry(dialog.getIndustry());
            c.setUrl(dialog.getUrl());
            companyDao.insert(c);          // fills in the new id
            loadCompanies(c.getId());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Could not add company", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Select the company with this id in the dropdown. */
    private void selectCompany(int id) {
        for (int i = 0; i < companies.size(); i++) {
            if (companies.get(i).getId() == id) {
                companyBox.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Reloads companies from the database; selects the given id (or nothing if -1). */
    private void loadCompanies(int selectId) {
        try {
            companies.clear();
            companies.addAll(companyDao.findAll());
            companies.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Could not load companies", JOptionPane.ERROR_MESSAGE);
        }
        companyBox.setModel(new DefaultComboBoxModel<>(companies.toArray(new Company[0])));
        companyBox.setSelectedIndex(-1);   // shows the placeholder
        if (selectId > 0) {
            selectCompany(selectId);
        }
    }

    // =====================================================================
    // Helpers
    // =====================================================================
    private void styleTextField(JTextField f, String placeholder) {
        f.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.putClientProperty("FlatLaf.style", INPUT_STYLE + "; margin: 0,12,0,12");
        f.putClientProperty("JTextField.placeholderText", placeholder);
        setHeight(f);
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
        fixHeight(p);
        return p;
    }

    /** Two fields side by side, equal width. */
    private JPanel row(JComponent left, JComponent right) {
        JPanel r = new JPanel(new GridLayout(1, 2, 16, 0));
        r.setOpaque(false);
        r.add(left);
        r.add(right);
        r.setAlignmentX(LEFT_ALIGNMENT);
        fixHeight(r);
        return r;
    }

    private void setHeight(JComponent c) {
        c.setPreferredSize(new Dimension(c.getPreferredSize().width, INPUT_HEIGHT));
    }

    /** Stretch to full width but keep natural height (for BoxLayout). */
    private void fixHeight(JComponent c) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
    }
}