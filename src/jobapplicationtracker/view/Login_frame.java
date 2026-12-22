/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package jobapplicationtracker.view;

import java.awt.Color;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import jobapplicationtracker.config.FontConfig;

/**
 *
 * @author Acer Nitro
 */
public class Login_frame extends javax.swing.JFrame {

    private static final String VALID_USER = "user";
    private static final String VALID_PASS = "password";

    private int mouseX;
    private int mouseY;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Login_frame.class.getName());

    /**
     * Creates new form Login_frame
     */
     public Login_frame() {
        setUndecorated(true);
        
        // Make JFrame background transparent
        setBackground(new Color(9, 12, 19, 100));

        initComponents();

        setResizable(false);
        setLocationRelativeTo(null);

        // Rounded JFrame corners
        setShape(new RoundRectangle2D.Double(
                0, 0,
                getWidth(),
                getHeight(),
                25, 25
        ));

        // Your draggable JFrame code
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }
        });

        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseDragged(java.awt.event.MouseEvent e) {
                int x = e.getXOnScreen() - mouseX;
                int y = e.getYOnScreen() - mouseY;

                setLocation(x, y);
            }
        });

        jLabel1.setFont(
                FontConfig.loadInter("Inter-Bold.ttf", 11f)
        );
        jLabel2.setFont(
                FontConfig.loadInter("Inter-Medium.ttf", 28f)
        );

        jLabel3.setFont(
                FontConfig.loadInter("Inter-Regular.ttf", 13f)
        );

        jLabel4.setFont(
                FontConfig.loadInter("Inter-Medium.ttf", 13f));

        username_box.setBackground(new Color(19, 30, 45));
        username_box.setForeground(new Color(220, 225, 235));

        username_box.putClientProperty("FlatLaf.style",
                "arc: 12;"
                + "borderWidth: 1;"
                + "borderColor: #303E50;"
                + "focusedBorderColor: #5082BE;"
                + "background: #131E2D;"
                + "foreground: #DCE1EB;"
                + "margin: 10,14,10,14");
        username_box.putClientProperty("JTextField.placeholderText", "Enter your login");
        username_box.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));
        
        
        jLabel5.setFont(
                FontConfig.loadInter("Inter-Medium.ttf", 13f));
        
        password_box.setBackground(new Color(19, 30, 45));
        password_box.setForeground(new Color(220, 225, 235));

        password_box.putClientProperty("FlatLaf.style",
                "arc: 12;"
                + "borderWidth: 1;"
                + "borderColor: #303E50;"
                + "focusedBorderColor: #5082BE;"
                + "background: #131E2D;"
                + "foreground: #DCE1EB;"
                + "margin: 10,14,10,14");
        password_box.putClientProperty("JTextField.placeholderText", "Enter your Password");
        password_box.setFont(FontConfig.loadInter("Inter-Regular.ttf", 14f));
        
        
        login_btn.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));
        login_btn.putClientProperty("FlatLaf.style",
                "arc: 14;");
        
        close_btn.putClientProperty("FlatLaf.style",
                "arc: 14;");
        
        close_btn.setFont(FontConfig.loadInter("Inter-Bold.ttf", 14f));

        setupValidation();
    }

    // =====================================================================
    // Validation helpers
    // =====================================================================
    private void setupValidation() {
        // Enter key = Login button
        getRootPane().setDefaultButton(login_btn);

        // Remove the red outline as soon as the user starts typing again
        DocumentListener clear = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { clearErrors(); }
            @Override public void removeUpdate(DocumentEvent e)  { clearErrors(); }
            @Override public void changedUpdate(DocumentEvent e) { clearErrors(); }
        };
        username_box.getDocument().addDocumentListener(clear);
        password_box.getDocument().addDocumentListener(clear);
    }

    private void markError(JComponent c) {
        c.putClientProperty("JComponent.outline", "error");   // FlatLaf red outline
    }

    private void clearErrors() {
        username_box.putClientProperty("JComponent.outline", null);
        password_box.putClientProperty("JComponent.outline", null);
    }

    private void showMessage(String message) {
        javax.swing.JOptionPane.showMessageDialog(this, message,
                "Login failed", JOptionPane.WARNING_MESSAGE);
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
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        username_box = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        password_box = new javax.swing.JPasswordField();
        close_btn = new javax.swing.JButton();
        login_btn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 0, 0));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(112, 165, 255));
        jLabel1.setText("JOB TRACKER");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Welcome back");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(156, 170, 192));
        jLabel3.setText("Log in to keep your next move on track.");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Login");

        username_box.setBackground(new java.awt.Color(17, 28, 45));
        username_box.setToolTipText("Enter your username");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Password");

        close_btn.setBackground(new java.awt.Color(9, 12, 19));
        close_btn.setForeground(new java.awt.Color(255, 255, 255));
        close_btn.setText("Close");
        close_btn.addActionListener(this::close_btnActionPerformed);

        login_btn.setBackground(new java.awt.Color(37, 99, 235));
        login_btn.setForeground(new java.awt.Color(255, 255, 255));
        login_btn.setText("Login");
        login_btn.addActionListener(this::login_btnActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(close_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 336, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel5)
                        .addComponent(jLabel4)
                        .addComponent(jLabel3)
                        .addComponent(jLabel2)
                        .addComponent(jLabel1)
                        .addComponent(username_box)
                        .addComponent(password_box)
                        .addComponent(login_btn, javax.swing.GroupLayout.DEFAULT_SIZE, 336, Short.MAX_VALUE)))
                .addContainerGap(33, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addGap(49, 49, 49)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(username_box, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(password_box, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 21, Short.MAX_VALUE)
                .addComponent(login_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(close_btn, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(23, 23, 23))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void close_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_close_btnActionPerformed
        System.exit(0);        // TODO add your handling code here:
    }//GEN-LAST:event_close_btnActionPerformed

    private void login_btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_login_btnActionPerformed
        String user = username_box.getText().trim();
        String pass = new String(password_box.getPassword());

        clearErrors();

        // 1) Empty fields
        if (user.isEmpty() || pass.isEmpty()) {
            if (user.isEmpty()) {
                markError(username_box);
            }
            if (pass.isEmpty()) {
                markError(password_box);
            }
            showMessage("Please enter your login and password.");
            return;
        }

        // 2) Wrong credentials
        if (!VALID_USER.equals(user) || !VALID_PASS.equals(pass)) {
            password_box.setText("");        // clear first (this also clears the outline)...
            markError(username_box);         // ...then mark both fields red
            markError(password_box);
            showMessage("Incorrect login or password.");
            password_box.requestFocusInWindow();
            return;
        }

        // 3) Success
        new Dashboard_frame().setVisible(true);
        dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_login_btnActionPerformed

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton close_btn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JButton login_btn;
    private javax.swing.JPasswordField password_box;
    private javax.swing.JTextField username_box;
    // End of variables declaration//GEN-END:variables
}
