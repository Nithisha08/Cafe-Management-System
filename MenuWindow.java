import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;

public class MenuWindow extends JFrame {

    // ====== STATIC SINGLETON FOR REOPENING MENU WITHOUT LOSING ITEMS ======
    public static MenuWindow instance = null;

    public static void showMenu() {
        if (instance == null) {
            instance = new MenuWindow();
        } else {
            instance.setVisible(true);
        }
    }

    // Made public so other windows can read totals / items
    public HashMap<String, Integer> quantityMap = new HashMap<>();
    public HashMap<String, Double> priceMap = new HashMap<>();
    private HashMap<String, JTextField> qtyBoxMap = new HashMap<>();

    private JTextArea receiptArea;
    private JButton placeOrderBtn; // will be show/hidden via logic
    private JButton makePaymentBtn; // not used here (kept for symmetry)
    private JButton showReceiptBtn;
    private JButton resetBtn;

    public MenuWindow() {
        setTitle("Cafe Management System");
        setSize(900, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JSplitPane split = new JSplitPane();
        split.setDividerLocation(460);

        // Left panel: menu + controls
        JPanel left = new JPanel();
        left.setLayout(new GridLayout(0, 2, 10, 10));

        // Right panel: receipt header + content + placeOrder button
        JPanel right = new JPanel(new BorderLayout());
        receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        receiptArea.setText("==== RECEIPT ====\n"); // title only initially

        // Load menu items from DB
        loadMenu(left);

        // Buttons on left bottom
        showReceiptBtn = new JButton("Show Receipt");
        showReceiptBtn.addActionListener(e -> printReceipt());

        resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> resetQuantities());

        left.add(showReceiptBtn);
        left.add(resetBtn);

        // Place Order button on right (per request it must be on right window)
        placeOrderBtn = new JButton("Place Order");
        placeOrderBtn.addActionListener(e -> handlePlaceOrder());
        placeOrderBtn.setVisible(true); // always visible — it will manage auth internally

        right.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        right.add(placeOrderBtn, BorderLayout.SOUTH);

        split.setLeftComponent(new JScrollPane(left));
        split.setRightComponent(right);

        add(split);
        setVisible(true);
    }

    private void loadMenu(JPanel panel) {
        try (Connection con = DB.getCon()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM menu");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String item = rs.getString("item_name");
                double price = rs.getDouble("price");
                priceMap.put(item, price);
                quantityMap.put(item, 0);

                JButton itemBtn = new JButton(item + " - Rs " + price);
                JTextField qtyField = new JTextField("0");
                qtyField.setEditable(false);
                qtyField.setHorizontalAlignment(SwingConstants.CENTER);

                qtyBoxMap.put(item, qtyField);

                itemBtn.addActionListener(e -> {
                    int q = quantityMap.getOrDefault(item, 0) + 1;
                    quantityMap.put(item, q);
                    qtyField.setText(String.valueOf(q));
                });

                panel.add(itemBtn);
                panel.add(qtyField);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading menu: " + ex.getMessage());
        }
    }

    // Called by Show Receipt button
    public void printReceipt() {
        double subtotal = 0;
        receiptArea.setText("==== RECEIPT ====\n\n");

        for (String item : quantityMap.keySet()) {
            int qty = quantityMap.get(item);
            if (qty > 0) {
                double amount = qty * priceMap.get(item);
                subtotal += amount;
                receiptArea.append(item + " x " + qty + " = Rs " + amount + "\n");
            }
        }
        double tax = subtotal * 0.05;
        double total = subtotal + tax;

        receiptArea.append("\nSubtotal: Rs " + subtotal);
        receiptArea.append("\nTax (5%): Rs " + tax);
        receiptArea.append("\n---------------------------");
        receiptArea.append("\nTotal: Rs " + total);
    }

    public void resetQuantities() {
        for (String item : quantityMap.keySet()) {
            quantityMap.put(item, 0);
            JTextField f = qtyBoxMap.get(item);
            if (f != null) f.setText("0");
        }
        receiptArea.setText("==== RECEIPT ====\n");
        // don't change login/session state
    }

    // When Place Order clicked
    private void handlePlaceOrder() {
        // If user not logged in -> show auth dialog (signup/login)
        if (Session.customerId == 0) {
            AuthDialog auth = new AuthDialog(this);
            auth.setVisible(true);
            // AuthDialog will set Session.customerId when login successful
            // After dialog closes, check if logged in; if yes, open payment
            if (Session.customerId != 0) {
                openPaymentWindow();
            }
        } else {
            // already logged in
            openPaymentWindow();
        }
    }

    // Open payment window passing reference to this window so totals/items preserved
    private void openPaymentWindow() {
        PaymentWindow pay = new PaymentWindow(this);
        pay.setVisible(true);
    }
}
