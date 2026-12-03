package Controlador;

import Modelo.ModeloMain;
import Vista.TemaIMSS;
import Vista.VistaMain;

import javax.swing.*;

public class ControladorMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TemaIMSS.aplicar();
            VistaMain vista = new VistaMain();
            ModeloMain dao = new ModeloMain();
            new HospitalController(vista, dao);
            vista.setVisible(true);
        });
    }
}