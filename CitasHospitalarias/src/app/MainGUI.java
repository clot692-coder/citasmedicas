package app;

import controlador.GuiController;
import vista.VentanaPrincipal;
import javax.swing.SwingUtilities;

public class MainGUI {
    public static void main(String[] args) {
        DatosIniciales.cargar();
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            new GuiController(ventana);
            ventana.setVisible(true);
        });
    }
}