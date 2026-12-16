package principal;

import javax.swing.SwingUtilities;
import logica.GestionMedicamentos;
import vista.FrmPrincipal;

public class Main {
    /** Swing crea y actualiza sus componentes en el hilo de eventos. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GestionMedicamentos gestion = new GestionMedicamentos();
            gestion.cargarEjemplos();
            new FrmPrincipal(gestion).setVisible(true);
        });
    }
}
