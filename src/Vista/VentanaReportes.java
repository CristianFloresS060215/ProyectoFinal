package Vista;

import Controlador.GeneradorReportes;
import java.awt.GridLayout;
import javax.swing.*;

public class VentanaReportes extends JFrame {

    public VentanaReportes() {

        super("Informes hospitalarios");

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(430, 220);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));

        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        agregar(panel, "Admisiones hospitalarias", "Admisiones");
        agregar(panel, "Ocupación de habitaciones", "Ocupacion");
        agregar(panel, "Ingresos económicos", "Ingresos");

        add(panel);
    }

    private void agregar(JPanel panel, String titulo, String archivo) {

        JButton boton = new JButton(titulo);

        boton.addActionListener(e -> {
            try {
                GeneradorReportes.mostrar(archivo);
            } catch (Exception ex) {
                ex.printStackTrace();

                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Error al generar informe",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        panel.add(boton);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaReportes().setVisible(true);
        });
    }
}