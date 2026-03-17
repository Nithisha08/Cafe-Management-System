import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AuthDialog extends JDialog {

    private MenuWindow parent;
    private CardLayout cards;
    private JPanel cardPanel;

    public AuthDialog(MenuWindow parent) {
        super((Frame)null, "Authenticate", true);
        this.parent = parent;
        setSize(420, 300);
        setLocationRelativeTo(parent);

        cards = new CardLayout();
        cardPanel = new JPanel(cards);

        cardPanel.add(new SignupPanel(this), "signup");
        cardPanel.add(new LoginPanel(this), "login");

        JPanel topButtons = new JPanel();
        JButton toSignup = new JButton("Signup");
        JButton toLogin = new JButton("Login");
        toSignup.addActionListener(e -> cards.show(cardPanel, "signup"));
        toLogin.addActionListener(e -> cards.show(cardPanel, "login"));

        topButtons.add(new JLabel("New user? Signup here / Already user? Login here"));
        topButtons.add(toSignup);
        topButtons.add(toLogin);

        setLayout(new BorderLayout());
        add(topButtons, BorderLayout.NORTH);
        add(cardPanel, BorderLayout.CENTER);
    }

    // Called by LoginPanel on success to close dialog
    public void authSuccess() {
        dispose();
    }
}

// SignupPanel nested class file-like
class SignupPanel extends JPanel {
    private AuthDialog parent;
    private JTextField nameField, emailField, phoneField;
    private JPasswordField passField;

    SignupPanel(AuthDialog parent) {
        this.parent = parent;
        setLayout(new GridLayout(6,1,6,6));
        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        passField = new JPasswordField();

        add(new JLabel("Name:"));
        add(nameField);
        add(new JLabel("Email:"));
        add(emailField);
        add(new JLabel("Phone:"));
        add(phoneField);
        add(new JLabel("Password:"));
        add(passField);

        JPanel btns = new JPanel();
        JButton create = new JButton("Create Account");
        JButton goLogin = new JButton("Login");

        create.addActionListener(e -> createAccount());
        goLogin.addActionListener(e -> {
            // switch to login card
            parent.getContentPane().invalidate();
            CardLayout cl = (CardLayout)((JPanel)parent.getContentPane().getComponent(1)).getLayout();
            cl.show((JPanel)parent.getContentPane().getComponent(1), "login");
        });

        btns.add(create);
        btns.add(goLogin);
        add(btns);
    }

    private void createAccount() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String pwd = new String(passField.getPassword());

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        try (Connection con = DB.getCon()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO customers (name, email, phone, password) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, pwd); // plain password per your request
            ps.executeUpdate();

            // don't auto-login; show message and prompt to login
            JOptionPane.showMessageDialog(this, "Account created successfully. Login please.");
            // optionally clear inputs
            nameField.setText(""); emailField.setText(""); phoneField.setText(""); passField.setText("");
        } catch (SQLIntegrityConstraintViolationException dup) {
            JOptionPane.showMessageDialog(this, "Email already exists. Please login or use another email.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error creating account: " + ex.getMessage());
        }
    }
}

// LoginPanel in same file for simplicity
class LoginPanel extends JPanel {
    private AuthDialog parent;
    private JTextField emailField;
    private JPasswordField passField;

    LoginPanel(AuthDialog parent) {
        this.parent = parent;
        setLayout(new GridLayout(5,1,6,6));
        emailField = new JTextField();
        passField = new JPasswordField();

        add(new JLabel("Email:"));
        add(emailField);
        add(new JLabel("Password:"));
        add(passField);

        JPanel btns = new JPanel();
        JButton login = new JButton("Login");
        JButton goSignup = new JButton("Signup");

        login.addActionListener(e -> doLogin());
        goSignup.addActionListener(ev -> {
            JPanel cardPanel = (JPanel) parent.getContentPane().getComponent(1);
            CardLayout cl = (CardLayout) cardPanel.getLayout();
            cl.show(cardPanel, "signup");
        });

        btns.add(login);
        btns.add(goSignup);
        add(btns);
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String pwd = new String(passField.getPassword());

        if (email.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter email and password.");
            return;
        }

        try (Connection con = DB.getCon()) {
            PreparedStatement ps = con.prepareStatement("SELECT id FROM customers WHERE email=? AND password=?");
            ps.setString(1, email);
            ps.setString(2, pwd);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                Session.customerId = id;
                Session.customerEmail = email;
                // Close dialog and proceed to payment (MenuWindow will open payment after dialog)
                parent.authSuccess();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Login error: " + ex.getMessage());
        }
    }
}
