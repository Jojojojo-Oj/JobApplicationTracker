package jobapplicationtracker;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import jobapplicationtracker.view.Login_frame;

public class JobApplicationTracker {

    public static void main(String[] args) {
        FlatDarkLaf.setup();
        UIManager.put("TextComponent.arc", 12);
        SwingUtilities.invokeLater(() -> {
            Login_frame frame = new Login_frame();
            frame.setVisible(true);
        });
    }
}