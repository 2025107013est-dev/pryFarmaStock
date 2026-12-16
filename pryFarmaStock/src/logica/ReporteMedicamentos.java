package logica;

import modelo.Medicamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

public class ReporteMedicamentos {
    private final List<Medicamento> datos;

    /** Conserva la vista de la colección original, no una copia de sus filas. */
    public ReporteMedicamentos(GestionMedicamentos gestion) {
        datos = gestion.listar();
    }

    /** Amplía a long antes de sumar para admitir varias cantidades grandes. */
    public long unidades() {
        return datos.stream().mapToInt(Medicamento::getCantidad).asLongStream().sum();
    }

    /** reduce combina los subtotales en decimal para evitar errores de suma monetaria. */
    public BigDecimal valor() {
        BinaryOperator<BigDecimal> sumar = BigDecimal::add;
        return datos.stream().map(m -> BigDecimal.valueOf(m.getPrecio())
                .multiply(BigDecimal.valueOf(m.getCantidad()))).reduce(BigDecimal.ZERO, sumar);
    }

    /** Promedio simple por registro. La vista distingue ausencia de precio y cero. */
    public OptionalDouble promedio() {
        return datos.stream().mapToDouble(Medicamento::getPrecio).average();
    }

    /** Indicadores que aparecen encima de todos los reportes. */
    public String resumen() {
        OptionalDouble media = promedio();
        return String.format(Locale.ROOT, "%d registros     •     %d unidades     •     Valor S/ %.2f     •     Precio medio %s",
                datos.size(), unidades(), valor(), media.isPresent() ? soles(media.getAsDouble()) : "—");
    }

    private static String soles(double precio) {
        return String.format(Locale.ROOT, "S/ %.2f", precio);
    }

    /** Los extremos son opcionales porque puede no haber registros. */
    public String precios() {
        Comparator<Medicamento> criterio = Comparator.comparingDouble(Medicamento::getPrecio);
        Function<Medicamento, String> detalle = m -> m + "    " + soles(m.getPrecio());
        String caro = datos.stream().max(criterio).map(detalle).orElse("Sin datos");
        String economico = datos.stream().min(criterio).map(detalle).orElse("Sin datos");
        return "Más caro         " + caro + "\nMás económico    " + economico;
    }

    /** Como en el ejercicio del podio, limit y skip dividen la clasificación sin solapar filas. */
    public String ranking() {
        List<Medicamento> ordenados = datos.stream()
                .sorted(Comparator.comparingInt(Medicamento::getCantidad).reversed()
                        .thenComparing(Medicamento::getCodigo)).toList();
        Function<Medicamento, String> fila = m -> m + "    " + m.getCantidad() + " uds.";
        return "Tres mayores existencias\n" + ordenados.stream().limit(3).map(fila).collect(Collectors.joining("\n"))
                + "\n\nDesde el cuarto puesto\n" + ordenados.stream().skip(3).map(fila).collect(Collectors.joining("\n"));
    }

    /** La categoría cumple el papel de carrera en los ejercicios 8 y 9 del docente. */
    public String categorias() {
        Map<String, Long> cantidades = datos.stream().collect(
                Collectors.groupingBy(Medicamento::getCategoria, Collectors.counting()));
        Map<String, Double> medias = datos.stream().collect(
                Collectors.groupingBy(Medicamento::getCategoria, Collectors.averagingDouble(Medicamento::getPrecio)));
        Map<String, List<String>> grupos = datos.stream().collect(Collectors.groupingBy(
                Medicamento::getCategoria, TreeMap::new, Collectors.mapping(Medicamento::toString, Collectors.toList())));
        StringBuilder salida = new StringBuilder();
        grupos.forEach((categoria, nombres) -> salida.append(categoria).append("    Registros: ")
                .append(cantidades.get(categoria)).append("    Precio medio: ").append(soles(medias.get(categoria)))
                .append("\n").append(String.join(", ", nombres)).append("\n\n"));
        return salida.toString();
    }

    /** Acumula unidades y crea una lista de reposición solo donde hay faltantes. */
    public String laboratorios() {
        Set<String> unicos = datos.stream().map(Medicamento::getLaboratorio).collect(Collectors.toSet());
        Map<String, Long> unidades = new HashMap<>();
        Map<String, List<String>> reponer = new HashMap<>();
        datos.forEach(m -> {
            String laboratorio = m.getLaboratorio();
            unidades.merge(laboratorio, (long) m.getCantidad(), Long::sum);
            if (m.getCantidad() <= 10)
                reponer.computeIfAbsent(laboratorio, clave -> new ArrayList<>()).add(m.toString());
        });
        return unicos.stream().sorted().map(lab -> lab + "    " + unidades.get(lab) + " uds.\nReponer: "
                + String.join(", ", reponer.getOrDefault(lab, List.of("ninguno")))).collect(Collectors.joining("\n\n"));
    }

    /** partitioningBy garantiza ambas claves incluso si un grupo está vacío. */
    public String vigencia() {
        Predicate<Medicamento> vencido = GestionMedicamentos.vencido(LocalDate.now());
        Map<Boolean, List<Medicamento>> grupos = datos.stream().collect(Collectors.partitioningBy(vencido));
        String aviso = datos.stream().noneMatch(vencido) ? "Sin vencidos" : "Revisar vencidos";
        return aviso + "\n\nVencidos\n" + fechas(grupos.get(true)) + "\n\nNo vencidos\n" + fechas(grupos.get(false));
    }

    private String fechas(List<Medicamento> grupo) {
        return grupo.isEmpty() ? "Ninguno" : grupo.stream().map(m -> m + "    " + m.getVencimiento())
                .collect(Collectors.joining("\n"));
    }

    /** toMap indexa cantidades por la clave única verificada al registrar. */
    public String existencias() {
        if (datos.isEmpty()) return "Sin registros";
        Map<String, Integer> stock = datos.stream().collect(Collectors.toMap(
                Medicamento::getCodigo, Medicamento::getCantidad));
        boolean disponibles = datos.stream().allMatch(GestionMedicamentos.CON_STOCK);
        long bajos = datos.stream().filter(GestionMedicamentos.BAJO).count();
        DoubleSummaryStatistics cifras = stock.values().stream().collect(Collectors.summarizingDouble(Integer::doubleValue));
        StringBuilder salida = new StringBuilder(disponibles ? "Todos tienen stock" : "Hay agotados");
        salida.append("\nStock bajo: ").append(bajos).append(String.format(Locale.ROOT,
                "\nUnidades por código: mín. %.0f   media %.2f   máx. %.0f\n\n",
                cifras.getMin(), cifras.getAverage(), cifras.getMax()));
        new TreeMap<>(stock).forEach((codigo, saldo) -> salida.append(codigo).append("    ").append(saldo).append("\n"));
        return salida.toString();
    }

    /** joining arma un bloque por medicamento sin un separador sobrante al final. */
    public String listado() {
        return datos.stream().map(m -> m + "    " + m.getCategoria() + " / " + m.getLaboratorio()
                + "\n" + soles(m.getPrecio()) + "    " + m.getCantidad() + " uds.    Vence " + m.getVencimiento())
                .collect(Collectors.joining("\n\n"));
    }
}
