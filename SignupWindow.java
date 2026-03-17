import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SignupWindow extends JFrame {
    private JTextField nameField, emailField, phoneField;
    private JPasswordField passField;
    private MenuWindow parent;

    SignupWindow(MenuWindow parent) {
        this.parent = parent;
        setTitle("Customer Signup");
        setSize(420, 280);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(6,2,6,6));

        add(new JLabel("Name:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Email:"));
        emailField = new JTextField();
        add(emailField);

        add(new JLabel("Phone:"));
        phoneField = new JTextField();
        add(phoneField);

        add(new JLabel("Password:"));
        passField = new JPasswordField();
        add(passField);

        // login button (navigate to login window)
        JButton gotoLogin = new JButton("Login");
        gotoLogin.addActionListener(e -> {
            dispose();
            new CustomerLoginWindow(parent);
        });

        // create account button
        JButton create = new JButton("Create Account");
        create.addActionListener(e -> createAccount());

        add(gotoLogin);
        add(create);

        setVisible(true);
    }

    private void createAccount() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String pass = String.valueOf(passField.getPassword()).trim();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill required fields (name,email,password).");
            return;
        }

        try (Connection con = DB.getCon();
             PreparedStatement ps = con.prepareStatement(
                 "INSERT INTO customers(name, email, phone, password) VALUES (?, ?, ?, ?)")) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, pass); // plain password (as requested)

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Account created successfully. Login please.");
            dispose();
            new CustomerLoginWindow(parent);

        } catch (SQLIntegrityConstraintViolationException ex) {
            // duplicate email
            JOptionPane.showMessageDialog(this, "Email already exists. Please login or use another email.");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }
}
