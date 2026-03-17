import javax.swing.*;
import java.awt.*;

public class CustomerChoiceWindow extends JFrame {
    MenuWindow parent;

    CustomerChoiceWindow(MenuWindow parent) {
        this.parent = parent;
        setTitle("Place Order - Customer");
        setSize(360, 160);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(4,1,6,6));

        JLabel lblNew = new JLabel("New user? Signup here");
        lblNew.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblNew);

        JButton signupBtn = new JButton("Signup");
        signupBtn.addActionListener(e -> {
            dispose();
            new SignupWindow(parent);
        });
        add(signupBtn);

        JLabel lblAlready = new JLabel("Already a user? Login here");
        lblAlready.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblAlready);

        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> {
            dispose();
            new CustomerLoginWindow(parent);
        });
        add(loginBtn);

        setVisible(true);
    }
}
