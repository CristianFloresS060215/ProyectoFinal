package Controlador;

import Modelo.ModeloMain;
import Vista.VistaMain;

import javax.swing.*;
import java.sql.SQLException;
import java.time.LocalDate;

public class HospitalController {
    private final VistaMain vista;
    private final ModeloMain dao;

    public HospitalController(VistaMain vista, ModeloMain dao) {
        this.vista = vista;
        this.dao = dao;
    }

    private String leerTextoSinMascara(JFormattedTextField field) {
        if (field.getText() == null) return "";
        return field.getText().replace("_", "").trim();
    }

    private void guardarPaciente() {
        String nombre = leerTextoSinMascara(vista.getTxtPacNombre());
        String apellidos = leerTextoSinMascara(vista.getTxtPacApellidos());
        String genero = (String) vista.getCbPacGenero().getSelectedItem();
        String fnacStr = leerTextoSinMascara(vista.getTxtPacFechaNac());
        String nss = leerTextoSinMascara(vista.getTxtPacNss());
        String telCel = leerTextoSinMascara(vista.getTxtPacTelCel());
        String cNom = leerTextoSinMascara(vista.getTxtPacContactoNom());
        String cTel = leerTextoSinMascara(vista.getTxtPacContactoTel());
        String calle = leerTextoSinMascara(vista.getTxtDirCalle());
        String ciudad = leerTextoSinMascara(vista.getTxtDirCiudad());
        String cp = leerTextoSinMascara(vista.getTxtDirCp());

        if (nombre.isEmpty()) {
            vista.mostrarMensaje("El nombre del paciente es obligatorio.", "Dato faltante", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate fnac;
        try {
            fnac = LocalDate.parse(fnacStr);
        } catch (Exception ex) {
            vista.mostrarMensaje("Usa el formato YYYY-MM-DD válido para la fecha de nacimiento.", "Fecha inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!nss.isEmpty() && !nss.matches("[0-9]{11}")) {
            vista.mostrarMensaje("El NSS debe contener exactamente 11 dígitos.", "NSS inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!telCel.isEmpty() && !telCel.matches("[0-9]{10}")) {
            vista.mostrarMensaje("El teléfono celular debe contener 10 dígitos.", "Teléfono inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!cTel.isEmpty() && !cTel.matches("[0-9]{10}")) {
            vista.mostrarMensaje("El teléfono de emergencia debe contener 10 dígitos.", "Teléfono inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!calle.isEmpty() && !cp.matches("[0-9]{5}")) {
            vista.mostrarMensaje("Si registras dirección, el código postal debe tener 5 dígitos.", "CP inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int nuevoPid = dao.registrarPaciente(
                    nombre, apellidos, genero, fnac, nss, telCel, cNom, cTel, calle, ciudad, cp);

            vista.mostrarMensaje("Paciente registrado con ID #" + nuevoPid + ".",
                    "Paciente guardado", JOptionPane.INFORMATION_MESSAGE);

            // Limpia valores de los JFormattedTextField
            vista.getTxtPacNombre().setValue(null);
            vista.getTxtPacNombre().setText("");
            vista.getTxtPacApellidos().setValue(null);
            vista.getTxtPacApellidos().setText("");
            vista.getTxtPacNss().setValue(null);
            vista.getTxtPacTelCel().setValue(null);
            vista.getTxtPacContactoNom().setValue(null);
            vista.getTxtPacContactoNom().setText("");
            vista.getTxtPacContactoTel().setValue(null);
            vista.getTxtDirCalle().setValue(null);
            vista.getTxtDirCalle().setText("");
            vista.getTxtDirCp().setValue(null);
        } catch (SQLException ex) {
            vista.mostrarMensaje("No se pudo guardar el paciente:\n" + ex.getMessage(),
                    "Error en PostgreSQL", JOptionPane.ERROR_MESSAGE);
        }
    }
}
