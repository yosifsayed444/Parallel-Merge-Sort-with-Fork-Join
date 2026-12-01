package mergesort;

import javax.swing.SwingUtilities;
import mergesort.gui.GUI;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GUI gui = new GUI();
            gui.setVisible(true);
        });
    }
}
