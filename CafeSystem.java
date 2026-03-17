public class CafeSystem {
    public static void main(String[] args) {
        // Launch menu directly (no initial login). Place Order will prompt auth when needed.
        javax.swing.SwingUtilities.invokeLater(() -> {
            new MenuWindow();
        });
    }
}
