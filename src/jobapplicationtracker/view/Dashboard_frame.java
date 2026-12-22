/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package jobapplicationtracker.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Image;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.SwingConstants;
import jobapplicationtracker.config.FontConfig;

/**
 *
 * @author Acer Nitro
 */
public class Dashboard_frame extends javax.swing.JFrame {

    private int mouseX;
    private int mouseY;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Dashboard_frame.class.getName());
    private static final Color TITLE_BAR_COLOR = new Color(9, 12, 19);

    /**
     * Creates new form Dashboard_frame
     */
    public Dashboard_frame() {
        setUndecorated(true);

        // Make JFrame background transparent
        setBackground(new Color(9, 12, 19, 100));

        initComponents();
        setupPages();

        // Custom title bar (must come after initComponents and before setShape)
        addTitleBar();

        setResizable(false);
        setLocationRelativeTo(null);

        // Rounded JFrame corners
        setShape(new RoundRectangle2D.Double(
                0, 0,
                getWidth(),
                getHeight(),
                25, 25
        ));
    }

    // =====================================================================
    // Pages (CardLayout) + sidebar navigation
    // =====================================================================
    // ---- Sidebar styling ----
    private static final String NAV_ICON_PATH = "/jobapplicationtracker/resources/icons/";
    private static final int NAV_ICON_SIZE = 20;
    private static final Color NAV_ACTIVE_BG = new Color(26, 38, 64);
    private static final Color NAV_ACTIVE_FG = new Color(112, 165, 255);
    private static final Color NAV_IDLE_BG = Color.BLACK;               // same as the sidebar
    private static final Color NAV_IDLE_FG = new Color(0xC9C9C9);

