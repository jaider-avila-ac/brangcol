package co.brangcol.ventas.dto;

import java.time.LocalDate;
import java.util.List;

public record VentaRequest(String cliente, String clase, String formaPago, LocalDate vencimiento, String bodega, String vendedor, String cotizacion, String observaciones, List<LineaRequest> lineas, List<PagoVentaRequest> pagos, String autorizacion) {
}
