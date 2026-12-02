package Modelo;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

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
}