/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package jobapplicationtracker.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;
import jobapplicationtracker.config.FontConfig;
import jobapplicationtracker.dao.ApplicationDAO;
import jobapplicationtracker.model.Application;

/**
 *
 * @author Acer Nitro
 */
public class applications_panel extends javax.swing.JPanel {

    private static final int COL_ID = 0, COL_COMPANY = 1, COL_ROLE = 2, COL_DATE = 3,
            COL_STATUS = 4, COL_UPDATED = 5, COL_ACTIONS = 6,
            COL_URL = 7, COL_NOTES = 8, COL_COMPANY_ID = 9;   // last three are hidden

    private static final int TOOLBAR_H = 40;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private final ApplicationDAO dao = new ApplicationDAO();
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private final ApplicationDetailsPanel details = new ApplicationDetailsPanel();

    /**
     * Creates new form applications_panel
     */
    public applications_panel() {
        initComponents();
        setupToolbar();
        setupTable();
        loadData();
        buildLayout();
    }

    // =====================================================================
    // Layout: toolbar on top, table in the middle (scrolls), details below
    // =====================================================================
    private void buildLayout() {
        removeAll();
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 28, 24, 28));

        // Toolbar: [search ..........] [status] [Add Application]
        db_search_box.setPreferredSize(new Dimension(200, TOOLBAR_H));
        db_search_box.setMinimumSize(new Dimension(120, TOOLBAR_H));
        db_search_box.setMaximumSize(new Dimension(Integer.MAX_VALUE, TOOLBAR_H));
        fixSize(jComboBox1, 150, TOOLBAR_H);
        fixSize(application_btn, 170, TOOLBAR_H);

        JPanel toolbar = new JPanel();
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.X_AXIS));
        toolbar.setOpaque(false);
        toolbar.add(db_search_box);
        toolbar.add(Box.createHorizontalStrut(12));
        toolbar.add(jComboBox1);
        toolbar.add(Box.createHorizontalStrut(12));
        toolbar.add(application_btn);

        // Details box under the table
        details.setPreferredSize(new Dimension(10, 220));

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(TableStyler.roundedCard(recent_scroll, TableStyler.BG, TableStyler.LINE, 14),
                BorderLayout.CENTER);
        center.add(details, BorderLayout.SOUTH);

        add(toolbar, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    // =====================================================================
    // Search, status filter, Add button
    // =====================================================================
    private void setupToolbar() {
        db_search_box.putClientProperty("FlatLaf.style",
                "arc: 14; borderWidth: 2; borderColor: #999999; focusedBorderColor: #CCCCCC;"
                + "background: #1F1F1F; foreground: #DCE1EB; margin: 0,10,0,10");
        db_search_box.putClientProperty("JTextField.placeholderText", "Search company, role, or ID...");
        db_search_box.putClientProperty("JTextField.leadingIcon", new com.formdev.flatlaf.icons.FlatSearchIcon());
        db_search_box.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));
        db_search_box.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilters();
            }
        });

        jComboBox1.setModel(new DefaultComboBoxModel<>(
                new String[]{"All Statuses", "Applied", "Interviewing", "Offer", "Rejected"}));
        jComboBox1.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));
        jComboBox1.putClientProperty("FlatLaf.style",
                "arc: 14; borderWidth: 2; borderColor: #999999; focusedBorderColor: #CCCCCC;"
                + "buttonBackground: #1F1F1F; buttonSeparatorColor: #1F1F1F; buttonArrowColor: #DCE1EB");
        jComboBox1.setBackground(new Color(0x1F1F1F));
        jComboBox1.setForeground(new Color(0xDCE1EB));
        jComboBox1.addActionListener(e -> applyFilters());

        application_btn.setFont(FontConfig.loadInter("Inter-Bold.ttf", 13f));
        application_btn.putClientProperty("FlatLaf.style", "arc: 14; background: #257DE0");
        application_btn.addActionListener(e -> addRow());
    }

    // =====================================================================
    // Table
    // =====================================================================
    /**
     * Called by the dashboard frame each time this page is shown.
     */
    public void refresh() {
        loadData();
    }

    private void setupTable() {
        // Short headers so nothing gets cut off with "..."
        String[] cols = {"ID", "Company", "Role", "Applied", "Status", "Updated", "Actions",
            "Job URL", "Notes", "CompanyId"};

        model = new DefaultTableModel(new Object[][]{}, cols) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        recent_table.setModel(model);
        TableStyler.style(recent_table, recent_scroll);
        recent_table.setRowHeight(58);
        recent_table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Hide Job URL, Notes and CompanyId (data stays in the model).
        // Remove from the end so the indexes don't shift.
        TableColumnModel cm = recent_table.getColumnModel();
        cm.removeColumn(cm.getColumn(COL_COMPANY_ID));
        cm.removeColumn(cm.getColumn(COL_NOTES));
        cm.removeColumn(cm.getColumn(COL_URL));

        // Fixed widths for short columns; Company and Role share the rest
        fixWidth(cm.getColumn(COL_ID), 58);
        fixWidth(cm.getColumn(COL_DATE), 92);
        fixWidth(cm.getColumn(COL_STATUS), 108);
        fixWidth(cm.getColumn(COL_UPDATED), 92);
        fixWidth(cm.getColumn(COL_ACTIONS), 72);
        cm.getColumn(COL_COMPANY).setPreferredWidth(80);
        cm.getColumn(COL_ROLE).setPreferredWidth(100);

        StatusPillRenderer pill = new StatusPillRenderer();
        pill.setFont(FontConfig.loadInter("Inter-Bold.ttf", 12f));
        cm.getColumn(COL_STATUS).setCellRenderer(pill);
        cm.getColumn(COL_ACTIONS).setCellRenderer(new ActionButtonsRenderer());

        // Sorting + filtering
        sorter = new TableRowSorter<>(model);
        sorter.setSortable(COL_ACTIONS, false);
        recent_table.setRowSorter(sorter);

        // Click a row -> fill Job URL and Notes
        recent_table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelected();
            }
        });

        // Edit / Delete clicks
        recent_table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String action = actionAt(e.getPoint());
                int viewRow = recent_table.rowAtPoint(e.getPoint());
                if ("edit".equals(action)) {
                    editRow(viewRow);
                } else if ("delete".equals(action)) {
                    deleteRow(viewRow);
                }
            }
        });

        // Hand cursor over the buttons
        recent_table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                recent_table.setCursor(actionAt(e.getPoint()) != null
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        });
    }

    private String actionAt(Point p) {
        int row = recent_table.rowAtPoint(p);
        int col = recent_table.columnAtPoint(p);
        if (row < 0 || col < 0 || recent_table.convertColumnIndexToModel(col) != COL_ACTIONS) {
            return null;
        }
        return ActionButtonsRenderer.hit(recent_table.getCellRect(row, col, false), p);
    }

    private void showSelected() {
        int viewRow = recent_table.getSelectedRow();
        if (viewRow < 0) {
            details.clear();
            return;
        }
        int r = recent_table.convertRowIndexToModel(viewRow);
        details.showApplication(str(r, COL_ID), str(r, COL_COMPANY), str(r, COL_ROLE),
                str(r, COL_URL), str(r, COL_NOTES));
    }

    private void loadData() {
        try {
            model.setRowCount(0);
            for (Application a : dao.findAll()) {
                model.addRow(new Object[]{
                    "#" + a.getId(),
                    a.getCompanyName(),
                    a.getRole(),
                    a.getApplicationDate().format(DATE_FMT),
                    a.getStatus(),
                    a.getUpdatedAt() == null ? "" : a.getUpdatedAt().toLocalDate().format(DATE_FMT),
                    "",
                    a.getJobUrl() == null ? "" : a.getJobUrl(),
                    a.getNotes() == null ? "" : a.getNotes(),
                    a.getCompanyId()
                });
            }
            details.clear();
        } catch (SQLException ex) {
            showError("Could not load applications", ex);
        }
    }

    private void addRow() {
        AddApplicationDialog dialog = new AddApplicationDialog(SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }
        try {
            dao.insert(fromDialog(dialog, new Application()));   // fills in the new id
            loadData();
        } catch (SQLException ex) {
            showError("Could not add application", ex);
        }
    }

    private void editRow(int viewRow) {
        int r = recent_table.convertRowIndexToModel(viewRow);
        AddApplicationDialog dialog = new AddApplicationDialog(
                SwingUtilities.getWindowAncestor(this),
                Integer.parseInt(str(r, COL_COMPANY_ID)), str(r, COL_ROLE),
                toDate(parseDate(str(r, COL_DATE))),
                str(r, COL_STATUS), str(r, COL_URL), str(r, COL_NOTES));
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }
        try {
            Application a = new Application();
            a.setId(idOf(r));
            dao.update(fromDialog(dialog, a));
            loadData();
        } catch (SQLException ex) {
            showError("Could not update application", ex);
        }
    }

    private void deleteRow(int viewRow) {
        int r = recent_table.convertRowIndexToModel(viewRow);
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete " + str(r, COL_ID) + " - " + str(r, COL_COMPANY) + "?",
                "Delete application", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(idOf(r));
            loadData();
        } catch (SQLException ex) {
            showError("Could not delete application", ex);
        }
    }

    /**
     * Copies the dialog's values onto an Application object.
     */
    private Application fromDialog(AddApplicationDialog d, Application a) {
        a.setCompanyId(d.getCompanyId());
        a.setRole(d.getRole());
        a.setApplicationDate(toLocalDate(d.getDate()));
        a.setStatus(d.getStatus());
        a.setJobUrl(d.getUrl());
        a.setNotes(d.getNotes());
        return a;
    }

    private void applyFilters() {
        List<RowFilter<Object, Object>> filters = new ArrayList<>();

        String q = db_search_box.getText().trim();
        if (!q.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(q), COL_ID, COL_COMPANY, COL_ROLE));
        }

        String status = (String) jComboBox1.getSelectedItem();
        if (status != null && !"All Statuses".equals(status)) {
            filters.add(RowFilter.regexFilter("^" + Pattern.quote(status) + "$", COL_STATUS));
        }

        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    // =====================================================================
    // Helpers
    // =====================================================================
    private int idOf(int modelRow) {
        return Integer.parseInt(str(modelRow, COL_ID).replace("#", ""));
    }

    private void showError(String title, Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), title, JOptionPane.ERROR_MESSAGE);
    }

    private LocalDate parseDate(String s) {
        try {
            return LocalDate.parse(s, DATE_FMT);
        } catch (DateTimeParseException e) {
            return LocalDate.now();
        }
    }

    private static Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate toLocalDate(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private String str(int modelRow, int col) {
        Object v = model.getValueAt(modelRow, col);
        return v == null ? "" : v.toString();
    }

    private void fixWidth(TableColumn c, int w) {
        c.setMinWidth(w);
        c.setMaxWidth(w);
        c.setPreferredWidth(w);
    }

    private void fixSize(JComponent c, int w, int h) {
        Dimension d = new Dimension(w, h);
        c.setPreferredSize(d);
        c.setMinimumSize(d);
        c.setMaximumSize(d);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    // </editor-fold>

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        db_search_box = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        recent_scroll = new javax.swing.JScrollPane();
        recent_table = new javax.swing.JTable();
        application_btn = new javax.swing.JButton();

        setBackground(new java.awt.Color(31, 31, 31));

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        recent_table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Company", "Role", "Application Date", "Status", "Update At", "Action"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        recent_scroll.setViewportView(recent_table);
        if (recent_table.getColumnModel().getColumnCount() > 0) {
            recent_table.getColumnModel().getColumn(0).setResizable(false);
            recent_table.getColumnModel().getColumn(1).setResizable(false);
            recent_table.getColumnModel().getColumn(2).setResizable(false);
            recent_table.getColumnModel().getColumn(3).setResizable(false);
            recent_table.getColumnModel().getColumn(4).setResizable(false);
            recent_table.getColumnModel().getColumn(5).setResizable(false);
        }

        application_btn.setForeground(new java.awt.Color(255, 255, 255));
        application_btn.setIcon(new javax.swing.ImageIcon(getClass().getResource("/jobapplicationtracker/resources/icons/add.png"))); // NOI18N
        application_btn.setText("Add Application");
        application_btn.setIconTextGap(8);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(33, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(db_search_box, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(application_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(recent_scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 579, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(db_search_box, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(application_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addComponent(recent_scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 436, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(204, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton application_btn;
    private javax.swing.JTextField db_search_box;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JScrollPane recent_scroll;
    private javax.swing.JTable recent_table;
    // End of variables declaration//GEN-END:variables
}
