import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Módulo de cálculo y reporte de ventas que aplica reglas de descuento
 * por volumen y membresía VIP bajo principios de Clean Code.
 */
public class SalesReview {

    /** Cantidad mínima de unidades para aplicar el descuento por volumen. */
    private static final int CANTIDAD_MINIMA_DESCUENTO_VOLUMEN = 10;

    /** Porcentaje de descuento por volumen (10 %). */
    private static final double TASA_DESCUENTO_VOLUMEN = 0.10;

    /** Porcentaje de descuento adicional para clientes VIP (5 %). */
    private static final double TASA_DESCUENTO_VIP = 0.05;

    /**
     * Representa una línea de venta individual con sus validaciones y cálculo propio.
     */
    public static final class Venta {

        private final String nombreProducto;
        private final double precioUnitario;
        private final int cantidad;

        /**
         * Crea una instancia de venta validando las reglas básicas de integridad.
         *
         * @param nombreProducto nombre descriptivo del producto
         * @param precioUnitario precio por unidad (mayor o igual a cero)
         * @param cantidad       unidades vendidas (mayor a cero)
         */
        public Venta(final String nombreProducto, final double precioUnitario, final int cantidad) {
            if (nombreProducto == null || nombreProducto.isBlank()) {
                throw new IllegalArgumentException("El nombre del producto no puede ser nulo ni estar vacío.");
            }
            if (precioUnitario < 0) {
                throw new IllegalArgumentException("El precio unitario no puede ser negativo.");
            }
            if (cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad vendida debe ser mayor que cero.");
            }
            this.nombreProducto = nombreProducto;
            this.precioUnitario = precioUnitario;
            this.cantidad = cantidad;
        }

        /**
         * Calcula el importe total de esta línea de venta.
         *
         * @return producto entre el precio unitario y la cantidad
         */
        public double calcularSubtotal() {
            return precioUnitario * cantidad;
        }

        public String getNombreProducto() {
            return nombreProducto;
        }

        public double getPrecioUnitario() {
            return precioUnitario;
        }

        public int getCantidad() {
            return cantidad;
        }
    }

    /**
     * Calcula el subtotal bruto sumando el importe de cada venta.
     *
     * @param ventas lista de ventas registradas
     * @return suma total antes de descuentos
     */
    public double calcularSubtotal(final List<Venta> ventas) {
        validarListaVentas(ventas);
        double subtotal = 0.0;
        for (Venta venta : ventas) {
            subtotal += venta.calcularSubtotal();
        }
        return subtotal;
    }

    /**
     * Obtiene la cantidad total de unidades vendidas en la lista.
     *
     * @param ventas lista de ventas registradas
     * @return suma total de unidades
     */
    public int calcularTotalUnidades(final List<Venta> ventas) {
        validarListaVentas(ventas);
        int totalUnidades = 0;
        for (Venta venta : ventas) {
            totalUnidades += venta.getCantidad();
        }
        return totalUnidades;
    }

    /**
     * Calcula el importe final aplicando primero el descuento por volumen
     * y luego el descuento VIP sobre el monto ya descontado.
     *
     * @param ventas       lista de ventas registradas
     * @param esClienteVip indica si el cliente tiene categoría VIP
     * @return total final a pagar
     */
    public double calcularTotalFinal(final List<Venta> ventas, final boolean esClienteVip) {
        double subtotal = calcularSubtotal(ventas);
        int totalUnidades = calcularTotalUnidades(ventas);

        double montoConDescuentoVolumen = aplicarDescuentoPorVolumen(subtotal, totalUnidades);
        return aplicarDescuentoVip(montoConDescuentoVolumen, esClienteVip);
    }

    /**
     * Muestra en consola el detalle por producto, el subtotal y el total final.
     *
     * @param ventas       lista de ventas registradas
     * @param esClienteVip indica si el cliente tiene categoría VIP
     */
    public void mostrarResumenVentas(final List<Venta> ventas, final boolean esClienteVip) {
        validarListaVentas(ventas);

        for (Venta venta : ventas) {
            System.out.println(venta.getNombreProducto() + ": " + venta.calcularSubtotal());
        }

        double subtotal = calcularSubtotal(ventas);
        double totalFinal = calcularTotalFinal(ventas, esClienteVip);

        System.out.printf(Locale.US, "Subtotal: %.2f%n", subtotal);
        System.out.printf(Locale.US, "Total: %.2f%n", totalFinal);
    }

    private double aplicarDescuentoPorVolumen(final double monto, final int totalUnidades) {
        if (totalUnidades >= CANTIDAD_MINIMA_DESCUENTO_VOLUMEN) {
            return monto * (1.0 - TASA_DESCUENTO_VOLUMEN);
        }
        return monto;
    }

    private double aplicarDescuentoVip(final double monto, final boolean esClienteVip) {
        if (esClienteVip) {
            return monto * (1.0 - TASA_DESCUENTO_VIP);
        }
        return monto;
    }

    private void validarListaVentas(final List<Venta> ventas) {
        Objects.requireNonNull(ventas, "La lista de ventas no puede ser nula.");
        for (Venta venta : ventas) {
            Objects.requireNonNull(venta, "La lista de ventas no puede contener registros nulos.");
        }
    }

    /**
     * Punto de entrada principal para ejecutar el resumen de ventas.
     *
     * @param args argumentos de consola (no utilizados)
     */
    public static void main(final String[] args) {

        System.out.println("Esta es la prueba de refactorización");

        SalesReview auditoriaVentas = new SalesReview();

        List<Venta> ventas = List.of(
                new Venta("Mouse", 20, 3),
                new Venta("Keyboard", 50, 7)
        );

        auditoriaVentas.mostrarResumenVentas(ventas, true);
    }
}
