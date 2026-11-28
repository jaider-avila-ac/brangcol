package co.brangcol.ventas.model;

import java.util.List;

public record Venta(VentaEncabezado encabezado, List<LineaVenta> lineas, List<PagoVenta> pagos, List<NotaVenta> notas) {
}
