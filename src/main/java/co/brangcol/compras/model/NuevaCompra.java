package co.brangcol.compras.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record NuevaCompra(String proveedor, String factura, LocalDate fecha, String bodega, String formaPago, LocalDate vencimiento, String observaciones, String cuenta, String medio, String referencia, BigDecimal abono, List<NuevaLineaCompra> lineas, List<PrecioVenta> precios, Boolean recibida, String orden) {
}
