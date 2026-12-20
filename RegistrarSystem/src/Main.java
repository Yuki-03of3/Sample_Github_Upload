import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::login);
    }

    private static void login() {
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        Object[] form = {"Username", user, "Password", pass};
        while (JOptionPane.showConfirmDialog(null, form, "Registrar Login", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                if (!DBConnection.query("SELECT user_id FROM users WHERE username=? AND password=SHA2(?,256)",
                        user.getText().trim(), new String(pass.getPassword())).isEmpty()) {
                    dashboard();
                    return;
                }
                JOptionPane.showMessageDialog(null, "Invalid username or password.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage());
            }
        }
    }

    static JFrame dashboard() {
        JFrame frame = new JFrame("Registrar Management System");
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", new StudentsPanel());
        tabs.addTab("Courses", new CoursesPanel());
        tabs.addTab("Subjects", new SubjectsPanel());
        tabs.addTab("Enrollment", new EnrollmentModule());
        tabs.addTab("Enrollment Reports", new ReportsPanel());
        tabs.addChangeListener(e -> ((BasePanel) tabs.getSelectedComponent()).refresh());
        ((BasePanel) tabs.getSelectedComponent()).refresh();
        frame.add(tabs);
        frame.setSize(1100, 620);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
        return frame;
    }
}
