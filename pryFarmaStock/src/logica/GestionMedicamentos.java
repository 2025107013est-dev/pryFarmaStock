package logica;

import modelo.Medicamento;
import utilidades.Validaciones;
import java.time.LocalDate;
import java.util.*;
import java.util.function.*;

public class GestionMedicamentos {
    private final ArrayList<Medicamento> inventario = new ArrayList<>();
    private static final Comparator<Medicamento> NOMBRE =
            Comparator.comparing(Medicamento::getNombre, String.CASE_INSENSITIVE_ORDER)
                      .thenComparing(Medicamento::getCodigo);
    private static final Comparator<Medicamento> PRECIO = Comparator.comparingDouble(Medicamento::getPrecio);
    public static final Predicate<Medicamento> CON_STOCK = m -> m.getCantidad() > 0;
    public static final Predicate<Medicamento> BAJO = CON_STOCK.and(m -> m.getCantidad() <= 10);

    public enum Estado { Todos, Bajo, Agotado, Vencido, Próximo }
    public enum Orden { Nombre, PrecioAscendente, PrecioDescendente, Cantidad }

    /** Vista viva para reportes. Solo la gestión agrega o retira elementos. */
    public List<Medicamento> listar() {
        return Collections.unmodifiableList(inventario);
    }

    /** anyMatch termina en cuanto detecta una clave repetida. */
    public void registrar(Medicamento nuevo) {
        if (inventario.stream().anyMatch(m -> m.getCodigo().equals(nuevo.getCodigo())))
            throw new IllegalArgumentException("El código ya está registrado.");
        inventario.add(nuevo);
    }

    /** findFirst representa la ausencia mediante Optional.empty(). */
    public Optional<Medicamento> buscar(String codigo) {
        return inventario.stream().filter(m -> m.getCodigo().equalsIgnoreCase(codigo.strip())).findFirst();
    }

    /** Reemplaza el registro completo por código, sin depender de la fila visible. */
    public void modificar(Medicamento nuevo) {
        if (buscar(nuevo.getCodigo()).isEmpty()) throw new IllegalArgumentException("Código inexistente.");
        inventario.replaceAll(m -> m.getCodigo().equals(nuevo.getCodigo()) ? nuevo : m);
    }

    /** Ajusta solo el stock cuando existe el código y comunica si lo encontró. */
    public boolean actualizarCantidad(String codigo, int cantidad) {
        Optional<Medicamento> resultado = buscar(codigo);
        resultado.ifPresent(m -> m.setCantidad(cantidad));
        return resultado.isPresent();
    }

    /** removeIf devuelve si se eliminó algún elemento. */
    public boolean eliminar(String codigo) {
        return inventario.removeIf(m -> m.getCodigo().equalsIgnoreCase(codigo.strip()));
    }

    /** Adapta el ejercicio 11 del manual a una actualización en la lista mutable. */
    public void renombrarCategoria(String anterior, String nueva) {
        String destino = Validaciones.texto(nueva, "nueva categoría");
        UnaryOperator<Medicamento> cambiar = m -> m.getCategoria().equals(anterior)
                ? m.conCategoria(destino) : m;
        inventario.replaceAll(cambiar);
    }

    /** Extrae los valores únicos para ambos filtros mediante una referencia a getter. */
    public List<String> opciones(Function<Medicamento, String> campo) {
        return inventario.stream().map(campo).distinct().sorted().toList();
    }

    /** El día de vencimiento aún está incluido en el intervalo válido. */
    public static Predicate<Medicamento> vencido(LocalDate hoy) {
        return m -> m.getVencimiento().isBefore(hoy);
    }

    /** Cada consulta usa un stream nuevo. Filtramos antes de proyectar los datos en la tabla. */
    public List<Medicamento> consultar(String texto, String categoria, String laboratorio,
                                       Estado estado, Orden orden) {
        LocalDate hoy = LocalDate.now();
        String clave = texto.strip().toUpperCase(Locale.ROOT);
        Predicate<Medicamento> codigo = m -> m.getCodigo().contains(clave);
        Predicate<Medicamento> coincide = codigo.or(m -> m.getNombre().toUpperCase(Locale.ROOT).contains(clave));
        if (categoria != null) coincide = coincide.and(m -> categoria.equals(m.getCategoria()));
        if (laboratorio != null) coincide = coincide.and(m -> laboratorio.equals(m.getLaboratorio()));
        Predicate<Medicamento> condicion = switch (estado) {
            case Todos -> m -> true;
            case Bajo -> BAJO;
            case Agotado -> CON_STOCK.negate();
            case Vencido -> vencido(hoy);
            case Próximo -> vencido(hoy).negate().and(m -> !m.getVencimiento().isAfter(hoy.plusDays(30)));
        };
        Comparator<Medicamento> criterio = switch (orden) {
            case Nombre -> NOMBRE;
            case PrecioAscendente -> PRECIO;
            case PrecioDescendente -> PRECIO.reversed();
            case Cantidad -> Comparator.comparingInt(Medicamento::getCantidad);
        };
        return inventario.stream().filter(coincide.and(condicion)).sorted(criterio.thenComparing(NOMBRE)).toList();
    }

    /** sort fija el orden inicial del inventario. sorted solo ordena una consulta. */
    public void cargarEjemplos() {
        if (!inventario.isEmpty()) return;
        LocalDate hoy = LocalDate.now();
        registrar(new Medicamento("M01", "Paracetamol", "Analgésico", "Nova", 2.50, 40, hoy.plusDays(90)));
        registrar(new Medicamento("M02", "Ibuprofeno", "Antiinflamatorio", "Andes", 4, 10, hoy.plusDays(30)));
        registrar(new Medicamento("M03", "Amoxicilina", "Antibiótico", "Nova", 12, 0, hoy.minusDays(5)));
        registrar(new Medicamento("M04", "Loratadina", "Antialérgico", "Sol", 5, 8, hoy));
        registrar(new Medicamento("M05", "Omeprazol", "Digestivo", "Andes", 6, 22, hoy.plusDays(31)));
        registrar(new Medicamento("M06", "Vitamina C", "Suplemento", "Sol", 8, 60, hoy.plusDays(180)));
        registrar(new Medicamento("M07", "Cetirizina", "Antialérgico", "Nova", 7, 1, hoy.minusDays(1)));
        registrar(new Medicamento("M08", "Suero oral", "Rehidratante", "Sol", 3, 35, hoy.plusDays(12)));
        registrar(new Medicamento("M09", "Naproxeno", "Antiinflamatorio", "Andes", 9, 0, hoy.plusDays(120)));
        registrar(new Medicamento("M10", "Diclofenaco", "Antiinflamatorio", "Nova", 10, 18, hoy.plusDays(75)));
        inventario.sort(NOMBRE);
    }
}
