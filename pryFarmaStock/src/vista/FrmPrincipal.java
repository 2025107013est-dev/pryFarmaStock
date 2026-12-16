package vista;

import logica.GestionMedicamentos;
import modelo.Medicamento;
import utilidades.Validaciones;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class FrmPrincipal extends JFrame {
    static final Color VERDE = new Color(18, 89, 72);
    static final Color SUAVE = new Color(224, 242, 233);
    private final GestionMedicamentos gestion;
    private final JTextField codigo = new JTextField(), nombre = new JTextField(),
            laboratorio = new JTextField(), precio = new JTextField(), cantidad = new JTextField(),
            fecha = new JTextField(), busqueda = new JTextField();
    private final JComboBox<String> categoria = new JComboBox<>(), categorias = new JComboBox<>(),
            laboratorios = new JComboBox<>();
    private final JComboBox<String> estado = new JComboBox<>(new String[]{
            "Todos", "Stock bajo", "Agotados", "Vencidos", "Próximos (0–30 días)"});
    private final JComboBox<String> orden = new JComboBox<>(new String[]{
            "Nombre A–Z", "Precio ↑", "Precio ↓", "Cantidad ↑"});
    private final JLabel contador = new JLabel();
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{
            "Código", "Nombre", "Categoría", "Laboratorio", "Precio S/", "Unidades", "Vence"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private boolean preparando;
    private String consulta = "";

    /** Distribuye el editor y las consultas sin usar posiciones absolutas. */
    public FrmPrincipal(GestionMedicamentos gestion) {
        super("FarmaStock · Control de medicamentos");
        this.gestion = gestion;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel base = new JPanel(new BorderLayout(12, 12));
        base.setBackground(new Color(242, 246, 244));
        base.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.add(titulo("FarmaStock   /   Inventario de medicamentos"));
        cabecera.add(boton("Reportes", () -> new FrmReportes(this, gestion).setVisible(true)), BorderLayout.EAST);
        base.add(cabecera, BorderLayout.NORTH);
        base.add(editor(), BorderLayout.WEST);
        base.add(inventario());
        setContentPane(base);
        mostrarTodos();
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1180, area.width), Math.min(700, area.height));
        setLocationRelativeTo(null);
    }

    /** Encabezado compartido por ambas ventanas. */
    static JLabel titulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setOpaque(true);
        etiqueta.setBackground(VERDE);
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        etiqueta.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
        return etiqueta;
    }

    /** Centraliza el estilo y muestra errores de validación sin cerrar la aplicación. */
    static JButton boton(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setBackground(SUAVE);
        boton.setForeground(VERDE);
        boton.addActionListener(e -> {
            try {
                accion.run();
            } catch (IllegalArgumentException error) {
                JOptionPane.showMessageDialog(boton, error.getMessage(), "Revisa los datos", JOptionPane.WARNING_MESSAGE);
            }
        });
        return boton;
    }

    /** Agrupa el rótulo y su control para que cambien de tamaño juntos. */
    private JPanel campo(String texto, JComponent control) {
        JPanel panel = new JPanel(new BorderLayout(0, 3));
        panel.setOpaque(false);
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(VERDE);
        etiqueta.setLabelFor(control);
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(control);
        return panel;
    }

    /** La categoría editable admite nuevas opciones sin un catálogo externo. */
    private JScrollPane editor() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        categoria.setEditable(true);
        panel.add(campo("Código único", codigo));
        panel.add(campo("Nombre", nombre));
        panel.add(campo("Categoría · elige o escribe", categoria));
        panel.add(campo("Laboratorio", laboratorio));
        panel.add(campo("Precio unitario (S/)", precio));
        panel.add(campo("Cantidad disponible", cantidad));
        panel.add(campo("Vencimiento (AAAA-MM-DD)", fecha));
        JPanel acciones = new JPanel(new GridLayout(2, 2, 5, 5));
        acciones.add(boton("Registrar", () -> guardar(false)));
        acciones.add(boton("Modificar", () -> guardar(true)));
        acciones.add(boton("Eliminar", this::eliminar));
        acciones.add(boton("Limpiar", this::limpiar));
        JPanel bloque = new JPanel(new BorderLayout());
        bloque.add(panel);
        bloque.add(acciones, BorderLayout.SOUTH);
        JScrollPane desplazamiento = new JScrollPane(bloque);
        desplazamiento.setPreferredSize(new Dimension(260, 500));
        return desplazamiento;
    }

    /** Los filtros se combinan con la última búsqueda confirmada. */
    private JPanel inventario() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        JPanel superior = new JPanel(new GridLayout(2, 1, 0, 8));
        superior.setOpaque(false);
        JPanel buscar = new JPanel(new BorderLayout(6, 0));
        buscar.setOpaque(false);
        buscar.add(campo("Código o nombre", busqueda));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 9));
        botones.setOpaque(false);
        botones.add(boton("Buscar", this::buscar));
        botones.add(boton("Mostrar todos", this::mostrarTodos));
        buscar.add(botones, BorderLayout.EAST);
        busqueda.addActionListener(e -> buscar());
        superior.add(buscar);
        JPanel filtros = new JPanel(new GridLayout(1, 4, 6, 0));
        filtros.setOpaque(false);
        filtros.add(campo("Categoría", categorias));
        filtros.add(campo("Laboratorio", laboratorios));
        filtros.add(campo("Estado", estado));
        filtros.add(campo("Ordenar por", orden));
        List.of(categorias, laboratorios, estado, orden).forEach(c -> c.addActionListener(e -> {
            if (!preparando) refrescar();
        }));
        superior.add(filtros);
        panel.add(superior, BorderLayout.NORTH);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(30);
        tabla.setSelectionBackground(SUAVE);
        tabla.setSelectionForeground(VERDE);
        tabla.setGridColor(new Color(225, 232, 228));
        tabla.setShowVerticalLines(false);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setBackground(SUAVE);
        tabla.setFillsViewportHeight(true);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(135);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(100);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0)
                gestion.buscar(seleccion()).ifPresent(this::cargar);
        });
        panel.add(new JScrollPane(tabla));
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.add(contador);
        pie.add(boton("Renombrar categoría", this::renombrar), BorderLayout.EAST);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    /** Reinicia filtros y actualiza las opciones tras cada cambio del inventario. */
    private void mostrarTodos() {
        preparando = true;
        consulta = "";
        busqueda.setText("");
        categorias.removeAllItems();
        categoria.removeAllItems();
        laboratorios.removeAllItems();
        categorias.addItem("Todas");
        laboratorios.addItem("Todos");
        gestion.opciones(Medicamento::getCategoria).forEach(c -> {
            categorias.addItem(c);
            categoria.addItem(c);
        });
        gestion.opciones(Medicamento::getLaboratorio).forEach(laboratorios::addItem);
        estado.setSelectedIndex(0);
        orden.setSelectedIndex(0);
        preparando = false;
        refrescar();
    }

    /** Consumer convierte cada resultado en una fila, sin modificar la lista de toList. */
    private void refrescar() {
        limpiar();
        modelo.setRowCount(0);
        List<Medicamento> filas = gestion.consultar(consulta,
                categorias.getSelectedIndex() == 0 ? null : (String) categorias.getSelectedItem(),
                laboratorios.getSelectedIndex() == 0 ? null : (String) laboratorios.getSelectedItem(),
                GestionMedicamentos.Estado.values()[estado.getSelectedIndex()],
                GestionMedicamentos.Orden.values()[orden.getSelectedIndex()]);
        Consumer<Medicamento> agregar = m -> modelo.addRow(new Object[]{m.getCodigo(), m.getNombre(),
                m.getCategoria(), m.getLaboratorio(), String.format(java.util.Locale.ROOT, "%.2f", m.getPrecio()),
                m.getCantidad(), m.getVencimiento()});
        filas.forEach(agregar);
        contador.setText(filas.size() + " de " + gestion.listar().size() + " registros");
    }

    private void buscar() {
        consulta = busqueda.getText();
        refrescar();
        if (tabla.getRowCount() == 0) JOptionPane.showMessageDialog(this, "Sin resultados con los filtros actuales.");
    }

    /** La fila solo sirve para leer la clave. Nunca se indexa el ArrayList. */
    private String seleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) throw new IllegalArgumentException("Selecciona un medicamento de la tabla.");
        return tabla.getValueAt(fila, 0).toString();
    }

    /** Bloquea el código para evitar cambiar la identidad al editar. */
    private void cargar(Medicamento m) {
        codigo.setText(m.getCodigo());
        codigo.setEditable(false);
        nombre.setText(m.getNombre());
        categoria.setSelectedItem(m.getCategoria());
        laboratorio.setText(m.getLaboratorio());
        precio.setText(java.math.BigDecimal.valueOf(m.getPrecio()).toPlainString());
        cantidad.setText(String.valueOf(m.getCantidad()));
        fecha.setText(m.getVencimiento().toString());
    }

    private void limpiar() {
        tabla.clearSelection();
        codigo.setEditable(true);
        List.of(codigo, nombre, laboratorio, precio, cantidad, fecha).forEach(c -> c.setText(""));
        categoria.setSelectedItem("");
    }

    /** Se validan todos los valores antes de modificar la colección. */
    private void guardar(boolean editar) {
        String clave = editar ? seleccion() : codigo.getText();
        Medicamento nuevo = new Medicamento(clave, nombre.getText(), (String) categoria.getEditor().getItem(),
                laboratorio.getText(), Validaciones.precio(precio.getText()),
                Validaciones.cantidad(cantidad.getText()), Validaciones.fecha(fecha.getText()));
        if (editar) gestion.modificar(nuevo);
        else gestion.registrar(nuevo);
        mostrarTodos();
    }

    private void eliminar() {
        String clave = seleccion();
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar " + clave + "?", "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            gestion.eliminar(clave);
            mostrarTodos();
        }
    }

    /** Se indica el alcance global antes de aplicar replaceAll. */
    private void renombrar() {
        if (categorias.getSelectedIndex() <= 0)
            throw new IllegalArgumentException("Elige una categoría en el filtro superior.");
        String anterior = (String) categorias.getSelectedItem();
        String nueva = JOptionPane.showInputDialog(this, "Nueva categoría para TODOS los registros de " + anterior, anterior);
        if (nueva != null) {
            gestion.renombrarCategoria(anterior, nueva);
            mostrarTodos();
        }
    }
}
