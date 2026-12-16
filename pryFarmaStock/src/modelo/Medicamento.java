package modelo;

import java.time.LocalDate;
import java.util.Locale;
import utilidades.Validaciones;

public class Medicamento {
    private final String codigo, nombre, categoria, laboratorio;
    private final double precio;
    private int cantidad;
    private final LocalDate vencimiento;

    /** El código normalizado conserva la identidad aunque cambien los demás datos. */
    public Medicamento(String codigo, String nombre, String categoria, String laboratorio,
                       double precio, int cantidad, LocalDate vencimiento) {
        this.codigo = Validaciones.texto(codigo, "código").toUpperCase(Locale.ROOT);
        this.nombre = Validaciones.texto(nombre, "nombre");
        this.categoria = Validaciones.texto(categoria, "categoría");
        this.laboratorio = Validaciones.texto(laboratorio, "laboratorio");
        this.precio = Validaciones.validarPrecio(precio);
        setCantidad(cantidad);
        if (vencimiento == null || vencimiento.getYear() < 1 || vencimiento.getYear() > 9999)
            throw new IllegalArgumentException("Vencimiento inválido.");
        this.vencimiento = vencimiento;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public String getLaboratorio() { return laboratorio; }
    public double getPrecio() { return precio; }
    public int getCantidad() { return cantidad; }
    public LocalDate getVencimiento() { return vencimiento; }

    /** Cambio puntual de existencias, como el setter del ejemplo del manual. */
    public void setCantidad(int cantidad) {
        if (cantidad < 0) throw new IllegalArgumentException("La cantidad no puede ser negativa.");
        this.cantidad = cantidad;
    }

    /** Una copia permite reclasificar sin alterar el objeto anterior. */
    public Medicamento conCategoria(String nueva) {
        return new Medicamento(codigo, nombre, nueva, laboratorio, precio, cantidad, vencimiento);
    }

    @Override public String toString() {
        return codigo + " · " + nombre;
    }
}
