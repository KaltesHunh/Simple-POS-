package Controller;

import Database.Actions;
import Model.DetallesFactura;
import Model.Factura;
import Model.Producto;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VentaController {

    public static final double IVA = 0.16;
    private final Actions actions;

    public VentaController() {
        this.actions = new Actions();
    }

    // ---------- LÓGICA PURA (para JUnit y cálculos en vivo) ----------

    public boolean hayStock(Producto p, int cantidad) {
        return p != null && cantidad > 0 && cantidad <= p.getStock();
    }

    public double calcularSubtotal(List<DetallesFactura> carrito) {
        double subtotal = 0;
        if (carrito != null) {
            for (DetallesFactura d : carrito) {
                subtotal += d.getPrecioUnitario() * d.getCantidad();
            }
        }
        return subtotal;
    }

    public double calcularTotal(double subtotal) {
        return subtotal * (1 + IVA);
    }

    // ---------- PROCESAMIENTO DE VENTA Y REPORTES ----------

    public String procesarVenta(int idUsuario, List<DetallesFactura> carrito, List<String> nombresProductos) throws SQLException {
        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }

        double subtotal = calcularSubtotal(carrito);
        double total = calcularTotal(subtotal);
        double montoIva = total - subtotal;
        Date hoy = Date.valueOf(LocalDate.now());

        int idFactura;
        try {
            actions.iniciarTransaccion();

            for (int i = 0; i < carrito.size(); i++) {
                DetallesFactura detalle = carrito.get(i);
                int stockActual = actions.obtenerStockBloqueado(detalle.getIdProducto());
                String nombre = (nombresProductos != null && i < nombresProductos.size())
                        ? nombresProductos.get(i)
                        : "Producto #" + detalle.getIdProducto();

                if (stockActual < 0) {
                    throw new SQLException("El producto \"" + nombre + "\" ya no está disponible.");
                }
                if (detalle.getCantidad() <= 0 || detalle.getCantidad() > stockActual) {
                    throw new SQLException("Stock insuficiente para \"" + nombre + "\". Disponible: " + stockActual);
                }
            }

            idFactura = actions.crearFactura(hoy, idUsuario, total);
            if (idFactura <= 0) {
                throw new SQLException("No se pudo generar el folio de la factura.");
            }

            for (DetallesFactura detalle : carrito) {
                actions.crearDetalleFactura(
                        detalle.getIdProducto(),
                        detalle.getCantidad(),
                        detalle.getPrecioUnitario(),
                        idFactura
                );
            }

            actions.confirmarTransaccion();
        } catch (SQLException | RuntimeException ex) {
            actions.revertirTransaccion();
            throw ex;
        }

        return generarTicket(idFactura, hoy.toString(), carrito, nombresProductos, subtotal, montoIva, total);
    }

    public List<Factura> obtenerVentasPorRango(String fechaInicio, String fechaFin) throws SQLException {
        List<Factura> todas = actions.leerFacturas();
        List<Factura> filtradas = new ArrayList<>();

        LocalDate inicio = (fechaInicio == null || fechaInicio.isBlank()) ? LocalDate.MIN : LocalDate.parse(fechaInicio.trim());
        LocalDate fin = (fechaFin == null || fechaFin.isBlank()) ? LocalDate.MAX : LocalDate.parse(fechaFin.trim());

        for (Factura f : todas) {
            LocalDate fechaFactura = LocalDate.parse(f.getFecha());
            if (!fechaFactura.isBefore(inicio) && !fechaFactura.isAfter(fin)) {
                filtradas.add(f);
            }
        }
        return filtradas;
    }

    public String obtenerDetallesVenta(int idFactura) throws SQLException {
        List<DetallesFactura> detalles = actions.leerDetallesFactura(idFactura);
        if (detalles.isEmpty()) {
            return "No hay detalles registrados para la factura #" + idFactura;
        }

        Map<Integer, String> mapaNombres = new HashMap<>();
        for (Producto p : actions.leerTodosLosProductos()) {
            mapaNombres.put(p.getIdProducto(), p.getTitulo());
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== DETALLE DE FACTURA #").append(idFactura).append(" ===\n\n");
        double subtotal = 0;

        for (DetallesFactura d : detalles) {
            String nombre = mapaNombres.getOrDefault(d.getIdProducto(), "Producto #" + d.getIdProducto());
            double importe = d.getPrecioUnitario() * d.getCantidad();
            subtotal += importe;
            sb.append(String.format("• %s | Cant: %d | P. Unit: $%.2f | Importe: $%.2f%n",
                    nombre, d.getCantidad(), d.getPrecioUnitario(), importe));
        }

        double total = calcularTotal(subtotal);
        sb.append("\n----------------------------------------\n");
        sb.append(String.format("Subtotal: $%.2f%n", subtotal));
        sb.append(String.format("IVA 16%%:  $%.2f%n", total - subtotal));
        sb.append(String.format("TOTAL:    $%.2f%n", total));
        return sb.toString();
    }

    private String generarTicket(int idFactura, String fecha, List<DetallesFactura> carrito,
                                 List<String> nombres, double subtotal, double iva, double total) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TICKET DE VENTA #").append(idFactura).append(" ===\n");
        sb.append("Fecha: ").append(fecha).append("\n");
        sb.append("----------------------------------\n");
        for (int i = 0; i < carrito.size(); i++) {
            DetallesFactura d = carrito.get(i);
            String nombre = (nombres != null && i < nombres.size()) ? nombres.get(i) : "Producto #" + d.getIdProducto();
            sb.append(String.format("%s x%d  -  $%.2f%n", nombre, d.getCantidad(), d.getPrecioUnitario() * d.getCantidad()));
        }
        sb.append("----------------------------------\n");
        sb.append(String.format("Subtotal: $%.2f%n", subtotal));
        sb.append(String.format("IVA 16%%:  $%.2f%n", iva));
        sb.append(String.format("TOTAL:    $%.2f%n", total));
        return sb.toString();
    }
}
