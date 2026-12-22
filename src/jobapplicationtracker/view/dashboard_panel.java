/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package jobapplicationtracker.view;

import jobapplicationtracker.config.FontConfig;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import jobapplicationtracker.config.FontConfig;
import jobapplicationtracker.dao.ApplicationDAO;
import jobapplicationtracker.model.Application;

/**
 *
 * @author Acer Nitro
 */
public class dashboard_panel extends javax.swing.JPanel {

    private static final int RECENT_LIMIT = 5;      // rows in the "Recent applications" table
    private static final int PIPELINE_LIMIT = 3;    // cards shown per pipeline column
    private static final DateTimeFormatter DATE_FMT
            = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    private final ApplicationDAO dao = new ApplicationDAO();
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;

    /**
     * Creates new form dashboard_panel
     */
    public dashboard_panel() {
        initComponents();
        styleComponents();
        setupRecentTable();
        setupActions();
        loadData();
    }

    public void refresh() {
        loadData();
    }

    // =====================================================================
    // Styling (fonts, rounded cards, search box, button)
    // =====================================================================
    private void styleComponents() {
        db_search_box.putClientProperty("FlatLaf.style",
                "arc: 14;"
                + "borderWidth: 2;"
                + "borderColor: #999999;"
                + "focusedBorderColor: #CCCCCC;"
                + "background: #1F1F1F;"
                + "foreground: #DCE1EB;"
                + "margin: 10,14,10,14");
        db_search_box.putClientProperty("JTextField.placeholderText", "Search company or role");
        db_search_box.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));

        application_btn.setFont(FontConfig.loadInter("Inter-Bold.ttf", 13f));
        application_btn.putClientProperty("FlatLaf.style",
                "arc: 14;"
                + "background: #257DE0");

        total_applied_panel.putClientProperty("FlatLaf.style", "arc: 14");
        offers_panel.putClientProperty("FlatLaf.style", "arc: 14");
        response_panel.putClientProperty("FlatLaf.style", "arc: 14");
        interview_panel.putClientProperty("FlatLaf.style", "arc: 14");

        pipeline_label1.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        pipeline_label2.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        pipeline_label3.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        pipeline_label4.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));

        pipeline_label6.setFont(FontConfig.loadInter("Inter-Bold.ttf", 28f));
        pipeline_label7.setFont(FontConfig.loadInter("Inter-Bold.ttf", 28f));
        pipeline_label8.setFont(FontConfig.loadInter("Inter-Bold.ttf", 28f));
        pipeline_label9.setFont(FontConfig.loadInter("Inter-Bold.ttf", 28f));

        pipeline_label.setFont(FontConfig.loadInter("Inter-Bold.ttf", 16f));
        jLabel1.setFont(FontConfig.loadInter("Inter-Bold.ttf", 16f));
    }

    // =====================================================================
    // Recent applications table (set up once; rows are filled by loadData)
    // =====================================================================
    private void setupRecentTable() {
        model = new DefaultTableModel(new Object[][]{},
                new String[]{"Company", "Role", "Date", "Status"}) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        recent_table.setModel(model);

        java.awt.Color bg = new java.awt.Color(0x1F1F1F);
        java.awt.Color line = new java.awt.Color(0x2E2E2E);
        java.awt.Color text = new java.awt.Color(0xE6E6E6);
        java.awt.Color muted = new java.awt.Color(0x8A8A8A);

        // Rows
        recent_table.setBackground(bg);
        recent_table.setForeground(text);
        recent_table.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        recent_table.setRowHeight(36);
        recent_table.setShowVerticalLines(false);
        recent_table.setShowHorizontalLines(true);
        recent_table.setGridColor(line);
        recent_table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        recent_table.setSelectionBackground(new java.awt.Color(0x1C2633));
        recent_table.setSelectionForeground(text);
        recent_table.setFocusable(false);
        recent_table.setFillsViewportHeight(true);

        // Padding for normal cells
        recent_table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v,
                    boolean sel, boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, false, r, c);
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        });

        // Status pills
        StatusPillRenderer pill = new StatusPillRenderer();
        pill.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        recent_table.getColumnModel().getColumn(3).setCellRenderer(pill);

        // Header
        javax.swing.table.JTableHeader header = recent_table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v,
                    boolean sel, boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, v, false, false, r, c);
                setHorizontalAlignment(LEFT);
                setBackground(bg);
                setForeground(muted);
                setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
                setBorder(javax.swing.BorderFactory.createCompoundBorder(
                        javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, line),
                        javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10)));
                return this;
            }
        });

        // Scroll pane
        recent_scroll.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        recent_scroll.getViewport().setBackground(bg);

        // Search box filters the recent table by company or role
        sorter = new TableRowSorter<>(model);
        recent_table.setRowSorter(sorter);
    }

    // =====================================================================
    // Buttons and search
    // =====================================================================
    private void setupActions() {
        application_btn.addActionListener(e -> addApplication());

        db_search_box.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
    }

    private void applyFilter() {
        String q = db_search_box.getText().trim();
        sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter(
                "(?i)" + Pattern.quote(q), 0, 1));   // Company, Role
    }

    private void addApplication() {
        AddApplicationDialog dialog = new AddApplicationDialog(SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }
        try {
            Application a = new Application();
            a.setCompanyId(dialog.getCompanyId());
            a.setRole(dialog.getRole());
            a.setApplicationDate(dialog.getDate().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate());
            a.setStatus(dialog.getStatus());
            a.setJobUrl(dialog.getUrl());
            a.setNotes(dialog.getNotes());
            dao.insert(a);
            loadData();
        } catch (SQLException ex) {
            showError("Could not add application", ex);
        }
    }

    // =====================================================================
    // Database -> screen
    // =====================================================================
    private void loadData() {
        try {
            List<Application> all = dao.findAll();   // newest first
            updateCards(all);
            updatePipeline(all);
            updateRecent(all);
        } catch (SQLException ex) {
            showError("Could not load dashboard", ex);
        }
    }

    /**
     * The four number cards at the top.
     */
    private void updateCards(List<Application> all) {
        int total = all.size();
        int interviewing = count(all, "Interviewing");
        int offers = count(all, "Offer");
        int rejected = count(all, "Rejected");

        // Response rate = applications that got any answer (anything past "Applied")
        int responded = interviewing + offers + rejected;
        int rate = total == 0 ? 0 : Math.round(responded * 100f / total);

        pipeline_label6.setText(String.valueOf(total));          // Total Applied
        pipeline_label8.setText(String.valueOf(interviewing));   // Interviews
        pipeline_label7.setText(String.valueOf(offers));         // Offers
        pipeline_label9.setText(rate + "%");                     // Response Rate
    }

    /**
     * The Applied / Interviewing / Offer columns (latest few of each).
     */
    private void updatePipeline(List<Application> all) {
        pipeline_container.removeAll();
        pipeline_container.add(buildColumn("Applied", all));
        pipeline_container.add(buildColumn("Interviewing", all));
        pipeline_container.add(buildColumn("Offer", all));
        pipeline_container.revalidate();
        pipeline_container.repaint();
    }

    private PipelineColumn buildColumn(String status, List<Application> all) {
        PipelineColumn column = new PipelineColumn(status);
        int shown = 0;
        for (Application a : all) {
            if (status.equals(a.getStatus())) {
                column.addCard(a.getRole(), a.getCompanyName());
                if (++shown == PIPELINE_LIMIT) {
                    break;
                }
            }
        }
        return column;
    }

    /**
     * The "Recent applications" table.
     */
    private void updateRecent(List<Application> all) {
        model.setRowCount(0);
        int n = Math.min(RECENT_LIMIT, all.size());
        for (int i = 0; i < n; i++) {
            Application a = all.get(i);
            model.addRow(new Object[]{
                a.getCompanyName(),
                a.getRole(),
                a.getApplicationDate().format(DATE_FMT),
                a.getStatus()
            });
        }
    }

    // =====================================================================
    // Helpers
    // =====================================================================
    private static int count(List<Application> all, String status) {
        int n = 0;
        for (Application a : all) {
            if (status.equals(a.getStatus())) {
                n++;
            }
        }
        return n;
    }

    private void showError(String title, Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), title, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jRadioButtonMenuItem1 = new javax.swing.JRadioButtonMenuItem();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        db_search_box = new javax.swing.JTextField();
        application_btn = new javax.swing.JButton();
        card_panel = new javax.swing.JPanel();
        total_applied_panel = new javax.swing.JPanel();
        pipeline_label1 = new javax.swing.JLabel();
        pipeline_label6 = new javax.swing.JLabel();
        interview_panel = new javax.swing.JPanel();
        pipeline_label2 = new javax.swing.JLabel();
        pipeline_label8 = new javax.swing.JLabel();
        offers_panel = new javax.swing.JPanel();
        pipeline_label3 = new javax.swing.JLabel();
        pipeline_label7 = new javax.swing.JLabel();
        response_panel = new javax.swing.JPanel();
        pipeline_label4 = new javax.swing.JLabel();
        pipeline_label9 = new javax.swing.JLabel();
        pipeline_label = new javax.swing.JLabel();
        pipeline_container = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        recent_scroll = new javax.swing.JScrollPane();
        recent_table = new javax.swing.JTable();

        jRadioButtonMenuItem1.setSelected(true);
        jRadioButtonMenuItem1.setText("jRadioButtonMenuItem1");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        setBackground(new java.awt.Color(31, 31, 31));
        setMaximumSize(new java.awt.Dimension(637, 741));
        setMinimumSize(new java.awt.Dimension(637, 741));

        application_btn.setForeground(new java.awt.Color(255, 255, 255));
        application_btn.setIcon(new javax.swing.ImageIcon(getClass().getResource("/jobapplicationtracker/resources/icons/add.png"))); // NOI18N
        application_btn.setText("Add Application");
        application_btn.setIconTextGap(8);

        card_panel.setBackground(new java.awt.Color(31, 31, 31));
        card_panel.setLayout(new java.awt.GridLayout(1, 4, 18, 0));

        total_applied_panel.setBackground(new java.awt.Color(42, 42, 42));

        pipeline_label1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        pipeline_label1.setForeground(new java.awt.Color(153, 153, 153));
        pipeline_label1.setText("Total Applied");

        pipeline_label6.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        pipeline_label6.setForeground(new java.awt.Color(255, 255, 255));
        pipeline_label6.setText("48");

        javax.swing.GroupLayout total_applied_panelLayout = new javax.swing.GroupLayout(total_applied_panel);
        total_applied_panel.setLayout(total_applied_panelLayout);
        total_applied_panelLayout.setHorizontalGroup(
            total_applied_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(total_applied_panelLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(total_applied_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(total_applied_panelLayout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addComponent(pipeline_label1))
                    .addComponent(pipeline_label6))
                .addContainerGap(27, Short.MAX_VALUE))
        );
        total_applied_panelLayout.setVerticalGroup(
            total_applied_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(total_applied_panelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pipeline_label1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pipeline_label6)
                .addContainerGap(11, Short.MAX_VALUE))
        );

        card_panel.add(total_applied_panel);

        interview_panel.setBackground(new java.awt.Color(42, 42, 42));

        pipeline_label2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        pipeline_label2.setForeground(new java.awt.Color(153, 153, 153));
        pipeline_label2.setText("Interviews");

        pipeline_label8.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        pipeline_label8.setForeground(new java.awt.Color(255, 255, 255));
        pipeline_label8.setText("9");

        javax.swing.GroupLayout interview_panelLayout = new javax.swing.GroupLayout(interview_panel);
        interview_panel.setLayout(interview_panelLayout);
        interview_panelLayout.setHorizontalGroup(
            interview_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(interview_panelLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(interview_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pipeline_label2)
                    .addComponent(pipeline_label8))
                .addContainerGap(51, Short.MAX_VALUE))
        );
        interview_panelLayout.setVerticalGroup(
            interview_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(interview_panelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pipeline_label2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pipeline_label8)
                .addContainerGap(11, Short.MAX_VALUE))
        );

        card_panel.add(interview_panel);

        offers_panel.setBackground(new java.awt.Color(42, 42, 42));

        pipeline_label3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        pipeline_label3.setForeground(new java.awt.Color(153, 153, 153));
        pipeline_label3.setText("Offers");

        pipeline_label7.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        pipeline_label7.setForeground(new java.awt.Color(255, 255, 255));
        pipeline_label7.setText("2");

        javax.swing.GroupLayout offers_panelLayout = new javax.swing.GroupLayout(offers_panel);
        offers_panel.setLayout(offers_panelLayout);
        offers_panelLayout.setHorizontalGroup(
            offers_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(offers_panelLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(offers_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pipeline_label3)
                    .addComponent(pipeline_label7))
                .addContainerGap(77, Short.MAX_VALUE))
        );
        offers_panelLayout.setVerticalGroup(
            offers_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(offers_panelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pipeline_label3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pipeline_label7)
                .addContainerGap(11, Short.MAX_VALUE))
        );

        card_panel.add(offers_panel);

        response_panel.setBackground(new java.awt.Color(42, 42, 42));

        pipeline_label4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        pipeline_label4.setForeground(new java.awt.Color(153, 153, 153));
        pipeline_label4.setText("Response Rate");

        pipeline_label9.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        pipeline_label9.setForeground(new java.awt.Color(255, 255, 255));
        pipeline_label9.setText("31");

        javax.swing.GroupLayout response_panelLayout = new javax.swing.GroupLayout(response_panel);
        response_panel.setLayout(response_panelLayout);
        response_panelLayout.setHorizontalGroup(
            response_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(response_panelLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(response_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pipeline_label4)
                    .addComponent(pipeline_label9))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        response_panelLayout.setVerticalGroup(
            response_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(response_panelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pipeline_label4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pipeline_label9)
                .addContainerGap(11, Short.MAX_VALUE))
        );

        card_panel.add(response_panel);

        pipeline_label.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        pipeline_label.setForeground(new java.awt.Color(255, 255, 255));
        pipeline_label.setText("Pipeline");

        pipeline_container.setBackground(new java.awt.Color(31, 31, 31));
        pipeline_container.setLayout(new java.awt.GridLayout(1, 3, 18, 0));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Recent applications");

        recent_table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Company", "Role", "Date", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        recent_scroll.setViewportView(recent_table);
        if (recent_table.getColumnModel().getColumnCount() > 0) {
            recent_table.getColumnModel().getColumn(0).setResizable(false);
            recent_table.getColumnModel().getColumn(1).setResizable(false);
        }

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel1)
                    .addComponent(pipeline_label)
                    .addComponent(card_panel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(db_search_box, javax.swing.GroupLayout.PREFERRED_SIZE, 394, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(application_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pipeline_container, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(recent_scroll))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(db_search_box, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(application_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(card_panel, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(pipeline_label)
                .addGap(18, 18, 18)
                .addComponent(pipeline_container, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 242, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(recent_scroll, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton application_btn;
    private javax.swing.JPanel card_panel;
    private javax.swing.JTextField db_search_box;
    private javax.swing.JPanel interview_panel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JRadioButtonMenuItem jRadioButtonMenuItem1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JPanel offers_panel;
    private javax.swing.JPanel pipeline_container;
    private javax.swing.JLabel pipeline_label;
    private javax.swing.JLabel pipeline_label1;
    private javax.swing.JLabel pipeline_label2;
    private javax.swing.JLabel pipeline_label3;
    private javax.swing.JLabel pipeline_label4;
    private javax.swing.JLabel pipeline_label6;
    private javax.swing.JLabel pipeline_label7;
    private javax.swing.JLabel pipeline_label8;
    private javax.swing.JLabel pipeline_label9;
    private javax.swing.JScrollPane recent_scroll;
    private javax.swing.JTable recent_table;
    private javax.swing.JPanel response_panel;
    private javax.swing.JPanel total_applied_panel;
    // End of variables declaration//GEN-END:variables
}
