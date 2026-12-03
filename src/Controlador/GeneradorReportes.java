package Controlador;

import Modelo.ConexionDB;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

public class GeneradorReportes {

    public static void mostrar(String nombre) throws Exception {

        try (Connection conexion = ConexionDB.getConnection();
             InputStream plantilla = GeneradorReportes.class
                     .getResourceAsStream("/reportes/" + nombre + ".jrxml")) {

            if (plantilla == null) {
                throw new IllegalArgumentException(
                        "No se encontró la plantilla: " + nombre
                );
            }

            JasperReport reporte =
                    JasperCompileManager.compileReport(plantilla);

            JasperPrint resultado =
                    JasperFillManager.fillReport(
                            reporte, new HashMap<>(), conexion
                    );

            JasperViewer.viewReport(resultado, false);
        }
    }
}