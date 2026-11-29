package co.brangcol.ventas.model;

import java.time.LocalDate;
import java.util.List;

public record NuevaVenta(String cliente, String clase, String formaPago, LocalDate vencimiento, String bodega, String vendedor, String cotizacion, String observaciones, List<NuevaLinea> lineas, List<NuevoPagoVenta> pagos, String autorizacion) {
}
