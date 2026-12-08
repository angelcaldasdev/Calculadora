package principal;

import javax.swing.SwingUtilities;
import misclasses.VentanaCalculadoraCientifica;

/**
 * Punto de entrada de la calculadora científica.
 * Ejecuta este archivo con Shift + F6 (Run File) en NetBeans.
 */
public class MainCalculadoraCientifica {

    public static void main(String[] args) {
        // invokeLater crea la ventana en el hilo correcto de Swing
        SwingUtilities.invokeLater(() -> new VentanaCalculadoraCientifica().setVisible(true));
    }
}