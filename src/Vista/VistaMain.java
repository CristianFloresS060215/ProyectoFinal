package Vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.DefaultFormatterFactory;
import javax.swing.text.InternationalFormatter;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.text.ParseException;

public class VistaMain extends JFrame {

    // Botón global
    private JButton btnRefrescarTodo;

    // Pestaña 1: Registrar Ingreso (sin Departamento)
    private JComboBox<String> cbPaciente;
    private JComboBox<String> cbEmpleado;
    private JTextField txtCondicion;
    private JCheckBox chkAmbulatorio;
    private JTextField txtPeso;
    private JTextField txtAltura;
    private JComboBox<String> cbEstadoCuenta;
    private JComboBox<String> cbHabitacion;
    private JTextArea txtDescripcion;
    private JButton btnLimpiarIngreso;
    private JButton btnGuardarIngreso;

    // Pestaña 2: Ingresos, Cargos y Alta
    private JComboBox<String> cbFiltroEstado;
    private JButton btnRefrescarTabla;
    private DefaultTableModel modeloIngresos;
    private JTable tablaIngresos;

    private DefaultTableModel modeloCargos;
    private JTable tablaCargos;
    private JComboBox<String> cbConcepto;
    private JTextField txtCantidad;
    private JButton btnAgregarCargo;
    private JButton btnActualizarCargo;
    private JButton btnEliminarCargo;

    private JButton btnMarcarPagada;
    private JButton btnDarAlta;

