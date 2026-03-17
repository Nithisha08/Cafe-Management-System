import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.StringJoiner;

public class PaymentWindow extends JFrame {

    private MenuWindow parent;
    private JLabel subtotalLabel, taxLabel, totalLabel;

    public PaymentWindow(MenuWindow parent) {
    this.parent = parent;
    setTitle("Payment");
    setSize(420, 300);
    setLocationRelativeTo(parent);
    setLayout(new BorderLayout());

    JPanel info = new JPanel(new GridLayout(0,1,6,6));
    subtotalLabel = new JLabel();
    taxLabel = new JLabel();
    totalLabel = new JLabel();

    computeTotals();

    info.add(new JLabel("Order Summary:"));
    info.add(subtotalLabel);
    info.add(taxLabel);
    info.add(totalLabel);

    add(info, BorderLayout.CENTER);

    JPanel btns = new JPanel();
    JButton makePayment = new JButton("Make Payment");
    JButton addMore = new JButton("Add More Items");

    makePayment.addActionListener(e -> doPayment());
    addMore.addActionListener(e -> {
        this.dispose();
    });

    btns.add(makePayment);
    btns.add(addMore);

    add(btns, BorderLayout.SOUTH);
}


    // computes subtotal/tax/total using parent's public maps
    private double subtotal, tax, total;
    private void computeTotals() {
        subtotal = 0;
        for (String item : parent.quantityMap.keySet()) {
            int qty = parent.quantityMap.get(item);
            if (qty > 0) {
                subtotal += qty * parent.priceMap.get(item);
            }
        }
        tax = subtotal * 0.05;
        total = subtotal + tax;

        subtotalLabel.setText("Subtotal: Rs " + subtotal);
        taxLabel.setText("Tax (5%): Rs " + tax);
        totalLabel.setText("Total: Rs " + total);
    }

    // Called when clicking Make Payment
    private void doPayment() {
        if (Session.customerId == 0) {
            JOptionPane.showMessageDialog(this, "You must login first.");
            return;
        }

        // Build items string
        StringJoiner sj = new StringJoiner(", ");
        for (String item : parent.quantityMap.keySet()) {
            int qty = parent.quantityMap.get(item);
            if (qty > 0) {
                sj.add(item + " x " + qty);
            }
        }
        String itemsStr = sj.toString();
        try (Connection con = DB.getCon()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO orders (customer_id, items, total_amount) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, Session.customerId);
            ps.setString(2, itemsStr);
            ps.setDouble(3, total);
            ps.executeUpdate();

            // Do NOT display customer id or other sensitive info
            JOptionPane.showMessageDialog(this, "Payment successful. Order placed!");

            // Optionally, clear quantities (if you want start fresh)
            for (String item : parent.quantityMap.keySet()) {
                parent.quantityMap.put(item, 0);
            }
            // Also update the UI quantity boxes (we don't have direct access; reopen MenuWindow would be bad)
            // To update UI fields we can ask parent to reset UI fields:
            parent.resetQuantities();
            parent.printReceipt();

            // keep Session logged-in so user won't be asked again
            this.dispose();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Payment error: " + ex.getMessage());
        }
    }
}
