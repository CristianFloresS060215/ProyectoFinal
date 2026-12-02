package Vista;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;

public class TemaIMSS {

    public static final Color VERDE_IMSS = new Color(0x0A, 0x6E, 0x4E);
    public static final Color VERDE_OSCURO = new Color(0x07, 0x52, 0x3A);
    public static final Color FONDO_CLARO = new Color(0xF4, 0xF6, 0xF5);
    public static final Color BLANCO = new Color(0xFF, 0xFF, 0xFF);
    public static final Color TEXTO_OSCURO = new Color(0x1A, 0x1F, 0x1D);
    public static final Color BORDE_SUAVE = new Color(0xD6, 0xDD, 0xD9);
    public static final Color ACENTO_DORADO = new Color(0xD9, 0xBE, 0x96);
    public static final Color SELECCION_SUAVE = new Color(0xE3, 0xF0, 0xEB);

    public static void aplicar() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        FontUIResource fontBase = new FontUIResource("Times New Roman", Font.PLAIN, 14);
        FontUIResource fontBold = new FontUIResource("Times New Roman", Font.BOLD, 14);
        FontUIResource fontTitulo = new FontUIResource("Times New Roman", Font.BOLD, 20);
        FontUIResource fontTablaHeader = new FontUIResource("Times New Roman", Font.BOLD, 14);

        establecerFuenteGlobal(fontBase);

        // Colores generales de paneles, ventanas y etiquetas
        UIManager.put("Panel.background", new ColorUIResource(FONDO_CLARO));
        UIManager.put("OptionPane.background", new ColorUIResource(BLANCO));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXTO_OSCURO));
        UIManager.put("Label.foreground", new ColorUIResource(TEXTO_OSCURO));
        UIManager.put("Label.font", fontBase);

        // Encabezados y bordes con título
        UIManager.put("TitledBorder.titleColor", new ColorUIResource(VERDE_IMSS));
        UIManager.put("TitledBorder.font", fontBold);
        UIManager.put("TitledBorder.border", new LineBorder(BORDE_SUAVE, 1, true));

        // Pestañas (JTabbedPane)
        UIManager.put("TabbedPane.background", new ColorUIResource(FONDO_CLARO));
        UIManager.put("TabbedPane.foreground", new ColorUIResource(TEXTO_OSCURO));
        UIManager.put("TabbedPane.selected", new ColorUIResource(VERDE_IMSS));
        UIManager.put("TabbedPane.selectHighlight", new ColorUIResource(VERDE_IMSS));
        UIManager.put("TabbedPane.contentAreaColor", new ColorUIResource(FONDO_CLARO));
        UIManager.put("TabbedPane.focus", new ColorUIResource(VERDE_IMSS));
        UIManager.put("TabbedPane.font", fontBold);

        // Botones
        UIManager.put("Button.background", new ColorUIResource(VERDE_IMSS));
        UIManager.put("Button.foreground", new ColorUIResource(TEXTO_OSCURO));
        UIManager.put("Button.select", new ColorUIResource(VERDE_OSCURO));
        UIManager.put("Button.focus", new ColorUIResource(ACENTO_DORADO));
        UIManager.put("Button.font", fontBold);

        // Campos de texto, áreas, combos y checkboxes
        UIManager.put("TextField.background", new ColorUIResource(BLANCO));
        UIManager.put("TextField.foreground", new ColorUIResource(TEXTO_OSCURO));
        UIManager.put("TextField.caretForeground", new ColorUIResource(VERDE_IMSS));
        UIManager.put("TextField.font", fontBase);

        UIManager.put("TextArea.background", new ColorUIResource(BLANCO));
        UIManager.put("TextArea.foreground", new ColorUIResource(TEXTO_OSCURO));
        UIManager.put("TextArea.caretForeground", new ColorUIResource(VERDE_IMSS));
        UIManager.put("TextArea.font", fontBase);

        UIManager.put("ComboBox.background", new ColorUIResource(BLANCO));
        UIManager.put("ComboBox.foreground", new ColorUIResource(TEXTO_OSCURO));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(VERDE_IMSS));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(BLANCO));
        UIManager.put("ComboBox.font", fontBase);

        UIManager.put("CheckBox.background", new ColorUIResource(FONDO_CLARO));
        UIManager.put("CheckBox.foreground", new ColorUIResource(TEXTO_OSCURO));
        UIManager.put("CheckBox.font", fontBase);

        // Tablas y encabezados de tabla
        UIManager.put("Table.background", new ColorUIResource(BLANCO));
        UIManager.put("Table.foreground", new ColorUIResource(TEXTO_OSCURO));
        UIManager.put("Table.selectionBackground", new ColorUIResource(SELECCION_SUAVE));
        UIManager.put("Table.selectionForeground", new ColorUIResource(TEXTO_OSCURO));
        UIManager.put("Table.gridColor", new ColorUIResource(BORDE_SUAVE));
        UIManager.put("Table.font", fontBase);

        UIManager.put("TableHeader.background", new ColorUIResource(VERDE_IMSS));
        UIManager.put("TableHeader.foreground", new ColorUIResource(BLANCO));
        UIManager.put("TableHeader.font", fontTablaHeader);

        // ScrollPane
        UIManager.put("ScrollPane.background", new ColorUIResource(BLANCO));
        UIManager.put("Viewport.background", new ColorUIResource(BLANCO));

        // Guardamos el título por si se consulta desde la Vista
        UIManager.put("Hospital.tituloFont", fontTitulo);
    }

    private static void establecerFuenteGlobal(FontUIResource fuente) {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                UIManager.put(key, fuente);
            }
        }
    }
}