import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginPage extends JFrame {
    JTextField txtUser;
    JPasswordField txtPass;

    LoginPage() {
        setTitle("Cafe Login (Admin)");
        setSize(320, 180);
        setLayout(new GridLayout(3, 2, 6, 6));
        setLocationRelativeTo(null);

        add(new JLabel("Username:"));
        txtUser = new JTextField("admin");
        add(txtUser);

        add(new JLabel("Password:"));
        txtPass = new JPasswordField("admin");
        add(txtPass);

        JButton btn = new JButton("Login");
        add(btn);

        btn.addActionListener(e -> doLogin());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    void doLogin() {
        String u = txtUser.getText().trim();
        String p = String.valueOf(txtPass.getPassword()).trim();
        try (Connection con = DB.getCon();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE username=? AND password=?")) {
            ps.setString(1, u);
            ps.setString(2, p);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                dispose();
                // Create single instance of MenuWindow
                MenuWindow.showMenu();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid admin login!");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }
}
