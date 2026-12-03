package Controlador;

import Modelo.ModeloMain;
import Vista.VistaMain;

import javax.swing.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HospitalController {
    private final VistaMain vista;
    private final ModeloMain dao;

    private Map<String, Integer> pacientesMap = new HashMap<>();
    private Map<String, Integer> empleadosMap = new HashMap<>();
    private Map<String, Integer> conceptosMap = new HashMap<>();

    public HospitalController(VistaMain vista, ModeloMain dao) {
        this.vista = vista;
        this.dao = dao;
        registrarEventos();
        cargarCatalogos();
        cargarTablaIngresos();
    }

    private void registrarEventos() {
        vista.getBtnRefrescarTodo().addActionListener(e -> {
            cargarCatalogos();
            cargarTablaIngresos();
        });

        // Pestaña 1
        vista.getChkAmbulatorio().addActionListener(e -> actualizarEstadoComboHabitacion());
        vista.getBtnLimpiarIngreso().addActionListener(e -> limpiarFormularioIngreso());
        vista.getBtnGuardarIngreso().addActionListener(e -> guardarIngreso());

        // Pestaña 2
        vista.getCbFiltroEstado().addActionListener(e -> cargarTablaIngresos());
        vista.getBtnRefrescarTabla().addActionListener(e -> cargarTablaIngresos());
        vista.getTablaIngresos().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarTablaCargosSeleccionado();
            }
        });
        vista.getTablaCargos().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                sincronizarFormularioConCargoSeleccionado();
            }
        });
        vista.getBtnAgregarCargo().addActionListener(e -> agregarCargo());
        vista.getBtnActualizarCargo().addActionListener(e -> actualizarCargo());
        vista.getBtnEliminarCargo().addActionListener(e -> eliminarCargo());
        vista.getBtnMarcarPagada().addActionListener(e -> marcarCuentaPagada());
        vista.getBtnDarAlta().addActionListener(e -> darDeAlta());

        // Pestaña 3
        vista.getBtnGuardarPaciente().addActionListener(e -> guardarPaciente());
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
            cargarCatalogos();
        } catch (SQLException ex) {
            vista.mostrarMensaje("No se pudo guardar el paciente:\n" + ex.getMessage(),
                    "Error en PostgreSQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarIngreso() {
        String pacSel = (String) vista.getCbPaciente().getSelectedItem();
        String empSel = (String) vista.getCbEmpleado().getSelectedItem();
        String condicion = vista.getTxtCondicion().getText().trim();
        String descripcion = vista.getTxtDescripcion().getText().trim();
        boolean ambulatorio = vista.getChkAmbulatorio().isSelected();
        String estadoCuenta = (String) vista.getCbEstadoCuenta().getSelectedItem();
        String habSel = (String) vista.getCbHabitacion().getSelectedItem();

        if (pacSel == null || !pacientesMap.containsKey(pacSel)) {
            vista.mostrarMensaje("Selecciona un paciente válido.", "Falta dato", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (condicion.isEmpty() || condicion.length() > 100) {
            vista.mostrarMensaje("La condición médica es obligatoria (máx. 100 caracteres).", "Dato inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (descripcion.isEmpty() || descripcion.length() > 100) {
            vista.mostrarMensaje("La descripción es obligatoria (máx. 100 caracteres).", "Dato inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal peso;
        BigDecimal altura;
        try {
            peso = parseOptionalDecimal(vista.getTxtPeso().getText(), "Peso", 0.0, 500.0);
            altura = parseOptionalDecimal(vista.getTxtAltura().getText(), "Altura", 0.0, 2.80);
        } catch (IllegalArgumentException ex) {
            vista.mostrarMensaje(ex.getMessage(), "Dato inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int pacienteId = pacientesMap.get(pacSel);
        Integer empleadoId = empleadosMap.get(empSel);
        String numHabitacion = null;
        if (!ambulatorio && habSel != null && !habSel.startsWith("(No asignar")) {
            numHabitacion = habSel.split(" ")[0].trim();
        }

        try {
            int nuevoIngresoId = dao.registrarIngreso(
                    pacienteId, empleadoId, condicion, ambulatorio,
                    peso, altura, descripcion, estadoCuenta, numHabitacion);

            vista.mostrarMensaje("Se creó el ingreso #" + nuevoIngresoId
                            + (numHabitacion != null ? " y se asignó la habitación " + numHabitacion + "." : "."),
                    "Ingreso registrado", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormularioIngreso();
            //cargarTablaIngresos();
        } catch (SQLException ex) {
            vista.mostrarMensaje("No se pudo guardar el ingreso:\n" + ex.getMessage(),
                    "Error en PostgreSQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormularioIngreso() {
        vista.getTxtCondicion().setText("");
        vista.getChkAmbulatorio().setSelected(false);
        actualizarEstadoComboHabitacion();
        vista.getTxtPeso().setText("");
        vista.getTxtAltura().setText("");
        vista.getCbEstadoCuenta().setSelectedItem("Sin cuenta");
        if (vista.getCbHabitacion().getItemCount() > 0) {
            vista.getCbHabitacion().setSelectedIndex(0);
        }
        vista.getTxtDescripcion().setText("");
    }

    private BigDecimal parseOptionalDecimal(String raw, String campo, double minExclusive, double maxInclusive) {
        String s = raw == null ? "" : raw.trim().replace(',', '.');
        if (s.isEmpty()) return null;
        try {
            BigDecimal val = new BigDecimal(s);
            if (val.doubleValue() <= minExclusive || val.doubleValue() > maxInclusive) {
                throw new NumberFormatException();
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    campo + " debe ser un número mayor a " + minExclusive + " y hasta " + maxInclusive + ".");
        }
    }

    private void actualizarEstadoComboHabitacion() {
        if (vista.getChkAmbulatorio().isSelected()) {
            if (vista.getCbHabitacion().getItemCount() > 0) {
                vista.getCbHabitacion().setSelectedIndex(0);
            }
            vista.getCbHabitacion().setEnabled(false);
        } else {
            vista.getCbHabitacion().setEnabled(true);
        }
    }

    public void cargarTablaIngresos() {
        vista.getModeloIngresos().setRowCount(0);
        vista.getModeloCargos().setRowCount(0);
        String filtro = (String) vista.getCbFiltroEstado().getSelectedItem();
        try {
            List<Object[]> filas = dao.listarIngresos(filtro);
            for (Object[] fila : filas) {
                vista.getModeloIngresos().addRow(fila);
            }
        } catch (SQLException ex) {
            vista.mostrarMensaje("No se pudieron cargar los ingresos:\n" + ex.getMessage(),
                    "Error al consultar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void darDeAlta() {
        Integer ingresoId = getSelectedIngresoId();
        if (ingresoId == null) return;

        try {
            dao.darDeAlta(ingresoId);
            cargarTablaIngresos();
            vista.mostrarMensaje("El ingreso #" + ingresoId + " se marcó como Finalizado.",
                    "Alta registrada", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            vista.mostrarMensaje("No se pudo dar de alta:\n" + ex.getMessage(),
                    "Error en PostgreSQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Integer getSelectedIngresoId() {
        int row = vista.getTablaIngresos().getSelectedRow();
        if (row < 0) {
            vista.mostrarMensaje("Selecciona un ingreso de la tabla.", "Sin selección", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return Integer.parseInt(vista.getModeloIngresos().getValueAt(row, 0).toString());
    }

    private void agregarCargo() {
        Integer ingresoId = getSelectedIngresoId();
        if (ingresoId == null) return;

        String conceptoSel = (String) vista.getCbConcepto().getSelectedItem();
        if (conceptoSel == null || !conceptosMap.containsKey(conceptoSel)) {
            vista.mostrarMensaje("Selecciona un concepto válido.", "Dato inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal cantidad = leerCantidadValida();
        if (cantidad == null) return;

        int conceptoId = conceptosMap.get(conceptoSel);

        try {
            dao.agregarCargo(ingresoId, conceptoId, cantidad);
            vista.getTxtCantidad().setText("1");
            int filaIngreso = vista.getTablaIngresos().getSelectedRow();
            cargarTablaIngresos();
            if (filaIngreso >= 0 && filaIngreso < vista.getTablaIngresos().getRowCount()) {
                vista.getTablaIngresos().setRowSelectionInterval(filaIngreso, filaIngreso);
            }
            vista.mostrarMensaje("Cargo registrado en el ingreso #" + ingresoId + ".",
                    "Cargo agregado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            vista.mostrarMensaje("No se pudo agregar el cargo:\n" + ex.getMessage(),
                    "Error en PostgreSQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private BigDecimal leerCantidadValida() {
        try {
            BigDecimal cantidad = new BigDecimal(vista.getTxtCantidad().getText().trim().replace(',', '.'));
            if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
                throw new NumberFormatException();
            }
            return cantidad;
        } catch (NumberFormatException ex) {
            vista.mostrarMensaje("La cantidad debe ser un número mayor a 0.",
                    "Dato inválido", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void cargarTablaCargosSeleccionado() {
        vista.getModeloCargos().setRowCount(0);
        int row = vista.getTablaIngresos().getSelectedRow();
        if (row < 0) return;

        int ingresoId = Integer.parseInt(vista.getModeloIngresos().getValueAt(row, 0).toString());
        try {
            List<Object[]> cargos = dao.listarCargosPorIngreso(ingresoId);
            for (Object[] cargo : cargos) {
                vista.getModeloCargos().addRow(cargo);
            }
        } catch (SQLException ex) {
            vista.mostrarMensaje("No se pudieron cargar los cargos del ingreso #" + ingresoId + ":\n" + ex.getMessage(),
                    "Error al consultar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarCargo() {
        Integer cargoId = getSelectedCargoId();
        if (cargoId == null) return;

        String conceptoSel = (String) vista.getCbConcepto().getSelectedItem();
        if (conceptoSel == null || !conceptosMap.containsKey(conceptoSel)) {
            vista.mostrarMensaje("Selecciona un concepto válido.", "Dato inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal cantidad = leerCantidadValida();
        if (cantidad == null) return;

        int conceptoId = conceptosMap.get(conceptoSel);

        try {
            dao.actualizarCargo(cargoId, conceptoId, cantidad);
            int filaIngreso = vista.getTablaIngresos().getSelectedRow();
            cargarTablaIngresos();
            if (filaIngreso >= 0 && filaIngreso < vista.getTablaIngresos().getRowCount()) {
                vista.getTablaIngresos().setRowSelectionInterval(filaIngreso, filaIngreso);
            }
            vista.mostrarMensaje("Cargo #" + cargoId + " actualizado.",
                    "Cargo actualizado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            vista.mostrarMensaje("No se pudo actualizar el cargo:\n" + ex.getMessage(),
                    "Error en PostgreSQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Integer getSelectedCargoId() {
        int row = vista.getTablaCargos().getSelectedRow();
        if (row < 0) {
            vista.mostrarMensaje("Selecciona un cargo de la tabla de cargos.", "Sin selección", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return Integer.parseInt(vista.getModeloCargos().getValueAt(row, 0).toString());
    }

    private void eliminarCargo() {
        Integer cargoId = getSelectedCargoId();
        if (cargoId == null) return;

        int resp = JOptionPane.showConfirmDialog(vista,
                "¿Eliminar el cargo #" + cargoId + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) return;

        try {
            dao.eliminarCargo(cargoId);
            int filaIngreso = vista.getTablaIngresos().getSelectedRow();
            cargarTablaIngresos();
            if (filaIngreso >= 0 && filaIngreso < vista.getTablaIngresos().getRowCount()) {
                vista.getTablaIngresos().setRowSelectionInterval(filaIngreso, filaIngreso);
            }
            vista.mostrarMensaje("Cargo #" + cargoId + " eliminado.",
                    "Cargo eliminado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            vista.mostrarMensaje("No se pudo eliminar el cargo:\n" + ex.getMessage(),
                    "Error en PostgreSQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cargarCatalogos() {
        String prevPac = (String) vista.getCbPaciente().getSelectedItem();
        String prevEmp = (String) vista.getCbEmpleado().getSelectedItem();
        String prevHab = (String) vista.getCbHabitacion().getSelectedItem();
        String prevCon = (String) vista.getCbConcepto().getSelectedItem();

        try {
            pacientesMap = dao.obtenerPacientes();
            DefaultComboBoxModel<String> pacModel = new DefaultComboBoxModel<>();
            for (String label : pacientesMap.keySet()) {
                pacModel.addElement(label);
            }
            vista.getCbPaciente().setModel(pacModel);
            if (prevPac != null && pacientesMap.containsKey(prevPac)) {
                vista.getCbPaciente().setSelectedItem(prevPac);
            }

            empleadosMap = dao.obtenerEmpleados();
            DefaultComboBoxModel<String> empModel = new DefaultComboBoxModel<>();
            empModel.addElement("(Sin asignar)");
            for (String label : empleadosMap.keySet()) {
                empModel.addElement(label);
            }
            vista.getCbEmpleado().setModel(empModel);
            if (prevEmp != null) {
                vista.getCbEmpleado().setSelectedItem(prevEmp);
            }

            DefaultComboBoxModel<String> habModel = new DefaultComboBoxModel<>();
            habModel.addElement("(No asignar habitación)");
            for (String hab : dao.obtenerHabitaciones()) {
                habModel.addElement(hab);
            }
            vista.getCbHabitacion().setModel(habModel);
            if (prevHab != null) {
                vista.getCbHabitacion().setSelectedItem(prevHab);
            }

            conceptosMap = dao.obtenerConceptos();
            DefaultComboBoxModel<String> conModel = new DefaultComboBoxModel<>();
            for (String label : conceptosMap.keySet()) {
                conModel.addElement(label);
            }
            vista.getCbConcepto().setModel(conModel);
            if (prevCon != null && conceptosMap.containsKey(prevCon)) {
                vista.getCbConcepto().setSelectedItem(prevCon);
            }

            actualizarEstadoComboHabitacion();
        } catch (SQLException ex) {
            vista.mostrarMensaje("No se pudieron cargar los catálogos:\n" + ex.getMessage(),
                    "Error de base de datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sincronizarFormularioConCargoSeleccionado() {
        int row = vista.getTablaCargos().getSelectedRow();
        if (row < 0) return;

        String conceptoNombre = String.valueOf(vista.getModeloCargos().getValueAt(row, 1));
        String cantidad = String.valueOf(vista.getModeloCargos().getValueAt(row, 2));

        for (String label : conceptosMap.keySet()) {
            if (label.startsWith(conceptoNombre + " [")) {
                vista.getCbConcepto().setSelectedItem(label);
                break;
            }
        }
        vista.getTxtCantidad().setText(cantidad);
    }

    private void marcarCuentaPagada() {
        Integer ingresoId = getSelectedIngresoId();
        if (ingresoId == null) return;

        try {
            dao.marcarCuentaPagada(ingresoId);
            cargarTablaIngresos();
            vista.mostrarMensaje("La cuenta del ingreso #" + ingresoId + " se marcó como Pagada.",
                    "Cuenta pagada", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            vista.mostrarMensaje("No se pudo actualizar la cuenta:\n" + ex.getMessage(),
                    "Error en PostgreSQL", JOptionPane.ERROR_MESSAGE);
        }
    }
}
