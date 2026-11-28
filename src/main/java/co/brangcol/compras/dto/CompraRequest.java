package co.brangcol.compras.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CompraRequest(String proveedor, String factura, LocalDate fecha, String bodega, String formaPago, LocalDate vencimiento, String observaciones, String cuenta, String medio, String referencia, BigDecimal abono, List<LineaCompraRequest> lineas, List<PrecioVentaRequest> precios, Boolean recibida, String orden) {
}
