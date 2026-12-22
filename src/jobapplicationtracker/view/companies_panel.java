/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package jobapplicationtracker.view;

/**
 *
 * @author Acer Nitro
 */
public class companies_panel extends javax.swing.JPanel {

    private static final int COL_ID = 0, COL_NAME = 1, COL_INDUSTRY = 2, COL_URL = 3, COL_ACTIONS = 4;
    private static final int TOOLBAR_H = 40;
    private final jobapplicationtracker.dao.CompanyDAO dao = new jobapplicationtracker.dao.CompanyDAO();
    private javax.swing.table.DefaultTableModel model;
    private javax.swing.table.TableRowSorter<javax.swing.table.DefaultTableModel> sorter;
    private final CompanyUrlPanel urlPanel = new CompanyUrlPanel();

    /**
     * Creates new form companies_panel
     */
    public companies_panel() {
        initComponents();
        setupToolbar();
        setupTable();
        loadData();
        buildLayout();
    }

    // =====================================================================
    // Layout: toolbar on top, table in the middle (scrolls), URL box below
    // =====================================================================
    private void buildLayout() {
        removeAll();
        setLayout(new java.awt.BorderLayout(0, 20));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(30, 28, 24, 28));

        // Search box stretches; the button keeps a fixed size
        db_search_box.setPreferredSize(new java.awt.Dimension(200, TOOLBAR_H));
        db_search_box.setMinimumSize(new java.awt.Dimension(120, TOOLBAR_H));
        db_search_box.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, TOOLBAR_H));
        java.awt.Dimension btn = new java.awt.Dimension(170, TOOLBAR_H);
        application_btn.setPreferredSize(btn);
        application_btn.setMinimumSize(btn);
        application_btn.setMaximumSize(btn);

        javax.swing.JPanel toolbar = new javax.swing.JPanel();
        toolbar.setLayout(new javax.swing.BoxLayout(toolbar, javax.swing.BoxLayout.X_AXIS));
        toolbar.setOpaque(false);
        toolbar.add(db_search_box);
        toolbar.add(javax.swing.Box.createHorizontalStrut(12));
        toolbar.add(application_btn);

        urlPanel.setPreferredSize(new java.awt.Dimension(10, 120));

        javax.swing.JPanel center = new javax.swing.JPanel(new java.awt.BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(TableStyler.roundedCard(recent_scroll, TableStyler.BG, TableStyler.LINE, 14),
                java.awt.BorderLayout.CENTER);
        center.add(urlPanel, java.awt.BorderLayout.SOUTH);

        add(toolbar, java.awt.BorderLayout.NORTH);
        add(center, java.awt.BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    // =====================================================================
    // Search box and Add button
    // =====================================================================
    private void setupToolbar() {
        db_search_box.putClientProperty("FlatLaf.style",
                "arc: 14; borderWidth: 2; borderColor: #999999; focusedBorderColor: #CCCCCC;"
                + "background: #1F1F1F; foreground: #DCE1EB; margin: 0,10,0,10");
        db_search_box.putClientProperty("JTextField.placeholderText", "Search company or industry...");
        db_search_box.putClientProperty("JTextField.leadingIcon", new com.formdev.flatlaf.icons.FlatSearchIcon());
        db_search_box.setFont(jobapplicationtracker.config.FontConfig.loadInter("Inter-Regular.ttf", 14f));
        db_search_box.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                applyFilter();
            }
        });

        application_btn.setFont(jobapplicationtracker.config.FontConfig.loadInter("Inter-Bold.ttf", 13f));
        application_btn.putClientProperty("FlatLaf.style", "arc: 14; background: #257DE0");
        application_btn.addActionListener(e -> addRow());
    }

    // =====================================================================
    // Table
    // =====================================================================
    private void setupTable() {
        Object[][] data = {};
        String[] cols = {"ID", "Name", "Industry", "URL", "Actions"};

        model = new javax.swing.table.DefaultTableModel(data, cols) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        recent_table.setModel(model);
        TableStyler.style(recent_table, recent_scroll);
        recent_table.setRowHeight(58);
        recent_table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        // Fixed widths for ID and Actions; the rest share the space
        javax.swing.table.TableColumnModel cm = recent_table.getColumnModel();
        fixWidth(cm.getColumn(COL_ID), 58);
        fixWidth(cm.getColumn(COL_ACTIONS), 72);
        cm.getColumn(COL_NAME).setPreferredWidth(100);
        cm.getColumn(COL_INDUSTRY).setPreferredWidth(100);
        cm.getColumn(COL_URL).setPreferredWidth(200);
        cm.getColumn(COL_ACTIONS).setCellRenderer(new ActionButtonsRenderer());

        // Sorting + filtering
        sorter = new javax.swing.table.TableRowSorter<>(model);
        sorter.setSortable(COL_ACTIONS, false);
        recent_table.setRowSorter(sorter);

        // Click a row -> show its URL below the table
        recent_table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelected();
            }
        });

        // Edit / Delete buttons
        recent_table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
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
        recent_table.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                recent_table.setCursor(actionAt(e.getPoint()) != null
                        ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR)
                        : java.awt.Cursor.getDefaultCursor());
            }
        });
    }

    private String actionAt(java.awt.Point p) {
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
            urlPanel.clear();
            return;
        }
        int r = recent_table.convertRowIndexToModel(viewRow);
        urlPanel.showCompany(str(r, COL_ID), str(r, COL_NAME), str(r, COL_INDUSTRY), str(r, COL_URL));
    }

    // ---------------------------------------------------------------------
    // Database
    // ---------------------------------------------------------------------
    /**
     * Called by the dashboard frame each time this page is shown.
     */
    public void refresh() {
        loadData();
    }

    private void loadData() {
        try {
            model.setRowCount(0);
            for (jobapplicationtracker.model.Company c : dao.findAll()) {
                model.addRow(new Object[]{
                    "#" + c.getId(),
                    c.getName(),
                    c.getIndustry() == null ? "" : c.getIndustry(),
                    c.getUrl() == null ? "" : c.getUrl(),
                    ""
                });
            }
            urlPanel.clear();
        } catch (java.sql.SQLException ex) {
            showError("Could not load companies", ex);
        }
    }

    private int idOf(int modelRow) {
        return Integer.parseInt(str(modelRow, COL_ID).replace("#", ""));
    }

    private void showError(String title, Exception ex) {
        javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), title,
                javax.swing.JOptionPane.ERROR_MESSAGE);
    }

    private void warn(String title, String message) {
        javax.swing.JOptionPane.showMessageDialog(this, message, title,
                javax.swing.JOptionPane.WARNING_MESSAGE);
    }

    // ---------------------------------------------------------------------
    // Add: the dialog already validated the fields and checked for duplicates
    // ---------------------------------------------------------------------
    private void addRow() {
        CompanyDialog dialog = new CompanyDialog(javax.swing.SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }
        try {
            jobapplicationtracker.model.Company c = new jobapplicationtracker.model.Company();
            c.setName(dialog.getCompanyName());
            c.setIndustry(dialog.getIndustry());
            c.setUrl(dialog.getUrl());
            dao.insert(c);          // fills in the new id
            loadData();
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            // Safety net: the database's unique index rejected a duplicate name
            warn("Cannot add company",
                    "A company named \"" + dialog.getCompanyName() + "\" already exists.");
            loadData();
        } catch (java.sql.SQLException ex) {
            showError("Could not add company", ex);
        }
    }

    // ---------------------------------------------------------------------
    // Edit
    // ---------------------------------------------------------------------
    private void editRow(int viewRow) {
        if (viewRow < 0) {
            return;
        }
        int r = recent_table.convertRowIndexToModel(viewRow);
        int id = idOf(r);
        CompanyDialog dialog = new CompanyDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                id, str(r, COL_NAME), str(r, COL_INDUSTRY), str(r, COL_URL));
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }
        try {
            jobapplicationtracker.model.Company c = new jobapplicationtracker.model.Company();
            c.setId(id);
            c.setName(dialog.getCompanyName());
            c.setIndustry(dialog.getIndustry());
            c.setUrl(dialog.getUrl());
            dao.update(c);
            loadData();
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            warn("Cannot update company",
                    "A company named \"" + dialog.getCompanyName() + "\" already exists.");
            loadData();
        } catch (java.sql.SQLException ex) {
            showError("Could not update company", ex);
        }
    }

    // ---------------------------------------------------------------------
    // Delete: blocked while the company still has applications
    // ---------------------------------------------------------------------
    private void deleteRow(int viewRow) {
        if (viewRow < 0) {
            return;
        }
        int r = recent_table.convertRowIndexToModel(viewRow);
        int id = idOf(r);
        String name = str(r, COL_NAME);
        try {
            if (dao.hasApplications(id)) {
                warn("Cannot delete company",
                        name + " still has applications.\nDelete or reassign them first.");
                return;
            }
            int choice = javax.swing.JOptionPane.showConfirmDialog(this,
                    "Delete " + name + "?\nThis cannot be undone.", "Delete company",
                    javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);
            if (choice == javax.swing.JOptionPane.YES_OPTION) {
                dao.delete(id);
                loadData();
            }
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            // Safety net: an application was added to this company a moment ago
            warn("Cannot delete company",
                    name + " is still used by an application.\nDelete or reassign it first.");
            loadData();
        } catch (java.sql.SQLException ex) {
            showError("Could not delete company", ex);
        }
    }

    private void applyFilter() {
        String q = db_search_box.getText().trim();
        sorter.setRowFilter(q.isEmpty() ? null : javax.swing.RowFilter.regexFilter(
                "(?i)" + java.util.regex.Pattern.quote(q), COL_NAME, COL_INDUSTRY));
    }

    // =====================================================================
    // Helpers
    // =====================================================================
    private String str(int modelRow, int col) {
        Object v = model.getValueAt(modelRow, col);
        return v == null ? "" : v.toString();
    }

    private void fixWidth(javax.swing.table.TableColumn c, int w) {
        c.setMinWidth(w);
        c.setMaxWidth(w);
        c.setPreferredWidth(w);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        db_search_box = new javax.swing.JTextField();
        recent_scroll = new javax.swing.JScrollPane();
        recent_table = new javax.swing.JTable();
        application_btn = new javax.swing.JButton();

        setBackground(new java.awt.Color(31, 31, 31));

        recent_table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Industry", "URL", "Action"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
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
        }

        application_btn.setForeground(new java.awt.Color(255, 255, 255));
        application_btn.setIcon(new javax.swing.ImageIcon(getClass().getResource("/jobapplicationtracker/resources/icons/add.png"))); // NOI18N
        application_btn.setText("Add Company");
        application_btn.setIconTextGap(8);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(recent_scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 583, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(db_search_box, javax.swing.GroupLayout.PREFERRED_SIZE, 417, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(application_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(31, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(db_search_box, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(application_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(recent_scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 442, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(205, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton application_btn;
    private javax.swing.JTextField db_search_box;
    private javax.swing.JScrollPane recent_scroll;
    private javax.swing.JTable recent_table;
    // End of variables declaration//GEN-END:variables
}
