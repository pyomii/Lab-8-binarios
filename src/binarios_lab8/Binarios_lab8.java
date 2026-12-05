package binarios_lab8;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Binarios_lab8 {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        SwingUtilities.invokeLater(() -> new Ventana_p().setVisible(true));
    }

}
