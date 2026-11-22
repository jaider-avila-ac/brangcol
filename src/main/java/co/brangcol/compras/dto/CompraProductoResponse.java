package co.brangcol.compras.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompraProductoResponse(String compra, String numero, LocalDate fecha, String proveedor, BigDecimal cantidad, String unidad, BigDecimal costoUnidad, BigDecimal costoBase, String estado) {
}
