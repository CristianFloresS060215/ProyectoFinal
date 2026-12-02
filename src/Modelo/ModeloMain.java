package Modelo;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModeloMain {
    public int registrarPaciente(String nombre, String apellidos, String genero, LocalDate fnac,
                                 String nss, String telCel, String cNom, String cTel,
                                 String calle, String ciudad, String cp) throws SQLException {
        String callSql = "CALL sp_registrar_paciente(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection();
             CallableStatement cs = conn.prepareCall(callSql)) {

            cs.setString(1, nombre);
            setNullableString(cs, 2, apellidos);
            cs.setString(3, genero);
            cs.setDate(4, Date.valueOf(fnac));
            setNullableString(cs, 5, nss);
            setNullableString(cs, 6, telCel);
            setNullableString(cs, 7, cNom);
            setNullableString(cs, 8, cTel);
            setNullableString(cs, 9, calle);
            setNullableString(cs, 10, ciudad);
            setNullableString(cs, 11, cp);

            cs.registerOutParameter(12, Types.INTEGER);
            cs.execute();
            return cs.getInt(12);
        }
    }

    private void setNullableString(PreparedStatement ps, int idx, String val) throws SQLException {
        if (val == null || val.isEmpty()) {
            ps.setNull(idx, Types.VARCHAR);
        } else {
            ps.setString(idx, val);
        }
    }

    public int registrarIngreso(int pacienteId, Integer empleadoId, String condicion,
                                boolean ambulatorio, BigDecimal peso, BigDecimal altura,
                                String descripcion, String estadoCuenta, String numHabitacion) throws SQLException {
        String callSql = "CALL sp_registrar_ingreso(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection();
             CallableStatement cs = conn.prepareCall(callSql)) {

            cs.setInt(1, pacienteId);
            if (empleadoId != null) cs.setInt(2, empleadoId);
            else cs.setNull(2, Types.INTEGER);
            cs.setString(3, condicion);
            cs.setBoolean(4, ambulatorio);
            if (peso != null) cs.setBigDecimal(5, peso);
            else cs.setNull(5, Types.NUMERIC);
            if (altura != null) cs.setBigDecimal(6, altura);
            else cs.setNull(6, Types.NUMERIC);
            cs.setString(7, descripcion);
            cs.setString(8, estadoCuenta);
            if (numHabitacion != null && !numHabitacion.isBlank()) cs.setString(9, numHabitacion);
            else cs.setNull(9, Types.VARCHAR);

            cs.registerOutParameter(10, Types.INTEGER);
            cs.execute();
            return cs.getInt(10);
        }
    }

    public List<Object[]> listarIngresos(String filtroEstado) throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT i.ingreso_id, " +
                        "       TRIM(p.nombre || ' ' || COALESCE(p.apellidos, '')) AS paciente, " +
                        "       i.nombre_departamento, " +
                        "       i.condicion, " +
                        "       CASE WHEN i.ambulatorio THEN 'Sí' ELSE 'No' END AS amb, " +
                        "       i.estado_ingreso, " +
                        "       i.estado_cuenta, " +
                        "       COALESCE(c.total, 0) AS total " +
                        "FROM ingresos i " +
                        "JOIN pacientes p ON p.paciente_id = i.paciente_id " +
                        "LEFT JOIN vw_cuentas c ON c.ingreso_id = i.ingreso_id ");

        boolean tieneFiltro = filtroEstado != null && !"Todos".equals(filtroEstado);
        if (tieneFiltro) {
            sql.append("WHERE i.estado_ingreso = ? ");
        }
        sql.append("ORDER BY i.ingreso_id DESC");

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (tieneFiltro) {
                ps.setString(1, filtroEstado);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal total = rs.getBigDecimal(8);
                    filas.add(new Object[]{
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getString(3),
                            rs.getString(4),
                            rs.getString(5),
                            rs.getString(6),
                            rs.getString(7),
                            String.format("$%,.2f", total != null ? total.doubleValue() : 0.0)
                    });
                }
            }
        }
        return filas;
    }

    public void darDeAlta(int ingresoId) throws SQLException {
        Timestamp ahora = Timestamp.valueOf(LocalDateTime.now());
        String updIngreso =
                "UPDATE ingresos " +
                        "SET estado_ingreso = 'Finalizado', fecha_alta = COALESCE(fecha_alta, ?) " +
                        "WHERE ingreso_id = ?";
        String updOcupaciones =
                "UPDATE ocupaciones " +
                        "SET fecha_salida = COALESCE(fecha_salida, ?) " +
                        "WHERE ingreso_id = ? AND fecha_salida IS NULL";

        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps1 = conn.prepareStatement(updIngreso)) {
                    ps1.setTimestamp(1, ahora);
                    ps1.setInt(2, ingresoId);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement(updOcupaciones)) {
                    ps2.setTimestamp(1, ahora);
                    ps2.setInt(2, ingresoId);
                    ps2.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void agregarCargo(int ingresoId, int conceptoId, BigDecimal cantidad) throws SQLException {
        String callSql = "CALL sp_agregar_cargo(?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection();
             CallableStatement cs = conn.prepareCall(callSql)) {

            cs.setInt(1, ingresoId);
            cs.setInt(2, conceptoId);
            cs.setBigDecimal(3, cantidad);
            cs.execute();
        }
    }

    public List<Object[]> listarCargosPorIngreso(int ingresoId) throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        String sql = "SELECT cargo_id, concepto, cantidad, unidad_medida, precio_unitario, total_articulo " +
                "FROM vw_cargos_detalle WHERE ingreso_id = ? ORDER BY cargo_id";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ingresoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new Object[]{
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getBigDecimal(3),
                            rs.getString(4),
                            String.format("$%,.2f", rs.getBigDecimal(5).doubleValue()),
                            String.format("$%,.2f", rs.getBigDecimal(6).doubleValue())
                    });
                }
            }
        }
        return filas;
    }

    public void actualizarCargo(int cargoId, int conceptoId, BigDecimal cantidad) throws SQLException {
        String sql = "UPDATE cargos SET concepto_id = ?, cantidad = ? WHERE cargo_id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, conceptoId);
            ps.setBigDecimal(2, cantidad);
            ps.setInt(3, cargoId);
            ps.executeUpdate();
        }
    }

    public void eliminarCargo(int cargoId) throws SQLException {
        String sql = "DELETE FROM cargos WHERE cargo_id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cargoId);
            ps.executeUpdate();
        }
    }

    public void marcarCuentaPagada(int ingresoId) throws SQLException {
        String sql =
                "UPDATE ingresos " +
                        "SET estado_cuenta = 'Pagada', " +
                        "    fecha_emision = COALESCE(fecha_emision, NOW()), " +
                        "    fecha_pago = NOW() " +
                        "WHERE ingreso_id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ingresoId);
            ps.executeUpdate();
        }
    }

    public Map<String, Integer> obtenerPacientes() throws SQLException {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        String sql = "SELECT paciente_id, nombre, COALESCE(apellidos, ''), COALESCE(nss, 'Sin NSS') " +
                "FROM pacientes ORDER BY paciente_id DESC";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt(1);
                String label = (id + " — " + rs.getString(2) + " " + rs.getString(3)).trim()
                        + " [" + rs.getString(4) + "]";
                mapa.put(label, id);
            }
        }
        return mapa;
    }

    public Map<String, Integer> obtenerEmpleados() throws SQLException {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        String sql = "SELECT empleado_id, nombre, apellidos, nombre_departamento, titulo_trabajo " +
                "FROM empleados ORDER BY empleado_id";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt(1);
                String label = id + " — " + rs.getString(2) + " " + rs.getString(3)
                        + " (" + rs.getString(4) + " / " + rs.getString(5) + ")";
                mapa.put(label, id);
            }
        }
        return mapa;
    }

    public List<String> obtenerHabitaciones() throws SQLException {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT num_habitacion, capacidad, estado_habitacion " +
                "FROM habitaciones ORDER BY num_habitacion";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(rs.getString(1) + " (Cap: " + rs.getInt(2) + ", " + rs.getString(3) + ")");
            }
        }
        return lista;
    }

    // Catálogo de conceptos: etiqueta visible -> concepto_id
    public Map<String, Integer> obtenerConceptos() throws SQLException {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        String sql = "SELECT concepto_id, concepto, unidad_medida, precio_unitario " +
                "FROM conceptos ORDER BY concepto_id";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt(1);
                String concepto = rs.getString(2);
                String unidad = rs.getString(3);
                BigDecimal precio = rs.getBigDecimal(4);
                String label = concepto + " [" + unidad + " — $" + precio + "]";
                mapa.put(label, id);
            }
        }
        return mapa;
    }
}