// button -> { idle icon, active icon }
    private final Map<JButton, Icon[]> navIcons = new LinkedHashMap<>();

    private void setupSidebar() {
        // PLACEHOLDERS: replace with your real icon file names
        addNav(dashboard_button, "layout (1).png", "layout.png");
        addNav(application_button, "briefcase.png", "briefcase (1).png");
        addNav(company_button, "building (3).png", "building (2).png");
    }

    private void addNav(JButton b, String idleIcon, String activeIcon) {
        navIcons.put(b, new Icon[]{loadNavIcon(idleIcon), loadNavIcon(activeIcon)});

        b.setHorizontalAlignment(SwingConstants.LEFT);   // icon + text on the left
        b.setIconTextGap(14);
        b.setFocusable(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty("FlatLaf.style",
                "arc: 12; borderWidth: 0; focusWidth: 0; margin: 0,16,0,16");
    }

    /**
     * Loads and scales an icon. Returns null if the file is missing
     * (placeholder).
     */
    private Icon loadNavIcon(String file) {
        java.net.URL url = getClass().getResource(NAV_ICON_PATH + file);
        if (url == null) {
            return null;
        }
        Image img = new ImageIcon(url).getImage()
                .getScaledInstance(NAV_ICON_SIZE, NAV_ICON_SIZE, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private java.awt.CardLayout cardLayout;
    private dashboard_panel dashboardPage;
    private applications_panel applicationsPage;
    private companies_panel companiesPage;

    private void setupPages() {

        cardLayout = new java.awt.CardLayout();
        jPanel2.setLayout(cardLayout);
        jPanel2.setPreferredSize(new Dimension(638, 741)); // keeps the content area's size

        dashboardPage = new dashboard_panel();
        applicationsPage = new applications_panel();
        companiesPage = new companies_panel();

        jPanel2.add(dashboardPage, "dashboard");
        jPanel2.add(applicationsPage, "applications");
        jPanel2.add(companiesPage, "companies");

        dashboard_button.addActionListener(e -> showPage("dashboard", dashboard_button));
        application_button.addActionListener(e -> showPage("applications", application_button));
        company_button.addActionListener(e -> showPage("companies", company_button));
        setupSidebar();
        showPage("dashboard", dashboard_button); // first page on startup
    }

    private void showPage(String name, JButton active) {
        // Reload the data of the page we are about to show
        if ("dashboard".equals(name)) {
            dashboardPage.refresh();
        } else if ("applications".equals(name)) {
            applicationsPage.refresh();
        } else if ("companies".equals(name)) {
            companiesPage.refresh();
        }

        cardLayout.show(jPanel2, name);

        // highlight the active sidebar button
            // highlight the active sidebar button
    for (Map.Entry<JButton, Icon[]> en : navIcons.entrySet()) {
        JButton b = en.getKey();
        boolean isActive = (b == active);
        b.setIcon(en.getValue()[isActive ? 1 : 0]);          // active icon vs idle icon
        b.setBackground(isActive ? NAV_ACTIVE_BG : NAV_IDLE_BG);
        b.setForeground(isActive ? NAV_ACTIVE_FG : NAV_IDLE_FG);
        b.setFont(FontConfig.loadInter(isActive ? "Inter-Bold.ttf" : "Inter-Regular.ttf", 14f));
    }
    }

    // =====================================================================
    // Custom title bar
    // =====================================================================
    private void addTitleBar() {
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(TITLE_BAR_COLOR);
        titleBar.setPreferredSize(new Dimension(0, 40));

        // Title
        JLabel titleLabel = new JLabel("Job Tracker");
        titleLabel.setForeground(new Color(112, 165, 255));
        titleLabel.setFont(loadFont("/jobapplicationtracker/resources/fonts/Inter-Bold.ttf", 14f)
                .deriveFont(Font.BOLD));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));

        // Exit button
        JButton exitButton = new JButton("✕");
        exitButton.setForeground(Color.WHITE);
        exitButton.setBackground(TITLE_BAR_COLOR);
        exitButton.setFocusPainted(false);
        exitButton.setBorderPainted(false);
        exitButton.setContentAreaFilled(false);
        exitButton.setOpaque(true);
        exitButton.setPreferredSize(new Dimension(50, 40));
        exitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exitButton.addActionListener(e -> System.exit(0));

        // Red hover effect
        exitButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                exitButton.setBackground(new Color(220, 53, 69));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                exitButton.setBackground(TITLE_BAR_COLOR);
            }
        });

        titleBar.add(titleLabel, BorderLayout.WEST);
        titleBar.add(exitButton, BorderLayout.EAST);

        // Drag the window by the title bar
        titleBar.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }
        });

        titleBar.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                setLocation(e.getXOnScreen() - mouseX, e.getYOnScreen() - mouseY);
            }
        });

        // Wrap the existing content and put the title bar on top
        Container oldContent = getContentPane();
        JPanel root = new JPanel(new BorderLayout());
        root.add(titleBar, BorderLayout.NORTH);
        root.add(oldContent, BorderLayout.CENTER);
        setContentPane(root);
        pack();
    }

    private Font loadFont(String path, float size) {
        try (java.io.InputStream is = getClass().getResourceAsStream(path)) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, is);
            return font.deriveFont(size);
        } catch (Exception e) {
            logger.log(java.util.logging.Level.WARNING, "Font failed to load", e);
            return new Font("Segoe UI", Font.PLAIN, (int) size); // fallback
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        dashboard_button = new javax.swing.JButton();
        application_button = new javax.swing.JButton();
        company_button = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 0, 0));

        dashboard_button.setText("Dashboard");

        application_button.setText("Applications");

        company_button.setText("Companies");
        company_button.addActionListener(this::company_buttonActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 644, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 741, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dashboard_button, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(application_button, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(company_button, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 245, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(dashboard_button, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(application_button, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(company_button, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(575, Short.MAX_VALUE))
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void company_buttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_company_buttonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_company_buttonActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Dashboard_frame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton application_button;
    private javax.swing.JButton company_button;
    private javax.swing.JButton dashboard_button;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    // End of variables declaration//GEN-END:variables
}
