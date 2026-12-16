package vista;

import logica.*;
import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class FrmReportes extends JDialog {
    /** El diálogo modal mantiene estable el inventario mientras se lee el reporte. */
    public FrmReportes(JFrame ventana, GestionMedicamentos gestion) {
        super(ventana, "FarmaStock · Reportes", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        ReporteMedicamentos reporte = new ReporteMedicamentos(gestion);
        Map<String, Supplier<String>> opciones = new LinkedHashMap<>();
        opciones.put("Precios extremos", reporte::precios);
        opciones.put("Ranking de stock", reporte::ranking);
        opciones.put("Categorías", reporte::categorias);
        opciones.put("Laboratorios y reposición", reporte::laboratorios);
        opciones.put("Vencimientos", reporte::vigencia);
        opciones.put("Existencias por código", reporte::existencias);
        opciones.put("Inventario completo", reporte::listado);

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.setBackground(FrmPrincipal.SUAVE);
        panel.add(FrmPrincipal.titulo("Reportes del inventario"), BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(10, 12));
        centro.setOpaque(false);
        centro.add(new JLabel(reporte.resumen()), BorderLayout.NORTH);
        JTextArea texto = new JTextArea();
        texto.setEditable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setMargin(new Insets(16, 16, 16, 16));
        texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        centro.add(new JScrollPane(texto));
        JComboBox<String> selector = new JComboBox<>(opciones.keySet().toArray(String[]::new));
        // Supplier difiere el cálculo hasta que se solicita la opción.
        selector.addActionListener(e -> {
            texto.setText(gestion.listar().isEmpty() ? "Inventario vacío."
                    : opciones.get(selector.getSelectedItem()).get());
            texto.setCaretPosition(0);
        });
        selector.setSelectedIndex(0);
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.add(selector, BorderLayout.WEST);
        pie.add(FrmPrincipal.boton("Regresar", this::dispose), BorderLayout.EAST);
        centro.add(pie, BorderLayout.SOUTH);
        panel.add(centro);
        setContentPane(panel);
        setSize(Math.min(820, ventana.getWidth()), Math.min(550, ventana.getHeight()));
        setLocationRelativeTo(ventana);
    }
}