    // Pestaña 3: Nuevo Paciente y Dirección
    private JFormattedTextField txtPacNombre;
    private JFormattedTextField txtPacApellidos;
    private JComboBox<String> cbPacGenero;
    private JFormattedTextField txtPacFechaNac;
    private JFormattedTextField txtPacNss;
    private JFormattedTextField txtPacTelCel;
    private JFormattedTextField txtPacContactoNom;
    private JFormattedTextField txtPacContactoTel;
    private JFormattedTextField txtDirCalle;
    private JFormattedTextField txtDirCiudad;
    private JFormattedTextField txtDirCp;
    private JButton btnGuardarPaciente;
    public VistaMain() {
        super("Admisiones Hospitalarias — VistaMain (Swing + PostgreSQL)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 720);
        setMinimumSize(new Dimension(940, 620));
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(TemaIMSS.VERDE_IMSS);
        topHeader.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel lblTitle = new JLabel("Sistema de Admisiones Hospitalarias");
        Font tituloFont = UIManager.getFont("Hospital.tituloFont");
        lblTitle.setFont(tituloFont != null ? tituloFont : new Font("Times New Roman", Font.BOLD, 20));
        lblTitle.setForeground(TemaIMSS.BLANCO);

        btnRefrescarTodo = new JButton("Actualizar Catálogos y Tablas");
        btnRefrescarTodo.setBackground(TemaIMSS.BLANCO);
        btnRefrescarTodo.setForeground(TemaIMSS.VERDE_IMSS);

        topHeader.add(lblTitle, BorderLayout.WEST);
        topHeader.add(btnRefrescarTodo, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Registrar Ingreso", crearPanelIngreso());
        tabs.addTab("2. Ingresos, Cargos y Alta", crearPanelGestion());
        tabs.addTab("3. Nuevo Paciente y Dirección", crearPanelPaciente());

        rootPanel.add(topHeader, BorderLayout.NORTH);
        rootPanel.add(tabs, BorderLayout.CENTER);
        setContentPane(rootPanel);
    }

    private JPanel crearPanelIngreso() {
        JPanel outer = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Datos del Episodio de Ingreso"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        cbPaciente = new JComboBox<>();
        cbEmpleado = new JComboBox<>();
        txtCondicion = new JTextField(35);
        chkAmbulatorio = new JCheckBox("Atención ambulatoria (no ocupa habitación)");
        txtPeso = new JTextField(10);
        txtAltura = new JTextField(10);
        cbEstadoCuenta = new JComboBox<>(new String[]{"Sin cuenta", "Pendiente"});
        cbHabitacion = new JComboBox<>();
        txtDescripcion = new JTextArea(4, 35);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);

        int r = 0;
        addRow(form, gbc, r++, "Paciente *:", cbPaciente, 2);
        addRow(form, gbc, r++, "Empleado responsable:", cbEmpleado, 2);
        addRow(form, gbc, r++, "Condición médica *:", txtCondicion, 2);
        addRow(form, gbc, r++, "Tipo de atención:", chkAmbulatorio, 2);

        gbc.gridy = r; gbc.gridx = 0; gbc.weightx = 0;
        form.add(new JLabel("Peso (kg):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        form.add(txtPeso, gbc);

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        altPanel.add(new JLabel("Altura (m, ej. 1.75):"));
        altPanel.add(txtAltura);
        gbc.gridx = 2; gbc.weightx = 0.7;
        form.add(altPanel, gbc);
        r++;

        addRow(form, gbc, r++, "Estado inicial de cuenta:", cbEstadoCuenta, 1);
        addRow(form, gbc, r++, "Habitación inicial:", cbHabitacion, 2);

        gbc.gridy = r; gbc.gridx = 0; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Descripción / evolución *:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        form.add(new JScrollPane(txtDescripcion), gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        r++;

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnLimpiarIngreso = new JButton("Limpiar");
        btnGuardarIngreso = new JButton("Guardar Ingreso");
        btns.add(btnLimpiarIngreso);
        btns.add(btnGuardarIngreso);

        gbc.gridy = r; gbc.gridx = 0; gbc.gridwidth = 3;
        form.add(btns, gbc);

        outer.add(form, BorderLayout.CENTER);
        return outer;
    }

    private JPanel crearPanelGestion() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.add(new JLabel("Filtrar por estado:"));
        cbFiltroEstado = new JComboBox<>(new String[]{"Todos", "Activo", "Finalizado", "Cancelado"});
        btnRefrescarTabla = new JButton("Refrescar lista");
        topBar.add(cbFiltroEstado);
        topBar.add(btnRefrescarTabla);

        String[] columnasIngresos = {"ID", "Paciente", "Departamento", "Condición", "Ambul.", "Estado", "Cuenta", "Total ($)"};
        modeloIngresos = new DefaultTableModel(columnasIngresos, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaIngresos = new JTable(modeloIngresos);
        tablaIngresos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Panel inferior: Cargos del ingreso seleccionado + acciones de cuenta/alta
        JPanel inferior = new JPanel(new BorderLayout(6, 6));
        inferior.setBorder(BorderFactory.createTitledBorder("Cargos y Acciones del Ingreso Seleccionado"));

        String[] columnasCargos = {"Cargo ID", "Concepto", "Cantidad", "Unidad", "P. Unitario", "Total"};
        modeloCargos = new DefaultTableModel(columnasCargos, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaCargos = new JTable(modeloCargos);
        tablaCargos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollCargos = new JScrollPane(tablaCargos);
        scrollCargos.setPreferredSize(new Dimension(0, 120));

        JPanel filaCargo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cbConcepto = new JComboBox<>();
        cbConcepto.setPreferredSize(new Dimension(240, 26));
        txtCantidad = new JTextField("1", 6);
        btnAgregarCargo = new JButton("Agregar Cargo");
        btnActualizarCargo = new JButton("Actualizar Cargo");
        btnEliminarCargo = new JButton("Eliminar Cargo");

        filaCargo.add(new JLabel("Concepto:"));
        filaCargo.add(cbConcepto);
        filaCargo.add(new JLabel("Cant.:"));
        filaCargo.add(txtCantidad);
        filaCargo.add(btnAgregarCargo);
        filaCargo.add(btnActualizarCargo);
        filaCargo.add(btnEliminarCargo);

        JPanel filaEstado = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnMarcarPagada = new JButton("Marcar Cuenta Pagada");
        btnDarAlta = new JButton("Dar de Alta (Finalizar)");
        filaEstado.add(btnMarcarPagada);
        filaEstado.add(btnDarAlta);

        JPanel controlesInferiores = new JPanel(new BorderLayout());
        controlesInferiores.add(filaCargo, BorderLayout.NORTH);
        controlesInferiores.add(filaEstado, BorderLayout.SOUTH);

        inferior.add(scrollCargos, BorderLayout.CENTER);
        inferior.add(controlesInferiores, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tablaIngresos), inferior);
        splitPane.setResizeWeight(0.55);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelPaciente() {
        JPanel outer = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Alta de Paciente y Domicilio Vigente"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Campos de texto con longitud máxima acorde a las columnas VARCHAR de PostgreSQL
        txtPacNombre = crearCampoTextoLimitado(50, 28);
        txtPacApellidos = crearCampoTextoLimitado(50, 28);
        cbPacGenero = new JComboBox<>(new String[]{"Masculino", "Femenino", "Otro", "No especificado"});

        // Fecha YYYY-MM-DD con máscara y validador de fecha real
        txtPacFechaNac = crearCampoMascara("####-##-##", '_', 15);
        txtPacFechaNac.setText("1995-01-01");

        // NSS: 11 dígitos exactos
        txtPacNss = crearCampoMascara("###########", '_', 15);

        // Teléfonos: 10 dígitos (ej. 6621234567)
        txtPacTelCel = crearCampoMascara("##########", '_', 18);
        txtPacContactoNom = crearCampoTextoLimitado(100, 28);
        txtPacContactoTel = crearCampoMascara("##########", '_', 18);

        // Dirección
        txtDirCalle = crearCampoTextoLimitado(150, 32);
        txtDirCiudad = crearCampoTextoLimitado(100, 25);
        txtDirCiudad.setText("Hermosillo, Sonora");
        txtDirCp = crearCampoMascara("#####", '_', 10);

        int r = 0;
        addRow(form, gbc, r++, "Nombre *:", txtPacNombre, 1);
        addRow(form, gbc, r++, "Apellidos:", txtPacApellidos, 1);
        addRow(form, gbc, r++, "Género *:", cbPacGenero, 1);
        addRow(form, gbc, r++, "Fecha nac. (YYYY-MM-DD) *:", txtPacFechaNac, 1);
        addRow(form, gbc, r++, "NSS (11 dígitos):", txtPacNss, 1);
        addRow(form, gbc, r++, "Tel. celular (10 dígitos):", txtPacTelCel, 1);
        addRow(form, gbc, r++, "Contacto emergencia:", txtPacContactoNom, 1);
        addRow(form, gbc, r++, "Tel. emergencia (10 dígitos):", txtPacContactoTel, 1);
        addRow(form, gbc, r++, "Calle, núm. y colonia:", txtDirCalle, 1);
        addRow(form, gbc, r++, "Ciudad y estado:", txtDirCiudad, 1);
        addRow(form, gbc, r++, "Código postal (5 dígitos):", txtDirCp, 1);

        btnGuardarPaciente = new JButton("Guardar Paciente");
        gbc.gridy = r; gbc.gridx = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        form.add(btnGuardarPaciente, gbc);

        outer.add(form, BorderLayout.CENTER);
        return outer;
    }

    private JFormattedTextField crearCampoTextoLimitado(int maxLen, int columnas) {
        InternationalFormatter formatter = new InternationalFormatter() {
            @Override
            public Object stringToValue(String text) throws ParseException {
                if (text != null && text.length() > maxLen) {
                    throw new ParseException("Máximo " + maxLen + " caracteres", maxLen);
                }
                return text;
            }
        };
        formatter.setAllowsInvalid(false);
        JFormattedTextField field = new JFormattedTextField(new DefaultFormatterFactory(formatter));
        field.setColumns(columnas);
        return field;
    }

    private JFormattedTextField crearCampoMascara(String mascara, char placeholder, int columnas) {
        try {
            MaskFormatter mf = new MaskFormatter(mascara);
            mf.setPlaceholderCharacter(placeholder);
            mf.setValueContainsLiteralCharacters(true);
            JFormattedTextField field = new JFormattedTextField(mf);
            field.setColumns(columnas);
            return field;
        } catch (ParseException e) {
            return new JFormattedTextField();
        }
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp, int colSpan) {
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridwidth = colSpan; gbc.weightx = 1;
        panel.add(comp, gbc);
        gbc.gridwidth = 1;
    }

    public void mostrarMensaje(String mensaje, String titulo, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }

    public JButton getBtnRefrescarTodo() { return btnRefrescarTodo; }
    public JComboBox<String> getCbPaciente() { return cbPaciente; }
    public JComboBox<String> getCbEmpleado() { return cbEmpleado; }
    public JTextField getTxtCondicion() { return txtCondicion; }
    public JCheckBox getChkAmbulatorio() { return chkAmbulatorio; }
    public JTextField getTxtPeso() { return txtPeso; }
    public JTextField getTxtAltura() { return txtAltura; }
    public JComboBox<String> getCbEstadoCuenta() { return cbEstadoCuenta; }
    public JComboBox<String> getCbHabitacion() { return cbHabitacion; }
    public JTextArea getTxtDescripcion() { return txtDescripcion; }
    public JButton getBtnLimpiarIngreso() { return btnLimpiarIngreso; }
    public JButton getBtnGuardarIngreso() { return btnGuardarIngreso; }

    public JComboBox<String> getCbFiltroEstado() { return cbFiltroEstado; }
    public JButton getBtnRefrescarTabla() { return btnRefrescarTabla; }
    public DefaultTableModel getModeloIngresos() { return modeloIngresos; }
    public JTable getTablaIngresos() { return tablaIngresos; }
    public DefaultTableModel getModeloCargos() { return modeloCargos; }
    public JTable getTablaCargos() { return tablaCargos; }
    public JComboBox<String> getCbConcepto() { return cbConcepto; }
    public JTextField getTxtCantidad() { return txtCantidad; }
    public JButton getBtnAgregarCargo() { return btnAgregarCargo; }
    public JButton getBtnActualizarCargo() { return btnActualizarCargo; }
    public JButton getBtnEliminarCargo() { return btnEliminarCargo; }
    public JButton getBtnMarcarPagada() { return btnMarcarPagada; }
    public JButton getBtnDarAlta() { return btnDarAlta; }

    public JFormattedTextField getTxtPacNombre() { return txtPacNombre; }
    public JFormattedTextField getTxtPacApellidos() { return txtPacApellidos; }
    public JComboBox<String> getCbPacGenero() { return cbPacGenero; }
    public JFormattedTextField getTxtPacFechaNac() { return txtPacFechaNac; }
    public JFormattedTextField getTxtPacNss() { return txtPacNss; }
    public JFormattedTextField getTxtPacTelCel() { return txtPacTelCel; }
    public JFormattedTextField getTxtPacContactoNom() { return txtPacContactoNom; }
    public JFormattedTextField getTxtPacContactoTel() { return txtPacContactoTel; }
    public JFormattedTextField getTxtDirCalle() { return txtDirCalle; }
    public JFormattedTextField getTxtDirCiudad() { return txtDirCiudad; }
    public JFormattedTextField getTxtDirCp() { return txtDirCp; }
    public JButton getBtnGuardarPaciente() { return btnGuardarPaciente; }
}